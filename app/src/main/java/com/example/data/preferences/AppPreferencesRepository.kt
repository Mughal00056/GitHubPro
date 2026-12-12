package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "after_motion_prefs")

data class AppSettings(
    val previewQuality: String = "540p",
    val defaultExportResolution: String = "RES_1080P",
    val defaultFps: Int = 30,
    val snapEnabled: Boolean = true,
    val magneticTimeline: Boolean = false,
    val showGridByDefault: Boolean = false,
    val proxyEnabled: Boolean = true,
    val hapticsEnabled: Boolean = true,
    val darkTheme: Boolean = true,
    val quickTools: List<String> = listOf(
        "Add", "3D +", "Text", "Shape", "Camera", "3D Mesh", "Marker",
        "Color", "FX", "Audio", "Chroma", "Speed", "SRT"
    ),
    val onboardingCompleted: Boolean = false,
    val defaultTimelineLocked: Boolean = true,
    val timelineViewMode: String = "TRACK",
    val releaseNotesDismissed: Boolean = false
)

class AppPreferencesRepository(private val context: Context) {

    private object Keys {
        val PREVIEW_QUALITY = stringPreferencesKey("preview_quality")
        val DEFAULT_EXPORT_RES = stringPreferencesKey("default_export_res")
        val DEFAULT_FPS = intPreferencesKey("default_fps")
        val SNAP_ENABLED = booleanPreferencesKey("snap_enabled")
        val MAGNETIC_TIMELINE = booleanPreferencesKey("magnetic_timeline")
        val SHOW_GRID = booleanPreferencesKey("show_grid")
        val PROXY_ENABLED = booleanPreferencesKey("proxy_enabled")
        val HAPTICS_ENABLED = booleanPreferencesKey("haptics_enabled")
        val DARK_THEME = booleanPreferencesKey("dark_theme")
        val QUICK_TOOLS = stringPreferencesKey("quick_tools")
        val ONBOARDING_COMPLETED = booleanPreferencesKey("onboarding_completed")
        val DEFAULT_TIMELINE_LOCKED = booleanPreferencesKey("default_timeline_locked")
        val TIMELINE_VIEW_MODE = stringPreferencesKey("timeline_view_mode")
        val RELEASE_NOTES_DISMISSED = booleanPreferencesKey("release_notes_dismissed")
    }

    val settingsFlow: Flow<AppSettings> = context.dataStore.data.map { p ->
        val rawTools = p[Keys.QUICK_TOOLS]
        val parsedTools = if (rawTools.isNullOrBlank()) {
            AppSettings().quickTools
        } else {
            rawTools.split("|").filter { it.isNotBlank() }
        }
        AppSettings(
            previewQuality = p[Keys.PREVIEW_QUALITY] ?: "540p",
            defaultExportResolution = p[Keys.DEFAULT_EXPORT_RES] ?: "RES_1080P",
            defaultFps = p[Keys.DEFAULT_FPS] ?: 30,
            snapEnabled = p[Keys.SNAP_ENABLED] ?: true,
            magneticTimeline = p[Keys.MAGNETIC_TIMELINE] ?: false,
            showGridByDefault = p[Keys.SHOW_GRID] ?: false,
            proxyEnabled = p[Keys.PROXY_ENABLED] ?: true,
            hapticsEnabled = p[Keys.HAPTICS_ENABLED] ?: true,
            darkTheme = p[Keys.DARK_THEME] ?: true,
            quickTools = parsedTools,
            onboardingCompleted = p[Keys.ONBOARDING_COMPLETED] ?: false,
            defaultTimelineLocked = p[Keys.DEFAULT_TIMELINE_LOCKED] ?: true,
            timelineViewMode = p[Keys.TIMELINE_VIEW_MODE] ?: "TRACK",
            releaseNotesDismissed = p[Keys.RELEASE_NOTES_DISMISSED] ?: false
        )
    }

    suspend fun updatePreviewQuality(quality: String) {
        context.dataStore.edit { it[Keys.PREVIEW_QUALITY] = quality }
    }

    suspend fun updateDefaultExportResolution(res: String) {
        context.dataStore.edit { it[Keys.DEFAULT_EXPORT_RES] = res }
    }

    suspend fun updateDefaultFps(fps: Int) {
        context.dataStore.edit { it[Keys.DEFAULT_FPS] = fps.coerceIn(1, 120) }
    }

    suspend fun updateSnapEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SNAP_ENABLED] = enabled }
    }

    suspend fun updateMagneticTimeline(enabled: Boolean) {
        context.dataStore.edit { it[Keys.MAGNETIC_TIMELINE] = enabled }
    }

    suspend fun updateShowGrid(enabled: Boolean) {
        context.dataStore.edit { it[Keys.SHOW_GRID] = enabled }
    }

    suspend fun updateProxyEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.PROXY_ENABLED] = enabled }
    }

    suspend fun updateHapticsEnabled(enabled: Boolean) {
        context.dataStore.edit { it[Keys.HAPTICS_ENABLED] = enabled }
    }

    suspend fun updateDarkTheme(enabled: Boolean) {
        context.dataStore.edit { it[Keys.DARK_THEME] = enabled }
    }

    suspend fun updateQuickTools(tools: List<String>) {
        context.dataStore.edit { it[Keys.QUICK_TOOLS] = tools.joinToString("|") }
    }

    suspend fun completeOnboarding(timelineLocked: Boolean, viewMode: String) {
        context.dataStore.edit {
            it[Keys.ONBOARDING_COMPLETED] = true
            it[Keys.DEFAULT_TIMELINE_LOCKED] = timelineLocked
            it[Keys.TIMELINE_VIEW_MODE] = viewMode
        }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[Keys.ONBOARDING_COMPLETED] = completed }
    }

    suspend fun updateReleaseNotesDismissed(dismissed: Boolean) {
        context.dataStore.edit { it[Keys.RELEASE_NOTES_DISMISSED] = dismissed }
    }
}
