package com.example.ui.editor.components

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.VolumeOff
import androidx.compose.material.icons.automirrored.filled.VolumeUp
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddPhotoAlternate
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.SkipNext
import androidx.compose.material.icons.filled.SkipPrevious
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material.icons.outlined.Layers
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.ClipType
import com.example.data.models.KeyframeNode
import com.example.data.models.KeyframeProperty
import com.example.data.models.TimelineClip
import com.example.data.models.Track
import com.example.data.models.TrackPropertyCategory
import com.example.data.models.TrackType
import com.example.data.models.VideoProject
import com.example.editor.keyframes.KeyframeEvaluator
import com.example.media.decoder.MediaProbeAndCache
import com.example.ui.editor.formatTimeMs
import com.example.ui.theme.AmberMarker
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.CyanGraph
import com.example.ui.theme.EditorBorderSubtle
import com.example.ui.theme.EditorCardBg
import com.example.ui.theme.EditorDivider
import com.example.ui.theme.EditorPanelBg
import com.example.ui.theme.EditorVoidBlack
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.EmeraldProxyBg
import com.example.ui.theme.EmeraldProxyText
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LavenderAxis
import com.example.ui.theme.MintGreen
import com.example.ui.theme.PlayheadRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToInt

@Composable
fun EditorTransportBar(
    isPlaying: Boolean,
    isTimelineLocked: Boolean,
    hasMarkerAtPlayhead: Boolean = false,
    onSplit: () -> Unit,
    onToggleMarker: () -> Unit,
    onSelectAllOrDeselect: () -> Unit,
    onStepPrev: () -> Unit,
    onPlayPause: () -> Unit,
    onStepNext: () -> Unit,
    onToggleTimelineLock: () -> Unit,
    onZoomOut: () -> Unit,
    onZoomIn: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF0B0D12))
            .padding(horizontal = 10.dp, vertical = 7.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Left pill: Scissors | Bookmark | Double-check
        Row(
            modifier = Modifier
                .height(36.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF161922))
                .border(1.dp, EditorBorderSubtle, RoundedCornerShape(18.dp))
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TransportIconButton(Icons.Default.ContentCut, "Split Clip", Color.White, "transport_split_button", onSplit)
            VerticalPillDivider()
            TransportIconButton(
                icon = if (hasMarkerAtPlayhead) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                description = "Toggle Marker",
                tint = if (hasMarkerAtPlayhead) AmberMarker else Color.White,
                testTag = "transport_marker_button",
                onClick = onToggleMarker
            )
            VerticalPillDivider()
            TransportIconButton(Icons.Default.DoneAll, "Select Clip", Color.White, "transport_select_button", onSelectAllOrDeselect)
        }

        // Center pill: |< | Blue Play Circle | >|
        Row(
            modifier = Modifier
                .height(42.dp)
                .clip(RoundedCornerShape(21.dp))
                .background(Color(0xFF161922))
                .border(1.dp, EditorBorderSubtle, RoundedCornerShape(21.dp))
                .padding(horizontal = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            TransportIconButton(Icons.Default.SkipPrevious, "Prev Frame", Color.White, "transport_prev_frame", onStepPrev)
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(ElectricBlue)
                    .clickable(onClick = onPlayPause)
                    .testTag("transport_play_pause"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Default.Pause else Icons.Default.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
            TransportIconButton(Icons.Default.SkipNext, "Next Frame", Color.White, "transport_next_frame", onStepNext)
        }

        // Right pill: Yellow Lock | - | +
        Row(
            modifier = Modifier
                .height(36.dp)
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF161922))
                .border(1.dp, EditorBorderSubtle, RoundedCornerShape(18.dp))
                .padding(horizontal = 4.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TransportIconButton(
                icon = if (isTimelineLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                description = "Lock Timeline",
                tint = if (isTimelineLocked) AmberMarker else Color(0xFFD1D5DB),
                testTag = "transport_lock_timeline",
                onClick = onToggleTimelineLock
            )
            VerticalPillDivider()
            TransportIconButton(Icons.Default.Remove, "Zoom Out", Color.White, "transport_zoom_out", onZoomOut)
            VerticalPillDivider()
            TransportIconButton(Icons.Default.Add, "Zoom In", Color.White, "transport_zoom_in", onZoomIn)
        }
    }
}

@Composable
private fun TransportIconButton(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    tint: Color,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(34.dp)
            .clip(CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = description, tint = tint, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun VerticalPillDivider() {
    Box(modifier = Modifier.width(1.dp).height(18.dp).background(EditorDivider))
}

@Composable
fun ProjectTimelineTabStrip(
    projectName: String,
    playheadMs: Long,
    durationMs: Long
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp)
            .background(Color(0xFF090B10)),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .width(132.dp)
                .fillMaxHeight()
                .background(Color(0xFF161E31))
        ) {
            Row(
                modifier = Modifier.weight(1f).padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Default.Movie, contentDescription = null, tint = ElectricBlueBright, modifier = Modifier.size(15.dp))
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = projectName,
                    color = Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Box(modifier = Modifier.fillMaxWidth().height(2.dp).background(ElectricBlueBright))
        }
        Row(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.End,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${formatTimeMs(playheadMs)} / ${formatTimeMs(durationMs)}",
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = TextSecondary
            )
        }
    }
}

@Composable
fun MultitrackTimelineView(
    project: VideoProject,
    playheadMs: Long,
    selectedTrackId: String?,
    selectedClipId: String?,
    zoomPxPerSec: Float,
    isTimelineLocked: Boolean,
    mediaProbeAndCache: MediaProbeAndCache,
    onSeek: (Long) -> Unit,
    onSelectClip: (trackId: String, clipId: String) -> Unit,
    onMoveClip: (clipId: String, newStartMs: Long) -> Unit,
    onTrimClipEnd: (clipId: String, newDurationMs: Long) -> Unit,
    onToggleVisibility: (String) -> Unit,
    onToggleMute: (String) -> Unit,
    onToggleLock: (String) -> Unit,
    onToggleExpand: (String) -> Unit,
    onSelectTrackCategory: (String, TrackPropertyCategory) -> Unit,
    onOpenColorGrading: () -> Unit,
    onOpenTransform: () -> Unit,
    onOpenEffects: () -> Unit,
    onReorderTrack: () -> Unit,
    onOpenAddMedia: () -> Unit,
    onOpenKeyframeGraph: (KeyframeProperty) -> Unit,
    isQuickAddOpen: Boolean = false,
    onOpenTransformRow: (String) -> Unit = {},
    selectedClip: TimelineClip? = null,
    isTrackPanelCollapsed: Boolean = false,
    onToggleTrackPanelCollapsed: () -> Unit = {},
    isInlineCurveGraphMode: Boolean = false,
    onToggleInlineCurveGraphMode: () -> Unit = {},
    activeCurveProperty: KeyframeProperty = KeyframeProperty.POSITION_X,
    onSelectInlineCurveProperty: (KeyframeProperty) -> Unit = {},
    onToggleKeyframeAtPlayhead: (KeyframeProperty) -> Unit = {},
    onJumpAdjacentKeyframe: (KeyframeProperty, Boolean) -> Unit = { _, _ -> },
    onUpdateKeyframeNode: (KeyframeProperty, KeyframeNode) -> Unit = { _, _ -> },
    modifier: Modifier = Modifier
) {
    val density = LocalDensity.current
    val horizontalScroll = rememberScrollState()
    val verticalScroll = rememberScrollState()
    val pxPerSec = with(density) { zoomPxPerSec.dp.toPx() }
    val pxPerMs = pxPerSec / 1000f
    val totalTimelineWidthDp = ((project.durationMs / 1000f) * zoomPxPerSec).coerceAtLeast(360f).dp
    var inlineTransformGroupExpanded by remember { mutableStateOf(true) }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(EditorPanelBg)
    ) {
        if (isTrackPanelCollapsed && !isInlineCurveGraphMode) {
            // Collapsed 24.dp left drawer strip with bottom '>' expand button (matching 18-20-15 & 18-21-10)
            Column(
                modifier = Modifier
                    .width(24.dp)
                    .fillMaxHeight()
                    .background(Color(0xFF10131A))
                    .border(1.dp, EditorDivider),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Spacer(modifier = Modifier.weight(1f))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .background(Color(0xFF13161E))
                        .clickable(onClick = onToggleTrackPanelCollapsed)
                        .testTag("timeline_expand_panel_btn"),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                        contentDescription = "Expand Track Panel",
                        tint = Color(0xFFD1D5DB),
                        modifier = Modifier.size(18.dp)
                    )
                }
            }
        } else {
            // Left Fixed Track / Curve Controls Column (130.dp wide)
            Column(
                modifier = Modifier
                    .width(130.dp)
                    .fillMaxHeight()
                    .background(Color(0xFF10131A))
                    .border(1.dp, EditorDivider)
            ) {
                if (isInlineCurveGraphMode) {
                    // Inline Curve Graph Header Bar: [ < | ◇ | > ] (42.dp matching ruler)
                    val hasKeyframeAtPlayhead = remember(selectedClip, activeCurveProperty, playheadMs) {
                        val c = selectedClip ?: return@remember false
                        val localMs = (playheadMs - c.startTimeMs).coerceIn(0L, c.durationMs)
                        c.keyframes.firstOrNull { it.property == activeCurveProperty }?.keyframes
                            ?.any { kotlin.math.abs(it.timeMs - localMs) < 120L } == true
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .background(Color(0xFF12151E))
                            .border(0.5.dp, EditorDivider)
                            .padding(horizontal = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onJumpAdjacentKeyframe(activeCurveProperty, false) }
                                .testTag("inline_curve_prev_kf"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = "Previous Keyframe",
                                tint = Color(0xFF6B7280),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onToggleKeyframeAtPlayhead(activeCurveProperty) }
                                .testTag("inline_curve_toggle_kf"),
                            contentAlignment = Alignment.Center
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(15.dp)
                                    .rotate(45f)
                                    .background(if (hasKeyframeAtPlayhead) AmberMarker else Color.Transparent)
                                    .border(
                                        1.6.dp,
                                        if (hasKeyframeAtPlayhead) AmberMarker else Color(0xFF6B7280)
                                    )
                            )
                        }
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .clickable { onJumpAdjacentKeyframe(activeCurveProperty, true) }
                                .testTag("inline_curve_next_kf"),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Next Keyframe",
                                tint = Color(0xFF6B7280),
                                modifier = Modifier.size(20.dp)
                            )
                        }
                    }

                    // Transform Property List for Inline Curve Graph (18-21-46)
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(verticalScroll)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(30.dp)
                                .background(Color(0xFF12151E))
                                .border(0.5.dp, EditorDivider)
                                .clickable { inlineTransformGroupExpanded = !inlineTransformGroupExpanded }
                                .padding(horizontal = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = if (inlineTransformGroupExpanded) Icons.Default.KeyboardArrowDown else Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = "Toggle Transform Group",
                                tint = Color(0xFF9CA3AF),
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Transform",
                                color = Color.White,
                                fontSize = 12.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        if (inlineTransformGroupExpanded) {
                            val inlineProps = listOf(
                                Triple("Anchor", "X,Y", KeyframeProperty.ANCHOR_X),
                                Triple("Position", "X,Y", KeyframeProperty.POSITION_X),
                                Triple("Scale", "X,Y", KeyframeProperty.SCALE_X),
                                Triple("Rotation", "", KeyframeProperty.ROTATION_Z),
                                Triple("Opacity", "", KeyframeProperty.OPACITY)
                            )
                            inlineProps.forEach { (name, axisSuffix, prop) ->
                                val isSelected = when (prop) {
                                    KeyframeProperty.ANCHOR_X -> activeCurveProperty in listOf(KeyframeProperty.ANCHOR_X, KeyframeProperty.ANCHOR_Y, KeyframeProperty.ANCHOR_Z)
                                    KeyframeProperty.POSITION_X -> activeCurveProperty in listOf(KeyframeProperty.POSITION_X, KeyframeProperty.POSITION_Y, KeyframeProperty.POSITION_Z)
                                    KeyframeProperty.SCALE_X -> activeCurveProperty in listOf(KeyframeProperty.SCALE_X, KeyframeProperty.SCALE_Y)
                                    KeyframeProperty.ROTATION_Z -> activeCurveProperty in listOf(KeyframeProperty.ROTATION_X, KeyframeProperty.ROTATION_Y, KeyframeProperty.ROTATION_Z)
                                    else -> activeCurveProperty == prop
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(35.dp)
                                        .background(if (isSelected) Color(0xFF182032) else Color(0xFF13161F))
                                        .border(0.5.dp, EditorDivider)
                                        .clickable { onSelectInlineCurveProperty(prop) }
                                        .padding(horizontal = 10.dp)
                                        .testTag("inline_curve_prop_${name.lowercase()}"),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(5.dp)
                                            .clip(CircleShape)
                                            .background(if (isSelected) CyanGraph else Color(0xFF6B7280))
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = name,
                                        color = if (isSelected) Color.White else Color(0xFFD1D5DB),
                                        fontSize = 12.sp,
                                        fontWeight = if (isSelected) FontWeight.SemiBold else FontWeight.Normal
                                    )
                                    if (axisSuffix.isNotEmpty()) {
                                        Spacer(modifier = Modifier.width(4.dp))
                                        Text(
                                            text = axisSuffix,
                                            color = Color(0xFF6B7280),
                                            fontSize = 11.sp
                                        )
                                    }
                                }
                            }
                        }
                    }
                } else {
                    // Normal Track Controls Mode: Top 3 square tool icons
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(42.dp)
                            .padding(horizontal = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        LeftControlSquare(Icons.Default.ViewInAr, "Transform", true, onOpenTransform, Modifier.weight(1f))
                        LeftControlSquare(Icons.Outlined.Layers, "Effects", false, onOpenEffects, Modifier.weight(1f))
                        LeftControlSquare(Icons.Default.SwapVert, "Reorder Track", false, onReorderTrack, Modifier.weight(1f))
                    }

                    // Track List + Expandable Property Tree
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(verticalScroll)
                    ) {
                        project.tracks.forEach { track ->
                            val isSelectedTrack = track.id == selectedTrackId
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(46.dp)
                                    .background(if (isSelectedTrack) Color(0xFF1B1F2B) else Color(0xFF141720))
                                    .border(0.5.dp, EditorDivider)
                                    .padding(horizontal = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(
                                    text = track.label,
                                    color = Color.White,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                                Icon(
                                    imageVector = if (track.isVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                                    contentDescription = "Toggle Visibility",
                                    tint = if (track.isVisible) Color(0xFFD1D5DB) else TextSecondary,
                                    modifier = Modifier.size(16.dp).clickable { onToggleVisibility(track.id) }
                                )
                                Icon(
                                    imageVector = if (track.isMuted) Icons.AutoMirrored.Filled.VolumeOff else Icons.AutoMirrored.Filled.VolumeUp,
                                    contentDescription = "Toggle Mute",
                                    tint = if (track.isMuted) PlayheadRed else Color(0xFFD1D5DB),
                                    modifier = Modifier.size(16.dp).clickable { onToggleMute(track.id) }
                                )
                                Icon(
                                    imageVector = if (track.isLocked) Icons.Default.Lock else Icons.Default.LockOpen,
                                    contentDescription = "Toggle Lock",
                                    tint = if (track.isLocked) AmberMarker else Color(0xFFD1D5DB),
                                    modifier = Modifier.size(15.dp).clickable { onToggleLock(track.id) }
                                )
                                Icon(
                                    imageVector = if (track.isExpanded) Icons.Default.KeyboardArrowDown else Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                    contentDescription = "Expand Track Properties",
                                    tint = Color.White,
                                    modifier = Modifier
                                        .size(18.dp)
                                        .clickable { onToggleExpand(track.id) }
                                        .testTag("track_expand_${track.label}")
                                )
                            }

                            if (track.isExpanded) {
                                val firstClip = track.clips.firstOrNull()
                                if (firstClip != null) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(34.dp)
                                            .background(Color(0xFF151923))
                                            .border(0.5.dp, EditorDivider)
                                            .padding(horizontal = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(PlayheadRed))
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = "${if (firstClip.type == ClipType.SHAPE) "Shape: " else ""}${firstClip.title}",
                                            color = Color.White,
                                            fontSize = 11.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                                TrackPropertyTreeRow("Transform", track.expandedCategory == TrackPropertyCategory.TRANSFORM, true) {
                                    onSelectTrackCategory(track.id, TrackPropertyCategory.TRANSFORM)
                                }
                                if (track.expandedCategory == TrackPropertyCategory.TRANSFORM) {
                                    listOf("Anchor" to "Anchor X,Y", "Position" to "Position X,Y", "Scale" to "Scale X,Y").forEach { (rowKey, label) ->
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .height(34.dp)
                                                .background(Color(0xFF161A25))
                                                .clickable { onOpenTransformRow(rowKey) }
                                                .padding(start = 12.dp, end = 6.dp),
                                            verticalAlignment = Alignment.CenterVertically
                                        ) {
                                            Box(modifier = Modifier.size(5.dp).clip(CircleShape).background(Color(0xFF9CA3AF)))
                                            Spacer(modifier = Modifier.width(8.dp))
                                            Text(label, color = Color(0xFFD1D5DB), fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
                                        }
                                    }
                                }
                                TrackPropertyTreeRow("Audio", track.expandedCategory == TrackPropertyCategory.AUDIO, false) {
                                    onSelectTrackCategory(track.id, TrackPropertyCategory.AUDIO)
                                }
                                TrackPropertyTreeRow("Color Grading", track.expandedCategory == TrackPropertyCategory.COLOR_GRADING, true) {
                                    onSelectTrackCategory(track.id, TrackPropertyCategory.COLOR_GRADING)
                                }
                                if (track.expandedCategory == TrackPropertyCategory.COLOR_GRADING) {
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(34.dp)
                                            .background(Color(0xFF161A25))
                                            .clickable(onClick = onOpenColorGrading)
                                            .padding(start = 10.dp, end = 6.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Box(modifier = Modifier.size(6.dp).clip(CircleShape).background(CyanAccent))
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("Temperature", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                    }
                                }
                            }
                        }
                    }
                }

                // Bottom-left action bar: [Image+ | Curve | <]
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(40.dp)
                        .background(Color(0xFF13161E))
                        .border(0.5.dp, EditorDivider)
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Default.AddPhotoAlternate,
                        contentDescription = "Quick Add Layer",
                        tint = if (isQuickAddOpen) ElectricBlueBright else Color(0xFF9CA3AF),
                        modifier = Modifier.size(19.dp).clickable(onClick = onOpenAddMedia).testTag("timeline_quick_add_btn")
                    )
                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier
                            .clickable(onClick = onToggleInlineCurveGraphMode)
                            .testTag("timeline_inline_curve_btn")
                    ) {
                        Icon(
                            imageVector = Icons.Default.ShowChart,
                            contentDescription = "Inline Keyframe Curve Graph",
                            tint = if (isInlineCurveGraphMode) ElectricBlueBright else Color(0xFF9CA3AF),
                            modifier = Modifier.size(19.dp)
                        )
                        if (isInlineCurveGraphMode) {
                            Box(
                                modifier = Modifier
                                    .width(20.dp)
                                    .height(2.dp)
                                    .background(ElectricBlueBright)
                            )
                        }
                    }
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                        contentDescription = "Collapse Track Panel",
                        tint = Color(0xFF9CA3AF),
                        modifier = Modifier
                            .size(20.dp)
                            .clickable(onClick = onToggleTrackPanelCollapsed)
                            .testTag("timeline_collapse_panel_btn")
                    )
                }
            }
        }

        // Right Scrollable Timeline / Inline Curve Canvas
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxHeight()
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .horizontalScroll(horizontalScroll)
            ) {
                Box(
                    modifier = Modifier
                        .width(totalTimelineWidthDp + 180.dp)
                        .fillMaxHeight()
                ) {
                    val leftInsetPx = with(density) { 42.dp.toPx() }
                    val latestPlayheadMs by rememberUpdatedState(playheadMs)
                    val latestLocked by rememberUpdatedState(isTimelineLocked)
                    val latestDurationMs by rememberUpdatedState(project.durationMs)

                    Column(modifier = Modifier.fillMaxSize()) {
                        // Time Ruler (42.dp): frame sub-ticks, +10f/+20f labels, yellow pentagon marker caps
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(42.dp)
                                .background(Color(0xFF0E1016))
                                .pointerInput(pxPerMs) {
                                    detectTapGestures { offset ->
                                        if (!latestLocked) {
                                            val ms = ((offset.x - leftInsetPx) / pxPerMs)
                                                .toLong()
                                                .coerceIn(0L, latestDurationMs)
                                            onSeek(ms)
                                        }
                                    }
                                }
                                .pointerInput(pxPerMs) {
                                    detectHorizontalDragGestures { change, _ ->
                                        change.consume()
                                        if (!latestLocked) {
                                            val ms = ((change.position.x - leftInsetPx) / pxPerMs)
                                                .toLong()
                                                .coerceIn(0L, latestDurationMs)
                                            onSeek(ms)
                                        }
                                    }
                                }
                        ) {
                            val fps = project.fps.coerceAtLeast(10)
                            Canvas(modifier = Modifier.fillMaxSize()) {
                                val totalSec = (project.durationMs / 1000L).toInt() + 2
                                val frameStep = if (zoomPxPerSec >= 90f) 2 else 5
                                for (s in 0..totalSec) {
                                    val secX = leftInsetPx + s * pxPerSec
                                    drawLine(
                                        color = Color(0xFF4B5563),
                                        start = Offset(secX, size.height - 14.dp.toPx()),
                                        end = Offset(secX, size.height),
                                        strokeWidth = 1.2.dp.toPx()
                                    )
                                    if (s < totalSec) {
                                        var f = frameStep
                                        while (f < fps) {
                                            val fx = secX + (f.toFloat() / fps.toFloat()) * pxPerSec
                                            val isTenMultiple = (f % 10 == 0)
                                            val tickH = if (isTenMultiple) 10.dp.toPx() else 6.dp.toPx()
                                            drawLine(
                                                color = if (isTenMultiple) Color(0xFF4B5563) else Color(0xFF2B3140),
                                                start = Offset(fx, size.height - tickH),
                                                end = Offset(fx, size.height),
                                                strokeWidth = 1.dp.toPx()
                                            )
                                            f += frameStep
                                        }
                                    }
                                }
                                drawLine(
                                    color = Color(0xFF232834),
                                    start = Offset(0f, size.height - 0.5.dp.toPx()),
                                    end = Offset(size.width, size.height - 0.5.dp.toPx()),
                                    strokeWidth = 1.dp.toPx()
                                )

                                // Yellow Pentagon House Marker Caps on bottom edge of ruler
                                project.markers.forEach { m ->
                                    val mx = leftInsetPx + m.timeMs * pxPerMs
                                    val halfW = 6.dp.toPx()
                                    val shoulderY = size.height - 9.5.dp.toPx()
                                    val peakY = size.height - 15.dp.toPx()
                                    val baseY = size.height
                                    val pentagon = Path().apply {
                                        moveTo(mx, peakY)
                                        lineTo(mx + halfW, shoulderY)
                                        lineTo(mx + halfW, baseY)
                                        lineTo(mx - halfW, baseY)
                                        lineTo(mx - halfW, shoulderY)
                                        close()
                                    }
                                    drawPath(pentagon, color = AmberMarker)
                                    drawPath(
                                        pentagon,
                                        color = Color.White,
                                        style = Stroke(width = 1.2.dp.toPx())
                                    )
                                }
                            }

                            // Time & frame sub-labels ("00:00", "+10f", "+20f", "00:01"...)
                            val totalSec = (project.durationMs / 1000L).toInt() + 1
                            val stepSec = if (zoomPxPerSec < 50f) 2 else 1
                            for (s in 0..totalSec step stepSec) {
                                val xOffsetDp = 42.dp + (s * zoomPxPerSec).dp
                                Text(
                                    text = formatTimeMs(s * 1000L),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    color = TextSecondary,
                                    modifier = Modifier.offset(x = xOffsetDp + 4.dp, y = 4.dp)
                                )
                                if (zoomPxPerSec >= 100f && s < totalSec) {
                                    listOf(10, 20).forEach { frameTick ->
                                        val frameOffsetDp = xOffsetDp + ((frameTick.toFloat() / fps.toFloat()) * zoomPxPerSec).dp
                                        Text(
                                            text = "+${frameTick}f",
                                            fontFamily = JetBrainsMonoFontFamily,
                                            fontSize = 10.sp,
                                            color = TextSecondary.copy(alpha = 0.78f),
                                            modifier = Modifier.offset(x = frameOffsetDp + 2.dp, y = 4.dp)
                                        )
                                    }
                                }
                            }
                        }

                        if (isInlineCurveGraphMode) {
                            // Inline Curve Graph Canvas below ruler (matching 18-21-46)
                            InlineTimelineCurveGraphCanvas(
                                project = project,
                                selectedClip = selectedClip,
                                property = activeCurveProperty,
                                leftInsetPx = leftInsetPx,
                                pxPerMs = pxPerMs,
                                pxPerSec = pxPerSec,
                                onUpdateKeyframeNode = onUpdateKeyframeNode,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            )
                        } else {
                            // Track Lanes matching Left Track Column heights
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .verticalScroll(verticalScroll)
                            ) {
                                project.tracks.forEach { track ->
                                    Box(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .height(46.dp)
                                            .background(Color(0xFF13161E))
                                            .border(0.5.dp, EditorDivider)
                                    ) {
                                        track.clips.forEach { clip ->
                                            val startDp = 42.dp + ((clip.startTimeMs / 1000f) * zoomPxPerSec).dp
                                            val widthDp = ((clip.durationMs / 1000f) * zoomPxPerSec).coerceAtLeast(32f).dp
                                            TimelineClipBlock(
                                                clip = clip,
                                                selected = clip.id == selectedClipId,
                                                isLocked = track.isLocked || isTimelineLocked,
                                                mediaProbeAndCache = mediaProbeAndCache,
                                                modifier = Modifier
                                                    .offset(x = startDp)
                                                    .width(widthDp)
                                                    .fillMaxHeight()
                                                    .padding(vertical = 3.dp),
                                                onClick = { onSelectClip(track.id, clip.id) },
                                                onDragMove = { deltaPx ->
                                                    val deltaMs = (deltaPx / pxPerMs).toLong()
                                                    onMoveClip(clip.id, clip.startTimeMs + deltaMs)
                                                },
                                                onDragTrimRight = { deltaPx ->
                                                    val deltaMs = (deltaPx / pxPerMs).toLong()
                                                    onTrimClipEnd(clip.id, clip.durationMs + deltaMs)
                                                }
                                            )
                                        }
                                    }

                                    if (track.isExpanded) {
                                        val clipRows = if (track.clips.isNotEmpty()) 1 else 0
                                        val extraSubRows = when (track.expandedCategory) {
                                            TrackPropertyCategory.TRANSFORM -> 3
                                            TrackPropertyCategory.COLOR_GRADING -> 1
                                            else -> 0
                                        }
                                        Spacer(modifier = Modifier.height(34.dp * (3 + clipRows)))
                                        if (extraSubRows > 0) {
                                            Box(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .height(34.dp * extraSubRows)
                                                    .background(Color(0xFF161A25))
                                                    .clickable {
                                                        if (track.expandedCategory == TrackPropertyCategory.TRANSFORM) {
                                                            onOpenKeyframeGraph(KeyframeProperty.POSITION_X)
                                                        } else {
                                                            onOpenKeyframeGraph(KeyframeProperty.TEMPERATURE)
                                                        }
                                                    }
                                            )
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Crisp Red Playhead Line
                    val playheadX = leftInsetPx + playheadMs * pxPerMs
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        drawLine(
                            color = PlayheadRed,
                            start = Offset(playheadX, 13.dp.toPx()),
                            end = Offset(playheadX, size.height),
                            strokeWidth = 1.6.dp.toPx()
                        )
                    }

                    // Yellow playhead handle tag at top — draggable only when unlocked
                    Box(
                        modifier = Modifier
                            .offset {
                                IntOffset(
                                    x = (playheadX - 18.dp.toPx()).roundToInt(),
                                    y = 0
                                )
                            }
                            .size(width = 36.dp, height = 30.dp)
                            .pointerInput(pxPerMs) {
                                detectHorizontalDragGestures { change, dragAmount ->
                                    change.consume()
                                    if (!latestLocked) {
                                        val nextMs = (latestPlayheadMs + (dragAmount / pxPerMs).toLong())
                                            .coerceIn(0L, latestDurationMs)
                                        onSeek(nextMs)
                                    }
                                }
                            }
                            .testTag("timeline_playhead_handle"),
                        contentAlignment = Alignment.TopCenter
                    ) {
                        Box(
                            modifier = Modifier
                                .padding(top = 1.dp)
                                .size(width = 18.dp, height = 14.dp)
                                .clip(RoundedCornerShape(3.dp))
                                .background(AmberMarker),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(verticalArrangement = Arrangement.spacedBy(1.8.dp)) {
                                repeat(3) {
                                    Box(modifier = Modifier.width(9.dp).height(1.3.dp).background(Color(0xFF422006)))
                                }
                            }
                        }
                    }
                }
            }

            // Sticky Y-Axis Labels & "Easings" Shortcut Pill when Inline Curve Graph Mode is active
            if (isInlineCurveGraphMode) {
                InlineCurveYAxisOverlay(
                    property = activeCurveProperty,
                    onOpenEasings = { onOpenKeyframeGraph(activeCurveProperty) },
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(top = 42.dp)
                )
            }
        }
    }
}

private fun inlineCurveRangeAndTicks(property: KeyframeProperty): Pair<ClosedFloatingPointRange<Float>, List<Float>> {
    return when (property) {
        KeyframeProperty.SCALE_X, KeyframeProperty.SCALE_Y ->
            0f..300f to listOf(300f, 200f, 100f, 0f)
        KeyframeProperty.OPACITY ->
            0f..100f to listOf(100f, 75f, 50f, 25f, 0f)
        KeyframeProperty.ROTATION_X, KeyframeProperty.ROTATION_Y, KeyframeProperty.ROTATION_Z ->
            -360f..360f to listOf(360f, 180f, 0f, -180f, -360f)
        else ->
            -550f..450f to listOf(333f, 167f, 0f, -167f, -333f, -500f)
    }
}

@Composable
private fun InlineTimelineCurveGraphCanvas(
    project: VideoProject,
    selectedClip: TimelineClip?,
    property: KeyframeProperty,
    leftInsetPx: Float,
    pxPerMs: Float,
    pxPerSec: Float,
    onUpdateKeyframeNode: (KeyframeProperty, KeyframeNode) -> Unit,
    modifier: Modifier = Modifier
) {
    val (range, ticks) = remember(property) { inlineCurveRangeAndTicks(property) }
    val minVal = range.start
    val maxVal = range.endInclusive
    val spanVal = (maxVal - minVal).coerceAtLeast(1f)
    val nodes = remember(selectedClip, property) {
        selectedClip?.keyframes?.firstOrNull { it.property == property }?.keyframes?.sortedBy { it.timeMs }.orEmpty()
    }
    var draggedNodeId by remember { mutableStateOf<String?>(null) }

    Box(
        modifier = modifier
            .background(Color(0xFF0B0D12))
            .pointerInput(selectedClip?.id, property, nodes, pxPerMs, minVal, maxVal) {
                detectDragGestures(
                    onDragStart = { start ->
                        val clip = selectedClip ?: return@detectDragGestures
                        if (nodes.isEmpty()) return@detectDragGestures
                        val hit = nodes.minByOrNull { n ->
                            val nx = leftInsetPx + (clip.startTimeMs + n.timeMs) * pxPerMs
                            val norm = ((n.value - minVal) / spanVal).coerceIn(0f, 1f)
                            val ny = size.height * (1f - norm)
                            kotlin.math.hypot(nx - start.x, ny - start.y)
                        }
                        if (hit != null) {
                            val nx = leftInsetPx + (clip.startTimeMs + hit.timeMs) * pxPerMs
                            val norm = ((hit.value - minVal) / spanVal).coerceIn(0f, 1f)
                            val ny = size.height * (1f - norm)
                            if (kotlin.math.hypot(nx - start.x, ny - start.y) < 36.dp.toPx()) {
                                draggedNodeId = hit.id
                            }
                        }
                    },
                    onDragEnd = { draggedNodeId = null },
                    onDragCancel = { draggedNodeId = null }
                ) { change, _ ->
                    val id = draggedNodeId ?: return@detectDragGestures
                    val node = nodes.firstOrNull { it.id == id } ?: return@detectDragGestures
                    change.consume()
                    val normY = (1f - (change.position.y / size.height.coerceAtLeast(1))).coerceIn(0f, 1f)
                    val newVal = (minVal + normY * spanVal).coerceIn(minVal, maxVal)
                    onUpdateKeyframeNode(property, node.copy(value = newVal))
                }
            }
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val w = size.width
            val h = size.height
            fun valueToY(v: Float): Float {
                val norm = ((v - minVal) / spanVal).coerceIn(0f, 1f)
                return h * (1f - norm)
            }

            // Horizontal value lines + dashed blue 0 baseline
            ticks.forEach { tickVal ->
                val y = valueToY(tickVal)
                if (tickVal == 0f) {
                    drawLine(
                        color = ElectricBlueBright.copy(alpha = 0.78f),
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1.4.dp.toPx(),
                        pathEffect = PathEffect.dashPathEffect(floatArrayOf(5.dp.toPx(), 5.dp.toPx()))
                    )
                } else {
                    drawLine(
                        color = Color(0xFF1A1F2B),
                        start = Offset(0f, y),
                        end = Offset(w, y),
                        strokeWidth = 1.dp.toPx()
                    )
                }
            }

            // Vertical time grid lines
            val totalSec = (project.durationMs / 1000L).toInt() + 2
            for (s in 0..totalSec) {
                val x = leftInsetPx + s * pxPerSec
                drawLine(
                    color = Color(0xFF181C26),
                    start = Offset(x, 0f),
                    end = Offset(x, h),
                    strokeWidth = 1.dp.toPx()
                )
            }

            // Clip keyframe curve or constant baseline
            val clip = selectedClip ?: return@Canvas
            val clipStartX = leftInsetPx + clip.startTimeMs * pxPerMs
            val clipEndX = leftInsetPx + clip.endTimeMs * pxPerMs
            if (nodes.isEmpty()) {
                val baseVal = KeyframeEvaluator.getCurrentPropertyValue(clip, property, 0L)
                val y = valueToY(baseVal)
                drawLine(
                    color = CyanGraph.copy(alpha = 0.65f),
                    start = Offset(clipStartX, y),
                    end = Offset(clipEndX, y),
                    strokeWidth = 1.6.dp.toPx()
                )
            } else {
                val curvePath = Path()
                val steps = 64
                for (i in 0..steps) {
                    val tFrac = i.toFloat() / steps.toFloat()
                    val globalMs = clip.startTimeMs + (clip.durationMs * tFrac).toLong()
                    val v = KeyframeEvaluator.getCurrentPropertyValue(clip, property, globalMs - clip.startTimeMs)
                    val px = leftInsetPx + globalMs * pxPerMs
                    val py = valueToY(v)
                    if (i == 0) curvePath.moveTo(px, py) else curvePath.lineTo(px, py)
                }
                drawPath(
                    path = curvePath,
                    color = CyanGraph,
                    style = Stroke(width = 2.dp.toPx(), cap = StrokeCap.Round)
                )
                nodes.forEach { n ->
                    val nx = leftInsetPx + (clip.startTimeMs + n.timeMs) * pxPerMs
                    val ny = valueToY(n.value)
                    drawCircle(color = Color.White, radius = 5.5.dp.toPx(), center = Offset(nx, ny))
                    drawCircle(color = CyanGraph, radius = 3.8.dp.toPx(), center = Offset(nx, ny))
                }
            }
        }
    }
}

@Composable
private fun InlineCurveYAxisOverlay(
    property: KeyframeProperty,
    onOpenEasings: () -> Unit,
    modifier: Modifier = Modifier
) {
    val (range, ticks) = remember(property) { inlineCurveRangeAndTicks(property) }
    val minVal = range.start
    val maxVal = range.endInclusive
    val spanVal = (maxVal - minVal).coerceAtLeast(1f)

    androidx.compose.foundation.layout.BoxWithConstraints(modifier = modifier) {
        val h = maxHeight
        ticks.forEach { tickVal ->
            val norm = ((tickVal - minVal) / spanVal).coerceIn(0f, 1f)
            val fractionFromTop = (1f - norm).coerceIn(0.04f, 0.94f)
            val yDp = (h * fractionFromTop - 7.dp).coerceAtLeast(2.dp)
            Text(
                text = tickVal.toInt().toString(),
                fontFamily = JetBrainsMonoFontFamily,
                fontSize = 11.sp,
                color = if (tickVal == 0f) Color(0xFFD1D5DB) else TextSecondary,
                modifier = Modifier
                    .align(Alignment.TopStart)
                    .padding(start = 8.dp)
                    .offset(y = yDp)
            )
        }

        // Compact "Easings" jump pill at top-right to open 22 Easing Presets sheet
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(8.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xCC161B26))
                .border(1.dp, EditorBorderSubtle, RoundedCornerShape(12.dp))
                .clickable(onClick = onOpenEasings)
                .padding(horizontal = 10.dp, vertical = 4.dp)
                .testTag("inline_curve_easings_btn")
        ) {
            Text(
                text = "Easings",
                color = CyanGraph,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold
            )
        }
    }
}

@Composable
private fun LeftControlSquare(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    highlighted: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .height(32.dp)
            .clip(RoundedCornerShape(7.dp))
            .background(Color(0xFF171B24))
            .border(1.dp, if (highlighted) Color(0xFF4B5563) else EditorBorderSubtle, RoundedCornerShape(7.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = description, tint = Color(0xFFD1D5DB), modifier = Modifier.size(17.dp))
    }
}

@Composable
private fun TrackPropertyTreeRow(
    title: String,
    expanded: Boolean,
    hasChevronDownWhenExpanded: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(34.dp)
            .background(Color(0xFF12151E))
            .border(0.5.dp, EditorDivider)
            .clickable(onClick = onClick)
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = if (expanded && hasChevronDownWhenExpanded) Icons.Default.KeyboardArrowDown else Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(16.dp)
        )
        Spacer(modifier = Modifier.width(4.dp))
        Text(title, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
private fun TimelineClipBlock(
    clip: TimelineClip,
    selected: Boolean,
    isLocked: Boolean,
    mediaProbeAndCache: MediaProbeAndCache,
    modifier: Modifier = Modifier,
    onClick: () -> Unit,
    onDragMove: (Float) -> Unit,
    onDragTrimRight: (Float) -> Unit
) {
    var thumb by remember(clip.id, clip.sourceUri) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(clip.id, clip.sourceUri) {
        val uri = clip.sourceUri ?: return@LaunchedEffect
        if (clip.type == ClipType.VIDEO) {
            thumb = mediaProbeAndCache.getVideoThumbnail(uri, clip.trimStartMs * 1000L, 120)
        } else if (clip.type == ClipType.IMAGE) {
            thumb = mediaProbeAndCache.getImageThumbnail(uri, 120)
        }
    }

    val bgColor = when (clip.type) {
        ClipType.AUDIO -> Color(0xFF0E2922)
        ClipType.TEXT -> Color(0xFF241B3B)
        ClipType.SHAPE -> Color(0xFF2B2111)
        ClipType.ADJUSTMENT, ClipType.LIGHT -> Color(0xFF33182B)
        ClipType.CAMERA, ClipType.THREE_D_MESH -> Color(0xFF132A38)
        ClipType.NULL_OBJECT, ClipType.SIMULATION -> Color(0xFF2E2216)
        else -> Color(0xFF1B2436)
    }

    Box(
        modifier = modifier
            .clip(RoundedCornerShape(6.dp))
            .background(bgColor)
            .border(
                width = if (selected) 2.dp else 1.dp,
                color = if (selected) Color.White else EditorBorderSubtle,
                shape = RoundedCornerShape(6.dp)
            )
            .clickable(onClick = onClick)
            .then(
                if (!isLocked) {
                    Modifier.pointerInput(clip.id) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            onDragMove(dragAmount.x)
                        }
                    }
                } else Modifier
            )
            .clipToBounds()
    ) {
        // Video/Image filmstrip thumbnail background
        val bmp = thumb
        if (bmp != null) {
            Row(modifier = Modifier.fillMaxSize()) {
                repeat(4) {
                    Image(
                        bitmap = bmp.asImageBitmap(),
                        contentDescription = null,
                        contentScale = ContentScale.Crop,
                        modifier = Modifier.weight(1f).fillMaxHeight(),
                        alpha = 0.55f
                    )
                }
            }
        }

        // Audio Waveform bars for Audio tracks
        if (clip.type == ClipType.AUDIO || clip.waveformSamples.isNotEmpty()) {
            val samples = clip.waveformSamples.ifEmpty { List(32) { 0.4f } }
            Canvas(modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp, vertical = 4.dp)) {
                val step = size.width / samples.size.coerceAtLeast(1)
                samples.forEachIndexed { i, amp ->
                    val h = size.height * amp
                    drawRect(
                        color = if (clip.type == ClipType.AUDIO) MintGreen.copy(alpha = 0.7f) else CyanGraph.copy(alpha = 0.45f),
                        topLeft = Offset(i * step, (size.height - h) / 2f),
                        size = Size((step * 0.65f).coerceAtLeast(1.5f), h)
                    )
                }
            }
        }

        // Yellow start handle notch matching Reference Image 1
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .width(8.dp)
                .fillMaxHeight()
                .background(AmberMarker)
        )

        // Clip label + PRX badge matching Reference Image 1 ("Video: ...  [PRX 3...]")
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 12.dp, end = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            val prefix = when (clip.type) {
                ClipType.VIDEO -> "Video: "
                ClipType.IMAGE -> "Image: "
                ClipType.AUDIO -> "Audio: "
                ClipType.TEXT -> "Text: "
                ClipType.SHAPE -> "Shape: "
                ClipType.FREEZE_FRAME -> "Freeze: "
                ClipType.ADJUSTMENT -> "Adj: "
                ClipType.CAMERA -> "Cam: "
                ClipType.NULL_OBJECT -> "Null: "
                ClipType.THREE_D_MESH -> "Mesh: "
                ClipType.LIGHT -> "Light: "
                ClipType.SIMULATION -> "Sim: "
            }
            if (clip.keyframes.any { it.keyframes.isNotEmpty() }) {
                Box(
                    modifier = Modifier
                        .size(7.dp)
                        .background(Color(0xFFD1D5DB), shape = RoundedCornerShape(1.dp))
                )
                Spacer(modifier = Modifier.width(5.dp))
            }
            Text(
                text = "$prefix${clip.title}",
                color = Color.White,
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f)
            )
            if (clip.type == ClipType.VIDEO) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(4.dp))
                        .background(EmeraldProxyBg)
                        .padding(horizontal = 4.dp, vertical = 1.dp)
                ) {
                    Text(clip.proxyLabel, color = EmeraldProxyText, fontSize = 9.sp, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Right trim handle when clip is selected
        if (selected && !isLocked) {
            Box(
                modifier = Modifier
                    .align(Alignment.CenterEnd)
                    .width(12.dp)
                    .fillMaxHeight()
                    .background(Color.White.copy(alpha = 0.85f))
                    .pointerInput(clip.id) {
                        detectDragGestures { change, dragAmount ->
                            change.consume()
                            onDragTrimRight(dragAmount.x)
                        }
                    }
            )
        }
    }
}
