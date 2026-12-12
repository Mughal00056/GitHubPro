package com.example

import android.app.Application
import android.content.Context
import androidx.annotation.OptIn
import androidx.media3.common.util.UnstableApi
import com.example.data.database.AppDatabase
import com.example.data.preferences.AppPreferencesRepository
import com.example.data.repository.ProjectRepository
import com.example.media.audio.AudioToolsEngine
import com.example.media.decoder.MediaProbeAndCache
import com.example.media.exporter.VideoExportEngine

@OptIn(UnstableApi::class)
class AppContainer(context: Context) {
    val database: AppDatabase = AppDatabase.create(context)
    val projectRepository: ProjectRepository = ProjectRepository(
        projectDao = database.projectDao(),
        exportHistoryDao = database.exportHistoryDao()
    )
    val preferencesRepository: AppPreferencesRepository = AppPreferencesRepository(context)
    val mediaProbeAndCache: MediaProbeAndCache = MediaProbeAndCache(context)
    val audioToolsEngine: AudioToolsEngine = AudioToolsEngine(context)
    val exportEngine: VideoExportEngine = VideoExportEngine(context)
}

class AfterMotionApp : Application() {
    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
    }
}
