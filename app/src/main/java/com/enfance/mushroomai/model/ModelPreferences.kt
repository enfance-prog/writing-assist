package com.enfance.mushroomai.model

import android.content.Context

enum class InferenceBackendPreference {
    Cpu,
    Gpu,
}

class ModelPreferences(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    fun getSelectedModelId(): String =
        prefs.getString(KEY_SELECTED_MODEL_ID, ModelCatalog.DEFAULT_MODEL_ID)
            ?: ModelCatalog.DEFAULT_MODEL_ID

    fun setSelectedModelId(modelId: String) {
        prefs.edit().putString(KEY_SELECTED_MODEL_ID, modelId).apply()
    }

    fun getBackendPreference(): InferenceBackendPreference {
        val value = prefs.getString(KEY_BACKEND, InferenceBackendPreference.Cpu.name)
        return when (value) {
            InferenceBackendPreference.Gpu.name -> InferenceBackendPreference.Gpu
            "Auto" -> InferenceBackendPreference.Cpu
            else -> InferenceBackendPreference.Cpu
        }
    }

    fun setBackendPreference(preference: InferenceBackendPreference) {
        prefs.edit().putString(KEY_BACKEND, preference.name).apply()
    }

    companion object {
        private const val PREFS_NAME = "mushroom_ai_prefs"
        private const val KEY_SELECTED_MODEL_ID = "selected_model_id"
        private const val KEY_BACKEND = "inference_backend"
    }
}
