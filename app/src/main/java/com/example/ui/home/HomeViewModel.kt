package com.example.ui.home

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.database.ExportHistoryEntity
import com.example.data.models.ClipType
import com.example.data.models.ExportResolution
import com.example.data.models.ImportPlacementMode
import com.example.data.models.ProjectCreationMode
import com.example.data.models.ProjectTemplate
import com.example.data.models.TimelineClip
import com.example.data.models.Track
import com.example.data.models.TrackType
import com.example.data.models.VideoProject
import com.example.data.preferences.AppPreferencesRepository
import com.example.data.preferences.AppSettings
import com.example.data.repository.ProjectRepository
import com.example.media.decoder.MediaProbeAndCache
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.UUID

data class PendingProjectConfig(
    val name: String = "Untitled Project",
    val width: Int = 1920,
    val height: Int = 1080,
    val fps: Int = 30,
    val resolution: ExportResolution = ExportResolution.RES_1080P,
    val projectMode: ProjectCreationMode = ProjectCreationMode.PROJECT,
    val canvasBackgroundHex: Long? = null
)

data class StagedMediaItem(
    val id: String = UUID.randomUUID().toString(),
    val uriString: String,
    val displayName: String,
    val isImage: Boolean,
    val width: Int,
    val height: Int,
    val sourceDurationMs: Long,
    val trimStartMs: Long = 0L,
    val trimEndMs: Long = sourceDurationMs,
    val imageDurationMs: Long = 5000L,
    val hasAudio: Boolean = false
) {
    val activeDurationMs: Long
        get() = if (isImage) imageDurationMs else (trimEndMs - trimStartMs).coerceAtLeast(300L)
}

class HomeViewModel(
    private val projectRepository: ProjectRepository,
    private val preferencesRepository: AppPreferencesRepository,
    val mediaProbeAndCache: MediaProbeAndCache
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    val recentProjects: StateFlow<List<VideoProject>> = projectRepository.allProjects
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    @OptIn(ExperimentalCoroutinesApi::class)
    val filteredProjects: StateFlow<List<VideoProject>> = _searchQuery
        .flatMapLatest { q ->
            if (q.isBlank()) projectRepository.allProjects
            else projectRepository.searchProjects(q.trim())
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val exportHistory: StateFlow<List<ExportHistoryEntity>> = projectRepository.exportHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val settings: StateFlow<AppSettings> = preferencesRepository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    private val _pendingConfig = MutableStateFlow(PendingProjectConfig())
    val pendingConfig: StateFlow<PendingProjectConfig> = _pendingConfig.asStateFlow()

    private val _stagedMedia = MutableStateFlow<List<StagedMediaItem>>(emptyList())
    val stagedMedia: StateFlow<List<StagedMediaItem>> = _stagedMedia.asStateFlow()

    private val _placementMode = MutableStateFlow(ImportPlacementMode.SEQUENCE)
    val placementMode: StateFlow<ImportPlacementMode> = _placementMode.asStateFlow()

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun startProjectDraft(config: PendingProjectConfig) {
        _pendingConfig.value = config
        _stagedMedia.value = emptyList()
        _placementMode.value = ImportPlacementMode.SEQUENCE
    }

    fun addStagedMediaUris(
        uris: List<Uri>,
        contentTypeResolver: (Uri) -> Boolean // true = image
    ) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            val probed = uris.map { uri ->
                val isImage = contentTypeResolver(uri)
                val info = mediaProbeAndCache.probeMedia(uri.toString(), isImage)
                StagedMediaItem(
                    uriString = uri.toString(),
                    displayName = info.displayName,
                    isImage = isImage,
                    width = info.width,
                    height = info.height,
                    sourceDurationMs = info.durationMs,
                    trimStartMs = 0L,
                    trimEndMs = info.durationMs,
                    imageDurationMs = 5000L,
                    hasAudio = info.hasAudio
                )
            }
            _stagedMedia.value = _stagedMedia.value + probed
        }
    }

    fun removeStagedMedia(itemId: String) {
        _stagedMedia.value = _stagedMedia.value.filterNot { it.id == itemId }
    }

    fun updateStagedImageDuration(itemId: String, durationMs: Long) {
        _stagedMedia.value = _stagedMedia.value.map {
            if (it.id == itemId) it.copy(imageDurationMs = durationMs.coerceIn(500L, 60_000L)) else it
        }
    }

    fun updateStagedVideoTrim(itemId: String, trimStartMs: Long, trimEndMs: Long) {
        _stagedMedia.value = _stagedMedia.value.map {
            if (it.id == itemId) {
                val safeStart = trimStartMs.coerceIn(0L, it.sourceDurationMs - 300L)
                val safeEnd = trimEndMs.coerceIn(safeStart + 300L, it.sourceDurationMs)
                it.copy(trimStartMs = safeStart, trimEndMs = safeEnd)
            } else it
        }
    }

    fun setPlacementMode(mode: ImportPlacementMode) {
        _placementMode.value = mode
    }

    fun createEmptyPendingProject(onCreated: (String) -> Unit) {
        val cfg = _pendingConfig.value
        createNewProject(
            name = cfg.name,
            width = cfg.width,
            height = cfg.height,
            fps = cfg.fps,
            projectMode = cfg.projectMode,
            canvasBackgroundHex = cfg.canvasBackgroundHex,
            onCreated = onCreated
        )
    }

    fun finalizeImportFromStaging(onCreated: (String) -> Unit) {
        val cfg = _pendingConfig.value
        val items = _stagedMedia.value
        if (items.isEmpty()) {
            createEmptyPendingProject(onCreated)
            return
        }

        viewModelScope.launch {
            val baseProject = projectRepository.createNewProject(
                name = cfg.name,
                width = cfg.width,
                height = cfg.height,
                fps = cfg.fps,
                projectMode = cfg.projectMode,
                canvasBackgroundHex = cfg.canvasBackgroundHex
            )

            var firstThumbPath: String? = null
            val first = items.first()
            firstThumbPath = mediaProbeAndCache.saveProjectThumbnailFromUri(
                baseProject.id, first.uriString, first.isImage
            )

            val builtTracks = mutableListOf<Track>()
            var totalDurMs = 5000L

            when (_placementMode.value) {
                ImportPlacementMode.SEQUENCE -> {
                    val trackId = baseProject.tracks.first().id
                    var cursorMs = 0L
                    val clips = items.map { item ->
                        val wf = if (!item.isImage && item.hasAudio) {
                            mediaProbeAndCache.extractWaveform(item.uriString, 48)
                        } else emptyList()
                        val clip = TimelineClip(
                            id = UUID.randomUUID().toString(),
                            trackId = trackId,
                            type = if (item.isImage) ClipType.IMAGE else ClipType.VIDEO,
                            title = item.displayName,
                            sourceUri = item.uriString,
                            proxyLabel = "PRX ${settings.value.previewQuality}",
                            startTimeMs = cursorMs,
                            durationMs = item.activeDurationMs,
                            trimStartMs = item.trimStartMs,
                            trimEndMs = if (item.isImage) item.activeDurationMs else item.trimEndMs,
                            sourceDurationMs = item.sourceDurationMs,
                            waveformSamples = wf
                        )
                        cursorMs += item.activeDurationMs
                        clip
                    }
                    totalDurMs = cursorMs.coerceAtLeast(5000L)
                    builtTracks.add(Track(id = trackId, label = "L1", type = TrackType.VIDEO, clips = clips))
                }
                ImportPlacementMode.MULTITRACK, ImportPlacementMode.FLAT_STACK -> {
                    items.forEachIndexed { idx, item ->
                        val trackId = if (idx == 0) baseProject.tracks.first().id else UUID.randomUUID().toString()
                        val wf = if (!item.isImage && item.hasAudio) {
                            mediaProbeAndCache.extractWaveform(item.uriString, 48)
                        } else emptyList()
                        val startMs = if (_placementMode.value == ImportPlacementMode.FLAT_STACK) 0L else idx * 500L
                        val clip = TimelineClip(
                            id = UUID.randomUUID().toString(),
                            trackId = trackId,
                            type = if (item.isImage) ClipType.IMAGE else ClipType.VIDEO,
                            title = item.displayName,
                            sourceUri = item.uriString,
                            proxyLabel = "PRX ${settings.value.previewQuality}",
                            startTimeMs = startMs,
                            durationMs = item.activeDurationMs,
                            trimStartMs = item.trimStartMs,
                            trimEndMs = if (item.isImage) item.activeDurationMs else item.trimEndMs,
                            sourceDurationMs = item.sourceDurationMs,
                            waveformSamples = wf
                        )
                        totalDurMs = maxOf(totalDurMs, clip.endTimeMs)
                        builtTracks.add(
                            Track(
                                id = trackId,
                                label = "L${idx + 1}",
                                type = if (idx == 0) TrackType.VIDEO else TrackType.OVERLAY,
                                clips = listOf(clip)
                            )
                        )
                    }
                }
            }

            projectRepository.saveProject(
                baseProject.copy(
                    thumbnailPath = firstThumbPath,
                    tracks = builtTracks,
                    durationMs = totalDurMs,
                    exportConfig = baseProject.exportConfig.copy(resolution = cfg.resolution, fps = cfg.fps)
                )
            )
            _stagedMedia.value = emptyList()
            onCreated(baseProject.id)
        }
    }

    fun createNewProject(
        name: String? = null,
        width: Int = 1080,
        height: Int = 1920,
        fps: Int = settings.value.defaultFps,
        projectMode: ProjectCreationMode = ProjectCreationMode.PROJECT,
        canvasBackgroundHex: Long? = null,
        onCreated: (String) -> Unit
    ) {
        viewModelScope.launch {
            val project = projectRepository.createNewProject(
                name = name,
                width = width,
                height = height,
                fps = fps,
                projectMode = projectMode,
                canvasBackgroundHex = canvasBackgroundHex
            )
            onCreated(project.id)
        }
    }

    fun createFromTemplate(template: ProjectTemplate, onCreated: (String) -> Unit) {
        viewModelScope.launch {
            val project = projectRepository.createProjectFromTemplate(template)
            onCreated(project.id)
        }
    }

    fun importMediaIntoNewProject(
        uris: List<Uri>,
        contentTypeResolver: (Uri) -> Boolean, // true = image
        onCreated: (String) -> Unit
    ) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            val project = projectRepository.createNewProject(fps = settings.value.defaultFps)
            val trackId = project.tracks.first().id
            var cursorMs = 0L
            val newClips = mutableListOf<TimelineClip>()
            var firstThumbPath: String? = null
            var projectW = project.width
            var projectH = project.height

            uris.forEachIndexed { idx, uri ->
                val isImage = contentTypeResolver(uri)
                val info = mediaProbeAndCache.probeMedia(uri.toString(), isImage)
                if (idx == 0) {
                    projectW = info.width
                    projectH = info.height
                    firstThumbPath = mediaProbeAndCache.saveProjectThumbnailFromUri(
                        project.id, uri.toString(), isImage
                    )
                }
                val wf = if (!isImage && info.hasAudio) {
                    mediaProbeAndCache.extractWaveform(uri.toString(), 48)
                } else emptyList()

                val clip = TimelineClip(
                    id = UUID.randomUUID().toString(),
                    trackId = trackId,
                    type = if (isImage) ClipType.IMAGE else ClipType.VIDEO,
                    title = info.displayName,
                    sourceUri = uri.toString(),
                    proxyLabel = "PRX ${settings.value.previewQuality}",
                    startTimeMs = cursorMs,
                    durationMs = info.durationMs,
                    trimStartMs = 0L,
                    trimEndMs = info.durationMs,
                    sourceDurationMs = info.durationMs,
                    waveformSamples = wf
                )
                newClips.add(clip)
                cursorMs += info.durationMs
            }

            val updatedTracks = listOf(
                Track(id = trackId, label = "L1", type = TrackType.VIDEO, clips = newClips)
            )
            projectRepository.saveProject(
                project.copy(
                    width = projectW,
                    height = projectH,
                    thumbnailPath = firstThumbPath,
                    tracks = updatedTracks,
                    durationMs = cursorMs.coerceAtLeast(5000L)
                )
            )
            onCreated(project.id)
        }
    }

    fun renameProject(projectId: String, newName: String) {
        viewModelScope.launch { projectRepository.renameProject(projectId, newName) }
    }

    fun duplicateProject(projectId: String) {
        viewModelScope.launch { projectRepository.duplicateProject(projectId) }
    }

    fun deleteProject(projectId: String) {
        viewModelScope.launch { projectRepository.deleteProject(projectId) }
    }

    fun deleteExportRecord(id: String) {
        viewModelScope.launch { projectRepository.deleteExportRecord(id) }
    }

    fun clearCachedThumbnails() {
        mediaProbeAndCache.clearCache()
    }

    fun updatePreviewQuality(q: String) = viewModelScope.launch { preferencesRepository.updatePreviewQuality(q) }
    fun updateDefaultExportRes(r: String) = viewModelScope.launch { preferencesRepository.updateDefaultExportResolution(r) }
    fun updateDefaultFps(fps: Int) = viewModelScope.launch { preferencesRepository.updateDefaultFps(fps) }
    fun updateSnap(v: Boolean) = viewModelScope.launch { preferencesRepository.updateSnapEnabled(v) }
    fun updateMagnetic(v: Boolean) = viewModelScope.launch { preferencesRepository.updateMagneticTimeline(v) }
    fun updateGrid(v: Boolean) = viewModelScope.launch { preferencesRepository.updateShowGrid(v) }
    fun updateProxy(v: Boolean) = viewModelScope.launch { preferencesRepository.updateProxyEnabled(v) }
    fun updateHaptics(v: Boolean) = viewModelScope.launch { preferencesRepository.updateHapticsEnabled(v) }
    fun updateDarkTheme(v: Boolean) = viewModelScope.launch { preferencesRepository.updateDarkTheme(v) }
    fun updateQuickTools(tools: List<String>) = viewModelScope.launch { preferencesRepository.updateQuickTools(tools) }
    fun completeOnboarding(timelineLocked: Boolean, viewMode: String) = viewModelScope.launch {
        preferencesRepository.completeOnboarding(timelineLocked, viewMode)
    }
    fun setReleaseNotesDismissed(dismissed: Boolean) = viewModelScope.launch {
        preferencesRepository.updateReleaseNotesDismissed(dismissed)
    }

    class Factory(
        private val projectRepository: ProjectRepository,
        private val preferencesRepository: AppPreferencesRepository,
        private val mediaProbeAndCache: MediaProbeAndCache
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return HomeViewModel(projectRepository, preferencesRepository, mediaProbeAndCache) as T
        }
    }
}
