package com.example.ui.editor

import android.Manifest
import android.content.ContentValues
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.net.Uri
import android.os.Build
import android.os.Environment
import android.provider.MediaStore
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.media3.common.util.UnstableApi
import com.example.data.models.ClipType
import com.example.data.models.KeyframeProperty
import com.example.media.decoder.SrtParser
import com.example.ui.components.RenameProjectDialog
import com.example.ui.editor.components.AddFloatingMenuPopup
import com.example.ui.editor.components.AudioStudioPanel
import com.example.ui.editor.components.ChromaAndMaskPanel
import com.example.data.models.ShapeType
import com.example.ui.editor.components.ChooseSolidColorDialog
import com.example.ui.editor.components.ClipStudioToolsPanel
import com.example.ui.editor.components.ColorAndEffectsPanel
import com.example.ui.editor.components.CompositionSettingsDialog
import com.example.ui.editor.components.ContextualClipBottomToolbar
import com.example.ui.editor.components.CustomizeQuickToolsDialog
import com.example.ui.editor.components.EditorBottomToolbar
import com.example.ui.editor.components.EditorTopBar
import com.example.ui.editor.components.EditorTransportBar
import com.example.ui.editor.components.ExportProjectDialog
import com.example.ui.editor.components.KeyframeCurveGraphPanel
import com.example.ui.editor.components.MultitrackTimelineView
import com.example.ui.editor.components.PreviewCanvasViewport
import com.example.ui.editor.components.ProjectAssetsDialog
import com.example.ui.editor.components.ProjectTimelineTabStrip
import com.example.ui.editor.components.QuickAddLayerBottomToolbar
import com.example.ui.editor.components.SelectedClipFloatingControls
import com.example.ui.editor.components.ShapeColorPickerDialog
import com.example.ui.editor.components.ShapePickerDialog
import com.example.ui.editor.components.SpeedAndTransitionsPanel
import com.example.ui.editor.components.TextAndSubtitlePanel
import com.example.ui.editor.components.TrackCreatorDialog
import com.example.ui.editor.components.TransformEditorPanel
import com.example.ui.theme.EditorCardBg
import com.example.ui.theme.EditorVoidBlack
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.OrangeShape
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlinx.coroutines.launch
import java.io.File

@OptIn(UnstableApi::class)
@Composable
fun EditorScreen(
    viewModel: EditorViewModel,
    onNavigateBack: () -> Unit,
    onNavigateAppSettings: () -> Unit
) {
    val context = LocalContext.current
    val haptics = LocalHapticFeedback.current
    val scope = rememberCoroutineScope()

    val projectState by viewModel.project.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()
    val playheadMs by viewModel.playheadMs.collectAsStateWithLifecycle()
    val isPlaying by viewModel.isPlaying.collectAsStateWithLifecycle()
    val isFullscreen by viewModel.isFullscreen.collectAsStateWithLifecycle()
    val selectedTrackId by viewModel.selectedTrackId.collectAsStateWithLifecycle()
    val selectedClipId by viewModel.selectedClipId.collectAsStateWithLifecycle()
    val zoomPxPerSec by viewModel.timelineZoomPxPerSec.collectAsStateWithLifecycle()
    val isTimelineLocked by viewModel.isTimelineLocked.collectAsStateWithLifecycle()
    val isTrackPanelCollapsed by viewModel.isTrackPanelCollapsed.collectAsStateWithLifecycle()
    val isInlineCurveGraphMode by viewModel.isInlineCurveGraphMode.collectAsStateWithLifecycle()
    val showGrid by viewModel.showGrid.collectAsStateWithLifecycle()
    val showTransformGizmo by viewModel.showTransformGizmo.collectAsStateWithLifecycle()
    val bottomMode by viewModel.bottomMode.collectAsStateWithLifecycle()
    val transformTab by viewModel.transformTab.collectAsStateWithLifecycle()
    val mTool by viewModel.mTransformTool.collectAsStateWithLifecycle()
    val activeAxis by viewModel.activeAxis.collectAsStateWithLifecycle()
    val selectedRow by viewModel.selectedTransformRow.collectAsStateWithLifecycle()
    val activeKfProp by viewModel.activeKeyframeProperty.collectAsStateWithLifecycle()
    val isClipToolbarActive by viewModel.isClipToolbarActive.collectAsStateWithLifecycle()
    val speedSubTab by viewModel.speedSubTab.collectAsStateWithLifecycle()
    val clipToolTab by viewModel.clipToolTab.collectAsStateWithLifecycle()
    val keyframeSubMode by viewModel.keyframeSubMode.collectAsStateWithLifecycle()
    val favoriteEasings by viewModel.favoriteEasings.collectAsStateWithLifecycle()
    val bakeProgressPct by viewModel.bakeProgressPct.collectAsStateWithLifecycle()
    val isBakingSpeed by viewModel.isBakingSpeed.collectAsStateWithLifecycle()
    val isQuickAddBarOpen by viewModel.isQuickAddBarOpen.collectAsStateWithLifecycle()
    val savedColors by viewModel.savedColors.collectAsStateWithLifecycle()
    val canUndo by viewModel.canUndo.collectAsStateWithLifecycle()
    val canRedo by viewModel.canRedo.collectAsStateWithLifecycle()
    val statusBanner by viewModel.statusBanner.collectAsStateWithLifecycle()
    val isRecordingVoice by viewModel.isRecordingVoice.collectAsStateWithLifecycle()
    val exportState by viewModel.exportState.collectAsStateWithLifecycle()

    var showAddMenu by remember { mutableStateOf(false) }
    var showRenameDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showAssetsDialog by remember { mutableStateOf(false) }
    var showCompositionDialog by remember { mutableStateOf(false) }
    var showQuickToolsDialog by remember { mutableStateOf(false) }
    var showShapePicker by remember { mutableStateOf(false) }
    var showChooseSolidColor by remember { mutableStateOf(false) }
    var showShapeColorPickerForCreate by remember { mutableStateOf(false) }
    var showShapeColorPickerForEdit by remember { mutableStateOf(false) }
    var showTrackCreator by remember { mutableStateOf(false) }
    var showQualityDropdown by remember { mutableStateOf(false) }
    var pendingPermissionRationale by remember { mutableStateOf<String?>(null) }
    var pendingCameraUri by remember { mutableStateOf<Uri?>(null) }

    val project = projectState
    if (project == null) {
        Box(modifier = Modifier.fillMaxSize().background(EditorVoidBlack), contentAlignment = Alignment.Center) {
            CircularProgressIndicator(color = ElectricBlue)
        }
        return
    }

    val selectedClip = remember(project, selectedClipId) {
        viewModel.getSelectedClip()
    }
    val hasMarkerAtPlayhead = remember(project.markers, playheadMs) {
        project.markers.any { kotlin.math.abs(it.timeMs - playheadMs) < 250L }
    }

    // Back handler inside secondary editor modes returns to timeline cleanly
    BackHandler(enabled = bottomMode != EditorBottomMode.TIMELINE || isFullscreen || isInlineCurveGraphMode || isClipToolbarActive || isQuickAddBarOpen) {
        when {
            isFullscreen -> viewModel.toggleFullscreen()
            bottomMode == EditorBottomMode.KEYFRAME_GRAPH -> viewModel.setBottomMode(EditorBottomMode.TRANSFORM)
            bottomMode != EditorBottomMode.TIMELINE -> viewModel.setBottomMode(EditorBottomMode.TIMELINE)
            isInlineCurveGraphMode -> viewModel.toggleInlineCurveGraphMode()
            isQuickAddBarOpen -> viewModel.setQuickAddBarOpen(false)
            isClipToolbarActive -> viewModel.deselectClipFocus()
        }
    }

    // Photo & Video Picker (zero-permission Android Photo Picker)
    val mediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(10)
    ) { uris ->
        if (uris.isNotEmpty()) {
            viewModel.addMediaClips(uris) { u ->
                context.contentResolver.getType(u)?.startsWith("image/") == true
            }
        }
    }

    val replaceMediaPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            val isImage = context.contentResolver.getType(uri)?.startsWith("image/") == true
            viewModel.replaceSelectedClip(uri, isImage)
        }
    }

    val audioPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let { viewModel.addImportedAudio(it) }
    }

    val srtImportPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        uri?.let {
            val content = context.contentResolver.openInputStream(it)?.bufferedReader()?.use { r -> r.readText() }
            if (!content.isNullOrBlank()) {
                val cues = SrtParser.parse(content)
                viewModel.importSrtCues(cues)
            }
        }
    }

    val srtExportSaver = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/x-subrip")
    ) { uri ->
        if (uri != null) {
            val cues = project.tracks.flatMap { it.clips }.flatMap { it.srtCues }.ifEmpty {
                project.tracks.flatMap { it.clips }.mapNotNull { c ->
                    c.textStyle?.let { ts ->
                        com.example.data.models.SubtitleCue(1, c.startTimeMs, c.endTimeMs, ts.text)
                    }
                }
            }
            val srtText = SrtParser.serialize(cues)
            context.contentResolver.openOutputStream(uri)?.bufferedWriter()?.use { it.write(srtText) }
            viewModel.showToastMessage("Exported SRT subtitle file")
        }
    }

    val cameraCaptureLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CaptureVideo()
    ) { success ->
        val uri = pendingCameraUri
        if (success && uri != null) {
            viewModel.addMediaClips(listOf(uri)) { false }
        }
        pendingCameraUri = null
    }

    val cameraPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            val dir = File(context.cacheDir, "camera").apply { mkdirs() }
            val file = File(dir, "cam_${System.currentTimeMillis()}.mp4")
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            pendingCameraUri = uri
            cameraCaptureLauncher.launch(uri)
        } else {
            viewModel.showToastMessage("Camera permission denied")
        }
    }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            viewModel.toggleVoiceRecording()
        } else {
            viewModel.showToastMessage("Microphone permission denied")
        }
    }

    fun launchCameraWithPermission() {
        val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) {
            val dir = File(context.cacheDir, "camera").apply { mkdirs() }
            val file = File(dir, "cam_${System.currentTimeMillis()}.mp4")
            val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
            pendingCameraUri = uri
            cameraCaptureLauncher.launch(uri)
        } else {
            pendingPermissionRationale = "CAMERA"
        }
    }

    fun launchMicWithPermission() {
        val hasPerm = ContextCompat.checkSelfPermission(context, Manifest.permission.RECORD_AUDIO) == PackageManager.PERMISSION_GRANTED
        if (hasPerm) viewModel.toggleVoiceRecording() else pendingPermissionRationale = "MIC"
    }

    Box(modifier = Modifier.fillMaxSize().background(EditorVoidBlack)) {
        Column(modifier = Modifier.fillMaxSize()) {
            // 1. Top Bar
            Box {
                EditorTopBar(
                    projectName = project.name,
                    previewQuality = settings.previewQuality,
                    isMaterialMode = bottomMode == EditorBottomMode.TRANSFORM ||
                        bottomMode == EditorBottomMode.KEYFRAME_GRAPH ||
                        bottomMode == EditorBottomMode.TRANSITIONS_AND_SPEED ||
                        bottomMode == EditorBottomMode.CLIP_STUDIO_TOOLS,
                    canUndo = canUndo,
                    canRedo = canRedo,
                    onBack = onNavigateBack,
                    onRenameClick = { showRenameDialog = true },
                    onUndo = viewModel::undo,
                    onRedo = viewModel::redo,
                    onQualityClick = { showQualityDropdown = true },
                    onExportClick = {
                        viewModel.resetExportState()
                        showExportDialog = true
                    },
                    onMenuProjectAssets = { showAssetsDialog = true },
                    onMenuComposition = { showCompositionDialog = true },
                    onMenuPreview = { showQualityDropdown = true },
                    onMenuSwitchTrackView = { viewModel.setBottomMode(EditorBottomMode.TIMELINE) },
                    onMenuCustomizeQuickTools = { showQuickToolsDialog = true },
                    onMenuAppSettings = onNavigateAppSettings
                )
                DropdownMenu(
                    expanded = showQualityDropdown,
                    onDismissRequest = { showQualityDropdown = false },
                    containerColor = EditorCardBg
                ) {
                    listOf("360p", "540p", "720p").forEach { q ->
                        DropdownMenuItem(
                            text = { Text("Preview Proxy: $q", color = TextPrimary) },
                            onClick = {
                                viewModel.updatePreviewQuality(q)
                                showQualityDropdown = false
                            }
                        )
                    }
                }
            }

            // 2. Real-Time Preview Viewport
            PreviewCanvasViewport(
                project = project,
                playheadMs = playheadMs,
                isPlaying = isPlaying,
                isFullscreen = isFullscreen,
                showGrid = showGrid,
                showTransformGizmo = showTransformGizmo,
                bottomMode = bottomMode,
                selectedClip = selectedClip,
                previewQuality = settings.previewQuality,
                mediaProbeAndCache = viewModel.mediaProbeAndCache,
                onSnapshot = {
                    scope.launch {
                        val activeUri = selectedClip?.sourceUri
                        if (activeUri != null) {
                            val bmp = if (selectedClip.type == ClipType.IMAGE) {
                                viewModel.mediaProbeAndCache.getImageThumbnail(activeUri, 1080)
                            } else {
                                viewModel.mediaProbeAndCache.getVideoThumbnail(activeUri, playheadMs * 1000L, 1080)
                            }
                            if (bmp != null) {
                                val vals = ContentValues().apply {
                                    put(MediaStore.Images.Media.DISPLAY_NAME, "AfterMotion_${System.currentTimeMillis()}.jpg")
                                    put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg")
                                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                                        put(MediaStore.Images.Media.RELATIVE_PATH, "${Environment.DIRECTORY_PICTURES}/AfterMotion")
                                    }
                                }
                                context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, vals)?.let { outUri ->
                                    context.contentResolver.openOutputStream(outUri)?.use { out ->
                                        bmp.compress(Bitmap.CompressFormat.JPEG, 92, out)
                                    }
                                }
                                viewModel.showToastMessage("Saved snapshot to Gallery")
                            }
                        } else {
                            viewModel.showToastMessage("Snapshot captured")
                        }
                    }
                },
                onToggleGrid = viewModel::toggleGrid,
                onOpenCrop = {
                    viewModel.setTransformTab(TransformSubTab.CROP)
                    viewModel.setBottomMode(EditorBottomMode.TRANSFORM)
                },
                onOpenTransform = { viewModel.setBottomMode(EditorBottomMode.TRANSFORM) },
                onResetTransform = viewModel::resetTransform,
                onToggleFullscreen = viewModel::toggleFullscreen,
                onDragLayerDelta = { dx, dy ->
                    val cur = selectedClip?.transform ?: return@PreviewCanvasViewport
                    viewModel.updateTransformValue(KeyframeProperty.POSITION_X, cur.positionX + dx * 1.6f)
                    viewModel.updateTransformValue(KeyframeProperty.POSITION_Y, cur.positionY + dy * 1.6f)
                },
                modifier = Modifier.weight(if (isFullscreen) 1f else 0.44f)
            )

            if (!isFullscreen) {
                // 3. Transport & Quick-Action Bar
                EditorTransportBar(
                    isPlaying = isPlaying,
                    isTimelineLocked = isTimelineLocked,
                    hasMarkerAtPlayhead = hasMarkerAtPlayhead,
                    onSplit = {
                        if (settings.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        viewModel.splitSelectedClipAtPlayhead()
                    },
                    onToggleMarker = viewModel::toggleMarkerAtPlayhead,
                    onSelectAllOrDeselect = {
                        val first = project.tracks.firstOrNull { it.clips.isNotEmpty() }
                        first?.clips?.firstOrNull()?.let { viewModel.selectClip(first.id, it.id) }
                        viewModel.showToastMessage("Active layer focused")
                    },
                    onStepPrev = { viewModel.stepFrame(-1) },
                    onPlayPause = viewModel::togglePlayPause,
                    onStepNext = { viewModel.stepFrame(1) },
                    onToggleTimelineLock = viewModel::toggleTimelineLock,
                    onZoomOut = { viewModel.adjustZoom(0.8f) },
                    onZoomIn = { viewModel.adjustZoom(1.25f) }
                )

                // 4. Project Tab Strip
                ProjectTimelineTabStrip(
                    projectName = project.name,
                    playheadMs = playheadMs,
                    durationMs = project.durationMs
                )

                // 5. Dynamic Bottom Workspace (Timeline, Transform, Curve Graph, Color/FX, Text/SRT, Audio, Chroma/Mask, Speed/Transitions)
                Box(modifier = Modifier.weight(0.46f).fillMaxWidth()) {
                    when (bottomMode) {
                        EditorBottomMode.TIMELINE -> {
                            Box(modifier = Modifier.fillMaxSize()) {
                                MultitrackTimelineView(
                                    project = project,
                                    playheadMs = playheadMs,
                                    selectedTrackId = selectedTrackId,
                                    selectedClipId = selectedClipId,
                                    zoomPxPerSec = zoomPxPerSec,
                                    isTimelineLocked = isTimelineLocked,
                                    mediaProbeAndCache = viewModel.mediaProbeAndCache,
                                    onSeek = viewModel::seekTo,
                                    onSelectClip = viewModel::selectClip,
                                    onMoveClip = viewModel::moveClipStart,
                                    onTrimClipEnd = viewModel::trimClipEnd,
                                    onToggleVisibility = viewModel::toggleTrackVisibility,
                                    onToggleMute = viewModel::toggleTrackMute,
                                    onToggleLock = viewModel::toggleTrackLock,
                                    onToggleExpand = viewModel::toggleTrackExpand,
                                    onSelectTrackCategory = viewModel::setTrackExpandedCategory,
                                    onOpenColorGrading = { viewModel.setBottomMode(EditorBottomMode.COLOR_AND_FX) },
                                    onOpenTransform = { viewModel.setBottomMode(EditorBottomMode.TRANSFORM) },
                                    onOpenEffects = { viewModel.setBottomMode(EditorBottomMode.COLOR_AND_FX) },
                                    onReorderTrack = viewModel::reorderSelectedTrackUp,
                                    onOpenAddMedia = {
                                        viewModel.setQuickAddBarOpen(!isQuickAddBarOpen)
                                    },
                                    onOpenKeyframeGraph = viewModel::openKeyframeGraphFor,
                                    isQuickAddOpen = isQuickAddBarOpen,
                                    onOpenTransformRow = { rowKey ->
                                        viewModel.selectTransformRow(rowKey)
                                        viewModel.setBottomMode(EditorBottomMode.TRANSFORM)
                                    },
                                    selectedClip = selectedClip,
                                    isTrackPanelCollapsed = isTrackPanelCollapsed,
                                    onToggleTrackPanelCollapsed = viewModel::toggleTrackPanelCollapsed,
                                    isInlineCurveGraphMode = isInlineCurveGraphMode,
                                    onToggleInlineCurveGraphMode = viewModel::toggleInlineCurveGraphMode,
                                    activeCurveProperty = activeKfProp,
                                    onSelectInlineCurveProperty = viewModel::selectInlineCurveProperty,
                                    onToggleKeyframeAtPlayhead = { prop ->
                                        if (settings.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                        viewModel.toggleKeyframeAtPlayhead(prop)
                                    },
                                    onJumpAdjacentKeyframe = viewModel::jumpToAdjacentKeyframe,
                                    onUpdateKeyframeNode = viewModel::updateKeyframeNode,
                                    modifier = Modifier.fillMaxSize()
                                )

                                if (isClipToolbarActive && selectedClip != null && !showAddMenu && !isQuickAddBarOpen && !isInlineCurveGraphMode) {
                                    SelectedClipFloatingControls(
                                        onJumpStart = viewModel::jumpToClipStart,
                                        onTrimLeft = viewModel::trimClipLeftToPlayhead,
                                        onSplit = {
                                            if (settings.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                            viewModel.splitSelectedClipAtPlayhead()
                                        },
                                        onTrimRight = viewModel::trimClipRightToPlayhead,
                                        onJumpEnd = viewModel::jumpToClipEnd,
                                        onDuplicate = viewModel::duplicateSelectedClip,
                                        onDelete = viewModel::deleteSelectedClip,
                                        modifier = Modifier
                                            .align(Alignment.BottomCenter)
                                            .padding(bottom = 10.dp)
                                    )
                                } else if (!isInlineCurveGraphMode && !showAddMenu && !isQuickAddBarOpen) {
                                    // Floating orange half-pill Quick Camera button docked on bottom-right edge (18-19-26..18-20-15)
                                    Box(
                                        modifier = Modifier
                                            .align(Alignment.BottomEnd)
                                            .padding(bottom = 14.dp)
                                            .size(width = 38.dp, height = 42.dp)
                                            .clip(RoundedCornerShape(topStart = 21.dp, bottomStart = 21.dp))
                                            .background(OrangeShape)
                                            .clickable { launchCameraWithPermission() }
                                            .testTag("timeline_floating_camera_btn"),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Default.Videocam,
                                            contentDescription = "Quick Camera",
                                            tint = Color(0xFFD1D5DB),
                                            modifier = Modifier.size(20.dp)
                                        )
                                    }
                                }
                            }
                        }
                        EditorBottomMode.TRANSFORM -> {
                            TransformEditorPanel(
                                clip = selectedClip,
                                playheadMs = playheadMs,
                                activeTab = transformTab,
                                mTool = mTool,
                                activeAxis = activeAxis,
                                selectedRow = selectedRow,
                                activeKeyframeProp = activeKfProp,
                                onBack = { viewModel.setBottomMode(EditorBottomMode.TIMELINE) },
                                onSelectTab = viewModel::setTransformTab,
                                onSelectMTool = viewModel::setMTransformTool,
                                onSelectAxis = viewModel::setActiveAxis,
                                onSelectRow = viewModel::selectTransformRow,
                                onUpdatePropValue = { prop, v -> viewModel.updateTransformValue(prop, v) },
                                onToggleScaleLock = viewModel::toggleScaleLock,
                                onResetTransform = viewModel::resetTransform,
                                onToggleKeyframe = { prop ->
                                    if (settings.hapticsEnabled) haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                                    viewModel.toggleKeyframeAtPlayhead(prop)
                                },
                                onPrevKeyframe = { viewModel.jumpToAdjacentKeyframe(it, next = false) },
                                onNextKeyframe = { viewModel.jumpToAdjacentKeyframe(it, next = true) },
                                onOpenCurveGraph = viewModel::openKeyframeGraphFor,
                                onUpdateCrop = viewModel::updateCrop,
                                onToggleFlipH = {
                                    selectedClip?.let {
                                        viewModel.updateSelectedClip { c ->
                                            c.copy(transform = c.transform.copy(flipHorizontal = !c.transform.flipHorizontal))
                                        }
                                    }
                                },
                                onToggleFlipV = {
                                    selectedClip?.let {
                                        viewModel.updateSelectedClip { c ->
                                            c.copy(transform = c.transform.copy(flipVertical = !c.transform.flipVertical))
                                        }
                                    }
                                },
                                onApplyPreset = viewModel::applyTransformPreset,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        EditorBottomMode.KEYFRAME_GRAPH -> {
                            KeyframeCurveGraphPanel(
                                clip = selectedClip,
                                playheadMs = playheadMs,
                                property = activeKfProp,
                                subMode = keyframeSubMode,
                                favoriteEasings = favoriteEasings,
                                onChangeSubMode = viewModel::setKeyframeSubMode,
                                onBack = { viewModel.setBottomMode(EditorBottomMode.TRANSFORM) },
                                onSelectProperty = viewModel::openKeyframeGraphFor,
                                onAddOrToggleKeyframe = viewModel::toggleKeyframeAtPlayhead,
                                onUpdateKeyframeNode = viewModel::updateKeyframeNode,
                                onApplyEasingCurve = viewModel::applyEasingCurveToProperty,
                                onToggleFavoriteEasing = viewModel::toggleFavoriteEasing,
                                onSeek = viewModel::seekTo,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        EditorBottomMode.COLOR_AND_FX -> {
                            ColorAndEffectsPanel(
                                clip = selectedClip,
                                onBack = { viewModel.setBottomMode(EditorBottomMode.TIMELINE) },
                                onUpdateColor = viewModel::updateColorGrading,
                                onUpdateEffects = viewModel::updateEffects,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        EditorBottomMode.CHROMA_AND_MASK -> {
                            ChromaAndMaskPanel(
                                clip = selectedClip,
                                onBack = { viewModel.setBottomMode(EditorBottomMode.TIMELINE) },
                                onUpdateChroma = viewModel::updateChromaKey,
                                onUpdateMask = viewModel::updateMask,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        EditorBottomMode.TEXT_AND_SRT -> {
                            TextAndSubtitlePanel(
                                clip = selectedClip,
                                onBack = { viewModel.setBottomMode(EditorBottomMode.TIMELINE) },
                                onAddTextLayer = viewModel::addTextLayer,
                                onUpdateTextStyle = viewModel::updateTextStyle,
                                onImportSrtClick = { srtImportPicker.launch(arrayOf("*/*")) },
                                onExportSrtClick = { srtExportSaver.launch("${project.name}.srt") },
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        EditorBottomMode.AUDIO -> {
                            AudioStudioPanel(
                                clip = selectedClip,
                                isRecordingVoice = isRecordingVoice,
                                onBack = { viewModel.setBottomMode(EditorBottomMode.TIMELINE) },
                                onImportAudioClick = { audioPicker.launch(arrayOf("audio/*")) },
                                onAddBuiltInAudio = viewModel::addBuiltInAudio,
                                onToggleVoiceRecord = { launchMicWithPermission() },
                                onExtractVideoAudio = viewModel::extractAudioFromSelectedVideo,
                                onUpdateAudioConfig = viewModel::updateAudioConfig,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        EditorBottomMode.TRANSITIONS_AND_SPEED -> {
                            SpeedAndTransitionsPanel(
                                clip = selectedClip,
                                activeTab = speedSubTab,
                                bakeProgressPct = bakeProgressPct,
                                isBaking = isBakingSpeed,
                                onSelectTab = viewModel::setSpeedSubTab,
                                onBack = { viewModel.setBottomMode(EditorBottomMode.TIMELINE) },
                                onUpdateSpeed = viewModel::updateClipSpeed,
                                onUpdateTimeRemap = viewModel::updateTimeRemapOffset,
                                onToggleReverse = viewModel::toggleClipReverse,
                                onUpdateSlowMo = viewModel::updateSlowMoMode,
                                onApplySpeedRamp = viewModel::applySpeedRampPreset,
                                onBakeSpeedRamp = viewModel::bakeSpeedRamp,
                                onClearSpeedRamp = viewModel::clearSpeedRamp,
                                onUpdateMotionBlur = viewModel::updateSpeedMotionBlur,
                                onOpenCurveGraph = viewModel::openKeyframeGraphFor,
                                onUpdateTransitionIn = viewModel::updateTransitionIn,
                                onUpdateTransitionOut = viewModel::updateTransitionOut,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                        EditorBottomMode.CLIP_STUDIO_TOOLS -> {
                            ClipStudioToolsPanel(
                                clip = selectedClip,
                                project = project,
                                activeTab = clipToolTab,
                                onSelectTab = viewModel::setClipToolTab,
                                onBack = { viewModel.setBottomMode(EditorBottomMode.TIMELINE) },
                                onUpdateBlendMode = viewModel::updateClipBlendMode,
                                onUpdatePuppetPin = viewModel::updatePuppetPin,
                                onToggleTracker = viewModel::toggleMotionTracker,
                                onLinkToNull = viewModel::linkToNullLayer,
                                onApplyPlugin = viewModel::applyPluginPreset,
                                onApplyAiAgent = viewModel::applyAiAutoEnhance,
                                modifier = Modifier.fillMaxSize()
                            )
                        }
                    }
                }

                // 6. Bottom Editor Toolbar (Quick-Add strip via [+], Contextual Selected-Clip strip, or Default Add strip)
                if (bottomMode == EditorBottomMode.TIMELINE) {
                    when {
                        isQuickAddBarOpen -> {
                            QuickAddLayerBottomToolbar(
                                onBack = { viewModel.setQuickAddBarOpen(false) },
                                onMedia = {
                                    viewModel.setQuickAddBarOpen(false)
                                    mediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                                },
                                onAudio = {
                                    viewModel.setQuickAddBarOpen(false)
                                    viewModel.setBottomMode(EditorBottomMode.AUDIO)
                                },
                                onSolid = {
                                    viewModel.setQuickAddBarOpen(false)
                                    showChooseSolidColor = true
                                },
                                onAdjustment = {
                                    viewModel.setQuickAddBarOpen(false)
                                    viewModel.addControlLayer(ClipType.ADJUSTMENT)
                                },
                                onNull = {
                                    viewModel.setQuickAddBarOpen(false)
                                    viewModel.addControlLayer(ClipType.NULL_OBJECT)
                                }
                            )
                        }
                        isClipToolbarActive && selectedClip != null -> {
                            ContextualClipBottomToolbar(
                                isShapeClip = selectedClip.type == ClipType.SHAPE,
                                onDeselectClip = viewModel::deselectClipFocus,
                                onToolSelected = { tool ->
                                    when (tool) {
                                        "Edit" -> viewModel.splitSelectedClipAtPlayhead()
                                        "Transform" -> viewModel.setBottomMode(EditorBottomMode.TRANSFORM)
                                        "Speed" -> {
                                            viewModel.setSpeedSubTab(SpeedSubTab.STANDARD)
                                            viewModel.setBottomMode(EditorBottomMode.TRANSITIONS_AND_SPEED)
                                        }
                                        "Shape" -> showShapeColorPickerForEdit = true
                                        "Transition" -> {
                                            viewModel.setSpeedSubTab(SpeedSubTab.TRANSITIONS)
                                            viewModel.setBottomMode(EditorBottomMode.TRANSITIONS_AND_SPEED)
                                        }
                                        "Effects", "Filter" -> viewModel.setBottomMode(EditorBottomMode.COLOR_AND_FX)
                                        "Blend" -> viewModel.setClipToolTab(ClipToolSubTab.BLEND)
                                        "Puppet" -> viewModel.setClipToolTab(ClipToolSubTab.PUPPET)
                                        "Tracker" -> viewModel.setClipToolTab(ClipToolSubTab.TRACKER)
                                        "Null" -> viewModel.setClipToolTab(ClipToolSubTab.NULL_LINK)
                                        "Markers" -> viewModel.toggleMarkerAtPlayhead()
                                        "Proxy" -> viewModel.toggleClipProxy()
                                        "Plugin" -> viewModel.setClipToolTab(ClipToolSubTab.PLUGIN)
                                        "AI Agent" -> viewModel.setClipToolTab(ClipToolSubTab.AI_AGENT)
                                        "Nest" -> viewModel.nestSelectedClip()
                                        "Replace" -> replaceMediaPicker.launch(
                                            PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                                        )
                                        "Delete" -> viewModel.deleteSelectedClip()
                                    }
                                }
                            )
                        }
                        else -> {
                            EditorBottomToolbar(
                                quickTools = settings.quickTools,
                                onToolSelected = { tool ->
                                    when (tool) {
                                        "Add" -> showAddMenu = !showAddMenu
                                        "3D +" -> viewModel.setBottomMode(EditorBottomMode.TRANSFORM)
                                        "3D Mesh" -> viewModel.addControlLayer(ClipType.THREE_D_MESH)
                                        "Text", "SRT" -> {
                                            if (selectedClip?.textStyle == null) viewModel.addTextLayer()
                                            else viewModel.setBottomMode(EditorBottomMode.TEXT_AND_SRT)
                                        }
                                        "Shape" -> showShapePicker = true
                                        "Camera" -> launchCameraWithPermission()
                                        "Marker" -> viewModel.toggleMarkerAtPlayhead()
                                        "Color", "FX" -> viewModel.setBottomMode(EditorBottomMode.COLOR_AND_FX)
                                        "Audio" -> viewModel.setBottomMode(EditorBottomMode.AUDIO)
                                        "Chroma" -> viewModel.setBottomMode(EditorBottomMode.CHROMA_AND_MASK)
                                        "Speed" -> {
                                            viewModel.setSpeedSubTab(SpeedSubTab.STANDARD)
                                            viewModel.setBottomMode(EditorBottomMode.TRANSITIONS_AND_SPEED)
                                        }
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }

        // Floating Add Menu Popup with Cascading Submenus (Shapes >, Control >, Track >)
        if (showAddMenu) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .clickable { showAddMenu = false }
            ) {
                AddFloatingMenuPopup(
                    onMedia = {
                        mediaPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                    },
                    onAudio = { viewModel.setBottomMode(EditorBottomMode.AUDIO) },
                    onText = { viewModel.addTextLayer() },
                    onSelectShape = { st -> viewModel.addShapeLayer(st) },
                    onOpenSolidColor = { showChooseSolidColor = true },
                    onControlLayer = viewModel::addControlLayer,
                    onAddTrackAbove = { viewModel.addTrackRelative(above = true) },
                    onAddTrackBelow = { viewModel.addTrackRelative(above = false) },
                    onDismiss = { showAddMenu = false },
                    modifier = Modifier
                        .align(Alignment.BottomStart)
                        .padding(start = 10.dp, bottom = 72.dp)
                )
            }
        }

        // Status Feedback Pill
        AnimatedVisibility(
            visible = statusBanner != null,
            modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 86.dp)
        ) {
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xEE181C26))
                    .padding(horizontal = 18.dp, vertical = 10.dp)
            ) {
                Text(statusBanner.orEmpty(), color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Medium)
            }
        }
    }

    // Dialogs
    if (showRenameDialog) {
        RenameProjectDialog(
            currentName = project.name,
            onDismiss = { showRenameDialog = false },
            onConfirm = { viewModel.renameProject(it); showRenameDialog = false }
        )
    }

    if (showExportDialog) {
        ExportProjectDialog(
            initialConfig = project.exportConfig,
            exportState = exportState,
            onDismiss = {
                viewModel.resetExportState()
                showExportDialog = false
            },
            onStartExport = viewModel::startForegroundExport,
            onEnqueueBackgroundExport = { cfg -> viewModel.enqueueBackgroundExport(context, cfg) },
            onCancelExport = viewModel::cancelExport
        )
    }

    if (showAssetsDialog) {
        ProjectAssetsDialog(
            project = project,
            onSelectClip = viewModel::selectClip,
            onDismiss = { showAssetsDialog = false }
        )
    }

    if (showCompositionDialog) {
        CompositionSettingsDialog(
            project = project,
            onSave = viewModel::updateCompositionSettings,
            onDismiss = { showCompositionDialog = false }
        )
    }

    if (showShapePicker) {
        ShapePickerDialog(
            onSelectShape = { st -> viewModel.addShapeLayer(st) },
            onSelectSolidColorFlow = { showChooseSolidColor = true },
            onDismiss = { showShapePicker = false }
        )
    }

    if (showChooseSolidColor) {
        ChooseSolidColorDialog(
            onSelectColor = { hex -> viewModel.addShapeLayer(ShapeType.SOLID, hex) },
            onOpenCustomPicker = { showShapeColorPickerForCreate = true },
            onDismiss = { showChooseSolidColor = false }
        )
    }

    if (showShapeColorPickerForCreate) {
        ShapeColorPickerDialog(
            initialColorHex = 0xFF2196F3L,
            savedColors = savedColors,
            onAddSavedColor = viewModel::addSavedColor,
            onApplyColor = { hex -> viewModel.addShapeLayer(ShapeType.SOLID, hex) },
            onDismiss = { showShapeColorPickerForCreate = false }
        )
    }

    if (showShapeColorPickerForEdit) {
        ShapeColorPickerDialog(
            initialColorHex = selectedClip?.shapeStyle?.fillColorHex ?: 0xFF2196F3L,
            savedColors = savedColors,
            onAddSavedColor = viewModel::addSavedColor,
            onApplyColor = viewModel::updateSelectedShapeColor,
            onDismiss = { showShapeColorPickerForEdit = false }
        )
    }

    if (showTrackCreator) {
        TrackCreatorDialog(
            onSelectTrackType = viewModel::addTrack,
            onDismiss = { showTrackCreator = false }
        )
    }

    if (showQuickToolsDialog) {
        CustomizeQuickToolsDialog(
            currentTools = settings.quickTools,
            onSave = viewModel::updateQuickTools,
            onDismiss = { showQuickToolsDialog = false }
        )
    }

    pendingPermissionRationale?.let { permType ->
        AlertDialog(
            onDismissRequest = { pendingPermissionRationale = null },
            containerColor = EditorCardBg,
            title = {
                Text(
                    text = if (permType == "CAMERA") "Camera Permission Needed" else "Microphone Permission Needed",
                    color = TextPrimary,
                    fontWeight = FontWeight.Bold
                )
            },
            text = {
                Text(
                    text = if (permType == "CAMERA") {
                        "After Motion uses the camera only when you choose to record a new video clip into your timeline."
                    } else {
                        "After Motion uses the microphone only when you record voiceover narration onto an audio track."
                    },
                    color = TextSecondary
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        pendingPermissionRationale = null
                        if (permType == "CAMERA") cameraPermissionLauncher.launch(Manifest.permission.CAMERA)
                        else micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                ) {
                    Text("Allow", color = Color.White)
                }
            },
            dismissButton = {
                TextButton(onClick = { pendingPermissionRationale = null }) {
                    Text("Not Now", color = TextSecondary)
                }
            }
        )
    }
}
