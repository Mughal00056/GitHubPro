package com.example.ui.editor.components

import android.graphics.Bitmap
import android.net.Uri
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.Redo
import androidx.compose.material.icons.automirrored.filled.Undo
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Crop
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Fullscreen
import androidx.compose.material.icons.filled.FullscreenExit
import androidx.compose.material.icons.filled.GridOn
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.ColorMatrix
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.media3.common.MediaItem
import androidx.media3.common.Player
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.PlayerView
import com.example.data.models.ClipType
import com.example.data.models.LutPreset
import com.example.data.models.MaskType
import com.example.data.models.ShapeType
import com.example.data.models.TextAlignmentMode
import com.example.data.models.TextAnimationType
import com.example.data.models.TimelineClip
import com.example.data.models.TrackType
import com.example.data.models.VideoProject
import com.example.editor.keyframes.KeyframeEvaluator
import com.example.media.decoder.MediaProbeAndCache
import com.example.media.renderer.Media3EffectsBuilder
import com.example.ui.editor.EditorBottomMode
import com.example.ui.theme.AxisXRed
import com.example.ui.theme.AxisYGreen
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EditorBorderSubtle
import com.example.ui.theme.EditorCardBg
import com.example.ui.theme.EditorCheckerDark
import com.example.ui.theme.EditorCheckerLight
import com.example.ui.theme.EditorDivider
import com.example.ui.theme.EditorTopBarBg
import com.example.ui.theme.EditorFontChoice
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.EmeraldProxyBg
import com.example.ui.theme.EmeraldProxyBorder
import com.example.ui.theme.EmeraldProxyText
import com.example.ui.theme.AmberMarker
import com.example.ui.theme.AxisZBlue
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun EditorTopBar(
    projectName: String,
    previewQuality: String,
    isMaterialMode: Boolean,
    canUndo: Boolean,
    canRedo: Boolean,
    onBack: () -> Unit,
    onRenameClick: () -> Unit,
    onUndo: () -> Unit,
    onRedo: () -> Unit,
    onQualityClick: () -> Unit,
    onExportClick: () -> Unit,
    onMenuProjectAssets: () -> Unit,
    onMenuComposition: () -> Unit,
    onMenuPreview: () -> Unit,
    onMenuSwitchTrackView: () -> Unit,
    onMenuCustomizeQuickTools: () -> Unit,
    onMenuAppSettings: () -> Unit
) {
    var overflowOpen by remember { mutableStateOf(false) }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(EditorTopBarBg)
            .statusBarsPadding()
            .height(54.dp)
            .padding(horizontal = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        IconButton(
            onClick = onBack,
            modifier = Modifier.size(42.dp).testTag("editor_back_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = Color.White
            )
        }

        Text(
            text = projectName,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .weight(1f)
                .clickable(onClick = onRenameClick)
                .padding(end = 4.dp)
                .testTag("editor_project_title")
        )

        IconButton(
            onClick = onUndo,
            enabled = canUndo,
            modifier = Modifier.size(36.dp).testTag("editor_undo_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Undo,
                contentDescription = "Undo",
                tint = if (canUndo) Color.White else Color(0xFF4B5563),
                modifier = Modifier.size(20.dp)
            )
        }

        IconButton(
            onClick = onRedo,
            enabled = canRedo,
            modifier = Modifier.size(36.dp).testTag("editor_redo_button")
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.Redo,
                contentDescription = "Redo",
                tint = if (canRedo) Color.White else Color(0xFF4B5563),
                modifier = Modifier.size(20.dp)
            )
        }

        Spacer(modifier = Modifier.width(4.dp))

        // Quality / Material pill matching Reference Images 1, 2, 3, 4
        Row(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(Color(0xFF141B2D))
                .border(1.dp, Color(0xFF2563EB), RoundedCornerShape(8.dp))
                .clickable(onClick = onQualityClick)
                .padding(horizontal = 10.dp, vertical = 6.dp)
                .testTag("editor_quality_pill"),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isMaterialMode) {
                Icon(
                    imageVector = Icons.Default.AutoAwesome,
                    contentDescription = null,
                    tint = CyanAccent,
                    modifier = Modifier.size(14.dp)
                )
                Spacer(modifier = Modifier.width(4.dp))
                Text("Material", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.width(2.dp))
                Icon(
                    imageVector = Icons.Default.KeyboardArrowDown,
                    contentDescription = null,
                    tint = TextSecondary,
                    modifier = Modifier.size(14.dp)
                )
            } else {
                Text(previewQuality, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.width(5.dp))
                Icon(
                    imageVector = Icons.Default.Tune,
                    contentDescription = null,
                    tint = ElectricBlueBright,
                    modifier = Modifier.size(14.dp)
                )
            }
        }

        Spacer(modifier = Modifier.width(8.dp))

        // Solid bright blue Export pill matching all Editor screenshots
        Box(
            modifier = Modifier
                .clip(RoundedCornerShape(8.dp))
                .background(ElectricBlue)
                .clickable(onClick = onExportClick)
                .padding(horizontal = 14.dp, vertical = 7.dp)
                .testTag("editor_export_button"),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = "Export",
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.Bold
            )
        }

        Box {
            IconButton(
                onClick = { overflowOpen = true },
                modifier = Modifier.size(38.dp).testTag("editor_overflow_button")
            ) {
                Icon(Icons.Default.MoreVert, contentDescription = "More Options", tint = Color.White)
            }
            // Exact Reference Image 1 Dropdown Menu
            DropdownMenu(
                expanded = overflowOpen,
                onDismissRequest = { overflowOpen = false },
                containerColor = Color(0xFF171A21),
                modifier = Modifier.width(248.dp).border(1.dp, EditorBorderSubtle, RoundedCornerShape(12.dp))
            ) {
                OverflowRow("Project Assets", Icons.Default.Folder, ElectricBlueBright) {
                    overflowOpen = false; onMenuProjectAssets()
                }
                HorizontalDivider(color = EditorDivider)
                OverflowRow("Composition", Icons.Default.Settings, Color(0xFF9EA4B0)) {
                    overflowOpen = false; onMenuComposition()
                }
                HorizontalDivider(color = EditorDivider)
                OverflowRow("Preview", Icons.Default.Tune, Color(0xFF9EA4B0)) {
                    overflowOpen = false; onMenuPreview()
                }
                HorizontalDivider(color = EditorDivider)
                OverflowRow("Switch to Track View", Icons.Default.Layers, Color(0xFF9EA4B0)) {
                    overflowOpen = false; onMenuSwitchTrackView()
                }
                HorizontalDivider(color = EditorDivider)
                OverflowRow("Customize Quick Tools...", Icons.Default.Tune, ElectricBlueBright) {
                    overflowOpen = false; onMenuCustomizeQuickTools()
                }
                HorizontalDivider(color = EditorDivider)
                OverflowRow("App Settings", Icons.Default.Settings, ElectricBlueBright) {
                    overflowOpen = false; onMenuAppSettings()
                }
            }
        }
    }
}

@Composable
private fun OverflowRow(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: Color,
    onClick: () -> Unit
) {
    DropdownMenuItem(
        text = { Text(label, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold) },
        leadingIcon = { Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp)) },
        onClick = onClick
    )
}

@OptIn(UnstableApi::class)
@Composable
fun PreviewCanvasViewport(
    project: VideoProject,
    playheadMs: Long,
    isPlaying: Boolean,
    isFullscreen: Boolean,
    showGrid: Boolean,
    showTransformGizmo: Boolean,
    bottomMode: EditorBottomMode,
    selectedClip: TimelineClip?,
    previewQuality: String,
    mediaProbeAndCache: MediaProbeAndCache,
    onSnapshot: () -> Unit,
    onToggleGrid: () -> Unit,
    onOpenCrop: () -> Unit,
    onOpenTransform: () -> Unit,
    onResetTransform: () -> Unit,
    onToggleFullscreen: () -> Unit,
    onDragLayerDelta: (dx: Float, dy: Float) -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var quickBarExpanded by remember { mutableStateOf(false) }

    // Active primary video clip at playhead for real hardware Media3 ExoPlayer preview
    val activeVideoClip = remember(project.tracks, playheadMs) {
        project.tracks
            .filter { it.isVisible && (it.type == TrackType.VIDEO || it.type == TrackType.OVERLAY) }
            .flatMap { it.clips }
            .firstOrNull { it.type == ClipType.VIDEO && !it.sourceUri.isNullOrBlank() && playheadMs in it.startTimeMs..it.endTimeMs }
    }

    val exoPlayer = remember {
        ExoPlayer.Builder(context).build().apply {
            repeatMode = Player.REPEAT_MODE_OFF
        }
    }

    DisposableEffect(Unit) {
        onDispose { exoPlayer.release() }
    }

    // Bind video source + real Media3 GlEffect shaders & MatrixTransformation to ExoPlayer!
    LaunchedEffect(
        activeVideoClip?.id,
        activeVideoClip?.sourceUri,
        activeVideoClip?.colorGrading,
        activeVideoClip?.effects,
        activeVideoClip?.chromaKey,
        activeVideoClip?.mask
    ) {
        val clip = activeVideoClip
        if (clip?.sourceUri != null) {
            val item = MediaItem.Builder()
                .setUri(Uri.parse(clip.sourceUri))
                .setClippingConfiguration(
                    MediaItem.ClippingConfiguration.Builder()
                        .setStartPositionMs(clip.trimStartMs.coerceAtLeast(0L))
                        .setEndPositionMs(clip.trimEndMs.coerceAtLeast(clip.trimStartMs + 250L))
                        .build()
                )
                .build()
            exoPlayer.setMediaItem(item)
            exoPlayer.setVideoEffects(
                Media3EffectsBuilder.buildClipVideoEffects(clip, project.width, project.height)
            )
            exoPlayer.setPlaybackSpeed(clip.speed.coerceIn(0.25f, 4f))
            exoPlayer.volume = if (clip.audioConfig.isMuted) 0f else clip.audioConfig.volume.coerceIn(0f, 1f)
            exoPlayer.prepare()
        } else {
            exoPlayer.stop()
            exoPlayer.clearMediaItems()
        }
    }

    LaunchedEffect(isPlaying, activeVideoClip?.id) {
        if (activeVideoClip != null) {
            if (isPlaying) exoPlayer.play() else exoPlayer.pause()
        }
    }

    LaunchedEffect(playheadMs, isPlaying, activeVideoClip?.id) {
        val clip = activeVideoClip ?: return@LaunchedEffect
        val targetPos = ((playheadMs - clip.startTimeMs) * clip.speed).toLong().coerceAtLeast(0L)
        if (!isPlaying || kotlin.math.abs(exoPlayer.currentPosition - targetPos) > 350L) {
            exoPlayer.seekTo(targetPos)
        }
    }

    Box(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF0E1015))
    ) {
        // Checkerboard transparency background matching all reference screenshots
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cell = 14.dp.toPx()
            val cols = (size.width / cell).toInt() + 1
            val rows = (size.height / cell).toInt() + 1
            for (r in 0..rows) {
                for (c in 0..cols) {
                    drawRect(
                        color = if ((r + c) % 2 == 0) EditorCheckerDark else EditorCheckerLight,
                        topLeft = Offset(c * cell, r * cell),
                        size = Size(cell, cell)
                    )
                }
            }
        }

        // Centered Aspect-Ratio Composition Viewport
        val aspect = (project.width.toFloat() / project.height.coerceAtLeast(1).toFloat()).coerceIn(0.4f, 2.2f)
        BoxWithConstraints(
            modifier = Modifier
                .fillMaxSize()
                .padding(vertical = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .fillMaxHeight()
                    .aspectRatio(aspect, matchHeightConstraintsFirst = true)
                    .clipToBounds()
                    .background(
                        project.canvasBackgroundHex?.let { Color(it) } ?: Color.Transparent
                    )
            ) {
                // 1. Live Video ExoPlayer Layer
                if (activeVideoClip != null) {
                    val eval = KeyframeEvaluator.evaluate(activeVideoClip, playheadMs)
                    AndroidView(
                        factory = { ctx ->
                            PlayerView(ctx).apply {
                                useController = false
                                player = exoPlayer
                            }
                        },
                        update = { view ->
                            if (view.player != exoPlayer) view.player = exoPlayer
                        },
                        modifier = Modifier
                            .fillMaxSize()
                            .alpha((eval.opacity / 100f) * eval.transitionAlpha)
                    )
                }

                // 2. Layered Images, Freeze Frames, Shapes, Text, Subtitles & Keyframe Transforms
                project.tracks.filter { it.isVisible }.forEach { track ->
                    track.clips.filter { playheadMs in it.startTimeMs..it.endTimeMs }.forEach { clip ->
                        if (clip.type != ClipType.AUDIO && (clip.type != ClipType.VIDEO || clip.id != activeVideoClip?.id)) {
                            RenderComposeLayerClip(
                                clip = clip,
                                project = project,
                                playheadMs = playheadMs,
                                mediaProbeAndCache = mediaProbeAndCache
                            )
                        } else if (clip.type == ClipType.VIDEO && (clip.textStyle != null || clip.srtCues.isNotEmpty())) {
                            RenderTextAndSrtOnly(clip, playheadMs)
                        }
                    }
                }

                // 3. Safe-area Grid Overlay (matching Reference Image 2 when Grid tool is active)
                if (showGrid) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val gridColor = Color.White.copy(alpha = 0.35f)
                        for (i in 1..2) {
                            val x = size.width * (i / 3f)
                            val y = size.height * (i / 3f)
                            drawLine(gridColor, Offset(x, 0f), Offset(x, size.height), strokeWidth = 1.dp.toPx())
                            drawLine(gridColor, Offset(0f, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
                        }
                        drawLine(CyanAccent.copy(alpha = 0.45f), Offset(size.width / 2f, 0f), Offset(size.width / 2f, size.height), strokeWidth = 1.dp.toPx())
                        drawLine(CyanAccent.copy(alpha = 0.45f), Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f), strokeWidth = 1.dp.toPx())
                    }
                }

                // 4. Blue Dashed Selection Bounding Box & 3D Transform Gizmo (exact match to all 17 screenshots)
                if (showTransformGizmo && selectedClip != null) {
                    val show3dAxes = bottomMode == EditorBottomMode.KEYFRAME_GRAPH ||
                        bottomMode == EditorBottomMode.TRANSITIONS_AND_SPEED ||
                        bottomMode == EditorBottomMode.CLIP_STUDIO_TOOLS
                    TransformGizmoOverlay(
                        clip = selectedClip,
                        playheadMs = playheadMs,
                        show3dAxes = show3dAxes,
                        onDragDelta = onDragLayerDelta
                    )
                }
            }
        }

        // Top-Right Quick Preview Toolbar
        val isPanelMode = bottomMode == EditorBottomMode.TRANSFORM ||
            bottomMode == EditorBottomMode.KEYFRAME_GRAPH ||
            bottomMode == EditorBottomMode.TRANSITIONS_AND_SPEED ||
            bottomMode == EditorBottomMode.CLIP_STUDIO_TOOLS

        if (isPanelMode) {
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 8.dp, end = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(38.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xCC161A23))
                        .border(1.dp, EditorBorderSubtle, RoundedCornerShape(8.dp))
                        .clickable(onClick = onOpenTransform),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Tune, contentDescription = "Parameters", tint = Color.White, modifier = Modifier.size(19.dp))
                }
                IconButton(
                    onClick = onResetTransform,
                    modifier = Modifier.size(36.dp)
                ) {
                    Icon(Icons.Default.Refresh, contentDescription = "Reset Transform", tint = CyanAccent, modifier = Modifier.size(22.dp))
                }
            }
        } else {
            Row(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(top = 8.dp, end = 10.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(Color(0xDD14171F))
                    .border(1.dp, EditorBorderSubtle, RoundedCornerShape(10.dp))
                    .padding(horizontal = 6.dp, vertical = 4.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                if (quickBarExpanded) {
                    PreviewBarIcon(Icons.Default.CameraAlt, "Snapshot", false, onSnapshot)
                    PreviewBarIcon(Icons.Default.GridOn, "Grid", showGrid, onToggleGrid)
                    PreviewBarIcon(Icons.Default.Crop, "Crop", false, onOpenCrop)
                    PreviewBarIcon(Icons.Default.ViewInAr, "3D Transform", showTransformGizmo, onOpenTransform)
                    Box(modifier = Modifier.width(1.dp).height(20.dp).background(EditorDivider))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Collapse Tools",
                        tint = Color.White,
                        modifier = Modifier
                            .size(24.dp)
                            .clickable { quickBarExpanded = false }
                    )
                } else {
                    PreviewBarIcon(Icons.Default.Tune, "Quick Tools", false) { quickBarExpanded = true }
                }
            }
        }

        // Bottom-Right Fullscreen Button
        Icon(
            imageVector = if (isFullscreen) Icons.Default.FullscreenExit else Icons.Default.Fullscreen,
            contentDescription = "Fullscreen Preview",
            tint = Color.White,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(end = 12.dp, bottom = 10.dp)
                .size(24.dp)
                .clickable(onClick = onToggleFullscreen)
                .testTag("preview_fullscreen_button")
        )
    }
}

@Composable
private fun PreviewBarIcon(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    active: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(32.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(if (active) Color(0xFF282E3D) else Color.Transparent)
            .border(if (active) 1.5.dp else 0.dp, if (active) Color.White else Color.Transparent, RoundedCornerShape(7.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = description, tint = Color.White, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun RenderComposeLayerClip(
    clip: TimelineClip,
    project: VideoProject,
    playheadMs: Long,
    mediaProbeAndCache: MediaProbeAndCache
) {
    val eval = KeyframeEvaluator.evaluate(clip, playheadMs)
    val finalAlpha = ((eval.opacity / 100f) * eval.transitionAlpha).coerceIn(0f, 1f)
    if (finalAlpha <= 0.01f) return

    var bitmap by remember(clip.id, clip.sourceUri) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(clip.id, clip.sourceUri, clip.type, clip.freezeAtMs) {
        val uri = clip.sourceUri ?: return@LaunchedEffect
        bitmap = when (clip.type) {
            ClipType.IMAGE -> mediaProbeAndCache.getImageThumbnail(uri, 720)
            ClipType.FREEZE_FRAME -> mediaProbeAndCache.getVideoThumbnail(uri, (clip.freezeAtMs ?: 0L) * 1000L, 480)
            else -> null
        }
    }

    val colorMatrix = remember(clip.colorGrading, eval.temperature) {
        val cg = clip.colorGrading
        val sat = (1f + cg.saturation / 100f).coerceAtLeast(0f)
        val cm = ColorMatrix().apply { setToSaturation(sat) }
        val contrast = 1f + cg.contrast / 100f * 0.7f
        val bright = cg.brightness / 100f * 80f
        val temp = eval.temperature / 100f * 30f
        val scale = floatArrayOf(
            contrast, 0f, 0f, 0f, bright + temp,
            0f, contrast, 0f, 0f, bright + cg.tint * 0.2f,
            0f, 0f, contrast, 0f, bright - temp,
            0f, 0f, 0f, 1f, 0f
        )
        val out = ColorMatrix(scale)
        out.timesAssign(cm)
        if (cg.lutPreset == LutPreset.NOIR) out.setToSaturation(0f)
        out
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .graphicsLayer {
                translationX = eval.positionX * 0.6f + eval.transitionOffsetXFraction * size.width
                translationY = eval.positionY * 0.6f
                scaleX = (eval.scaleX / 100f) * eval.transitionScaleMultiplier * if (clip.transform.flipHorizontal) -1f else 1f
                scaleY = (eval.scaleY / 100f) * eval.transitionScaleMultiplier * if (clip.transform.flipVertical) -1f else 1f
                rotationX = eval.rotationX
                rotationY = eval.rotationY
                rotationZ = eval.rotationZ + eval.transitionRotationOffset
                alpha = finalAlpha
            },
        contentAlignment = Alignment.Center
    ) {
        val bmp = bitmap
        if (bmp != null) {
            Image(
                bitmap = bmp.asImageBitmap(),
                contentDescription = clip.title,
                contentScale = ContentScale.Fit,
                colorFilter = ColorFilter.colorMatrix(colorMatrix),
                modifier = Modifier.fillMaxSize()
            )
        }

        clip.shapeStyle?.let { shape ->
            if (shape.shapeType == ShapeType.SOLID) {
                Box(modifier = Modifier.fillMaxSize().background(Color(shape.fillColorHex)))
            } else {
                Canvas(modifier = Modifier.fillMaxSize(0.55f).aspectRatio(1f)) {
                    val fill = Color(shape.fillColorHex)
                    val stroke = Color(shape.strokeColorHex)
                    val half = min(size.width, size.height) * 0.42f
                    val cx = size.width / 2f
                    val cy = size.height / 2f
                    when (shape.shapeType) {
                        ShapeType.SOLID -> drawRect(fill)
                        ShapeType.CIRCLE -> {
                            drawCircle(fill, radius = half, center = Offset(cx, cy))
                            if (shape.strokeWidth > 0f) drawCircle(stroke, radius = half, center = Offset(cx, cy), style = Stroke(shape.strokeWidth))
                        }
                        ShapeType.RECTANGLE -> {
                            drawRoundRect(
                                color = fill,
                                topLeft = Offset(cx - half, cy - half * 0.7f),
                                size = Size(half * 2f, half * 1.4f),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(shape.cornerRadius)
                            )
                        }
                        ShapeType.CAPSULE -> {
                            val hCapsule = half * 1.1f
                            drawRoundRect(
                                color = fill,
                                topLeft = Offset(cx - half, cy - hCapsule / 2f),
                                size = Size(half * 2f, hCapsule),
                                cornerRadius = androidx.compose.ui.geometry.CornerRadius(hCapsule / 2f)
                            )
                            if (shape.strokeWidth > 0f) {
                                drawRoundRect(
                                    color = stroke,
                                    topLeft = Offset(cx - half, cy - hCapsule / 2f),
                                    size = Size(half * 2f, hCapsule),
                                    cornerRadius = androidx.compose.ui.geometry.CornerRadius(hCapsule / 2f),
                                    style = Stroke(shape.strokeWidth)
                                )
                            }
                        }
                        ShapeType.POLYGON -> {
                            val p = Path()
                            for (i in 0 until 5) {
                                val a = Math.toRadians((i * 72 - 90).toDouble())
                                val x = cx + (cos(a) * half).toFloat()
                                val y = cy + (sin(a) * half).toFloat()
                                if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
                            }
                            p.close()
                            drawPath(p, fill)
                            if (shape.strokeWidth > 0f) drawPath(p, stroke, style = Stroke(shape.strokeWidth))
                        }
                        ShapeType.DIAMOND -> {
                            val p = Path().apply {
                                moveTo(cx, cy - half); lineTo(cx + half, cy); lineTo(cx, cy + half); lineTo(cx - half, cy); close()
                            }
                            drawPath(p, fill)
                            if (shape.strokeWidth > 0f) drawPath(p, stroke, style = Stroke(shape.strokeWidth))
                        }
                        ShapeType.TRIANGLE -> {
                            val p = Path().apply {
                                moveTo(cx, cy - half); lineTo(cx + half, cy + half * 0.85f); lineTo(cx - half, cy + half * 0.85f); close()
                            }
                            drawPath(p, fill)
                        }
                        ShapeType.STAR -> {
                            val p = Path()
                            for (i in 0 until 10) {
                                val r = if (i % 2 == 0) half else half * 0.45f
                                val a = Math.toRadians((i * 36 - 90).toDouble())
                                val x = cx + (cos(a) * r).toFloat()
                                val y = cy + (sin(a) * r).toFloat()
                                if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
                            }
                            p.close()
                            drawPath(p, fill)
                        }
                        ShapeType.ARROW -> {
                            val p = Path().apply {
                                moveTo(cx - half, cy - half * 0.25f)
                                lineTo(cx + half * 0.2f, cy - half * 0.25f)
                                lineTo(cx + half * 0.2f, cy - half * 0.65f)
                                lineTo(cx + half, cy)
                                lineTo(cx + half * 0.2f, cy + half * 0.65f)
                                lineTo(cx + half * 0.2f, cy + half * 0.25f)
                                lineTo(cx - half, cy + half * 0.25f)
                                close()
                            }
                            drawPath(p, fill)
                        }
                    }
                }
            }
        }

        RenderTextAndSrtOnly(clip, playheadMs)

        // Mask preview overlay
        if (clip.mask.type == MaskType.CIRCLE || clip.mask.type == MaskType.RECTANGLE) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val r = min(size.width, size.height) * clip.mask.scale * 0.5f
                if (clip.mask.type == MaskType.CIRCLE) {
                    drawCircle(
                        color = CyanAccent.copy(alpha = 0.4f),
                        radius = r,
                        center = Offset(size.width * clip.mask.centerX, size.height * clip.mask.centerY),
                        style = Stroke(2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))
                    )
                } else {
                    drawRect(
                        color = CyanAccent.copy(alpha = 0.4f),
                        topLeft = Offset(size.width * clip.mask.centerX - r, size.height * clip.mask.centerY - r),
                        size = Size(r * 2f, r * 2f),
                        style = Stroke(2.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(10f, 8f)))
                    )
                }
            }
        }
    }
}

@Composable
private fun RenderTextAndSrtOnly(clip: TimelineClip, playheadMs: Long) {
    clip.textStyle?.let { ts ->
        val localMs = (playheadMs - clip.startTimeMs).coerceAtLeast(0L)
        val shownText = if (ts.animation == TextAnimationType.TYPEWRITER && clip.durationMs > 0) {
            val chars = ((localMs.toFloat() / min(clip.durationMs, 2000L)) * ts.text.length).toInt().coerceIn(1, ts.text.length)
            ts.text.take(chars)
        } else ts.text

        val fontFamily = EditorFontChoice.fromId(ts.fontId).fontFamily
        val textAlign = when (ts.alignment) {
            TextAlignmentMode.START -> TextAlign.Start
            TextAlignmentMode.CENTER -> TextAlign.Center
            TextAlignmentMode.END -> TextAlign.End
        }

        Box(
            modifier = Modifier
                .then(
                    if (ts.backgroundEnabled) {
                        Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(ts.backgroundColorHex))
                            .padding(horizontal = 12.dp, vertical = 6.dp)
                    } else Modifier
                ),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = shownText,
                fontFamily = fontFamily,
                fontSize = (ts.fontSizeSp * 0.55f).sp,
                fontWeight = if (ts.fontWeight >= 600) FontWeight.Bold else FontWeight.Normal,
                letterSpacing = ts.letterSpacing.sp,
                textAlign = textAlign,
                style = if (ts.gradientEnabled) {
                    androidx.compose.ui.text.TextStyle(
                        brush = Brush.horizontalGradient(listOf(Color(ts.colorHex), Color(ts.gradientEndHex)))
                    )
                } else {
                    androidx.compose.ui.text.TextStyle(color = Color(ts.colorHex))
                }
            )
        }
    }

    val activeCue = clip.srtCues.firstOrNull { playheadMs in it.startMs..it.endMs }
    if (activeCue != null) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = 18.dp, start = 12.dp, end = 12.dp),
            contentAlignment = Alignment.BottomCenter
        ) {
            Text(
                text = activeCue.text,
                color = Color.White,
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xAA000000))
                    .padding(horizontal = 10.dp, vertical = 4.dp)
            )
        }
    }
}

@Composable
private fun TransformGizmoOverlay(
    clip: TimelineClip,
    playheadMs: Long,
    show3dAxes: Boolean,
    onDragDelta: (dx: Float, dy: Float) -> Unit
) {
    val eval = KeyframeEvaluator.evaluate(clip, playheadMs)
    Box(
        modifier = Modifier
            .fillMaxSize()
            .pointerInput(clip.id) {
                detectDragGestures { change, dragAmount ->
                    change.consume()
                    onDragDelta(dragAmount.x, dragAmount.y)
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val cx = size.width / 2f + eval.positionX * 0.45f
            val cy = size.height / 2f + eval.positionY * 0.45f
            val sx = (eval.scaleX / 100f).coerceIn(0.3f, 2.2f)
            val sy = (eval.scaleY / 100f).coerceIn(0.3f, 2.2f)
            val boxW = size.width * 0.92f * sx
            val boxH = size.height * 0.92f * sy
            val left = cx - boxW / 2f
            val top = cy - boxH / 2f

            withTransform({
                rotate(degrees = eval.rotationZ, pivot = Offset(cx, cy))
            }) {
                // Blue dashed border
                drawRect(
                    color = ElectricBlueBright,
                    topLeft = Offset(left, top),
                    size = Size(boxW, boxH),
                    style = Stroke(
                        width = 2.5.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(18f, 12f), 0f)
                    )
                )

                // Corner circular white handles
                val corners = listOf(
                    Offset(left, top),
                    Offset(left + boxW, top),
                    Offset(left, top + boxH),
                    Offset(left + boxW, top + boxH)
                )
                corners.forEach { pt ->
                    drawCircle(ElectricBlueBright, radius = 5.5.dp.toPx(), center = pt)
                    drawCircle(Color.White, radius = 4.dp.toPx(), center = pt)
                }

                // Side & top/bottom rectangular white handles
                drawRect(Color.White, topLeft = Offset(left - 3.dp.toPx(), cy - 9.dp.toPx()), size = Size(6.dp.toPx(), 18.dp.toPx()))
                drawRect(Color.White, topLeft = Offset(left + boxW - 3.dp.toPx(), cy - 9.dp.toPx()), size = Size(6.dp.toPx(), 18.dp.toPx()))
                drawRect(Color.White, topLeft = Offset(cx - 9.dp.toPx(), top - 3.dp.toPx()), size = Size(18.dp.toPx(), 6.dp.toPx()))
                drawRect(Color.White, topLeft = Offset(cx - 9.dp.toPx(), top + boxH - 3.dp.toPx()), size = Size(18.dp.toPx(), 6.dp.toPx()))

                // Bottom blue rotation stem & circle
                val bottomCenter = Offset(cx, top + boxH)
                drawLine(ElectricBlueBright, bottomCenter, Offset(bottomCenter.x, bottomCenter.y - 20.dp.toPx()), strokeWidth = 2.5.dp.toPx())
                drawCircle(ElectricBlueBright, radius = 7.dp.toPx(), center = Offset(bottomCenter.x, bottomCenter.y - 22.dp.toPx()))
            }

            // Anchor & Axis Gizmo at pivot center
            val anchorCx = cx + eval.anchorX * 0.25f
            val anchorCy = cy + eval.anchorY * 0.25f

            if (show3dAxes) {
                val axisLen = 48.dp.toPx()
                // Green Y-up arrow
                val yTip = Offset(anchorCx, anchorCy - axisLen)
                drawLine(AxisYGreen, Offset(anchorCx, anchorCy), yTip, strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                val yArrow = Path().apply {
                    moveTo(yTip.x, yTip.y - 6.dp.toPx())
                    lineTo(yTip.x - 4.dp.toPx(), yTip.y + 4.dp.toPx())
                    lineTo(yTip.x + 4.dp.toPx(), yTip.y + 4.dp.toPx())
                    close()
                }
                drawPath(yArrow, AxisYGreen)

                // Red X-right arrow
                val xTip = Offset(anchorCx + axisLen, anchorCy)
                drawLine(AxisXRed, Offset(anchorCx, anchorCy), xTip, strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                val xArrow = Path().apply {
                    moveTo(xTip.x + 6.dp.toPx(), xTip.y)
                    lineTo(xTip.x - 4.dp.toPx(), xTip.y - 4.dp.toPx())
                    lineTo(xTip.x - 4.dp.toPx(), xTip.y + 4.dp.toPx())
                    close()
                }
                drawPath(xArrow, AxisXRed)

                // Blue Z sphere handle + white square center
                drawCircle(AxisZBlue, radius = 5.dp.toPx(), center = Offset(anchorCx - 8.dp.toPx(), anchorCy))
                drawRect(Color.White, topLeft = Offset(anchorCx - 3.5.dp.toPx(), anchorCy - 3.5.dp.toPx()), size = Size(7.dp.toPx(), 7.dp.toPx()))
            } else {
                // Gold '+' Anchor crosshair matching Reference Images 1, 2, 4, 5, 6, 7
                val crossLen = 8.dp.toPx()
                drawLine(AmberMarker, Offset(anchorCx - crossLen, anchorCy), Offset(anchorCx + crossLen, anchorCy), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                drawLine(AmberMarker, Offset(anchorCx, anchorCy - crossLen), Offset(anchorCx, anchorCy + crossLen), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
            }
        }
    }
}
