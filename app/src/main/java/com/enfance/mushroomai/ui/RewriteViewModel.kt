package com.enfance.mushroomai.ui

import android.app.Application
import android.content.Intent
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.enfance.mushroomai.MushroomAIApplication
import com.enfance.mushroomai.ai.EngineLoadState
import com.enfance.mushroomai.ai.PresetDefinitions
import com.enfance.mushroomai.model.InferenceBackendPreference
import com.enfance.mushroomai.model.ModelDownloader
import com.enfance.mushroomai.model.ModelEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.launch

enum class LaunchMode {
    Standalone,
    ProcessText,
    ShareText,
}

sealed class ModelUiState {
    data object Checking : ModelUiState()
    data class SetupRequired(
        val downloadable: List<ModelEntry>,
        val available: List<ModelEntry>,
        val selected: ModelEntry?,
    ) : ModelUiState()

    data class Downloading(
        val model: ModelEntry,
        val progress: Float,
        val downloadedBytes: Long,
        val totalBytes: Long?,
    ) : ModelUiState()

    data object LoadingEngine : ModelUiState()
    data class Ready(val activeModel: ModelEntry) : ModelUiState()
    data class Error(val message: String) : ModelUiState()
}

class RewriteViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as MushroomAIApplication
    private val modelRepository = app.modelRepository
    private val modelPreferences = app.modelPreferences
    private val modelDownloader = ModelDownloader(application)
    private val engineHolder = app.engineHolder

    private val _modelState = MutableStateFlow<ModelUiState>(ModelUiState.Checking)
    val modelState: StateFlow<ModelUiState> = _modelState.asStateFlow()

    private val _inputText = MutableStateFlow("")
    val inputText: StateFlow<String> = _inputText.asStateFlow()

    private val _outputText = MutableStateFlow("")
    val outputText: StateFlow<String> = _outputText.asStateFlow()

    private val _customPrompt = MutableStateFlow("")
    val customPrompt: StateFlow<String> = _customPrompt.asStateFlow()

    private val _isProcessing = MutableStateFlow(false)
    val isProcessing: StateFlow<Boolean> = _isProcessing.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _showModelSettings = MutableStateFlow(false)
    val showModelSettings: StateFlow<Boolean> = _showModelSettings.asStateFlow()

    private val _backendPreference = MutableStateFlow(modelPreferences.getBackendPreference())
    val backendPreference: StateFlow<InferenceBackendPreference> = _backendPreference.asStateFlow()

    var launchMode: LaunchMode = LaunchMode.Standalone
        private set

    var canReturnProcessedText: Boolean = false
        private set

    val presets = PresetDefinitions.all

    init {
        refreshModelState()
        viewModelScope.launch {
            engineHolder.loadState.collect { loadState ->
                when (loadState) {
                    is EngineLoadState.Loading -> {
                        if (_modelState.value !is ModelUiState.Downloading) {
                            _modelState.value = ModelUiState.LoadingEngine
                        }
                    }

                    is EngineLoadState.Ready -> {
                        val active = modelRepository.resolveSelectedModel(modelPreferences)
                        if (active != null) {
                            _modelState.value = ModelUiState.Ready(active)
                        }
                    }

                    is EngineLoadState.Error -> {
                        _modelState.value = ModelUiState.Error(loadState.message)
                    }

                    EngineLoadState.Idle -> Unit
                }
            }
        }
    }

    fun handleIntent(intent: Intent?) {
        if (intent == null) return

        launchMode = when (intent.action) {
            Intent.ACTION_PROCESS_TEXT -> LaunchMode.ProcessText
            Intent.ACTION_SEND -> LaunchMode.ShareText
            else -> LaunchMode.Standalone
        }

        canReturnProcessedText = launchMode == LaunchMode.ProcessText &&
            !intent.getBooleanExtra(Intent.EXTRA_PROCESS_TEXT_READONLY, false)

        val incoming = when (intent.action) {
            Intent.ACTION_PROCESS_TEXT ->
                intent.getCharSequenceExtra(Intent.EXTRA_PROCESS_TEXT)?.toString().orEmpty()
            Intent.ACTION_SEND ->
                intent.getStringExtra(Intent.EXTRA_TEXT).orEmpty()
            else -> ""
        }

        if (incoming.isNotBlank()) {
            _inputText.value = incoming
            _outputText.value = incoming
        }
    }

    fun updateInputText(value: String) {
        _inputText.value = value
    }

    fun updateCustomPrompt(value: String) {
        _customPrompt.value = value
    }

    fun updateOutputText(value: String) {
        _outputText.value = value
    }

    fun toggleModelSettings() {
        _showModelSettings.value = !_showModelSettings.value
    }

    fun setBackendPreference(preference: InferenceBackendPreference) {
        if (_backendPreference.value == preference) return
        modelPreferences.setBackendPreference(preference)
        _backendPreference.value = preference
        reloadEngineForSelectedModel()
    }

    fun selectModel(entry: ModelEntry) {
        modelPreferences.setSelectedModelId(entry.id)
        if (modelRepository.isDownloaded(entry)) {
            reloadEngineForSelectedModel()
        } else {
            refreshModelState()
        }
    }

    fun refreshModelState() {
        viewModelScope.launch {
            _modelState.value = ModelUiState.Checking
            try {
                val available = modelRepository.listAvailableModels()
                val selected = modelRepository.resolveSelectedModel(modelPreferences)
                if (available.isEmpty() || selected == null) {
                    _modelState.value = ModelUiState.SetupRequired(
                        downloadable = modelRepository.allDownloadableModels(),
                        available = available,
                        selected = selected,
                    )
                    return@launch
                }

                val modelPath = modelRepository.modelFile(selected).absolutePath
                if (engineHolder.isReadyFor(modelPath)) {
                    _modelState.value = ModelUiState.Ready(selected)
                    return@launch
                }

                engineHolder.preloadAsync(modelPath)
            } catch (e: Exception) {
                _modelState.value = ModelUiState.Error(e.message ?: "モデルの確認に失敗しました")
            }
        }
    }

    fun startModelDownload(entry: ModelEntry) {
        viewModelScope.launch {
            try {
                modelPreferences.setSelectedModelId(entry.id)
                _modelState.value = ModelUiState.Downloading(entry, 0f, 0L, null)
                modelDownloader.download(entry) { downloaded, total ->
                    val progress = if (total != null && total > 0L) {
                        downloaded.toFloat() / total.toFloat()
                    } else {
                        0f
                    }
                    _modelState.value = ModelUiState.Downloading(entry, progress, downloaded, total)
                }
                reloadEngineForSelectedModel()
            } catch (e: Exception) {
                _modelState.value = ModelUiState.Error(e.message ?: "ダウンロードに失敗しました")
            }
        }
    }

    fun rewrite(instruction: String) {
        val text = _inputText.value.trim()
        val prompt = instruction.trim()
        if (text.isBlank() || prompt.isBlank()) return

        val state = _modelState.value
        if (state !is ModelUiState.Ready && state !is ModelUiState.LoadingEngine) return
        if (engineHolder.loadState.value !is EngineLoadState.Ready) return

        viewModelScope.launch {
            _isProcessing.value = true
            _outputText.value = ""
            _errorMessage.value = null
            try {
                engineHolder.rewriteStreaming(prompt, text)
                    .catch { throw it }
                    .collect { chunk ->
                        _outputText.value += chunk
                    }
            } catch (e: Exception) {
                _errorMessage.value = e.message ?: "リライトに失敗しました"
            } finally {
                _isProcessing.value = false
            }
        }
    }

    fun availableModels(): List<ModelEntry> = modelRepository.listAvailableModels()

    fun downloadableModels(): List<ModelEntry> = modelRepository.allDownloadableModels()

    fun primaryModel(): ModelEntry = modelRepository.primaryModel()

    fun optionalModels(): List<ModelEntry> = modelRepository.optionalModels()

    fun selectedModel(): ModelEntry? = modelRepository.resolveSelectedModel(modelPreferences)

    fun downloadAndActivate(entry: ModelEntry) = startModelDownload(entry)

    private fun reloadEngineForSelectedModel() {
        viewModelScope.launch {
            val selected = modelRepository.resolveSelectedModel(modelPreferences) ?: run {
                refreshModelState()
                return@launch
            }
            try {
                engineHolder.close()
                val path = modelRepository.modelFile(selected).absolutePath
                engineHolder.preloadAsync(path)
            } catch (e: Exception) {
                _modelState.value = ModelUiState.Error(e.message ?: "モデルの切り替えに失敗しました")
            }
        }
    }

    override fun onCleared() {
        super.onCleared()
    }
}
