package com.example.ui.editor.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.StarBorder
import androidx.compose.material.icons.filled.Timeline
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.EasingPreset
import com.example.data.models.EasingPresetCatalog
import com.example.data.models.InterpolationType
import com.example.data.models.KeyframeNode
import com.example.data.models.KeyframeProperty
import com.example.data.models.TimelineClip
import com.example.editor.keyframes.KeyframeEvaluator
import com.example.ui.editor.formatTimeMs
import com.example.ui.theme.AmberMarker
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.CyanGraph
import com.example.ui.theme.EditorBorderSubtle
import com.example.ui.theme.EditorCardBg
import com.example.ui.theme.EditorDivider
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.PlayheadRed
import com.example.ui.theme.TextSecondary
import kotlin.math.hypot

@Composable
fun KeyframeCurveGraphPanel(
    clip: TimelineClip?,
    playheadMs: Long,
    property: KeyframeProperty,
    subMode: Int,
    favoriteEasings: Set<String>,
    onChangeSubMode: (Int) -> Unit,
    onBack: () -> Unit,
    onSelectProperty: (KeyframeProperty) -> Unit,
    onAddOrToggleKeyframe: (KeyframeProperty) -> Unit,
    onUpdateKeyframeNode: (KeyframeProperty, KeyframeNode) -> Unit,
    onApplyEasingCurve: (KeyframeProperty, Float, Float, Float, Float) -> Unit,
    onToggleFavoriteEasing: (String) -> Unit,
    onSeek: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    var verticalZoom by remember { mutableFloatStateOf(1f) }
    var horizontalZoom by remember { mutableFloatStateOf(1f) }

    val track = clip?.keyframes?.firstOrNull { it.property == property }
    val nodes = track?.keyframes?.sortedBy { it.timeMs } ?: emptyList()
    var selectedNodeId by remember(nodes) { mutableStateOf(nodes.firstOrNull()?.id) }
    val selectedNode = nodes.firstOrNull { it.id == selectedNodeId } ?: nodes.lastOrNull()

    // Live interactive Bezier control points for the Easing Library left preview
    var cp1X by remember(selectedNode?.id) { mutableFloatStateOf(selectedNode?.cp1X ?: 0.33f) }
    var cp1Y by remember(selectedNode?.id) { mutableFloatStateOf(selectedNode?.cp1Y ?: 0.33f) }
    var cp2X by remember(selectedNode?.id) { mutableFloatStateOf(selectedNode?.cp2X ?: 0.66f) }
    var cp2Y by remember(selectedNode?.id) { mutableFloatStateOf(selectedNode?.cp2Y ?: 0.66f) }
    var selectedPresetId by remember { mutableStateOf("linear") }
    var libraryTab by remember { mutableIntStateOf(0) } // 0=Library, 1=Favs

    Row(
        modifier = modifier
            .fillMaxWidth()
            .background(Color(0xFF0E1118))
    ) {
        // Left vertical strip matching Reference Images (15-00-34, 15-00-43, 15-00-46): [<- | Graph View | Easing Library]
        Column(
            modifier = Modifier
                .width(52.dp)
                .fillMaxHeight()
                .background(Color(0xFF12151C))
                .border(0.5.dp, EditorDivider)
                .padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = Color.White,
                modifier = Modifier
                    .size(22.dp)
                    .clickable(onClick = onBack)
                    .testTag("graph_back_button")
            )
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (subMode == 0) Color(0xFF152340) else Color(0xFF1B1E28))
                    .border(1.5.dp, if (subMode == 0) ElectricBlueBright else EditorBorderSubtle, RoundedCornerShape(8.dp))
                    .clickable { onChangeSubMode(0) }
                    .testTag("keyframe_graph_view_btn"),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.Timeline, contentDescription = "Graph View", tint = if (subMode == 0) ElectricBlueBright else TextSecondary, modifier = Modifier.size(18.dp))
            }
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(if (subMode == 1) Color(0xFF152340) else Color(0xFF1B1E28))
                    .border(1.5.dp, if (subMode == 1) ElectricBlueBright else EditorBorderSubtle, RoundedCornerShape(8.dp))
                    .clickable { onChangeSubMode(1) }
                    .testTag("keyframe_easing_library_btn"),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.ShowChart, contentDescription = "Easing Library", tint = if (subMode == 1) ElectricBlueBright else TextSecondary, modifier = Modifier.size(18.dp))
            }
        }

        if (subMode == 0) {
            // GRAPH / SPLINE VIEW matching 15-00-34
            val minY = (property.defaultMin * 0.05f - 0.6f) / verticalZoom
            val maxY = (property.defaultMax * 0.05f + 4.8f) / verticalZoom
            val yLabels = List(8) { i -> maxY - (maxY - minY) * (i / 7f) }

            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Top Time Bar matching 15-00-34 (00:00 ... 00:01)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(28.dp)
                            .background(Color(0xFF0C0F16))
                            .padding(start = 46.dp, end = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        val dur = (clip?.durationMs ?: 5000L).coerceAtLeast(1000L)
                        Text(formatTimeMs(0L), fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = TextSecondary)
                        Text(property.displayName, fontSize = 10.5.sp, color = CyanAccent, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable {
                            val nextIdx = (KeyframeProperty.entries.indexOf(property) + 1) % KeyframeProperty.entries.size
                            onSelectProperty(KeyframeProperty.entries[nextIdx])
                        })
                        Text(formatTimeMs((dur / horizontalZoom).toLong()), fontFamily = JetBrainsMonoFontFamily, fontSize = 10.sp, color = TextSecondary)
                        Icon(
                            imageVector = Icons.Default.Diamond,
                            contentDescription = "Toggle Keyframe",
                            tint = AmberMarker,
                            modifier = Modifier.size(16.dp).clickable { onAddOrToggleKeyframe(property) }
                        )
                    }

                    // Interactive Coordinate Grid Canvas
                    Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                        Canvas(
                            modifier = Modifier
                                .fillMaxSize()
                                .pointerInput(clip?.id, property, nodes, verticalZoom, horizontalZoom) {
                                    detectDragGestures { change, dragAmount ->
                                        change.consume()
                                        val c = clip ?: return@detectDragGestures
                                        val node = selectedNode ?: return@detectDragGestures
                                        val valDelta = -(dragAmount.y / size.height.coerceAtLeast(1)) * (maxY - minY)
                                        val timeDelta = ((dragAmount.x / size.width.coerceAtLeast(1)) * (c.durationMs / horizontalZoom)).toLong()
                                        onUpdateKeyframeNode(
                                            property,
                                            node.copy(
                                                timeMs = (node.timeMs + timeDelta).coerceIn(0L, c.durationMs),
                                                value = (node.value + valDelta).coerceIn(property.defaultMin, property.defaultMax)
                                            )
                                        )
                                    }
                                }
                        ) {
                            val chartLeft = 42.dp.toPx()
                            val chartW = (size.width - chartLeft).coerceAtLeast(1f)
                            val chartH = size.height

                            for (i in 0..7) {
                                val y = chartH * (i / 7f)
                                drawLine(Color(0xFF1A1F2B), Offset(chartLeft, y), Offset(size.width, y), strokeWidth = 1.dp.toPx())
                            }
                            for (c in 0..4) {
                                val x = chartLeft + chartW * (c / 4f)
                                drawLine(Color(0xFF1A1F2B), Offset(x, 0f), Offset(x, chartH), strokeWidth = 1.dp.toPx())
                            }

                            val dur = ((clip?.durationMs ?: 5000L).coerceAtLeast(1L).toFloat() / horizontalZoom).coerceAtLeast(300f)
                            fun xFor(tMs: Long) = chartLeft + (tMs / dur).coerceIn(0f, 1f) * chartW
                            fun yFor(v: Float) = (1f - ((v - minY) / (maxY - minY)).coerceIn(0f, 1f)) * chartH

                            // Red vertical playhead line with red dot cap matching 15-00-34
                            val localPlay = if (clip != null) (playheadMs - clip.startTimeMs).coerceIn(0L, clip.durationMs) else 0L
                            val phX = xFor(localPlay)
                            drawLine(PlayheadRed, Offset(phX, 0f), Offset(phX, chartH), strokeWidth = 2.dp.toPx())
                            drawCircle(PlayheadRed, radius = 4.dp.toPx(), center = Offset(phX, 4.dp.toPx()))

                            if (nodes.isNotEmpty()) {
                                val curvePath = Path()
                                val first = nodes.first()
                                curvePath.moveTo(xFor(first.timeMs), yFor(first.value))
                                for (i in 0 until nodes.size - 1) {
                                    val a = nodes[i]
                                    val b = nodes[i + 1]
                                    val ax = xFor(a.timeMs)
                                    val ay = yFor(a.value)
                                    val bx = xFor(b.timeMs)
                                    val by = yFor(b.value)
                                    if (a.interpolation == InterpolationType.LINEAR) {
                                        curvePath.lineTo(bx, by)
                                    } else {
                                        val c1x = ax + (bx - ax) * a.cp1X
                                        val c1y = ay + (by - ay) * a.cp1Y
                                        val c2x = ax + (bx - ax) * a.cp2X
                                        val c2y = ay + (by - ay) * a.cp2Y
                                        curvePath.cubicTo(c1x, c1y, c2x, c2y, bx, by)
                                        // Cyan & Red control dots along spline matching 15-00-34
                                        drawCircle(CyanAccent.copy(alpha = 0.25f), radius = 9.dp.toPx(), center = Offset(c1x, c1y))
                                        drawCircle(CyanAccent, radius = 4.dp.toPx(), center = Offset(c1x, c1y))
                                        drawCircle(PlayheadRed.copy(alpha = 0.28f), radius = 9.dp.toPx(), center = Offset(c2x, c2y))
                                        drawCircle(PlayheadRed, radius = 4.dp.toPx(), center = Offset(c2x, c2y))
                                    }
                                }
                                drawPath(curvePath, ElectricBlueBright, style = Stroke(2.2.dp.toPx(), cap = StrokeCap.Round))

                                // Diamond keyframe markers (yellow with teal glow)
                                nodes.forEach { n ->
                                    val nx = xFor(n.timeMs)
                                    val ny = yFor(n.value)
                                    val isSel = n.id == selectedNode?.id
                                    drawCircle(
                                        color = if (isSel) CyanGraph.copy(alpha = 0.35f) else AmberMarker.copy(alpha = 0.2f),
                                        radius = 12.dp.toPx(),
                                        center = Offset(nx, ny)
                                    )
                                    val d = 5.5.dp.toPx()
                                    val diamond = Path().apply {
                                        moveTo(nx, ny - d)
                                        lineTo(nx + d, ny)
                                        lineTo(nx, ny + d)
                                        lineTo(nx - d, ny)
                                        close()
                                    }
                                    drawPath(diamond, AmberMarker)
                                    drawCircle(Color.White, radius = 1.8.dp.toPx(), center = Offset(nx, ny))
                                }
                            }
                        }

                        // Y-axis numerical labels matching 15-00-34
                        Column(
                            modifier = Modifier.fillMaxHeight().padding(start = 6.dp, top = 4.dp, bottom = 6.dp),
                            verticalArrangement = Arrangement.SpaceBetween
                        ) {
                            yLabels.forEach { v ->
                                Text(
                                    text = "%.1f".format(v),
                                    fontFamily = JetBrainsMonoFontFamily,
                                    fontSize = 10.sp,
                                    color = TextSecondary
                                )
                            }
                        }

                        // Bottom-Right Horizontal [- | +] and Vertical [+ / -] Zoom Controls matching 15-00-34
                        Row(
                            modifier = Modifier.align(Alignment.BottomEnd).padding(10.dp),
                            verticalAlignment = Alignment.Bottom,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Row(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xDD141822))
                                    .border(1.dp, EditorBorderSubtle, RoundedCornerShape(8.dp)),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    Icons.Default.Remove,
                                    contentDescription = "Zoom Out Horizontal",
                                    tint = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp).size(18.dp).clickable {
                                        horizontalZoom = (horizontalZoom * 0.8f).coerceIn(0.4f, 4f)
                                    }
                                )
                                Box(modifier = Modifier.width(1.dp).height(18.dp).background(EditorDivider))
                                Icon(
                                    Icons.Default.Add,
                                    contentDescription = "Zoom In Horizontal",
                                    tint = Color.White,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp).size(18.dp).clickable {
                                        horizontalZoom = (horizontalZoom * 1.25f).coerceIn(0.4f, 4f)
                                    }
                                )
                            }
                            Column(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xDD141822))
                                    .border(1.dp, EditorBorderSubtle, RoundedCornerShape(8.dp)),
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                Icon(
                                    Icons.Default.Add,
                                    contentDescription = "Zoom In Vertical",
                                    tint = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp).size(18.dp).clickable {
                                        verticalZoom = (verticalZoom * 1.25f).coerceIn(0.4f, 4f)
                                    }
                                )
                                Box(modifier = Modifier.width(18.dp).height(1.dp).background(EditorDivider))
                                Icon(
                                    Icons.Default.Remove,
                                    contentDescription = "Zoom Out Vertical",
                                    tint = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp).size(18.dp).clickable {
                                        verticalZoom = (verticalZoom * 0.8f).coerceIn(0.4f, 4f)
                                    }
                                )
                            }
                        }
                    }
                }
            }
        } else {
            // EASING LIBRARY VIEW matching 15-00-43 & 15-00-46!
            Row(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxHeight()
                    .padding(8.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                // Left Live Bezier Editor Column (~46%)
                Column(
                    modifier = Modifier
                        .weight(0.47f)
                        .fillMaxHeight(),
                    verticalArrangement = Arrangement.SpaceBetween
                ) {
                    // Draggable Bezier Grid Box with 2 Yellow Control Handles
                    var draggingHandle by remember { mutableIntStateOf(0) } // 1=cp1, 2=cp2
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .background(Color(0xFF0A0C12))
                            .border(1.dp, EditorBorderSubtle, RoundedCornerShape(12.dp))
                            .pointerInput(Unit) {
                                detectDragGestures(
                                    onDragStart = { start ->
                                        val pad = 18.dp.toPx()
                                        val w = (size.width - pad * 2).coerceAtLeast(1f)
                                        val h = (size.height - pad * 2).coerceAtLeast(1f)
                                        val h1 = Offset(pad + cp1X * w, pad + (1f - cp1Y) * h)
                                        val h2 = Offset(pad + cp2X * w, pad + (1f - cp2Y) * h)
                                        val d1 = hypot(start.x - h1.x, start.y - h1.y)
                                        val d2 = hypot(start.x - h2.x, start.y - h2.y)
                                        draggingHandle = if (d1 <= d2) 1 else 2
                                    },
                                    onDragEnd = { draggingHandle = 0 }
                                ) { change, dragAmount ->
                                    change.consume()
                                    val pad = 18.dp.toPx()
                                    val w = (size.width - pad * 2).coerceAtLeast(1f)
                                    val h = (size.height - pad * 2).coerceAtLeast(1f)
                                    val dx = dragAmount.x / w
                                    val dy = -dragAmount.y / h
                                    if (draggingHandle == 1) {
                                        cp1X = (cp1X + dx).coerceIn(0f, 1f)
                                        cp1Y = (cp1Y + dy).coerceIn(-0.4f, 1.4f)
                                    } else if (draggingHandle == 2) {
                                        cp2X = (cp2X + dx).coerceIn(0f, 1f)
                                        cp2Y = (cp2Y + dy).coerceIn(-0.4f, 1.4f)
                                    }
                                }
                            }
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val pad = 18.dp.toPx()
                            val w = (size.width - pad * 2).coerceAtLeast(1f)
                            val h = (size.height - pad * 2).coerceAtLeast(1f)

                            // 4x4 dark grid
                            for (i in 0..4) {
                                val gx = pad + w * (i / 4f)
                                val gy = pad + h * (i / 4f)
                                drawLine(Color(0xFF171B24), Offset(gx, pad), Offset(gx, pad + h), strokeWidth = 1.dp.toPx())
                                drawLine(Color(0xFF171B24), Offset(pad, gy), Offset(pad + w, gy), strokeWidth = 1.dp.toPx())
                            }

                            val p0 = Offset(pad, pad + h)
                            val p3 = Offset(pad + w, pad)
                            val c1 = Offset(pad + cp1X * w, pad + (1f - cp1Y) * h)
                            val c2 = Offset(pad + cp2X * w, pad + (1f - cp2Y) * h)

                            // Tangent lines
                            drawLine(Color(0xFF4B5563), p0, c1, strokeWidth = 1.5.dp.toPx())
                            drawLine(Color(0xFF4B5563), p3, c2, strokeWidth = 1.5.dp.toPx())

                            // Crisp White Cubic Bezier Curve
                            val path = Path().apply {
                                moveTo(p0.x, p0.y)
                                cubicTo(c1.x, c1.y, c2.x, c2.y, p3.x, p3.y)
                            }
                            drawPath(path, Color.White, style = Stroke(2.8.dp.toPx(), cap = StrokeCap.Round))

                            // Endpoints & Yellow Draggable Handles matching 15-00-43
                            drawCircle(Color.White, radius = 4.dp.toPx(), center = p0)
                            drawCircle(Color.White, radius = 4.dp.toPx(), center = p3)
                            drawCircle(AmberMarker, radius = 6.5.dp.toPx(), center = c1)
                            drawCircle(AmberMarker, radius = 6.5.dp.toPx(), center = c2)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // Numeric Bezier Readout + Reset Pill: [0.33, 0.33, 0.66, 0.66   ↺]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(34.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF171A23))
                            .border(1.dp, EditorBorderSubtle, RoundedCornerShape(8.dp))
                            .padding(horizontal = 10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${"%.2f".format(cp1X)}, ${"%.2f".format(cp1Y)}, ${"%.2f".format(cp2X)}, ${"%.2f".format(cp2Y)}",
                            color = Color.White,
                            fontSize = 11.5.sp,
                            fontFamily = JetBrainsMonoFontFamily,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f)
                        )
                        Icon(
                            imageVector = Icons.Default.Refresh,
                            contentDescription = "Reset Curve",
                            tint = TextSecondary,
                            modifier = Modifier.size(16.dp).clickable {
                                cp1X = 0.33f; cp1Y = 0.33f; cp2X = 0.66f; cp2Y = 0.66f
                                selectedPresetId = "linear"
                            }
                        )
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    // APPLY + Favorite Star Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(ElectricBlue)
                                .clickable { onApplyEasingCurve(property, cp1X, cp1Y, cp2X, cp2Y) }
                                .testTag("easing_apply_button"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("APPLY", color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.Bold)
                        }
                        val isFav = selectedPresetId in favoriteEasings
                        Box(
                            modifier = Modifier
                                .size(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF171A23))
                                .border(1.dp, EditorBorderSubtle, RoundedCornerShape(8.dp))
                                .clickable { onToggleFavoriteEasing(selectedPresetId) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = if (isFav) Icons.Default.Star else Icons.Default.StarBorder,
                                contentDescription = "Favorite Easing",
                                tint = if (isFav) AmberMarker else TextSecondary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                    }
                }

                // Right Easing Presets Grid Column (~53%) matching 15-00-43 & 15-00-46
                Column(modifier = Modifier.weight(0.53f).fillMaxHeight()) {
                    // Header Tabs: [ > ] [ Library ] [ ★ Favs ]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(width = 36.dp, height = 28.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(Color(0xFF171A23))
                                .border(1.dp, EditorBorderSubtle, RoundedCornerShape(7.dp))
                                .clickable { onChangeSubMode(0) },
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Back to Graph", tint = Color.White, modifier = Modifier.size(16.dp))
                        }
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(28.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(if (libraryTab == 0) Color(0xFF152038) else Color(0xFF171A23))
                                .border(1.dp, if (libraryTab == 0) ElectricBlue else EditorBorderSubtle, RoundedCornerShape(7.dp))
                                .clickable { libraryTab = 0 },
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Library", color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .height(28.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(if (libraryTab == 1) Color(0xFF152038) else Color(0xFF171A23))
                                .border(1.dp, if (libraryTab == 1) ElectricBlue else EditorBorderSubtle, RoundedCornerShape(7.dp))
                                .clickable { libraryTab = 1 },
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Icon(Icons.Default.Star, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(12.dp))
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("Favs", color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }

                    Spacer(modifier = Modifier.height(6.dp))

                    val shownPresets = remember(libraryTab, favoriteEasings) {
                        if (libraryTab == 1) EasingPresetCatalog.presets.filter { it.id in favoriteEasings }
                        else EasingPresetCatalog.presets
                    }

                    LazyVerticalGrid(
                        columns = GridCells.Fixed(3),
                        contentPadding = PaddingValues(bottom = 6.dp),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalArrangement = Arrangement.spacedBy(5.dp),
                        modifier = Modifier.fillMaxSize()
                    ) {
                        items(shownPresets, key = { it.id }) { preset ->
                            EasingPresetCard(
                                preset = preset,
                                selected = selectedPresetId == preset.id,
                                onClick = {
                                    selectedPresetId = preset.id
                                    cp1X = preset.cp1X
                                    cp1Y = preset.cp1Y
                                    cp2X = preset.cp2X
                                    cp2Y = preset.cp2Y
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EasingPresetCard(
    preset: EasingPreset,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) Color(0xFF17223B) else Color(0xFF141720))
            .border(1.dp, if (selected) ElectricBlue else EditorBorderSubtle, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 4.dp, vertical = 6.dp)
            .testTag("easing_card_${preset.id}"),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(28.dp)
                .padding(horizontal = 6.dp, vertical = 3.dp)
        ) {
            val w = size.width
            val h = size.height
            val p0 = Offset(0f, h)
            val p3 = Offset(w, 0f)
            val c1 = Offset(preset.cp1X.coerceIn(0f, 1f) * w, (1f - preset.cp1Y.coerceIn(-0.3f, 1.3f)) * h)
            val c2 = Offset(preset.cp2X.coerceIn(0f, 1f) * w, (1f - preset.cp2Y.coerceIn(-0.3f, 1.3f)) * h)
            val p = Path().apply {
                moveTo(p0.x, p0.y)
                cubicTo(c1.x, c1.y, c2.x, c2.y, p3.x, p3.y)
            }
            drawPath(p, Color.White, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
            drawCircle(Color.White, radius = 2.dp.toPx(), center = Offset(w * 0.35f, KeyframeEvaluator.solveCubicBezier(0.35f, preset.cp1X, preset.cp1Y, preset.cp2X, preset.cp2Y).let { (1f - it) * h }))
            drawCircle(Color.White, radius = 2.dp.toPx(), center = Offset(w * 0.65f, KeyframeEvaluator.solveCubicBezier(0.65f, preset.cp1X, preset.cp1Y, preset.cp2X, preset.cp2Y).let { (1f - it) * h }))
        }
        Spacer(modifier = Modifier.height(3.dp))
        Text(
            text = preset.label,
            color = if (selected) Color.White else TextSecondary,
            fontSize = 10.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
