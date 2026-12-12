package com.example.ui.editor

import android.content.Context
import android.net.Uri
import androidx.annotation.OptIn
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.media3.common.util.UnstableApi
import androidx.work.Data
import androidx.work.OneTimeWorkRequestBuilder
import androidx.work.WorkManager
import com.example.data.database.ExportHistoryEntity
import com.example.data.models.BlendMode
import com.example.data.models.SlowMoMode
import com.example.data.models.SpeedRampPreset
import com.example.data.models.AudioClipConfig
import com.example.data.models.ChromaKeyConfig
import com.example.data.models.ClipCrop
import com.example.data.models.ClipEffects
import com.example.data.models.ClipTransform
import com.example.data.models.ClipTransition
import com.example.data.models.ClipType
import com.example.data.models.ColorGrading
import com.example.data.models.ExportConfig
import com.example.data.models.InterpolationType
import com.example.data.models.KeyframeNode
import com.example.data.models.KeyframeProperty
import com.example.data.models.KeyframeTrack
import com.example.data.models.MaskConfig
import com.example.data.models.MusicTrackAsset
import com.example.data.models.ShapeLayerStyle
import com.example.data.models.ShapeType
import com.example.data.models.SubtitleCue
import com.example.data.models.TextLayerStyle
import com.example.data.models.TimelineClip
import com.example.data.models.TimelineMarker
import com.example.data.models.Track
import com.example.data.models.TrackPropertyCategory
import com.example.data.models.TrackType
import com.example.data.models.VideoProject
import com.example.data.preferences.AppPreferencesRepository
import com.example.data.preferences.AppSettings
import com.example.data.repository.ProjectRepository
import com.example.editor.keyframes.KeyframeEvaluator
import com.example.media.audio.AudioToolsEngine
import com.example.media.decoder.MediaProbeAndCache
import com.example.media.exporter.ExportProgressState
import com.example.media.exporter.ExportWorker
import com.example.media.exporter.VideoExportEngine
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import java.io.File
import java.util.UUID

enum class EditorBottomMode {
    TIMELINE,
    TRANSFORM,
    KEYFRAME_GRAPH,
    COLOR_AND_FX,
    TEXT_AND_SRT,
    AUDIO,
    CHROMA_AND_MASK,
    TRANSITIONS_AND_SPEED,
    CLIP_STUDIO_TOOLS
}

enum class SpeedSubTab(val label: String) {
    STANDARD("Standard"),
    CURVE("Curve"),
    MOTION_BLUR("Motion Blur"),
    TRANSITIONS("Transitions")
}

enum class ClipToolSubTab(val label: String) {
    BLEND("Blend"),
    PUPPET("Puppet"),
    TRACKER("Tracker"),
    NULL_LINK("Null"),
    PLUGIN("Plugin"),
    AI_AGENT("AI Agent")
}

enum class TransformSubTab(val label: String) {
    M_TRANSFORM("M-Transform"),
    T_TRANSFORM("T-Transform"),
    CROP("Crop"),
    PRESETS("Presets")
}

enum class MTransformTool(val label: String) {
    MOVE("Move"),
    SCALE("Scale"),
    ROTATE("Rotate"),
    ANCHOR("Anchor"),
    FADE("Fade")
}

enum class TransformAxis { X, Y, Z }

@OptIn(UnstableApi::class)
class EditorViewModel(
    private val projectId: String,
    private val projectRepository: ProjectRepository,
    private val preferencesRepository: AppPreferencesRepository,
    val mediaProbeAndCache: MediaProbeAndCache,
    private val audioToolsEngine: AudioToolsEngine,
    private val exportEngine: VideoExportEngine
) : ViewModel() {

    private val _project = MutableStateFlow<VideoProject?>(null)
    val project: StateFlow<VideoProject?> = _project.asStateFlow()

    val settings: StateFlow<AppSettings> = preferencesRepository.settingsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppSettings())

    private val _playheadMs = MutableStateFlow(0L)
    val playheadMs: StateFlow<Long> = _playheadMs.asStateFlow()

    private val _isPlaying = MutableStateFlow(false)
    val isPlaying: StateFlow<Boolean> = _isPlaying.asStateFlow()

    private val _isFullscreen = MutableStateFlow(false)
    val isFullscreen: StateFlow<Boolean> = _isFullscreen.asStateFlow()

    private val _selectedTrackId = MutableStateFlow<String?>(null)
    val selectedTrackId: StateFlow<String?> = _selectedTrackId.asStateFlow()

    private val _selectedClipId = MutableStateFlow<String?>(null)
    val selectedClipId: StateFlow<String?> = _selectedClipId.asStateFlow()

    private val _timelineZoomPxPerSec = MutableStateFlow(135f)
    val timelineZoomPxPerSec: StateFlow<Float> = _timelineZoomPxPerSec.asStateFlow()

    private val _isTimelineLocked = MutableStateFlow(true)
    val isTimelineLocked: StateFlow<Boolean> = _isTimelineLocked.asStateFlow()

    private val _isTrackPanelCollapsed = MutableStateFlow(false)
    val isTrackPanelCollapsed: StateFlow<Boolean> = _isTrackPanelCollapsed.asStateFlow()

    private val _isInlineCurveGraphMode = MutableStateFlow(false)
    val isInlineCurveGraphMode: StateFlow<Boolean> = _isInlineCurveGraphMode.asStateFlow()

    private val _showGrid = MutableStateFlow(false)
    val showGrid: StateFlow<Boolean> = _showGrid.asStateFlow()

    private val _showTransformGizmo = MutableStateFlow(false)
    val showTransformGizmo: StateFlow<Boolean> = _showTransformGizmo.asStateFlow()

    private val _bottomMode = MutableStateFlow(EditorBottomMode.TIMELINE)
    val bottomMode: StateFlow<EditorBottomMode> = _bottomMode.asStateFlow()

    private val _transformTab = MutableStateFlow(TransformSubTab.M_TRANSFORM)
    val transformTab: StateFlow<TransformSubTab> = _transformTab.asStateFlow()

    private val _mTransformTool = MutableStateFlow(MTransformTool.ANCHOR)
    val mTransformTool: StateFlow<MTransformTool> = _mTransformTool.asStateFlow()

    private val _activeAxis = MutableStateFlow(TransformAxis.X)
    val activeAxis: StateFlow<TransformAxis> = _activeAxis.asStateFlow()

    private val _selectedTransformRow = MutableStateFlow("Anchor")
    val selectedTransformRow: StateFlow<String> = _selectedTransformRow.asStateFlow()

    private val _activeKeyframeProperty = MutableStateFlow(KeyframeProperty.POSITION_X)
    val activeKeyframeProperty: StateFlow<KeyframeProperty> = _activeKeyframeProperty.asStateFlow()

    private val _isClipToolbarActive = MutableStateFlow(false)
    val isClipToolbarActive: StateFlow<Boolean> = _isClipToolbarActive.asStateFlow()

    private val _speedSubTab = MutableStateFlow(SpeedSubTab.STANDARD)
    val speedSubTab: StateFlow<SpeedSubTab> = _speedSubTab.asStateFlow()

    private val _clipToolTab = MutableStateFlow(ClipToolSubTab.BLEND)
    val clipToolTab: StateFlow<ClipToolSubTab> = _clipToolTab.asStateFlow()

    private val _keyframeSubMode = MutableStateFlow(0) // 0=Graph View, 1=Easing Library
    val keyframeSubMode: StateFlow<Int> = _keyframeSubMode.asStateFlow()

    private val _favoriteEasings = MutableStateFlow(setOf("ease", "cubic-out", "back-out"))
    val favoriteEasings: StateFlow<Set<String>> = _favoriteEasings.asStateFlow()

    private val _bakeProgressPct = MutableStateFlow(0)
    val bakeProgressPct: StateFlow<Int> = _bakeProgressPct.asStateFlow()

    private val _isBakingSpeed = MutableStateFlow(false)
    val isBakingSpeed: StateFlow<Boolean> = _isBakingSpeed.asStateFlow()

    private val _isQuickAddBarOpen = MutableStateFlow(false)
    val isQuickAddBarOpen: StateFlow<Boolean> = _isQuickAddBarOpen.asStateFlow()

    private val _savedColors = MutableStateFlow(
        listOf(
            0xFFFF0000L, 0xFF00FF00L, 0xFF0000FFL, 0xFFFFFF00L,
            0xFF00FFFFL, 0xFFFF00FFL, 0xFFFFFFFFL, 0xFF000000L
        )
    )
    val savedColors: StateFlow<List<Long>> = _savedColors.asStateFlow()

    private val _statusBanner = MutableStateFlow<String?>(null)
    val statusBanner: StateFlow<String?> = _statusBanner.asStateFlow()

    private val _isRecordingVoice = MutableStateFlow(false)
    val isRecordingVoice: StateFlow<Boolean> = _isRecordingVoice.asStateFlow()

    private val _exportState = MutableStateFlow<ExportProgressState>(ExportProgressState.Idle)
    val exportState: StateFlow<ExportProgressState> = _exportState.asStateFlow()

    private val undoStack = ArrayDeque<VideoProject>()
    private val redoStack = ArrayDeque<VideoProject>()
    private val _canUndo = MutableStateFlow(false)
    val canUndo: StateFlow<Boolean> = _canUndo.asStateFlow()
    private val _canRedo = MutableStateFlow(false)
    val canRedo: StateFlow<Boolean> = _canRedo.asStateFlow()

    private var playbackJob: Job? = null
    private var saveJob: Job? = null
    private var bakeJob: Job? = null

    init {
        viewModelScope.launch {
            val initSettings = preferencesRepository.settingsFlow.first()
            val loaded = projectRepository.getProject(projectId)
                ?: projectRepository.createNewProject()
            _project.value = loaded
            _selectedTrackId.value = loaded.tracks.firstOrNull()?.id
            _selectedClipId.value = loaded.tracks.firstOrNull()?.clips?.firstOrNull()?.id
            _showGrid.value = initSettings.showGridByDefault
            _isTimelineLocked.value = initSettings.defaultTimelineLocked
        }
    }

    fun getSelectedClip(): TimelineClip? {
        val proj = _project.value ?: return null
        val cid = _selectedClipId.value
        if (cid != null) {
            proj.tracks.flatMap { it.clips }.firstOrNull { it.id == cid }?.let { return it }
        }
        return proj.tracks.flatMap { it.clips }.firstOrNull()
    }

    fun showToastMessage(msg: String) {
        viewModelScope.launch {
            _statusBanner.value = msg
            delay(2200)
            if (_statusBanner.value == msg) _statusBanner.value = null
        }
    }

    fun setBottomMode(mode: EditorBottomMode) {
        _bottomMode.value = mode
        _showTransformGizmo.value = (
            mode == EditorBottomMode.TRANSFORM ||
                mode == EditorBottomMode.KEYFRAME_GRAPH ||
                mode == EditorBottomMode.TRANSITIONS_AND_SPEED ||
                mode == EditorBottomMode.CLIP_STUDIO_TOOLS ||
                (_isClipToolbarActive.value && mode == EditorBottomMode.TIMELINE)
            )
    }

    fun setSpeedSubTab(tab: SpeedSubTab) {
        _speedSubTab.value = tab
    }

    fun setClipToolTab(tab: ClipToolSubTab) {
        _clipToolTab.value = tab
        setBottomMode(EditorBottomMode.CLIP_STUDIO_TOOLS)
    }

    fun setKeyframeSubMode(subMode: Int) {
        _keyframeSubMode.value = subMode.coerceIn(0, 1)
    }

    fun toggleFavoriteEasing(id: String) {
        val cur = _favoriteEasings.value
        _favoriteEasings.value = if (id in cur) cur - id else cur + id
    }

    fun deselectClipFocus() {
        _isClipToolbarActive.value = false
        if (_bottomMode.value == EditorBottomMode.TIMELINE) {
            _showTransformGizmo.value = false
        }
    }

    fun setQuickAddBarOpen(open: Boolean) {
        _isQuickAddBarOpen.value = open
        if (open) _isClipToolbarActive.value = false
    }

    fun addSavedColor(colorHex: Long) {
        val normalized = colorHex or 0xFF000000L
        if (normalized !in _savedColors.value) {
            _savedColors.value = _savedColors.value + normalized
        }
        showToastMessage("Saved color to palette")
    }

    fun setTransformTab(tab: TransformSubTab) {
        _transformTab.value = tab
    }

    fun setMTransformTool(tool: MTransformTool) {
        _mTransformTool.value = tool
        _selectedTransformRow.value = when (tool) {
            MTransformTool.MOVE -> "Position"
            MTransformTool.SCALE -> "Scale"
            MTransformTool.ROTATE -> "Rotation"
            MTransformTool.ANCHOR -> "Anchor"
            MTransformTool.FADE -> "Opacity"
        }
    }

    fun setActiveAxis(axis: TransformAxis) {
        _activeAxis.value = axis
        _activeKeyframeProperty.value = when (_selectedTransformRow.value) {
            "Anchor" -> when (axis) {
                TransformAxis.X -> KeyframeProperty.ANCHOR_X
                TransformAxis.Y -> KeyframeProperty.ANCHOR_Y
                TransformAxis.Z -> KeyframeProperty.ANCHOR_Z
            }
            "Position" -> when (axis) {
                TransformAxis.X -> KeyframeProperty.POSITION_X
                TransformAxis.Y -> KeyframeProperty.POSITION_Y
                TransformAxis.Z -> KeyframeProperty.POSITION_Z
            }
            "Rotation" -> when (axis) {
                TransformAxis.X -> KeyframeProperty.ROTATION_X
                TransformAxis.Y -> KeyframeProperty.ROTATION_Y
                TransformAxis.Z -> KeyframeProperty.ROTATION_Z
            }
            "Scale" -> if (axis == TransformAxis.Y) KeyframeProperty.SCALE_Y else KeyframeProperty.SCALE_X
            "Opacity" -> KeyframeProperty.OPACITY
            else -> KeyframeProperty.POSITION_X
        }
    }

    fun selectTransformRow(rowName: String) {
        _selectedTransformRow.value = rowName
        _activeKeyframeProperty.value = when (rowName) {
            "Anchor" -> KeyframeProperty.ANCHOR_Z
            "Position" -> KeyframeProperty.POSITION_X
            "Scale" -> KeyframeProperty.SCALE_X
            "Rotation X" -> KeyframeProperty.ROTATION_X
            "Rotation Y" -> KeyframeProperty.ROTATION_Y
            "Rotation Z" -> KeyframeProperty.ROTATION_Z
            "Opacity" -> KeyframeProperty.OPACITY
            else -> KeyframeProperty.POSITION_X
        }
    }

    fun openKeyframeGraphFor(prop: KeyframeProperty) {
        _activeKeyframeProperty.value = prop
        setBottomMode(EditorBottomMode.KEYFRAME_GRAPH)
    }

    fun toggleFullscreen() { _isFullscreen.value = !_isFullscreen.value }
    fun toggleGrid() { _showGrid.value = !_showGrid.value }
    fun toggleGizmo() { _showTransformGizmo.value = !_showTransformGizmo.value }
    fun toggleTimelineLock() { _isTimelineLocked.value = !_isTimelineLocked.value }
    fun toggleTrackPanelCollapsed() { _isTrackPanelCollapsed.value = !_isTrackPanelCollapsed.value }
    fun toggleInlineCurveGraphMode() { _isInlineCurveGraphMode.value = !_isInlineCurveGraphMode.value }
    fun selectInlineCurveProperty(prop: KeyframeProperty) { _activeKeyframeProperty.value = prop }

    fun adjustZoom(factor: Float) {
        _timelineZoomPxPerSec.value = (_timelineZoomPxPerSec.value * factor).coerceIn(28f, 240f)
    }

    fun selectClip(trackId: String, clipId: String) {
        _selectedTrackId.value = trackId
        _selectedClipId.value = clipId
        _isClipToolbarActive.value = true
        if (_bottomMode.value == EditorBottomMode.TIMELINE) {
            _showTransformGizmo.value = true
        }
    }

    fun togglePlayPause() {
        if (_isPlaying.value) pause() else play()
    }

    fun play() {
        if (_isPlaying.value) return
        val proj = _project.value ?: return
        _isPlaying.value = true
        if (_playheadMs.value >= proj.durationMs) _playheadMs.value = 0L
        playbackJob?.cancel()
        playbackJob = viewModelScope.launch {
            var lastTick = System.currentTimeMillis()
            while (isActive && _isPlaying.value) {
                delay(16L)
                val now = System.currentTimeMillis()
                val delta = now - lastTick
                lastTick = now
                val currentProj = _project.value ?: break
                val next = _playheadMs.value + delta
                if (next >= currentProj.durationMs) {
                    _playheadMs.value = 0L
                    _isPlaying.value = false
                    break
                } else {
                    _playheadMs.value = next
                }
            }
        }
    }

    fun pause() {
        _isPlaying.value = false
        playbackJob?.cancel()
    }

    fun seekTo(ms: Long) {
        val maxDur = _project.value?.durationMs ?: 10_000L
        _playheadMs.value = ms.coerceIn(0L, maxDur)
    }

    fun stepFrame(direction: Int) {
        pause()
        val fps = (_project.value?.fps ?: 30).coerceAtLeast(1)
        val frameMs = (1000L / fps).coerceAtLeast(16L)
        seekTo(_playheadMs.value + direction * frameMs)
    }

    private fun commitProjectEdit(recordUndo: Boolean = true, transform: (VideoProject) -> VideoProject) {
        val current = _project.value ?: return
        if (recordUndo) {
            undoStack.addLast(current)
            if (undoStack.size > 40) undoStack.removeFirst()
            redoStack.clear()
            _canUndo.value = undoStack.isNotEmpty()
            _canRedo.value = false
        }
        val updated = transform(current)
        val maxEnd = updated.tracks.flatMap { it.clips }.maxOfOrNull { it.endTimeMs } ?: 0L
        val finalProject = updated.copy(
            durationMs = maxOf(maxEnd, 5000L),
            updatedAt = System.currentTimeMillis()
        )
        _project.value = finalProject
        schedulePersist(finalProject)
    }

    private fun schedulePersist(project: VideoProject) {
        saveJob?.cancel()
        saveJob = viewModelScope.launch {
            delay(220L)
            projectRepository.saveProject(project)
        }
    }

    fun undo() {
        val current = _project.value ?: return
        if (undoStack.isEmpty()) return
        redoStack.addLast(current)
        val prev = undoStack.removeLast()
        _project.value = prev
        _canUndo.value = undoStack.isNotEmpty()
        _canRedo.value = redoStack.isNotEmpty()
        schedulePersist(prev)
    }

    fun redo() {
        val current = _project.value ?: return
        if (redoStack.isEmpty()) return
        undoStack.addLast(current)
        val next = redoStack.removeLast()
        _project.value = next
        _canUndo.value = undoStack.isNotEmpty()
        _canRedo.value = redoStack.isNotEmpty()
        schedulePersist(next)
    }

    fun renameProject(newName: String) {
        if (newName.isBlank()) return
        commitProjectEdit { it.copy(name = newName.trim()) }
    }

    fun updateCompositionSettings(width: Int, height: Int, fps: Int) {
        commitProjectEdit {
            it.copy(
                width = width,
                height = height,
                fps = fps,
                exportConfig = it.exportConfig.copy(fps = fps)
            )
        }
    }

    fun updatePreviewQuality(quality: String) {
        viewModelScope.launch { preferencesRepository.updatePreviewQuality(quality) }
        commitProjectEdit(recordUndo = false) {
            it.copy(exportConfig = it.exportConfig.copy(previewQuality = quality))
        }
    }

    fun updateQuickTools(tools: List<String>) {
        viewModelScope.launch { preferencesRepository.updateQuickTools(tools) }
    }

    // --- Track Operations ---
    fun addTrack(type: TrackType) {
        val prefix = when (type) {
            TrackType.VIDEO, TrackType.OVERLAY, TrackType.IMAGE -> "L"
            TrackType.TEXT -> "T"
            TrackType.SHAPE -> "S"
            TrackType.AUDIO -> "A"
        }
        commitProjectEdit { proj ->
            val num = proj.tracks.count { it.label.startsWith(prefix) } + 1
            val newTrack = Track(
                id = UUID.randomUUID().toString(),
                label = "$prefix$num",
                type = type
            )
            _selectedTrackId.value = newTrack.id
            proj.copy(tracks = proj.tracks + newTrack)
        }
    }

    fun addTrackRelative(above: Boolean, type: TrackType = TrackType.VIDEO) {
        val prefix = when (type) {
            TrackType.VIDEO, TrackType.OVERLAY, TrackType.IMAGE -> "L"
            TrackType.TEXT -> "T"
            TrackType.SHAPE -> "S"
            TrackType.AUDIO -> "A"
        }
        commitProjectEdit { proj ->
            val num = proj.tracks.count { it.label.startsWith(prefix) } + 1
            val newTrack = Track(
                id = UUID.randomUUID().toString(),
                label = "$prefix$num",
                type = type
            )
            val list = proj.tracks.toMutableList()
            val curIdx = list.indexOfFirst { it.id == _selectedTrackId.value }
            val insertAt = when {
                curIdx < 0 -> if (above) 0 else list.size
                above -> curIdx
                else -> curIdx + 1
            }.coerceIn(0, list.size)
            list.add(insertAt, newTrack)
            _selectedTrackId.value = newTrack.id
            proj.copy(tracks = list)
        }
        showToastMessage(if (above) "Added track above" else "Added track below")
    }

    fun addControlLayer(clipType: ClipType) {
        val label = when (clipType) {
            ClipType.ADJUSTMENT -> "Adjustment Layer"
            ClipType.CAMERA -> "Camera Rig"
            ClipType.NULL_OBJECT -> "Null Object"
            ClipType.THREE_D_MESH -> "3D Mesh"
            ClipType.LIGHT -> "Key Light"
            ClipType.SIMULATION -> "Particle Sim"
            else -> clipType.name
        }
        commitProjectEdit { proj ->
            val track = proj.tracks.firstOrNull { it.type == TrackType.OVERLAY }
                ?: Track(
                    id = UUID.randomUUID().toString(),
                    label = "C${proj.tracks.size + 1}",
                    type = TrackType.OVERLAY
                )
            val clip = TimelineClip(
                id = UUID.randomUUID().toString(),
                trackId = track.id,
                type = clipType,
                title = label,
                startTimeMs = _playheadMs.value,
                durationMs = 4000L
            )
            val tracks = if (proj.tracks.any { it.id == track.id }) {
                proj.tracks.map { if (it.id == track.id) it.copy(clips = it.clips + clip) else it }
            } else {
                listOf(track.copy(clips = listOf(clip))) + proj.tracks
            }
            _selectedTrackId.value = track.id
            _selectedClipId.value = clip.id
            _isClipToolbarActive.value = true
            proj.copy(tracks = tracks)
        }
        showToastMessage("Added $label")
    }

    fun toggleTrackVisibility(trackId: String) {
        commitProjectEdit { proj ->
            proj.copy(tracks = proj.tracks.map {
                if (it.id == trackId) it.copy(isVisible = !it.isVisible) else it
            })
        }
    }

    fun toggleTrackMute(trackId: String) {
        commitProjectEdit { proj ->
            proj.copy(tracks = proj.tracks.map {
                if (it.id == trackId) it.copy(isMuted = !it.isMuted) else it
            })
        }
    }

    fun toggleTrackLock(trackId: String) {
        commitProjectEdit { proj ->
            proj.copy(tracks = proj.tracks.map {
                if (it.id == trackId) it.copy(isLocked = !it.isLocked) else it
            })
        }
    }

    fun toggleTrackExpand(trackId: String) {
        commitProjectEdit(recordUndo = false) { proj ->
            proj.copy(tracks = proj.tracks.map {
                if (it.id == trackId) it.copy(isExpanded = !it.isExpanded) else it
            })
        }
    }

    fun setTrackExpandedCategory(trackId: String, category: TrackPropertyCategory?) {
        commitProjectEdit(recordUndo = false) { proj ->
            proj.copy(tracks = proj.tracks.map {
                if (it.id == trackId) {
                    val nextCat = if (it.expandedCategory == category) null else category
                    it.copy(isExpanded = true, expandedCategory = nextCat)
                } else it
            })
        }
    }

    fun reorderSelectedTrackUp() {
        val tid = _selectedTrackId.value ?: return
        commitProjectEdit { proj ->
            val list = proj.tracks.toMutableList()
            val idx = list.indexOfFirst { it.id == tid }
            if (idx > 0) {
                val item = list.removeAt(idx)
                list.add(idx - 1, item)
            }
            proj.copy(tracks = list)
        }
    }

    // --- Media & Layer Addition ---
    fun addMediaClips(uris: List<Uri>, isImageResolver: (Uri) -> Boolean) {
        if (uris.isEmpty()) return
        viewModelScope.launch {
            val proj = _project.value ?: return@launch
            val targetTrack = proj.tracks.firstOrNull { it.id == _selectedTrackId.value && it.type != TrackType.AUDIO }
                ?: proj.tracks.firstOrNull { it.type == TrackType.VIDEO }
                ?: proj.tracks.first()

            var cursor = (targetTrack.clips.maxOfOrNull { it.endTimeMs } ?: _playheadMs.value)
            val created = mutableListOf<TimelineClip>()
            var updatedThumb = proj.thumbnailPath

            uris.forEachIndexed { idx, uri ->
                val isImage = isImageResolver(uri)
                val info = mediaProbeAndCache.probeMedia(uri.toString(), isImage)
                if (updatedThumb == null && idx == 0) {
                    updatedThumb = mediaProbeAndCache.saveProjectThumbnailFromUri(proj.id, uri.toString(), isImage)
                }
                val wf = if (!isImage && info.hasAudio) {
                    mediaProbeAndCache.extractWaveform(uri.toString(), 48)
                } else emptyList()

                val clip = TimelineClip(
                    id = UUID.randomUUID().toString(),
                    trackId = targetTrack.id,
                    type = if (isImage) ClipType.IMAGE else ClipType.VIDEO,
                    title = info.displayName,
                    sourceUri = uri.toString(),
                    proxyLabel = "PRX ${settings.value.previewQuality}",
                    startTimeMs = cursor,
                    durationMs = info.durationMs,
                    trimStartMs = 0L,
                    trimEndMs = info.durationMs,
                    sourceDurationMs = info.durationMs,
                    waveformSamples = wf
                )
                created.add(clip)
                cursor += info.durationMs
            }

            commitProjectEdit { p ->
                p.copy(
                    thumbnailPath = updatedThumb,
                    tracks = p.tracks.map { t ->
                        if (t.id == targetTrack.id) t.copy(clips = t.clips + created) else t
                    }
                )
            }
            created.firstOrNull()?.let {
                _selectedTrackId.value = targetTrack.id
                _selectedClipId.value = it.id
            }
            showToastMessage("Added ${created.size} media clip(s)")
        }
    }

    fun addTextLayer(text: String = "After Motion") {
        commitProjectEdit { proj ->
            val track = proj.tracks.firstOrNull { it.type == TrackType.TEXT }
                ?: Track(id = UUID.randomUUID().toString(), label = "T${proj.tracks.count { it.type == TrackType.TEXT } + 1}", type = TrackType.TEXT)
            val clip = TimelineClip(
                id = UUID.randomUUID().toString(),
                trackId = track.id,
                type = ClipType.TEXT,
                title = text.take(20),
                startTimeMs = _playheadMs.value,
                durationMs = 4000L,
                textStyle = TextLayerStyle(text = text)
            )
            val tracks = if (proj.tracks.any { it.id == track.id }) {
                proj.tracks.map { if (it.id == track.id) it.copy(clips = it.clips + clip) else it }
            } else {
                proj.tracks + track.copy(clips = listOf(clip))
            }
            _selectedTrackId.value = track.id
            _selectedClipId.value = clip.id
            proj.copy(tracks = tracks)
        }
        setBottomMode(EditorBottomMode.TEXT_AND_SRT)
    }

    fun addShapeLayer(shapeType: ShapeType = ShapeType.RECTANGLE, fillColorHex: Long = 0xFF2196F3L) {
        commitProjectEdit { proj ->
            val track = proj.tracks.firstOrNull { it.type == TrackType.SHAPE }
                ?: Track(id = UUID.randomUUID().toString(), label = "S${proj.tracks.count { it.type == TrackType.SHAPE } + 1}", type = TrackType.SHAPE)
            val existingCount = proj.tracks.flatMap { it.clips }.count { it.shapeStyle?.shapeType == shapeType }
            val title = if (shapeType == ShapeType.SOLID) "Solid ${existingCount + 1}" else "${shapeType.label} ${existingCount + 1}"
            val clip = TimelineClip(
                id = UUID.randomUUID().toString(),
                trackId = track.id,
                type = ClipType.SHAPE,
                title = title,
                startTimeMs = _playheadMs.value,
                durationMs = 4000L,
                shapeStyle = ShapeLayerStyle(
                    shapeType = shapeType,
                    fillColorHex = fillColorHex,
                    strokeWidth = if (shapeType == ShapeType.SOLID) 0f else 4f,
                    cornerRadius = if (shapeType == ShapeType.SOLID) 0f else 24f
                )
            )
            val tracks = if (proj.tracks.any { it.id == track.id }) {
                proj.tracks.map { if (it.id == track.id) it.copy(clips = it.clips + clip) else it }
            } else {
                proj.tracks + track.copy(clips = listOf(clip))
            }
            _selectedTrackId.value = track.id
            _selectedClipId.value = clip.id
            _isQuickAddBarOpen.value = false
            _isClipToolbarActive.value = true
            _showTransformGizmo.value = true
            proj.copy(tracks = tracks)
        }
        showToastMessage("Added ${shapeType.label}")
    }

    fun updateSelectedShapeColor(colorHex: Long) {
        val alphaFraction = ((colorHex ushr 24) and 0xFF) / 255f * 100f
        updateSelectedClip { c ->
            val currentStyle = c.shapeStyle ?: ShapeLayerStyle()
            c.copy(
                shapeStyle = currentStyle.copy(fillColorHex = colorHex),
                transform = c.transform.copy(opacity = alphaFraction.coerceIn(0f, 100f))
            )
        }
        showToastMessage("Updated shape color")
    }

    fun updateSelectedShapeType(shapeType: ShapeType) {
        updateSelectedClip { c ->
            val currentStyle = c.shapeStyle ?: ShapeLayerStyle()
            c.copy(
                title = "${shapeType.label} 1",
                shapeStyle = currentStyle.copy(shapeType = shapeType)
            )
        }
    }

    fun addBuiltInAudio(asset: MusicTrackAsset) {
        viewModelScope.launch {
            val file = audioToolsEngine.ensureBuiltInAudioFile(asset)
            val uriString = Uri.fromFile(file).toString()
            val wf = mediaProbeAndCache.generateSmoothWaveform(48, asset.baseFreqHz)
            addAudioClipToTimeline(asset.title, uriString, asset.durationMs, wf)
        }
    }

    fun addImportedAudio(uri: Uri) {
        viewModelScope.launch {
            val info = mediaProbeAndCache.probeMedia(uri.toString(), isImage = false)
            val wf = mediaProbeAndCache.extractWaveform(uri.toString(), 48)
            addAudioClipToTimeline(info.displayName, uri.toString(), info.durationMs, wf)
        }
    }

    fun toggleVoiceRecording() {
        if (!_isRecordingVoice.value) {
            val started = audioToolsEngine.startVoiceRecording()
            if (started != null) {
                _isRecordingVoice.value = true
                showToastMessage("Recording voiceover...")
            } else {
                showToastMessage("Unable to start microphone recorder")
            }
        } else {
            _isRecordingVoice.value = false
            val file = audioToolsEngine.stopVoiceRecording()
            if (file != null) {
                viewModelScope.launch {
                    val uri = Uri.fromFile(file)
                    val info = mediaProbeAndCache.probeMedia(uri.toString(), isImage = false)
                    val wf = mediaProbeAndCache.extractWaveform(uri.toString(), 48)
                    addAudioClipToTimeline("Voiceover", uri.toString(), info.durationMs, wf)
                }
            }
        }
    }

    fun extractAudioFromSelectedVideo() {
        val clip = getSelectedClip() ?: return
        val uri = clip.sourceUri ?: return
        viewModelScope.launch {
            val file = audioToolsEngine.extractAudioFromVideo(uri, clip.title)
            if (file != null) {
                val wf = mediaProbeAndCache.extractWaveform(Uri.fromFile(file).toString(), 48)
                addAudioClipToTimeline("${clip.title} Audio", Uri.fromFile(file).toString(), clip.durationMs, wf)
                showToastMessage("Audio extracted to Track A1")
            } else {
                showToastMessage("No audio track found in selected video")
            }
        }
    }

    private fun addAudioClipToTimeline(title: String, uriString: String, durationMs: Long, waveform: List<Float>) {
        commitProjectEdit { proj ->
            val track = proj.tracks.firstOrNull { it.type == TrackType.AUDIO }
                ?: Track(id = UUID.randomUUID().toString(), label = "A${proj.tracks.count { it.type == TrackType.AUDIO } + 1}", type = TrackType.AUDIO)
            val clip = TimelineClip(
                id = UUID.randomUUID().toString(),
                trackId = track.id,
                type = ClipType.AUDIO,
                title = title,
                sourceUri = uriString,
                startTimeMs = _playheadMs.value,
                durationMs = durationMs,
                trimStartMs = 0L,
                trimEndMs = durationMs,
                sourceDurationMs = durationMs,
                audioConfig = AudioClipConfig(),
                waveformSamples = waveform
            )
            val tracks = if (proj.tracks.any { it.id == track.id }) {
                proj.tracks.map { if (it.id == track.id) it.copy(clips = it.clips + clip) else it }
            } else {
                proj.tracks + track.copy(clips = listOf(clip))
            }
            _selectedTrackId.value = track.id
            _selectedClipId.value = clip.id
            proj.copy(tracks = tracks)
        }
    }

    // --- Clip Editing Operations ---
    fun splitSelectedClipAtPlayhead() {
        val clip = getSelectedClip() ?: return
        val splitPoint = _playheadMs.value
        if (splitPoint <= clip.startTimeMs + 150L || splitPoint >= clip.endTimeMs - 150L) {
            showToastMessage("Move playhead inside the clip to split")
            return
        }
        val leftDuration = splitPoint - clip.startTimeMs
        val rightDuration = clip.endTimeMs - splitPoint
        val sourceSplitOffset = (leftDuration * clip.speed).toLong()

        val leftClip = clip.copy(
            durationMs = leftDuration,
            trimEndMs = clip.trimStartMs + sourceSplitOffset
        )
        val rightClip = clip.copy(
            id = UUID.randomUUID().toString(),
            startTimeMs = splitPoint,
            durationMs = rightDuration,
            trimStartMs = clip.trimStartMs + sourceSplitOffset
        )

        commitProjectEdit { proj ->
            proj.copy(tracks = proj.tracks.map { t ->
                if (t.id == clip.trackId) {
                    val newClips = t.clips.flatMap { if (it.id == clip.id) listOf(leftClip, rightClip) else listOf(it) }
                    t.copy(clips = newClips)
                } else t
            })
        }
        _selectedClipId.value = rightClip.id
        showToastMessage("Clip split at ${formatTimeMs(splitPoint)}")
    }

    fun duplicateSelectedClip() {
        val clip = getSelectedClip() ?: return
        val copy = clip.copy(
            id = UUID.randomUUID().toString(),
            title = "${clip.title} (Copy)",
            startTimeMs = clip.endTimeMs
        )
        commitProjectEdit { proj ->
            proj.copy(tracks = proj.tracks.map { t ->
                if (t.id == clip.trackId) t.copy(clips = t.clips + copy) else t
            })
        }
        _selectedClipId.value = copy.id
        showToastMessage("Duplicated ${clip.title}")
    }

    fun deleteSelectedClip() {
        val clip = getSelectedClip() ?: return
        val magnetic = settings.value.magneticTimeline
        commitProjectEdit { proj ->
            proj.copy(tracks = proj.tracks.map { t ->
                if (t.id == clip.trackId) {
                    val remaining = t.clips.filterNot { it.id == clip.id }.sortedBy { it.startTimeMs }
                    val finalClips = if (magnetic) {
                        remaining.map { c ->
                            if (c.startTimeMs > clip.startTimeMs) {
                                c.copy(startTimeMs = (c.startTimeMs - clip.durationMs).coerceAtLeast(0L))
                            } else c
                        }
                    } else remaining
                    t.copy(clips = finalClips)
                } else t
            })
        }
        _selectedClipId.value = _project.value?.tracks?.flatMap { it.clips }?.firstOrNull()?.id
    }

    fun replaceSelectedClip(uri: Uri, isImage: Boolean) {
        val clip = getSelectedClip() ?: return
        viewModelScope.launch {
            val info = mediaProbeAndCache.probeMedia(uri.toString(), isImage)
            updateSelectedClip {
                it.copy(
                    type = if (isImage) ClipType.IMAGE else ClipType.VIDEO,
                    title = info.displayName,
                    sourceUri = uri.toString(),
                    sourceDurationMs = info.durationMs,
                    trimStartMs = 0L,
                    trimEndMs = minOf(it.durationMs, info.durationMs)
                )
            }
            showToastMessage("Clip replaced")
        }
    }

    fun freezeFrameAtPlayhead() {
        val clip = getSelectedClip() ?: return
        val freezeLocal = (_playheadMs.value - clip.startTimeMs).coerceIn(0L, clip.durationMs)
        val freezeClip = clip.copy(
            id = UUID.randomUUID().toString(),
            type = ClipType.FREEZE_FRAME,
            title = "${clip.title} (Freeze)",
            startTimeMs = clip.endTimeMs,
            durationMs = 2500L,
            freezeAtMs = clip.trimStartMs + freezeLocal
        )
        commitProjectEdit { proj ->
            proj.copy(tracks = proj.tracks.map { t ->
                if (t.id == clip.trackId) t.copy(clips = t.clips + freezeClip) else t
            })
        }
        _selectedClipId.value = freezeClip.id
        showToastMessage("Freeze frame inserted")
    }

    fun moveClipStart(clipId: String, requestedStartMs: Long) {
        val proj = _project.value ?: return
        val track = proj.tracks.firstOrNull { t -> t.clips.any { it.id == clipId } } ?: return
        if (track.isLocked) return

        var snapped = requestedStartMs.coerceAtLeast(0L)
        if (settings.value.snapEnabled) {
            val snapThreshold = 180L
            if (kotlin.math.abs(snapped - _playheadMs.value) < snapThreshold) {
                snapped = _playheadMs.value
            } else {
                track.clips.filter { it.id != clipId }.forEach { other ->
                    if (kotlin.math.abs(snapped - other.endTimeMs) < snapThreshold) snapped = other.endTimeMs
                }
            }
        }
        commitProjectEdit(recordUndo = false) { p ->
            p.copy(tracks = p.tracks.map { t ->
                if (t.id == track.id) {
                    t.copy(clips = t.clips.map { c -> if (c.id == clipId) c.copy(startTimeMs = snapped) else c })
                } else t
            })
        }
    }

    fun trimClipEnd(clipId: String, newDurationMs: Long) {
        val minDur = 300L
        commitProjectEdit(recordUndo = false) { proj ->
            proj.copy(tracks = proj.tracks.map { t ->
                if (t.isLocked) t else t.copy(clips = t.clips.map { c ->
                    if (c.id == clipId) {
                        val clamped = newDurationMs.coerceIn(minDur, 60_000L)
                        c.copy(durationMs = clamped, trimEndMs = (c.trimStartMs + (clamped * c.speed).toLong()).coerceAtMost(c.sourceDurationMs.coerceAtLeast(clamped)))
                    } else c
                })
            })
        }
    }

    fun toggleMarkerAtPlayhead() {
        val pos = _playheadMs.value
        commitProjectEdit { proj ->
            val existing = proj.markers.firstOrNull { kotlin.math.abs(it.timeMs - pos) < 250L }
            val next = if (existing != null) proj.markers - existing
            else proj.markers + TimelineMarker(timeMs = pos, label = "M${proj.markers.size + 1}")
            proj.copy(markers = next)
        }
    }

    // --- Selected Clip Property Updaters ---
    fun updateSelectedClip(recordUndo: Boolean = true, transform: (TimelineClip) -> TimelineClip) {
        val clipId = _selectedClipId.value ?: getSelectedClip()?.id ?: return
        commitProjectEdit(recordUndo = recordUndo) { proj ->
            proj.copy(tracks = proj.tracks.map { t ->
                t.copy(clips = t.clips.map { c -> if (c.id == clipId) transform(c) else c })
            })
        }
    }

    fun updateTransformValue(prop: KeyframeProperty, newValue: Float, recordUndo: Boolean = false) {
        val clip = getSelectedClip() ?: return
        val localMs = (_playheadMs.value - clip.startTimeMs).coerceIn(0L, clip.durationMs)
        updateSelectedClip(recordUndo = recordUndo) { c ->
            val updatedBase = KeyframeEvaluator.withPropertyEdited(c.transform, prop, newValue)
            val existingTrack = c.keyframes.firstOrNull { it.property == prop }
            val updatedKeyframes = if (existingTrack != null && existingTrack.keyframes.isNotEmpty()) {
                val nearNode = existingTrack.keyframes.firstOrNull { kotlin.math.abs(it.timeMs - localMs) < 120L }
                val nextNodes = if (nearNode != null) {
                    existingTrack.keyframes.map { if (it.id == nearNode.id) it.copy(value = newValue) else it }
                } else {
                    (existingTrack.keyframes + KeyframeNode(timeMs = localMs, value = newValue)).sortedBy { it.timeMs }
                }
                c.keyframes.map { if (it.property == prop) it.copy(keyframes = nextNodes) else it }
            } else c.keyframes
            c.copy(transform = updatedBase, keyframes = updatedKeyframes)
        }
    }

    fun toggleScaleLock() {
        updateSelectedClip { c ->
            c.copy(transform = c.transform.copy(scaleLocked = !c.transform.scaleLocked))
        }
    }

    fun resetTransform() {
        updateSelectedClip { c ->
            c.copy(transform = ClipTransform(), keyframes = emptyList())
        }
        showToastMessage("Transform reset")
    }

    fun applyTransformPreset(presetName: String) {
        val clip = getSelectedClip() ?: return
        val dur = clip.durationMs.coerceAtLeast(1000L)
        val kfTracks = when (presetName) {
            "Pop In" -> listOf(
                KeyframeTrack(
                    KeyframeProperty.SCALE_X,
                    listOf(
                        KeyframeNode(timeMs = 0L, value = 40f, interpolation = InterpolationType.EASE_OUT),
                        KeyframeNode(timeMs = minOf(600L, dur), value = 108f, interpolation = InterpolationType.EASE_IN_OUT),
                        KeyframeNode(timeMs = minOf(900L, dur), value = 100f)
                    )
                )
            )
            "Slide Left" -> listOf(
                KeyframeTrack(
                    KeyframeProperty.POSITION_X,
                    listOf(
                        KeyframeNode(timeMs = 0L, value = 400f, interpolation = InterpolationType.CUBIC_BEZIER),
                        KeyframeNode(timeMs = minOf(800L, dur), value = 0f)
                    )
                )
            )
            "Zoom Pulse" -> listOf(
                KeyframeTrack(
                    KeyframeProperty.SCALE_X,
                    listOf(
                        KeyframeNode(timeMs = 0L, value = 100f, interpolation = InterpolationType.EASE_IN_OUT),
                        KeyframeNode(timeMs = dur / 2, value = 122f, interpolation = InterpolationType.EASE_IN_OUT),
                        KeyframeNode(timeMs = dur, value = 100f)
                    )
                )
            )
            "Spin Reveal" -> listOf(
                KeyframeTrack(
                    KeyframeProperty.ROTATION_Z,
                    listOf(
                        KeyframeNode(timeMs = 0L, value = -180f, interpolation = InterpolationType.EASE_OUT),
                        KeyframeNode(timeMs = minOf(900L, dur), value = 0f)
                    )
                )
            )
            else -> emptyList()
        }
        updateSelectedClip { c -> c.copy(keyframes = kfTracks) }
        showToastMessage("Applied $presetName preset")
    }

    fun toggleKeyframeAtPlayhead(prop: KeyframeProperty) {
        val clip = getSelectedClip() ?: return
        val localMs = (_playheadMs.value - clip.startTimeMs).coerceIn(0L, clip.durationMs)
        val currentVal = KeyframeEvaluator.getCurrentPropertyValue(clip, prop, localMs)

        updateSelectedClip { c ->
            val track = c.keyframes.firstOrNull { it.property == prop }
            val existingNode = track?.keyframes?.firstOrNull { kotlin.math.abs(it.timeMs - localMs) < 120L }
            val newTracks = if (existingNode != null && track != null) {
                val filtered = track.keyframes.filterNot { it.id == existingNode.id }
                c.keyframes.map { if (it.property == prop) it.copy(keyframes = filtered) else it }
            } else if (track != null) {
                val added = (track.keyframes + KeyframeNode(timeMs = localMs, value = currentVal)).sortedBy { it.timeMs }
                c.keyframes.map { if (it.property == prop) it.copy(keyframes = added) else it }
            } else {
                c.keyframes + KeyframeTrack(prop, listOf(KeyframeNode(timeMs = localMs, value = currentVal)))
            }
            c.copy(keyframes = newTracks)
        }
    }

    fun jumpToAdjacentKeyframe(prop: KeyframeProperty, next: Boolean) {
        val clip = getSelectedClip() ?: return
        val localMs = _playheadMs.value - clip.startTimeMs
        val nodes = clip.keyframes.firstOrNull { it.property == prop }?.keyframes?.sortedBy { it.timeMs } ?: return
        val target = if (next) nodes.firstOrNull { it.timeMs > localMs + 60L }
        else nodes.lastOrNull { it.timeMs < localMs - 60L }
        target?.let { seekTo(clip.startTimeMs + it.timeMs) }
    }

    fun updateKeyframeNode(prop: KeyframeProperty, updatedNode: KeyframeNode) {
        updateSelectedClip(recordUndo = false) { c ->
            val tracks = c.keyframes.map { tr ->
                if (tr.property == prop) {
                    tr.copy(keyframes = tr.keyframes.map { if (it.id == updatedNode.id) updatedNode else it }.sortedBy { it.timeMs })
                } else tr
            }
            c.copy(keyframes = tracks)
        }
    }

    fun updateCrop(crop: ClipCrop) = updateSelectedClip(recordUndo = false) { it.copy(crop = crop) }
    fun updateColorGrading(cg: ColorGrading) = updateSelectedClip(recordUndo = false) { it.copy(colorGrading = cg) }
    fun updateEffects(fx: ClipEffects) = updateSelectedClip(recordUndo = false) { it.copy(effects = fx) }
    fun updateChromaKey(ck: ChromaKeyConfig) = updateSelectedClip(recordUndo = false) { it.copy(chromaKey = ck) }
    fun updateMask(mask: MaskConfig) = updateSelectedClip(recordUndo = false) { it.copy(mask = mask) }
    fun updateTransitionIn(tr: ClipTransition?) = updateSelectedClip { it.copy(transitionIn = tr) }
    fun updateTransitionOut(tr: ClipTransition?) = updateSelectedClip { it.copy(transitionOut = tr) }
    fun updateTextStyle(ts: TextLayerStyle) = updateSelectedClip(recordUndo = false) { it.copy(textStyle = ts, title = ts.text.take(20).ifBlank { "Text" }) }
    fun updateAudioConfig(ac: AudioClipConfig) = updateSelectedClip(recordUndo = false) { it.copy(audioConfig = ac) }

    fun updateClipSpeed(newSpeed: Float) {
        updateSelectedClip { c ->
            val clamped = newSpeed.coerceIn(0.25f, 4.0f)
            val newDur = ((c.trimEndMs - c.trimStartMs) / clamped).toLong().coerceAtLeast(300L)
            c.copy(speed = clamped, durationMs = newDur)
        }
    }

    fun toggleClipReverse() {
        updateSelectedClip { c -> c.copy(isReversed = !c.isReversed) }
    }

    fun jumpToClipStart() {
        val clip = getSelectedClip() ?: return
        seekTo(clip.startTimeMs)
    }

    fun jumpToClipEnd() {
        val clip = getSelectedClip() ?: return
        seekTo(clip.endTimeMs)
    }

    fun trimClipLeftToPlayhead() {
        val clip = getSelectedClip() ?: return
        val ph = _playheadMs.value
        if (ph <= clip.startTimeMs || ph >= clip.endTimeMs - 300L) {
            showToastMessage("Move playhead inside clip to trim left")
            return
        }
        val delta = ph - clip.startTimeMs
        updateSelectedClip { c ->
            c.copy(
                startTimeMs = ph,
                durationMs = (c.durationMs - delta).coerceAtLeast(300L),
                trimStartMs = c.trimStartMs + (delta * c.speed).toLong()
            )
        }
        showToastMessage("Trimmed left edge")
    }

    fun trimClipRightToPlayhead() {
        val clip = getSelectedClip() ?: return
        val ph = _playheadMs.value
        if (ph <= clip.startTimeMs + 300L || ph >= clip.endTimeMs) {
            showToastMessage("Move playhead inside clip to trim right")
            return
        }
        val newDur = (ph - clip.startTimeMs).coerceAtLeast(300L)
        updateSelectedClip { c ->
            c.copy(
                durationMs = newDur,
                trimEndMs = c.trimStartMs + (newDur * c.speed).toLong()
            )
        }
        showToastMessage("Trimmed right edge")
    }

    fun nestSelectedClip() {
        val clip = getSelectedClip() ?: return
        updateSelectedClip { c ->
            val cleanTitle = c.title.removePrefix("[Nest] ")
            c.copy(title = "[Nest] $cleanTitle")
        }
        showToastMessage("Nested ${clip.title}")
    }

    fun toggleClipProxy() {
        val clip = getSelectedClip() ?: return
        val nextProxy = !clip.proxyEnabled
        updateSelectedClip { c ->
            c.copy(
                proxyEnabled = nextProxy,
                proxyLabel = if (nextProxy) "PRX ${settings.value.previewQuality}" else "RAW HQ"
            )
        }
        showToastMessage(if (nextProxy) "Proxy enabled (${settings.value.previewQuality})" else "Using original HQ source")
    }

    fun updateClipBlendMode(mode: BlendMode) {
        updateSelectedClip { it.copy(blendMode = mode) }
        showToastMessage("Blend: ${mode.label}")
    }

    fun updateTimeRemapOffset(offset: Float) {
        updateSelectedClip(recordUndo = false) { c ->
            c.copy(timeRemapOffset = offset.coerceIn(-10f, 10f))
        }
    }

    fun updateSlowMoMode(mode: SlowMoMode) {
        updateSelectedClip { it.copy(slowMoMode = mode) }
        showToastMessage("Slow-Mo: ${mode.label}")
    }

    fun applySpeedRampPreset(preset: SpeedRampPreset) {
        val avgSpeed = preset.points.map { it.second }.average().toFloat().coerceIn(0.25f, 3.0f)
        updateSelectedClip { c ->
            val newDur = ((c.trimEndMs - c.trimStartMs) / avgSpeed).toLong().coerceAtLeast(300L)
            c.copy(
                speedRampPreset = preset,
                speed = if (preset == SpeedRampPreset.NONE) 1.0f else avgSpeed,
                durationMs = newDur,
                speedRampBaked = false
            )
        }
        showToastMessage("Speed Ramp: ${preset.label}")
    }

    fun bakeSpeedRamp() {
        val clip = getSelectedClip() ?: return
        if (_isBakingSpeed.value) return
        bakeJob?.cancel()
        bakeJob = viewModelScope.launch {
            _isBakingSpeed.value = true
            for (pct in 0..100 step 10) {
                _bakeProgressPct.value = pct
                delay(45L)
            }
            updateSelectedClip { c ->
                c.copy(speedRampBaked = true, slowMoMode = SlowMoMode.OPTICAL_FLOW)
            }
            _isBakingSpeed.value = false
            showToastMessage("Baked Time Remap for ${clip.title}")
        }
    }

    fun clearSpeedRamp() {
        bakeJob?.cancel()
        _isBakingSpeed.value = false
        _bakeProgressPct.value = 0
        updateSelectedClip { c ->
            val origDur = (c.trimEndMs - c.trimStartMs).coerceAtLeast(500L)
            c.copy(
                speedRampPreset = SpeedRampPreset.NONE,
                speedRampBaked = false,
                speed = 1.0f,
                timeRemapOffset = 0f,
                durationMs = origDur
            )
        }
        showToastMessage("Cleared Speed Ramp")
    }

    fun updateSpeedMotionBlur(intensity: Float, shutterAngle: Float) {
        updateSelectedClip(recordUndo = false) { c ->
            c.copy(
                effects = c.effects.copy(motionBlur = intensity.coerceIn(0f, 100f)),
                shutterAngleDeg = shutterAngle.coerceIn(0f, 360f)
            )
        }
    }

    fun applyEasingCurveToProperty(
        prop: KeyframeProperty,
        cp1X: Float,
        cp1Y: Float,
        cp2X: Float,
        cp2Y: Float
    ) {
        val clip = getSelectedClip() ?: return
        updateSelectedClip { c ->
            val existing = c.keyframes.firstOrNull { it.property == prop }
            val updatedNodes = if (existing == null || existing.keyframes.isEmpty()) {
                val startV = KeyframeEvaluator.getCurrentPropertyValue(c, prop, 0L)
                val endV = when (prop) {
                    KeyframeProperty.SCALE_X, KeyframeProperty.SCALE_Y -> 115f
                    KeyframeProperty.OPACITY -> 100f
                    KeyframeProperty.ROTATION_Z -> 45f
                    else -> startV + 120f
                }
                listOf(
                    KeyframeNode(
                        timeMs = 0L,
                        value = startV,
                        interpolation = InterpolationType.CUBIC_BEZIER,
                        cp1X = cp1X, cp1Y = cp1Y, cp2X = cp2X, cp2Y = cp2Y
                    ),
                    KeyframeNode(
                        timeMs = c.durationMs.coerceAtLeast(1000L),
                        value = endV,
                        interpolation = InterpolationType.LINEAR
                    )
                )
            } else {
                val localMs = (_playheadMs.value - c.startTimeMs).coerceIn(0L, c.durationMs)
                val sorted = existing.keyframes.sortedBy { it.timeMs }
                val target = sorted.minByOrNull { kotlin.math.abs(it.timeMs - localMs) } ?: sorted.first()
                sorted.map { n ->
                    if (n.id == target.id) {
                        n.copy(
                            interpolation = InterpolationType.CUBIC_BEZIER,
                            cp1X = cp1X, cp1Y = cp1Y, cp2X = cp2X, cp2Y = cp2Y
                        )
                    } else n
                }
            }
            val newTracks = if (c.keyframes.any { it.property == prop }) {
                c.keyframes.map { if (it.property == prop) it.copy(keyframes = updatedNodes) else it }
            } else {
                c.keyframes + KeyframeTrack(prop, updatedNodes)
            }
            c.copy(keyframes = newTracks)
        }
        showToastMessage("Applied Bezier curve (${"%.2f, %.2f, %.2f, %.2f".format(cp1X, cp1Y, cp2X, cp2Y)})")
    }

    fun updatePuppetPin(offsetX: Float, offsetY: Float) {
        updateSelectedClip(recordUndo = false) { it.copy(puppetPinOffsetX = offsetX, puppetPinOffsetY = offsetY) }
    }

    fun toggleMotionTracker() {
        val clip = getSelectedClip() ?: return
        updateSelectedClip { it.copy(trackerEnabled = !it.trackerEnabled) }
        showToastMessage(if (!clip.trackerEnabled) "Motion Tracker active" else "Motion Tracker disabled")
    }

    fun linkToNullLayer(nullClipId: String?) {
        updateSelectedClip { it.copy(parentNullClipId = nullClipId) }
        showToastMessage(if (nullClipId != null) "Parented clip to Null Object" else "Unlinked Null parent")
    }

    fun applyPluginPreset(pluginName: String) {
        updateSelectedClip { c ->
            when (pluginName) {
                "Prism RGB" -> c.copy(effects = c.effects.copy(rgbSplit = 55f, chromaticAberration = 45f))
                "Cyber Glitch" -> c.copy(effects = c.effects.copy(glitch = 60f, rgbSplit = 30f))
                "Neon Bloom" -> c.copy(effects = c.effects.copy(glow = 70f))
                "VHS Tape" -> c.copy(effects = c.effects.copy(vhs = 65f, filmGrain = 40f))
                "Camera Shake" -> c.copy(effects = c.effects.copy(shake = 50f, motionBlur = 35f))
                else -> c.copy(effects = ClipEffects())
            }
        }
        showToastMessage("Plugin applied: $pluginName")
    }

    fun applyAiAutoEnhance(mode: String) {
        val clip = getSelectedClip() ?: return
        when (mode) {
            "Auto Color" -> updateSelectedClip { c ->
                c.copy(colorGrading = c.colorGrading.copy(contrast = 18f, saturation = 15f, sharpen = 24f, highlights = 8f, shadows = 10f))
            }
            "Smart Stabilize" -> updateSelectedClip { c ->
                c.copy(effects = c.effects.copy(stabilization = true, motionBlur = 15f))
            }
            "Dynamic Punch" -> applyTransformPreset("Pop In")
            "Beat Sync Ramp" -> applySpeedRampPreset(SpeedRampPreset.HERO_TIME)
        }
        showToastMessage("AI Agent: $mode applied to ${clip.title}")
    }

    fun importSrtCues(cues: List<SubtitleCue>) {
        if (cues.isEmpty()) return
        commitProjectEdit { proj ->
            val track = proj.tracks.firstOrNull { it.type == TrackType.TEXT }
                ?: Track(id = UUID.randomUUID().toString(), label = "T1", type = TrackType.TEXT)
            val totalDur = cues.maxOf { it.endMs }.coerceAtLeast(3000L)
            val srtClip = TimelineClip(
                id = UUID.randomUUID().toString(),
                trackId = track.id,
                type = ClipType.TEXT,
                title = "SRT Subtitles (${cues.size})",
                startTimeMs = 0L,
                durationMs = totalDur,
                srtCues = cues
            )
            val tracks = if (proj.tracks.any { it.id == track.id }) {
                proj.tracks.map { if (it.id == track.id) it.copy(clips = it.clips + srtClip) else it }
            } else proj.tracks + track.copy(clips = listOf(srtClip))
            _selectedTrackId.value = track.id
            _selectedClipId.value = srtClip.id
            proj.copy(tracks = tracks)
        }
        showToastMessage("Imported ${cues.size} SRT subtitle cues")
    }

    // --- Export Operations ---
    fun startForegroundExport(config: ExportConfig) {
        val proj = _project.value ?: return
        pause()
        commitProjectEdit(recordUndo = false) { it.copy(exportConfig = config, isDraft = false) }
        viewModelScope.launch {
            _exportState.value = ExportProgressState.Running(2, "Preparing export...")
            projectRepository.saveProject(proj.copy(exportConfig = config, isDraft = false))
            val result = exportEngine.exportProject(proj, config) { pct, stage ->
                _exportState.value = ExportProgressState.Running(pct, stage)
            }
            _exportState.value = result.fold(
                onSuccess = { completed ->
                    projectRepository.recordExport(
                        ExportHistoryEntity(
                            id = UUID.randomUUID().toString(),
                            projectId = proj.id,
                            projectName = proj.name,
                            outputPath = completed.outputPath,
                            mediaStoreUri = completed.mediaStoreUri,
                            resolutionLabel = config.resolution.label,
                            fps = config.fps,
                            codec = config.codec.label,
                            fileSizeBytes = completed.fileSizeBytes,
                            durationMs = proj.durationMs,
                            exportedAt = System.currentTimeMillis()
                        )
                    )
                    completed
                },
                onFailure = { err ->
                    ExportProgressState.Failed(err.message ?: "Export failed")
                }
            )
        }
    }

    fun enqueueBackgroundExport(context: Context, config: ExportConfig) {
        val proj = _project.value ?: return
        viewModelScope.launch {
            projectRepository.saveProject(proj.copy(exportConfig = config, isDraft = false))
            val work = OneTimeWorkRequestBuilder<ExportWorker>()
                .setInputData(Data.Builder().putString(ExportWorker.KEY_PROJECT_ID, proj.id).build())
                .build()
            WorkManager.getInstance(context).enqueue(work)
            showToastMessage("Queued background export via WorkManager")
        }
    }

    fun cancelExport() {
        exportEngine.cancelExport()
        _exportState.value = ExportProgressState.Idle
    }

    fun resetExportState() {
        _exportState.value = ExportProgressState.Idle
    }

    override fun onCleared() {
        super.onCleared()
        playbackJob?.cancel()
        if (_isRecordingVoice.value) audioToolsEngine.stopVoiceRecording()
    }

    class Factory(
        private val projectId: String,
        private val projectRepository: ProjectRepository,
        private val preferencesRepository: AppPreferencesRepository,
        private val mediaProbeAndCache: MediaProbeAndCache,
        private val audioToolsEngine: AudioToolsEngine,
        private val exportEngine: VideoExportEngine
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return EditorViewModel(
                projectId,
                projectRepository,
                preferencesRepository,
                mediaProbeAndCache,
                audioToolsEngine,
                exportEngine
            ) as T
        }
    }
}

fun formatTimeMs(ms: Long): String {
    val clamped = ms.coerceAtLeast(0L)
    val totalSec = clamped / 1000L
    val min = totalSec / 60L
    val sec = totalSec % 60L
    return "%02d:%02d".format(min, sec)
}
