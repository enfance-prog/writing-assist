package com.enfance.mushroomai.model

data class ModelEntry(
    val id: String,
    val displayName: String,
    val fileName: String,
    val downloadUrl: String?,
    val description: String,
    val approximateSizeLabel: String,
    val isDefault: Boolean = false,
    val isOptional: Boolean = false,
)

object ModelCatalog {
    const val MODEL_DIR_NAME = "models"
    const val DEFAULT_MODEL_ID = "gemma4_e2b"

    val builtIn: List<ModelEntry> = listOf(
        ModelEntry(
            id = DEFAULT_MODEL_ID,
            displayName = "Gemma 4 E2B",
            fileName = "gemma-4-E2B-it.litertlm",
            downloadUrl = "https://huggingface.co/litert-community/gemma-4-E2B-it-litert-lm/resolve/main/gemma-4-E2B-it.litertlm",
            description = "推奨。軽量・高速。6GB RAM以上",
            approximateSizeLabel = "約2.6GB",
            isDefault = true,
        ),
        ModelEntry(
            id = "gemma4_e4b",
            displayName = "Gemma 4 E4B",
            fileName = "gemma-4-E4B-it.litertlm",
            downloadUrl = "https://huggingface.co/litert-community/gemma-4-E4B-it-litert-lm/resolve/main/gemma-4-E4B-it.litertlm",
            description = "高精度オプション。8GB RAM以上推奨",
            approximateSizeLabel = "約3.7GB",
            isOptional = true,
        ),
    )

    val defaultModel: ModelEntry
        get() = builtIn.first { it.id == DEFAULT_MODEL_ID }

    val optionalModels: List<ModelEntry>
        get() = builtIn.filter { it.isOptional }

    fun findById(id: String): ModelEntry? = builtIn.find { it.id == id }

    fun customEntry(fileName: String): ModelEntry = ModelEntry(
        id = "custom:$fileName",
        displayName = fileName,
        fileName = fileName,
        downloadUrl = null,
        description = "ローカルに配置されたモデル",
        approximateSizeLabel = "—",
    )
}
