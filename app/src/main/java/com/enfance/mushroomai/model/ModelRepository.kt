package com.enfance.mushroomai.model

import android.content.Context
import java.io.File

class ModelRepository(private val context: Context) {

    private val modelsDir: File
        get() = File(context.filesDir, ModelCatalog.MODEL_DIR_NAME).also { it.mkdirs() }

    fun modelFile(entry: ModelEntry): File = File(modelsDir, entry.fileName)

    fun isDownloaded(entry: ModelEntry): Boolean {
        val file = modelFile(entry)
        return file.exists() && file.length() > 0L
    }

    fun listAvailableModels(): List<ModelEntry> {
        val builtInReady = ModelCatalog.builtIn.filter { isDownloaded(it) }
        val builtInFileNames = ModelCatalog.builtIn.map { it.fileName }.toSet()

        val custom = modelsDir.listFiles()
            ?.filter { file ->
                file.isFile &&
                    (file.name.endsWith(".litertlm") || file.name.endsWith(".task")) &&
                    file.name !in builtInFileNames &&
                    file.length() > 0L
            }
            ?.map { ModelCatalog.customEntry(it.name) }
            .orEmpty()

        return builtInReady + custom
    }

    fun resolveSelectedModel(preferences: ModelPreferences): ModelEntry? {
        val selectedId = preferences.getSelectedModelId()
        val selected = ModelCatalog.findById(selectedId)
            ?: ModelCatalog.customEntry(selectedId.removePrefix("custom:"))

        return if (isDownloaded(selected)) {
            selected
        } else {
            listAvailableModels().firstOrNull { it.id == ModelCatalog.DEFAULT_MODEL_ID }
                ?: listAvailableModels().firstOrNull()
        }
    }

    fun primaryModel(): ModelEntry = ModelCatalog.defaultModel

    fun optionalModels(): List<ModelEntry> = ModelCatalog.optionalModels

    fun allDownloadableModels(): List<ModelEntry> =
        ModelCatalog.builtIn.filter { it.downloadUrl != null }
}
