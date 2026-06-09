package com.enfance.mushroomai

import android.app.Activity
import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.enfance.mushroomai.model.InferenceBackendPreference
import com.enfance.mushroomai.model.ModelEntry
import com.enfance.mushroomai.ui.LaunchMode
import com.enfance.mushroomai.ui.ModelUiState
import com.enfance.mushroomai.ui.RewriteViewModel
import com.enfance.mushroomai.ui.formatBytes
import com.enfance.mushroomai.ui.theme.EnfanceColors
import com.enfance.mushroomai.ui.theme.EnfanceDivider
import com.enfance.mushroomai.ui.theme.EnfanceFilterChip
import com.enfance.mushroomai.ui.theme.EnfanceGlassCard
import com.enfance.mushroomai.ui.theme.EnfanceHeader
import com.enfance.mushroomai.ui.theme.EnfanceLoadingIndicator
import com.enfance.mushroomai.ui.theme.EnfanceOutlineButton
import com.enfance.mushroomai.ui.theme.EnfancePresetChip
import com.enfance.mushroomai.ui.theme.EnfancePrimaryButton
import com.enfance.mushroomai.ui.theme.EnfanceProgressBar
import com.enfance.mushroomai.ui.theme.EnfanceScreenBackground
import com.enfance.mushroomai.ui.theme.EnfanceSecondaryButton
import com.enfance.mushroomai.ui.theme.EnfanceSectionLabel
import com.enfance.mushroomai.ui.theme.EnfanceTextField
import com.enfance.mushroomai.ui.theme.MushroomAITheme

class MainActivity : ComponentActivity() {

    private val viewModel: RewriteViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        viewModel.handleIntent(intent)

        setContent {
            MushroomAITheme {
                RewriteApp(
                    viewModel = viewModel,
                    onApplyResult = { result -> returnProcessedText(result) },
                    onCancel = { finishWithCancel() },
                )
            }
        }
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        viewModel.handleIntent(intent)
    }

    private fun returnProcessedText(resultText: String) {
        if (viewModel.launchMode == LaunchMode.ProcessText && viewModel.canReturnProcessedText) {
            val resultIntent = Intent().apply {
                putExtra(Intent.EXTRA_PROCESS_TEXT, resultText)
                clipData = ClipData.newPlainText("rewrite", resultText)
            }
            setResult(Activity.RESULT_OK, resultIntent)
        }
        finish()
    }

    private fun finishWithCancel() {
        if (viewModel.launchMode == LaunchMode.ProcessText) {
            setResult(Activity.RESULT_CANCELED)
        }
        finish()
    }
}

@Composable
fun RewriteApp(
    viewModel: RewriteViewModel,
    onApplyResult: (String) -> Unit,
    onCancel: () -> Unit,
) {
    val modelState by viewModel.modelState.collectAsState()
    val context = LocalContext.current

    EnfanceScreenBackground {
        Scaffold(
            containerColor = EnfanceColors.Secondary50.copy(alpha = 0f),
            contentWindowInsets = WindowInsets.safeDrawing,
            topBar = {
                if (modelState is ModelUiState.Ready || modelState is ModelUiState.LoadingEngine) {
                    EnfanceHeader(
                        title = stringResource(R.string.app_name),
                        actionLabel = stringResource(R.string.model_settings),
                        onAction = viewModel::toggleModelSettings,
                        applyTopWindowInsets = true,
                    )
                }
            },
        ) { padding ->
            when (val state = modelState) {
                ModelUiState.Checking -> LoadingPanel(
                    message = stringResource(R.string.model_loading_engine),
                    modifier = Modifier.padding(padding),
                )

                is ModelUiState.SetupRequired -> ModelSetupPanel(
                    modifier = Modifier.padding(padding),
                    primaryModel = viewModel.primaryModel(),
                    optionalModels = viewModel.optionalModels(),
                    available = state.available,
                    selected = state.selected,
                    onSelect = viewModel::selectModel,
                    onDownloadAndActivate = viewModel::downloadAndActivate,
                )

                is ModelUiState.Downloading -> DownloadProgressPanel(
                    modifier = Modifier.padding(padding),
                    modelName = state.model.displayName,
                    progress = state.progress,
                    downloadedBytes = state.downloadedBytes,
                    totalBytes = state.totalBytes,
                )

                ModelUiState.LoadingEngine -> RewriteScreen(
                    modifier = Modifier.padding(padding),
                    viewModel = viewModel,
                    activeModelName = viewModel.selectedModel()?.displayName,
                    engineReady = false,
                    showHeader = false,
                    onCopy = { copyText(context, it) },
                    onShare = { shareText(context, it) },
                    onApplyResult = onApplyResult,
                    onCancel = onCancel,
                )

                is ModelUiState.Error -> ErrorPanel(
                    modifier = Modifier.padding(padding),
                    message = state.message,
                    onRetry = viewModel::refreshModelState,
                )

                is ModelUiState.Ready -> RewriteScreen(
                    modifier = Modifier.padding(padding),
                    viewModel = viewModel,
                    activeModelName = state.activeModel.displayName,
                    engineReady = true,
                    showHeader = false,
                    onCopy = { copyText(context, it) },
                    onShare = { shareText(context, it) },
                    onApplyResult = onApplyResult,
                    onCancel = onCancel,
                )
            }
        }
    }
}

private fun copyText(context: android.content.Context, text: String) {
    val clipboard = context.getSystemService(ClipboardManager::class.java)
    clipboard.setPrimaryClip(ClipData.newPlainText("rewrite", text))
    Toast.makeText(context, R.string.copied, Toast.LENGTH_SHORT).show()
}

private fun shareText(context: android.content.Context, text: String) {
    context.startActivity(
        Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }.let { Intent.createChooser(it, null) },
    )
}

@Composable
private fun LoadingPanel(message: String, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        EnfanceLoadingIndicator()
        Spacer(Modifier.height(16.dp))
        Text(message, style = MaterialTheme.typography.bodyMedium, color = EnfanceColors.TextMuted)
    }
}

@Composable
private fun ModelSetupPanel(
    primaryModel: ModelEntry,
    optionalModels: List<ModelEntry>,
    available: List<ModelEntry>,
    selected: ModelEntry?,
    onSelect: (ModelEntry) -> Unit,
    onDownloadAndActivate: (ModelEntry) -> Unit,
    modifier: Modifier = Modifier,
) {
    val scrollState = rememberScrollState()
    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(scrollState)
            .padding(horizontal = 20.dp, vertical = 24.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp),
    ) {
        EnfanceHeader(title = stringResource(R.string.app_name))

        Text(
            text = stringResource(R.string.model_download_title),
            style = MaterialTheme.typography.headlineMedium,
            color = EnfanceColors.TextMain,
        )
        Text(
            text = stringResource(R.string.model_download_description),
            style = MaterialTheme.typography.bodyMedium,
            color = EnfanceColors.TextMuted,
        )
        Text(
            text = stringResource(R.string.model_custom_hint),
            style = MaterialTheme.typography.bodySmall,
            color = EnfanceColors.TextMuted,
        )

        if (available.isNotEmpty()) {
            EnfanceSectionLabel(stringResource(R.string.model_section_downloaded))
            available.forEach { entry ->
                ModelCard(
                    entry = entry,
                    isSelected = entry.id == selected?.id,
                    isDownloaded = true,
                    actionLabel = if (entry.id == selected?.id) {
                        stringResource(R.string.model_selected)
                    } else {
                        stringResource(R.string.model_select_button)
                    },
                    onAction = { onSelect(entry) },
                    enabled = entry.id != selected?.id,
                )
            }
        }

        EnfanceSectionLabel(stringResource(R.string.model_section_recommended))
        SetupModelCard(
            entry = primaryModel,
            isDownloaded = available.any { it.id == primaryModel.id },
            isSelected = primaryModel.id == selected?.id,
            onSelect = { onSelect(primaryModel) },
            onDownloadAndActivate = { onDownloadAndActivate(primaryModel) },
        )

        if (optionalModels.isNotEmpty()) {
            EnfanceSectionLabel(stringResource(R.string.model_section_optional))
            optionalModels.forEach { entry ->
                SetupModelCard(
                    entry = entry,
                    isDownloaded = available.any { it.id == entry.id },
                    isSelected = entry.id == selected?.id,
                    onSelect = { onSelect(entry) },
                    onDownloadAndActivate = { onDownloadAndActivate(entry) },
                )
            }
        }
    }
}

@Composable
private fun SetupModelCard(
    entry: ModelEntry,
    isDownloaded: Boolean,
    isSelected: Boolean,
    onSelect: () -> Unit,
    onDownloadAndActivate: () -> Unit,
) {
    ModelCard(
        entry = entry,
        isSelected = isSelected,
        isDownloaded = isDownloaded,
        actionLabel = when {
            isSelected -> stringResource(R.string.model_selected)
            isDownloaded -> stringResource(R.string.model_select_button)
            else -> stringResource(R.string.model_download_button)
        },
        onAction = {
            if (isDownloaded) onSelect() else onDownloadAndActivate()
        },
        enabled = !isSelected,
    )
}

@Composable
private fun ModelCard(
    entry: ModelEntry,
    isSelected: Boolean,
    isDownloaded: Boolean,
    actionLabel: String,
    onAction: () -> Unit,
    enabled: Boolean = true,
) {
    EnfanceGlassCard {
        Text(entry.displayName, style = MaterialTheme.typography.titleMedium, color = EnfanceColors.TextMain)
        Text(entry.description, style = MaterialTheme.typography.bodySmall, color = EnfanceColors.TextMuted)
        Text(entry.approximateSizeLabel, style = MaterialTheme.typography.labelSmall, color = EnfanceColors.Sage)
        if (isSelected) {
            Text("✓ 選択中", color = EnfanceColors.Primary600, style = MaterialTheme.typography.labelMedium)
        }
        if (isDownloaded && !isSelected) {
            EnfanceSecondaryButton(onClick = onAction, enabled = enabled, modifier = Modifier.fillMaxWidth()) {
                Text(actionLabel)
            }
        } else if (!isSelected) {
            EnfancePrimaryButton(onClick = onAction, enabled = enabled, modifier = Modifier.fillMaxWidth()) {
                Text(actionLabel)
            }
        }
    }
}

@Composable
private fun DownloadProgressPanel(
    modelName: String,
    progress: Float,
    downloadedBytes: Long,
    totalBytes: Long?,
    modifier: Modifier = Modifier,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
    ) {
        Text(modelName, style = MaterialTheme.typography.headlineMedium, color = EnfanceColors.Primary600)
        Spacer(Modifier.height(16.dp))
        EnfanceProgressBar(progress = { progress.coerceIn(0f, 1f) })
        Spacer(Modifier.height(8.dp))
        val progressLabel = if (totalBytes != null) {
            "${formatBytes(downloadedBytes)} / ${formatBytes(totalBytes)}"
        } else {
            formatBytes(downloadedBytes)
        }
        Text(progressLabel, style = MaterialTheme.typography.bodySmall, color = EnfanceColors.TextMuted)
    }
}

@Composable
private fun ErrorPanel(message: String, onRetry: () -> Unit, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(message, color = EnfanceColors.Primary700, style = MaterialTheme.typography.bodyMedium)
        Spacer(Modifier.height(16.dp))
        EnfancePrimaryButton(onClick = onRetry) {
            Text("再試行")
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun RewriteScreen(
    viewModel: RewriteViewModel,
    activeModelName: String?,
    engineReady: Boolean,
    showHeader: Boolean,
    onCopy: (String) -> Unit,
    onShare: (String) -> Unit,
    onApplyResult: (String) -> Unit,
    onCancel: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val inputText by viewModel.inputText.collectAsState()
    val outputText by viewModel.outputText.collectAsState()
    val customPrompt by viewModel.customPrompt.collectAsState()
    val isProcessing by viewModel.isProcessing.collectAsState()
    val errorMessage by viewModel.errorMessage.collectAsState()
    val showModelSettings by viewModel.showModelSettings.collectAsState()
    val backendPreference by viewModel.backendPreference.collectAsState()
    val scrollState = rememberScrollState()

    Column(
        modifier = modifier
            .fillMaxSize()
            .imePadding()
            .verticalScroll(scrollState)
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        if (showHeader) {
            EnfanceHeader(
                title = stringResource(R.string.app_name),
                actionLabel = stringResource(R.string.model_settings),
                onAction = viewModel::toggleModelSettings,
                applyTopWindowInsets = true,
            )
        }

        if (activeModelName != null) {
            val backendLabel = if (backendPreference == InferenceBackendPreference.Gpu) "GPU" else "CPU"
            Text(
                text = stringResource(R.string.model_active_with_backend, activeModelName, backendLabel),
                style = MaterialTheme.typography.labelMedium,
                color = EnfanceColors.Primary600,
            )
        }

        if (!engineReady) {
            EnfanceProgressBar()
            Text(
                text = stringResource(R.string.engine_preparing),
                style = MaterialTheme.typography.bodySmall,
                color = EnfanceColors.TextMuted,
            )
        }

        if (showModelSettings) {
            ModelSettingsPanel(
                availableModels = viewModel.availableModels(),
                downloadableModels = viewModel.downloadableModels(),
                selectedModel = viewModel.selectedModel(),
                backendPreference = backendPreference,
                onSelectModel = viewModel::selectModel,
                onDownloadModel = viewModel::startModelDownload,
                onBackendChange = viewModel::setBackendPreference,
            )
            EnfanceDivider()
        }

        if (viewModel.launchMode != LaunchMode.Standalone) {
            Text(
                text = when (viewModel.launchMode) {
                    LaunchMode.ProcessText -> "選択テキストを受け取りました"
                    LaunchMode.ShareText -> "共有テキストを受け取りました"
                    LaunchMode.Standalone -> ""
                },
                style = MaterialTheme.typography.labelMedium,
                color = EnfanceColors.Sage,
            )
        }

        if (isProcessing) {
            EnfanceProgressBar()
        }

        EnfanceSectionLabel(stringResource(R.string.input_label))
        EnfanceTextField(
            value = inputText,
            onValueChange = viewModel::updateInputText,
            minLines = 4,
            enabled = !isProcessing,
            placeholder = { Text(stringResource(R.string.input_hint)) },
        )

        EnfanceDivider()

        EnfanceSectionLabel(stringResource(R.string.presets_label))
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            viewModel.presets.forEach { preset ->
                EnfancePresetChip(
                    label = preset.label,
                    onClick = { viewModel.rewrite(preset.instruction) },
                    enabled = engineReady && !isProcessing && inputText.isNotBlank(),
                )
            }
        }

        Text(
            text = stringResource(R.string.preset_suggestions_body),
            style = MaterialTheme.typography.bodySmall,
            color = EnfanceColors.TextMuted,
        )

        EnfanceTextField(
            value = customPrompt,
            onValueChange = viewModel::updateCustomPrompt,
            label = { Text(stringResource(R.string.custom_prompt_label)) },
            placeholder = { Text(stringResource(R.string.custom_prompt_hint)) },
            enabled = !isProcessing,
        )

        EnfancePrimaryButton(
            onClick = { viewModel.rewrite(customPrompt) },
            modifier = Modifier.fillMaxWidth(),
            enabled = engineReady && customPrompt.isNotBlank() && inputText.isNotBlank() && !isProcessing,
        ) {
            Text(stringResource(R.string.run_ai))
        }

        if (errorMessage != null) {
            Text(
                text = errorMessage.orEmpty(),
                color = EnfanceColors.Primary700,
                style = MaterialTheme.typography.bodySmall,
            )
        }

        EnfanceDivider()

        EnfanceSectionLabel(stringResource(R.string.output_label))
        EnfanceTextField(
            value = outputText,
            onValueChange = viewModel::updateOutputText,
            minLines = 4,
            enabled = !isProcessing,
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            EnfanceOutlineButton(onClick = onCancel, modifier = Modifier.weight(1f)) {
                Text(stringResource(R.string.cancel))
            }
            EnfanceOutlineButton(
                onClick = { onCopy(outputText) },
                modifier = Modifier.weight(1f),
                enabled = outputText.isNotBlank() && !isProcessing,
            ) {
                Text(stringResource(R.string.copy_result))
            }
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            EnfanceOutlineButton(
                onClick = { onShare(outputText) },
                modifier = Modifier.weight(1f),
                enabled = outputText.isNotBlank() && !isProcessing,
            ) {
                Text(stringResource(R.string.share_result))
            }
            if (viewModel.canReturnProcessedText) {
                EnfancePrimaryButton(
                    onClick = { onApplyResult(outputText) },
                    modifier = Modifier.weight(1f),
                    enabled = outputText.isNotBlank() && !isProcessing,
                ) {
                    Text(stringResource(R.string.apply_result))
                }
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ModelSettingsPanel(
    availableModels: List<ModelEntry>,
    downloadableModels: List<ModelEntry>,
    selectedModel: ModelEntry?,
    backendPreference: InferenceBackendPreference,
    onSelectModel: (ModelEntry) -> Unit,
    onDownloadModel: (ModelEntry) -> Unit,
    onBackendChange: (InferenceBackendPreference) -> Unit,
) {
    EnfanceGlassCard {
        Text(stringResource(R.string.model_settings), style = MaterialTheme.typography.titleSmall)

        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            availableModels.forEach { entry ->
                EnfanceFilterChip(
                    label = entry.displayName,
                    selected = entry.id == selectedModel?.id,
                    onClick = { onSelectModel(entry) },
                )
            }
        }

        val notInstalled = downloadableModels.filter { d ->
            availableModels.none { it.id == d.id }
        }
        if (notInstalled.isNotEmpty()) {
            EnfanceSectionLabel(stringResource(R.string.model_section_optional))
        }
        notInstalled.forEach { entry ->
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(entry.displayName, style = MaterialTheme.typography.bodyMedium)
                    Text(
                        "${entry.description} / ${entry.approximateSizeLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = EnfanceColors.TextMuted,
                    )
                }
                TextButton(onClick = { onDownloadModel(entry) }) {
                    Text(stringResource(R.string.model_download_button), color = EnfanceColors.Primary600)
                }
            }
        }

        EnfanceDivider()
        EnfanceSectionLabel(stringResource(R.string.model_backend))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            EnfanceFilterChip(
                label = stringResource(R.string.backend_cpu),
                selected = backendPreference == InferenceBackendPreference.Cpu,
                onClick = { onBackendChange(InferenceBackendPreference.Cpu) },
            )
            EnfanceFilterChip(
                label = stringResource(R.string.backend_gpu),
                selected = backendPreference == InferenceBackendPreference.Gpu,
                onClick = { onBackendChange(InferenceBackendPreference.Gpu) },
            )
        }
    }
}
