package com.example.ui.editor.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.CallSplit
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.LinkOff
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.models.ClipCrop
import com.example.data.models.CropAspectPreset
import com.example.data.models.KeyframeProperty
import com.example.data.models.TimelineClip
import com.example.editor.keyframes.KeyframeEvaluator
import com.example.ui.editor.MTransformTool
import com.example.ui.editor.TransformAxis
import com.example.ui.editor.TransformSubTab
import com.example.ui.theme.AxisXRed
import com.example.ui.theme.AxisYGreen
import com.example.ui.theme.AxisZBlue
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EditorBorderSubtle
import com.example.ui.theme.EditorCardBg
import com.example.ui.theme.EditorDivider
import com.example.ui.theme.EditorPanelBg
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LavenderAxis
import com.example.ui.theme.MintGreen
import com.example.ui.theme.OrangeShape
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.abs
import kotlin.math.atan2
import kotlin.math.cos
import kotlin.math.min
import kotlin.math.sin

@Composable
fun TransformEditorPanel(
    clip: TimelineClip?,
    playheadMs: Long,
    activeTab: TransformSubTab,
    mTool: MTransformTool,
    activeAxis: TransformAxis,
    selectedRow: String,
    activeKeyframeProp: KeyframeProperty,
    onBack: () -> Unit,
    onSelectTab: (TransformSubTab) -> Unit,
    onSelectMTool: (MTransformTool) -> Unit,
    onSelectAxis: (TransformAxis) -> Unit,
    onSelectRow: (String) -> Unit,
    onUpdatePropValue: (KeyframeProperty, Float) -> Unit,
    onToggleScaleLock: () -> Unit,
    onResetTransform: () -> Unit,
    onToggleKeyframe: (KeyframeProperty) -> Unit,
    onPrevKeyframe: (KeyframeProperty) -> Unit,
    onNextKeyframe: (KeyframeProperty) -> Unit,
    onOpenCurveGraph: (KeyframeProperty) -> Unit,
    onUpdateCrop: (ClipCrop) -> Unit,
    onToggleFlipH: () -> Unit,
    onToggleFlipV: () -> Unit,
    onApplyPreset: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(EditorPanelBg)
    ) {
        val localMs = if (clip != null) (playheadMs - clip.startTimeMs).coerceIn(0L, clip.durationMs) else 0L
        val hasKfHere = clip?.keyframes?.firstOrNull { it.property == activeKeyframeProp }
            ?.keyframes?.any { abs(it.timeMs - localMs) < 120L } == true

        // Header bar matching 14-56-43, 14-56-53, 14-57-01, 14-57-07, 14-57-12
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(46.dp)
                .background(Color(0xFF141720))
                .padding(horizontal = 10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back to Timeline",
                tint = Color.White,
                modifier = Modifier.size(22.dp).clickable(onClick = onBack).testTag("transform_back_button")
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text("Transform", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)

            Spacer(modifier = Modifier.weight(1f))

            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.width(1.dp).height(18.dp).background(EditorDivider))
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                    contentDescription = "Previous Keyframe",
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp).clickable { onPrevKeyframe(activeKeyframeProp) }
                )
                Icon(
                    imageVector = Icons.Default.Diamond,
                    contentDescription = "Toggle Keyframe",
                    tint = if (hasKfHere) CyanAccent else TextSecondary,
                    modifier = Modifier
                        .size(22.dp)
                        .clickable { onToggleKeyframe(activeKeyframeProp) }
                        .testTag("transform_add_keyframe")
                )
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = "Next Keyframe",
                    tint = TextSecondary,
                    modifier = Modifier.size(20.dp).clickable { onNextKeyframe(activeKeyframeProp) }
                )
                Box(modifier = Modifier.width(1.dp).height(18.dp).background(EditorDivider))
            }

            Spacer(modifier = Modifier.width(10.dp))

            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF14213D))
                    .border(1.5.dp, ElectricBlue, RoundedCornerShape(8.dp))
                    .clickable { onOpenCurveGraph(activeKeyframeProp) }
                    .testTag("transform_open_curve_graph"),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.ShowChart, contentDescription = "Open Curve Graph", tint = ElectricBlueBright, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Default.Menu,
                contentDescription = "T-Transform List",
                tint = Color.White,
                modifier = Modifier.size(20.dp).clickable {
                    onSelectTab(if (activeTab == TransformSubTab.T_TRANSFORM) TransformSubTab.M_TRANSFORM else TransformSubTab.T_TRANSFORM)
                }
            )
            Spacer(modifier = Modifier.width(6.dp))
            Icon(Icons.Default.MoreVert, contentDescription = "Reset Transform", tint = Color.White, modifier = Modifier.size(20.dp).clickable(onClick = onResetTransform))
        }

        // 4 Segmented Tabs: M-Transform | T-Transform | Crop | Presets
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 8.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            TransformSubTab.entries.forEach { tab ->
                val selected = tab == activeTab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) Color(0xFF152038) else Color(0xFF171A23))
                        .border(1.dp, if (selected) ElectricBlue else EditorBorderSubtle, RoundedCornerShape(8.dp))
                        .clickable { onSelectTab(tab) }
                        .padding(vertical = 7.dp)
                        .testTag("transform_tab_${tab.name}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab.label,
                        color = if (selected) Color.White else TextSecondary,
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        }

        if (clip == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Select a clip on the timeline to transform", color = TextSecondary, fontSize = 13.sp)
            }
            return
        }

        val eval = KeyframeEvaluator.evaluate(clip, playheadMs)

        when (activeTab) {
            TransformSubTab.M_TRANSFORM -> {
                Row(modifier = Modifier.fillMaxSize()) {
                    // Left vertical navigation rail: Move / Scale / Rotate / Anchor / Fade / Reset
                    Column(
                        modifier = Modifier
                            .width(82.dp)
                            .fillMaxHeight()
                            .background(Color(0xFF10131A))
                            .padding(vertical = 6.dp),
                        verticalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            MTransformTool.entries.forEach { tool ->
                                val isSel = tool == mTool
                                val labelColor = when (tool) {
                                    MTransformTool.MOVE -> if (isSel) Color.White else Color(0xFF2DD4BF)
                                    MTransformTool.SCALE -> if (isSel) Color.White else MintGreen
                                    MTransformTool.ROTATE -> if (isSel) Color.White else OrangeShape
                                    MTransformTool.ANCHOR -> if (isSel) Color.White else LavenderAxis
                                    MTransformTool.FADE -> if (isSel) Color.White else Color(0xFF60A5FA)
                                }
                                Row(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(34.dp)
                                        .clickable { onSelectMTool(tool) }
                                        .padding(end = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .width(3.dp)
                                            .height(18.dp)
                                            .background(if (isSel) Color.White else Color.Transparent)
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Text(
                                        text = tool.label,
                                        color = labelColor,
                                        fontSize = 12.sp,
                                        fontWeight = if (isSel) FontWeight.Bold else FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                        Column {
                            HorizontalDivider(color = EditorDivider)
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(onClick = onResetTransform)
                                    .padding(horizontal = 8.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(Icons.Default.Refresh, contentDescription = "Reset", tint = Color.White, modifier = Modifier.size(14.dp))
                                Spacer(modifier = Modifier.width(4.dp))
                                Text("Reset", color = Color.White, fontSize = 11.5.sp)
                            }
                        }
                    }

                    // Right dedicated interactive surface per M-Transform tool!
                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxHeight()
                            .padding(horizontal = 10.dp, vertical = 4.dp)
                    ) {
                        when (mTool) {
                            MTransformTool.MOVE -> {
                                val tealAccent = Color(0xFF2DD4BF)
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(34.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFF14343B))
                                            .border(1.dp, tealAccent.copy(alpha = 0.55f), RoundedCornerShape(8.dp))
                                    ) {
                                        MTwoToneAxisPill("X", "%.1f".format(eval.positionX), tealAccent, activeAxis == TransformAxis.X, Color(0xFF1A464F), Modifier.weight(1f)) {
                                            onSelectAxis(TransformAxis.X)
                                        }
                                        Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(tealAccent.copy(alpha = 0.35f)))
                                        MTwoToneAxisPill("Y", "%.1f".format(eval.positionY), tealAccent, activeAxis == TransformAxis.Y, Color(0xFF1A464F), Modifier.weight(1f)) {
                                            onSelectAxis(TransformAxis.Y)
                                        }
                                    }
                                    MRightIconSquare(Icons.AutoMirrored.Filled.CallSplit, "Toggle Axis", tealAccent.copy(alpha = 0.4f)) {
                                        onSelectAxis(if (activeAxis == TransformAxis.X) TransformAxis.Y else TransformAxis.X)
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF161820))
                                        .border(1.dp, EditorBorderSubtle, RoundedCornerShape(10.dp))
                                        .pointerInput(clip.id, eval.positionX, eval.positionY) {
                                            detectDragGestures { change, dragAmount ->
                                                change.consume()
                                                onUpdatePropValue(KeyframeProperty.POSITION_X, eval.positionX + dragAmount.x * 1.4f)
                                                onUpdatePropValue(KeyframeProperty.POSITION_Y, eval.positionY + dragAmount.y * 1.4f)
                                            }
                                        }
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val cx = size.width / 2f
                                        val cy = size.height / 2f
                                        drawLine(Color(0xFF2D3342), Offset(cx, 0f), Offset(cx, size.height), strokeWidth = 1.dp.toPx())
                                        drawLine(Color(0xFF2D3342), Offset(0f, cy), Offset(size.width, cy), strokeWidth = 1.dp.toPx())
                                        val tx = (cx + (eval.positionX / 500f) * (size.width * 0.4f)).coerceIn(14f, size.width - 14f)
                                        val ty = (cy + (eval.positionY / 500f) * (size.height * 0.4f)).coerceIn(14f, size.height - 14f)
                                        drawCircle(tealAccent.copy(alpha = 0.25f), radius = 12.dp.toPx(), center = Offset(tx, ty))
                                        drawCircle(tealAccent, radius = 4.dp.toPx(), center = Offset(tx, ty))
                                    }
                                    PadResetSquareButton(
                                        borderColor = tealAccent,
                                        onClick = {
                                            onUpdatePropValue(KeyframeProperty.POSITION_X, 0f)
                                            onUpdatePropValue(KeyframeProperty.POSITION_Y, 0f)
                                        },
                                        modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
                                    )
                                }
                            }

                            MTransformTool.SCALE -> {
                                val greenAccent = MintGreen
                                val yActive = activeAxis == TransformAxis.Y && !clip.transform.scaleLocked
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(34.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFF171A23))
                                            .border(1.dp, greenAccent.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                    ) {
                                        MTwoToneAxisPill("X", "${"%.1f".format(eval.scaleX)}%", Color.White, !yActive, Color(0xFF2F5E38), Modifier.weight(1f)) {
                                            onSelectAxis(TransformAxis.X)
                                        }
                                        MTwoToneAxisPill("Y", "${"%.1f".format(eval.scaleY)}%", Color.White, yActive, Color(0xFF2F5E38), Modifier.weight(1f)) {
                                            onSelectAxis(TransformAxis.Y)
                                        }
                                    }
                                    MRightIconSquare(
                                        icon = if (clip.transform.scaleLocked) Icons.Default.Link else Icons.Default.LinkOff,
                                        description = "Scale Link",
                                        borderColor = EditorBorderSubtle,
                                        onClick = onToggleScaleLock
                                    )
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF161820))
                                        .border(1.dp, EditorBorderSubtle, RoundedCornerShape(10.dp))
                                        .pointerInput(clip.id, eval.scaleX, eval.scaleY, activeAxis, clip.transform.scaleLocked) {
                                            detectDragGestures { change, dragAmount ->
                                                change.consume()
                                                val delta = (dragAmount.x - dragAmount.y) * 0.4f
                                                if (clip.transform.scaleLocked || activeAxis != TransformAxis.Y) {
                                                    onUpdatePropValue(KeyframeProperty.SCALE_X, (eval.scaleX + delta).coerceIn(10f, 300f))
                                                } else {
                                                    onUpdatePropValue(KeyframeProperty.SCALE_Y, (eval.scaleY + delta).coerceIn(10f, 300f))
                                                }
                                            }
                                        }
                                ) {
                                    // 3 Green Vertical/Horizontal Scale Lines + 4 Corner L-Brackets matching 14-56-53!
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val cx = size.width / 2f
                                        val cy = size.height / 2f
                                        val bLen = 14.dp.toPx()
                                        val bOffX = size.width * 0.25f
                                        val bOffY = size.height * 0.28f
                                        val bracketCol = Color(0xFF4B5563)
                                        // 4 corner brackets
                                        drawLine(bracketCol, Offset(cx - bOffX, cy - bOffY), Offset(cx - bOffX + bLen, cy - bOffY), 1.5.dp.toPx())
                                        drawLine(bracketCol, Offset(cx - bOffX, cy - bOffY), Offset(cx - bOffX, cy - bOffY + bLen), 1.5.dp.toPx())
                                        drawLine(bracketCol, Offset(cx + bOffX, cy - bOffY), Offset(cx + bOffX - bLen, cy - bOffY), 1.5.dp.toPx())
                                        drawLine(bracketCol, Offset(cx + bOffX, cy - bOffY), Offset(cx + bOffX, cy - bOffY + bLen), 1.5.dp.toPx())
                                        drawLine(bracketCol, Offset(cx - bOffX, cy + bOffY), Offset(cx - bOffX + bLen, cy + bOffY), 1.5.dp.toPx())
                                        drawLine(bracketCol, Offset(cx - bOffX, cy + bOffY), Offset(cx - bOffX, cy + bOffY - bLen), 1.5.dp.toPx())
                                        drawLine(bracketCol, Offset(cx + bOffX, cy + bOffY), Offset(cx + bOffX - bLen, cy + bOffY), 1.5.dp.toPx())
                                        drawLine(bracketCol, Offset(cx + bOffX, cy + bOffY), Offset(cx + bOffX, cy + bOffY - bLen), 1.5.dp.toPx())

                                        // 3 green guide bars matching 14-56-53
                                        val spacing = 22.dp.toPx()
                                        for (i in -1..1) {
                                            val x = cx + i * spacing
                                            drawLine(
                                                color = Color(0xFF4B8356),
                                                start = Offset(x, cy - bOffY * 0.85f),
                                                end = Offset(x, cy + bOffY * 0.85f),
                                                strokeWidth = 2.dp.toPx(),
                                                cap = StrokeCap.Round
                                            )
                                        }
                                    }
                                    PadResetSquareButton(
                                        borderColor = greenAccent,
                                        onClick = {
                                            onUpdatePropValue(KeyframeProperty.SCALE_X, 100f)
                                            onUpdatePropValue(KeyframeProperty.SCALE_Y, 100f)
                                        },
                                        modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
                                    )
                                }
                            }

                            MTransformTool.ROTATE -> {
                                val amber = Color(0xFFD99B38)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(34.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(0xFF5C4422))
                                        .border(1.dp, amber.copy(alpha = 0.55f), RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("${eval.rotationZ.toInt()}°", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF161820))
                                        .border(1.dp, EditorBorderSubtle, RoundedCornerShape(10.dp))
                                        .pointerInput(clip.id) {
                                            detectDragGestures { change, _ ->
                                                change.consume()
                                                val cx = size.width / 2f
                                                val cy = size.height / 2f
                                                val rad = atan2(change.position.y - cy, change.position.x - cx)
                                                val deg = Math.toDegrees(rad.toDouble()).toFloat() + 90f
                                                val normalized = ((deg + 540f) % 360f) - 180f
                                                onUpdatePropValue(KeyframeProperty.ROTATION_Z, normalized)
                                            }
                                        }
                                ) {
                                    // Exact Rotary Dial from 14-57-01
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val cx = size.width / 2f
                                        val cy = size.height / 2f
                                        val r = min(size.width, size.height) * 0.36f
                                        drawCircle(Color(0xFF4B5563), radius = r, center = Offset(cx, cy), style = Stroke(1.5.dp.toPx()))
                                        // 4 cardinal ticks
                                        for (a in listOf(0f, 90f, 180f, 270f)) {
                                            val rad = Math.toRadians(a.toDouble())
                                            val ix = cx + cos(rad).toFloat() * (r - 4.dp.toPx())
                                            val iy = cy + sin(rad).toFloat() * (r - 4.dp.toPx())
                                            val ox = cx + cos(rad).toFloat() * (r + 3.dp.toPx())
                                            val oy = cy + sin(rad).toFloat() * (r + 3.dp.toPx())
                                            drawLine(Color(0xFF4B5563), Offset(ix, iy), Offset(ox, oy), strokeWidth = 1.dp.toPx())
                                        }
                                        val needleRad = Math.toRadians((eval.rotationZ - 90f).toDouble())
                                        val knob = Offset(cx + cos(needleRad).toFloat() * r, cy + sin(needleRad).toFloat() * r)
                                        drawLine(amber, Offset(cx, cy), knob, strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
                                        drawCircle(Color(0xFF9CA3AF), radius = 3.dp.toPx(), center = Offset(cx, cy))
                                        drawCircle(amber.copy(alpha = 0.45f), radius = 10.dp.toPx(), center = knob)
                                        drawCircle(amber, radius = 5.5.dp.toPx(), center = knob)
                                    }
                                    PadResetSquareButton(
                                        borderColor = Color(0xFF4B5563),
                                        onClick = { onUpdatePropValue(KeyframeProperty.ROTATION_Z, 0f) },
                                        modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
                                    )
                                }
                            }

                            MTransformTool.ANCHOR -> {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                                ) {
                                    Row(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(34.dp)
                                            .clip(RoundedCornerShape(8.dp))
                                            .background(Color(0xFF493E69))
                                            .border(1.dp, LavenderAxis.copy(alpha = 0.5f), RoundedCornerShape(8.dp))
                                    ) {
                                        MTwoToneAxisPill("X", "${eval.anchorX.toInt()}", LavenderAxis, activeAxis == TransformAxis.X, Color(0xFF56487D), Modifier.weight(1f)) {
                                            onSelectAxis(TransformAxis.X)
                                        }
                                        Box(modifier = Modifier.width(1.dp).fillMaxHeight().background(Color(0xFF6E5FA0)))
                                        MTwoToneAxisPill("Y", "${eval.anchorY.toInt()}", LavenderAxis, activeAxis == TransformAxis.Y, Color(0xFF56487D), Modifier.weight(1f)) {
                                            onSelectAxis(TransformAxis.Y)
                                        }
                                    }
                                    MRightIconSquare(Icons.AutoMirrored.Filled.CallSplit, "Toggle Axis", EditorBorderSubtle) {
                                        onSelectAxis(if (activeAxis == TransformAxis.X) TransformAxis.Y else TransformAxis.X)
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF161820))
                                        .border(1.dp, EditorBorderSubtle, RoundedCornerShape(10.dp))
                                        .pointerInput(clip.id, eval.anchorX, eval.anchorY) {
                                            detectDragGestures { change, dragAmount ->
                                                change.consume()
                                                onUpdatePropValue(KeyframeProperty.ANCHOR_X, eval.anchorX + dragAmount.x * 0.8f)
                                                onUpdatePropValue(KeyframeProperty.ANCHOR_Y, eval.anchorY + dragAmount.y * 0.8f)
                                            }
                                        }
                                ) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val cx = size.width / 2f
                                        val cy = size.height / 2f
                                        drawLine(Color(0xFF2D3342), Offset(cx, 0f), Offset(cx, size.height), strokeWidth = 1.dp.toPx())
                                        drawLine(Color(0xFF2D3342), Offset(0f, cy), Offset(size.width, cy), strokeWidth = 1.dp.toPx())
                                        val tx = (cx + (eval.anchorX / 400f) * (size.width * 0.4f)).coerceIn(14f, size.width - 14f)
                                        val ty = (cy + (eval.anchorY / 400f) * (size.height * 0.4f)).coerceIn(14f, size.height - 14f)
                                        drawCircle(Color(0xFF6B7280), radius = 10.dp.toPx(), center = Offset(tx, ty), style = Stroke(1.5.dp.toPx()))
                                        drawCircle(Color(0xFF9CA3AF), radius = 3.5.dp.toPx(), center = Offset(tx, ty))
                                    }
                                    PadResetSquareButton(
                                        borderColor = Color(0xFF4B5563),
                                        onClick = {
                                            onUpdatePropValue(KeyframeProperty.ANCHOR_X, 0f)
                                            onUpdatePropValue(KeyframeProperty.ANCHOR_Y, 0f)
                                        },
                                        modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
                                    )
                                }
                            }

                            MTransformTool.FADE -> {
                                val fadeSlate = Color(0xFF4F6B7A)
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(34.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(fadeSlate)
                                        .border(1.dp, Color(0xFF6B8A9C), RoundedCornerShape(8.dp)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("${eval.opacity.toInt()}%", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .fillMaxWidth()
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(0xFF161820))
                                        .border(1.dp, EditorBorderSubtle, RoundedCornerShape(10.dp))
                                        .pointerInput(clip.id, eval.opacity) {
                                            detectDragGestures { change, dragAmount ->
                                                change.consume()
                                                onUpdatePropValue(KeyframeProperty.OPACITY, (eval.opacity + dragAmount.x * 0.35f).coerceIn(0f, 100f))
                                            }
                                        }
                                ) {
                                    // Horizontal Capsule Opacity Bar matching 14-57-12
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val barW = size.width * 0.72f
                                        val barH = 22.dp.toPx()
                                        val left = (size.width - barW) / 2f
                                        val top = size.height * 0.62f
                                        drawRoundRect(
                                            color = Color(0xFF232834),
                                            topLeft = Offset(left, top),
                                            size = Size(barW, barH),
                                            cornerRadius = CornerRadius(6.dp.toPx())
                                        )
                                        val fillW = barW * (eval.opacity / 100f).coerceIn(0f, 1f)
                                        drawRoundRect(
                                            color = Color(0xFF5D7F8E),
                                            topLeft = Offset(left, top),
                                            size = Size(fillW, barH),
                                            cornerRadius = CornerRadius(6.dp.toPx())
                                        )
                                        val handleX = left + fillW
                                        drawLine(
                                            color = Color.White,
                                            start = Offset(handleX, top - 3.dp.toPx()),
                                            end = Offset(handleX, top + barH + 3.dp.toPx()),
                                            strokeWidth = 2.dp.toPx()
                                        )
                                    }
                                    PadResetSquareButton(
                                        borderColor = Color(0xFF4B5563),
                                        onClick = { onUpdatePropValue(KeyframeProperty.OPACITY, 100f) },
                                        modifier = Modifier.align(Alignment.TopEnd).padding(8.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }

            TransformSubTab.T_TRANSFORM -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    val anchorProp = when (activeAxis) {
                        TransformAxis.X -> KeyframeProperty.ANCHOR_X
                        TransformAxis.Y -> KeyframeProperty.ANCHOR_Y
                        TransformAxis.Z -> KeyframeProperty.ANCHOR_Z
                    }
                    val anchorVal = when (activeAxis) {
                        TransformAxis.X -> eval.anchorX
                        TransformAxis.Y -> eval.anchorY
                        TransformAxis.Z -> eval.anchorZ
                    }
                    RulerParameterRow(
                        label = "Anchor",
                        valueText = "%.1f".format(anchorVal),
                        value = anchorVal,
                        minVal = -400f,
                        maxVal = 400f,
                        selected = selectedRow == "Anchor",
                        showAxes = true,
                        activeAxis = activeAxis,
                        onSelectRow = { onSelectRow("Anchor") },
                        onSelectAxis = onSelectAxis,
                        onValueChange = { onUpdatePropValue(anchorProp, it) },
                        onReset = { onUpdatePropValue(anchorProp, 0f) }
                    )

                    val posProp = when (activeAxis) {
                        TransformAxis.X -> KeyframeProperty.POSITION_X
                        TransformAxis.Y -> KeyframeProperty.POSITION_Y
                        TransformAxis.Z -> KeyframeProperty.POSITION_Z
                    }
                    val posVal = when (activeAxis) {
                        TransformAxis.X -> eval.positionX
                        TransformAxis.Y -> eval.positionY
                        TransformAxis.Z -> eval.positionZ
                    }
                    RulerParameterRow(
                        label = "Position",
                        valueText = "%.1f".format(posVal),
                        value = posVal,
                        minVal = -600f,
                        maxVal = 600f,
                        selected = selectedRow == "Position",
                        showAxes = true,
                        activeAxis = activeAxis,
                        onSelectRow = { onSelectRow("Position") },
                        onSelectAxis = onSelectAxis,
                        onValueChange = { onUpdatePropValue(posProp, it) },
                        onReset = { onUpdatePropValue(posProp, 0f) }
                    )

                    RulerParameterRow(
                        label = "Scale",
                        valueText = "${eval.scaleX.toInt()}",
                        value = eval.scaleX,
                        minVal = 10f,
                        maxVal = 300f,
                        selected = selectedRow == "Scale",
                        showScaleLink = true,
                        scaleLocked = clip.transform.scaleLocked,
                        onToggleScaleLink = onToggleScaleLock,
                        onSelectRow = { onSelectRow("Scale") },
                        onValueChange = { onUpdatePropValue(KeyframeProperty.SCALE_X, it) },
                        onReset = { onUpdatePropValue(KeyframeProperty.SCALE_X, 100f) }
                    )

                    RulerParameterRow(
                        label = "Rotation X",
                        valueText = "${eval.rotationX.toInt()}°",
                        value = eval.rotationX,
                        minVal = -180f,
                        maxVal = 180f,
                        selected = selectedRow == "Rotation X",
                        onSelectRow = { onSelectRow("Rotation X") },
                        onValueChange = { onUpdatePropValue(KeyframeProperty.ROTATION_X, it) },
                        onReset = { onUpdatePropValue(KeyframeProperty.ROTATION_X, 0f) }
                    )

                    RulerParameterRow(
                        label = "Rotation Y",
                        valueText = "${eval.rotationY.toInt()}°",
                        value = eval.rotationY,
                        minVal = -180f,
                        maxVal = 180f,
                        selected = selectedRow == "Rotation Y",
                        onSelectRow = { onSelectRow("Rotation Y") },
                        onValueChange = { onUpdatePropValue(KeyframeProperty.ROTATION_Y, it) },
                        onReset = { onUpdatePropValue(KeyframeProperty.ROTATION_Y, 0f) }
                    )

                    RulerParameterRow(
                        label = "Rotation Z",
                        valueText = "${eval.rotationZ.toInt()}°",
                        value = eval.rotationZ,
                        minVal = -180f,
                        maxVal = 180f,
                        selected = selectedRow == "Rotation Z",
                        onSelectRow = { onSelectRow("Rotation Z") },
                        onValueChange = { onUpdatePropValue(KeyframeProperty.ROTATION_Z, it) },
                        onReset = { onUpdatePropValue(KeyframeProperty.ROTATION_Z, 0f) }
                    )

                    RulerParameterRow(
                        label = "Opacity",
                        valueText = "${eval.opacity.toInt()}",
                        value = eval.opacity,
                        minVal = 0f,
                        maxVal = 100f,
                        selected = selectedRow == "Opacity",
                        onSelectRow = { onSelectRow("Opacity") },
                        onValueChange = { onUpdatePropValue(KeyframeProperty.OPACITY, it) },
                        onReset = { onUpdatePropValue(KeyframeProperty.OPACITY, 100f) }
                    )

                    Spacer(modifier = Modifier.height(10.dp))
                }
            }

            TransformSubTab.CROP -> {
                val crop = clip.crop
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        CropAspectPreset.entries.forEach { preset ->
                            val act = crop.aspectPreset == preset
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (act) ElectricBlue else EditorCardBg)
                                    .clickable { onUpdateCrop(crop.copy(aspectPreset = preset)) }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(preset.label, color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        SmallToolPill("Flip Horizontal", clip.transform.flipHorizontal, Modifier.weight(1f), onToggleFlipH)
                        SmallToolPill("Flip Vertical", clip.transform.flipVertical, Modifier.weight(1f), onToggleFlipV)
                    }
                    LabeledSlider("Crop Left", crop.left, 0f..0.45f) { onUpdateCrop(crop.copy(left = it)) }
                    LabeledSlider("Crop Right", 1f - crop.right, 0f..0.45f) { onUpdateCrop(crop.copy(right = 1f - it)) }
                    LabeledSlider("Crop Top", crop.top, 0f..0.45f) { onUpdateCrop(crop.copy(top = it)) }
                    LabeledSlider("Crop Bottom", 1f - crop.bottom, 0f..0.45f) { onUpdateCrop(crop.copy(bottom = 1f - it)) }
                }
            }

            TransformSubTab.PRESETS -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Pop In", "Slide Left", "Zoom Pulse", "Spin Reveal", "Reset").forEach { preset ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(EditorCardBg)
                                .border(1.dp, EditorBorderSubtle, RoundedCornerShape(10.dp))
                                .clickable { onApplyPreset(preset) }
                                .padding(horizontal = 14.dp, vertical = 12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(preset, color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text("Apply Keyframes", color = CyanAccent, fontSize = 12.sp)
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MTwoToneAxisPill(
    axis: String,
    value: String,
    axisColor: Color,
    highlighted: Boolean,
    highlightBg: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Row(
        modifier = modifier
            .fillMaxHeight()
            .background(if (highlighted) highlightBg else Color.Transparent)
            .clickable(onClick = onClick),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(axis, color = axisColor, fontSize = 12.sp, fontWeight = FontWeight.Bold)
        Spacer(modifier = Modifier.width(5.dp))
        Text(value, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun MRightIconSquare(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    description: String,
    borderColor: Color,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(width = 44.dp, height = 34.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF171A23))
            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = description, tint = TextSecondary, modifier = Modifier.size(18.dp))
    }
}

@Composable
private fun PadResetSquareButton(
    borderColor: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(
        modifier = modifier
            .size(34.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(Color(0xFF1D222D))
            .border(1.dp, borderColor, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(Icons.Default.Refresh, contentDescription = "Reset", tint = Color.White, modifier = Modifier.size(17.dp))
    }
}

@Composable
fun RulerParameterRow(
    label: String,
    valueText: String,
    value: Float,
    minVal: Float,
    maxVal: Float,
    selected: Boolean,
    showAxes: Boolean = false,
    activeAxis: TransformAxis = TransformAxis.X,
    showScaleLink: Boolean = false,
    scaleLocked: Boolean = true,
    onToggleScaleLink: () -> Unit = {},
    onSelectRow: () -> Unit,
    onSelectAxis: (TransformAxis) -> Unit = {},
    onValueChange: (Float) -> Unit,
    onReset: () -> Unit,
    showDotWhenUnselected: Boolean = false,
    leftLabelText: String? = null,
    rightLabelText: String? = null
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(46.dp)
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) Color(0xFF10182C) else Color(0xFF12151E))
            .border(if (selected) 1.dp else 0.dp, if (selected) ElectricBlue else Color.Transparent, RoundedCornerShape(8.dp))
            .clickable(onClick = onSelectRow)
            .padding(horizontal = 6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (selected) {
            Box(modifier = Modifier.width(3.dp).height(26.dp).background(ElectricBlueBright))
            Spacer(modifier = Modifier.width(6.dp))
        } else {
            Spacer(modifier = Modifier.width(9.dp))
        }

        Row(modifier = Modifier.width(86.dp), verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = label,
                color = if (selected) Color.White else TextSecondary,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
            if (showDotWhenUnselected && !selected) {
                Spacer(modifier = Modifier.width(4.dp))
                Box(modifier = Modifier.size(6.dp).clip(RoundedCornerShape(50)).background(CyanAccent))
            }
        }

        Box(
            modifier = Modifier
                .weight(1f)
                .height(34.dp)
                .clip(RoundedCornerShape(7.dp))
                .background(if (selected) Color(0xFF102446) else Color(0xFF171B24))
                .border(1.dp, if (selected) ElectricBlue else EditorBorderSubtle, RoundedCornerShape(7.dp))
                .pointerInput(minVal, maxVal, value) {
                    detectDragGestures { change, dragAmount ->
                        change.consume()
                        val span = (maxVal - minVal)
                        val delta = (dragAmount.x / size.width.coerceAtLeast(1)) * span * 0.5f
                        onValueChange((value + delta).coerceIn(minVal, maxVal))
                    }
                },
            contentAlignment = Alignment.Center
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val ticks = 22
                for (i in 1 until ticks) {
                    val x = size.width * (i / ticks.toFloat())
                    val isMajor = i % 5 == 0
                    drawLine(
                        color = Color(0xFF334155),
                        start = Offset(x, 2.dp.toPx()),
                        end = Offset(x, if (isMajor) 10.dp.toPx() else 6.dp.toPx()),
                        strokeWidth = 1.dp.toPx()
                    )
                }
                val norm = ((value - minVal) / (maxVal - minVal)).coerceIn(0f, 1f)
                val markerX = size.width * norm
                drawLine(CyanAccent, Offset(markerX, 0f), Offset(markerX, size.height), strokeWidth = 2.dp.toPx())
            }
            if (leftLabelText != null && rightLabelText != null) {
                Row(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 10.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.Bottom
                ) {
                    Text(leftLabelText, color = TextSecondary, fontSize = 9.sp)
                    Text(rightLabelText, color = TextSecondary, fontSize = 9.sp)
                }
            }
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(if (selected) Color(0xCC1E3A8A) else Color(0xCC272C3A))
                    .padding(horizontal = 10.dp, vertical = 2.dp)
            ) {
                Text(
                    text = valueText,
                    color = if (selected) CyanAccent else Color.White,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    fontFamily = JetBrainsMonoFontFamily
                )
            }
        }

        if (showAxes) {
            Spacer(modifier = Modifier.width(6.dp))
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(7.dp))
                    .background(Color(0xFF171A23))
                    .border(1.dp, EditorBorderSubtle, RoundedCornerShape(7.dp))
                    .padding(2.dp),
                horizontalArrangement = Arrangement.spacedBy(2.dp)
            ) {
                listOf(
                    Triple(TransformAxis.X, AxisXRed, "X"),
                    Triple(TransformAxis.Y, AxisYGreen, "Y"),
                    Triple(TransformAxis.Z, AxisZBlue, "Z")
                ).forEach { (axis, color, text) ->
                    val act = axis == activeAxis
                    Box(
                        modifier = Modifier
                            .size(24.dp)
                            .clip(RoundedCornerShape(5.dp))
                            .background(if (act) color.copy(alpha = 0.2f) else Color.Transparent)
                            .border(if (act) 1.dp else 0.dp, if (act) color else Color.Transparent, RoundedCornerShape(5.dp))
                            .clickable { onSelectAxis(axis) },
                        contentAlignment = Alignment.Center
                    ) {
                        Text(text, color = color, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                }
            }
        } else if (showScaleLink) {
            Spacer(modifier = Modifier.width(6.dp))
            Icon(
                imageVector = if (scaleLocked) Icons.Default.Link else Icons.Default.LinkOff,
                contentDescription = "Lock Aspect",
                tint = if (scaleLocked) ElectricBlueBright else TextSecondary,
                modifier = Modifier.size(20.dp).clickable(onClick = onToggleScaleLink)
            )
        }

        Spacer(modifier = Modifier.width(6.dp))
        Icon(
            imageVector = Icons.Default.Refresh,
            contentDescription = "Reset",
            tint = TextSecondary,
            modifier = Modifier.size(18.dp).clickable(onClick = onReset)
        )
    }
}

@Composable
fun LabeledSlider(
    label: String,
    value: Float,
    range: ClosedFloatingPointRange<Float>,
    suffix: String = "",
    onValueChange: (Float) -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            Text(label, color = TextPrimary, fontSize = 12.sp, fontWeight = FontWeight.Medium)
            Text("${"%.1f".format(value)}$suffix", color = CyanAccent, fontSize = 12.sp, fontFamily = JetBrainsMonoFontFamily)
        }
        Slider(
            value = value.coerceIn(range.start, range.endInclusive),
            onValueChange = onValueChange,
            valueRange = range,
            colors = SliderDefaults.colors(
                thumbColor = Color.White,
                activeTrackColor = ElectricBlue,
                inactiveTrackColor = Color(0xFF262B38)
            ),
            modifier = Modifier.height(28.dp)
        )
    }
}

@Composable
private fun SmallToolPill(
    label: String,
    active: Boolean,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (active) ElectricBlue else EditorCardBg)
            .border(1.dp, if (active) ElectricBlue else EditorBorderSubtle, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}
