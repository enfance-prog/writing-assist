package com.enfance.mushroomai.ai

import android.content.Context
import com.enfance.mushroomai.model.InferenceBackendPreference
import com.enfance.mushroomai.model.ModelPreferences
import com.google.ai.edge.litertlm.Backend
import com.google.ai.edge.litertlm.Contents
import com.google.ai.edge.litertlm.ConversationConfig
import com.google.ai.edge.litertlm.Engine
import com.google.ai.edge.litertlm.EngineConfig
import com.google.ai.edge.litertlm.SamplerConfig
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flow
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext

sealed class EngineLoadState {
    data object Idle : EngineLoadState()
    data object Loading : EngineLoadState()
    data class Ready(val modelPath: String) : EngineLoadState()
    data class Error(val message: String) : EngineLoadState()
}

class GemmaEngineHolder(
    private val context: Context,
    private val preferences: ModelPreferences,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    private val mutex = Mutex()

    private var engine: Engine? = null
    private var loadedModelPath: String? = null

    private val _loadState = MutableStateFlow<EngineLoadState>(EngineLoadState.Idle)
    val loadState: StateFlow<EngineLoadState> = _loadState.asStateFlow()

    fun preloadAsync(modelPath: String) {
        scope.launch {
            runCatching { initialize(modelPath) }
                .onFailure { error ->
                    _loadState.value = EngineLoadState.Error(
                        error.message ?: "モデルの読み込みに失敗しました",
                    )
                }
        }
    }

    suspend fun initialize(modelPath: String) = mutex.withLock {
        if (engine != null && loadedModelPath == modelPath) {
            _loadState.value = EngineLoadState.Ready(modelPath)
            return@withLock
        }

        _loadState.value = EngineLoadState.Loading
        engine?.close()
        engine = null
        loadedModelPath = null

        withContext(Dispatchers.IO) {
            val newEngine = createEngine(modelPath)
            engine = newEngine
            loadedModelPath = modelPath
        }
        _loadState.value = EngineLoadState.Ready(modelPath)
    }

    fun isReadyFor(modelPath: String): Boolean =
        engine != null && loadedModelPath == modelPath && _loadState.value is EngineLoadState.Ready

    fun rewriteStreaming(instruction: String, inputText: String): Flow<String> = flow {
        val activeEngine = engine ?: throw IllegalStateException("モデルがまだ読み込まれていません")

        val prompt = buildRewritePrompt(instruction, inputText)
        val conversationConfig = ConversationConfig(
            systemInstruction = Contents.of(
                "あなたは文章編集アシスタントです。指示に従ってテキストをリライトし、結果のテキストのみを返してください。",
            ),
            samplerConfig = SamplerConfig(
                topK = 40,
                topP = 0.95,
                temperature = 0.7,
            ),
        )

        activeEngine.createConversation(conversationConfig).use { conversation ->
            conversation.sendMessageAsync(prompt).collect { token ->
                emit(token.toString())
            }
        }
    }

    suspend fun close() = mutex.withLock {
        engine?.close()
        engine = null
        loadedModelPath = null
        _loadState.value = EngineLoadState.Idle
    }

    private fun createEngine(modelPath: String): Engine {
        val backendOrder = resolveBackendOrder()
        var lastError: Exception? = null

        backendOrder.forEachIndexed { index, backend ->
            try {
                val config = EngineConfig(
                    modelPath = modelPath,
                    backend = backend,
                    cacheDir = context.cacheDir.absolutePath,
                    maxNumTokens = 4096,
                )
                val newEngine = Engine(config)
                newEngine.initialize()
                return newEngine
            } catch (error: Exception) {
                lastError = error
                if (shouldTryNextBackend(error, backendOrder, index)) return@forEachIndexed
                throw error
            }
        }

        throw lastError ?: IllegalStateException("推論エンジンの初期化に失敗しました")
    }

    private fun resolveBackendOrder(): List<Backend> {
        return when (preferences.getBackendPreference()) {
            InferenceBackendPreference.Cpu -> listOf(Backend.CPU())
            InferenceBackendPreference.Gpu -> listOf(Backend.GPU(), Backend.CPU())
        }
    }

    private fun shouldTryNextBackend(
        error: Exception,
        backends: List<Backend>,
        index: Int,
    ): Boolean {
        if (index >= backends.lastIndex) return false
        val message = error.message.orEmpty().lowercase()
        return message.contains("opencl") ||
            message.contains("gpu") ||
            message.contains("unknown")
    }

    companion object {
        fun buildRewritePrompt(instruction: String, inputText: String): String {
            val body = inputText.trimEnd()
            return """
                $instruction

                以下の <input> タグ内のテキスト全体を編集してください。複数行・段落がある場合はすべて対象です。

                <input>
                $body
                </input>

                共通ルール:
                - 翻訳・言語変換の指示がない限り、入力の言語・表記（ひらがな・カタカナ・漢字・英語の混在）を維持する
                - 改行や段落の区切りは、入力の構造に合わせて維持する
                - 英語出力の場合は、ネイティブの米国英語として自然な表現にする（教科書英語は避ける）
                - 編集後のテキストのみを出力する（説明・前置き・メタコメント・<input>タグは不要）
                """.trimIndent()
        }
    }
}
