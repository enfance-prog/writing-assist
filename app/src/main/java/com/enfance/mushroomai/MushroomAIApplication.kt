package com.enfance.mushroomai

import android.app.Application
import com.enfance.mushroomai.ai.GemmaEngineHolder
import com.enfance.mushroomai.model.ModelPreferences
import com.enfance.mushroomai.model.ModelRepository

class MushroomAIApplication : Application() {

    lateinit var engineHolder: GemmaEngineHolder
        private set

    lateinit var modelPreferences: ModelPreferences
        private set

    lateinit var modelRepository: ModelRepository
        private set

    override fun onCreate() {
        super.onCreate()
        modelPreferences = ModelPreferences(this)
        modelRepository = ModelRepository(this)
        engineHolder = GemmaEngineHolder(this, modelPreferences)

        val selected = modelRepository.resolveSelectedModel(modelPreferences)
        if (selected != null) {
            val path = modelRepository.modelFile(selected).absolutePath
            engineHolder.preloadAsync(path)
        }
    }
}
