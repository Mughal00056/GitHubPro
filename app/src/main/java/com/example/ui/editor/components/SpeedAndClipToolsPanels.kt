package com.example.ui.editor.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.FastRewind
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.Menu
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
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
import com.example.data.models.BlendMode
import com.example.data.models.ClipTransition
import com.example.data.models.ClipType
import com.example.data.models.KeyframeProperty
import com.example.data.models.SlowMoMode
import com.example.data.models.SpeedRampPreset
import com.example.data.models.TimelineClip
import com.example.data.models.TransitionType
import com.example.data.models.VideoProject
import com.example.ui.editor.ClipToolSubTab
import com.example.ui.editor.SpeedSubTab
import com.example.ui.theme.AmberMarker
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EditorBorderSubtle
import com.example.ui.theme.EditorCardBg
import com.example.ui.theme.EditorDivider
import com.example.ui.theme.EditorPanelBg
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.MintGreen
import com.example.ui.theme.PlayheadRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun SpeedAndTransitionsPanel(
    clip: TimelineClip?,
    activeTab: SpeedSubTab,
    bakeProgressPct: Int,
    isBaking: Boolean,
    onSelectTab: (SpeedSubTab) -> Unit,
    onBack: () -> Unit,
    onUpdateSpeed: (Float) -> Unit,
    onUpdateTimeRemap: (Float) -> Unit,
    onToggleReverse: () -> Unit,
    onUpdateSlowMo: (SlowMoMode) -> Unit,
    onApplySpeedRamp: (SpeedRampPreset) -> Unit,
    onBakeSpeedRamp: () -> Unit,
    onClearSpeedRamp: () -> Unit,
    onUpdateMotionBlur: (Float, Float) -> Unit,
    onOpenCurveGraph: (KeyframeProperty) -> Unit,
    onUpdateTransitionIn: (ClipTransition?) -> Unit,
    onUpdateTransitionOut: (ClipTransition?) -> Unit,
    modifier: Modifier = Modifier
) {
    var slowMoDropdown by remember { mutableStateOf(false) }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(EditorPanelBg)
    ) {
        // Exact Header matching 14-59-59 (Speed) and 15-00-03 (Time Remap)
        val headerTitle = when (activeTab) {
            SpeedSubTab.STANDARD -> "Speed"
            SpeedSubTab.CURVE -> "Time Remap"
            SpeedSubTab.MOTION_BLUR -> "Motion Blur"
            SpeedSubTab.TRANSITIONS -> "Transitions"
        }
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
                modifier = Modifier.size(22.dp).clickable(onClick = onBack).testTag("speed_back_button")
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(headerTitle, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Spacer(modifier = Modifier.weight(1f))
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Box(modifier = Modifier.width(1.dp).height(18.dp).background(EditorDivider))
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
                Icon(
                    imageVector = Icons.Default.Diamond,
                    contentDescription = "Keyframe",
                    tint = if (activeTab == SpeedSubTab.CURVE) CyanAccent else TextSecondary,
                    modifier = Modifier.size(20.dp)
                )
                Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(20.dp))
                Box(modifier = Modifier.width(1.dp).height(18.dp).background(EditorDivider))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(RoundedCornerShape(8.dp))
                    .background(Color(0xFF14213D))
                    .border(1.5.dp, ElectricBlue, RoundedCornerShape(8.dp))
                    .clickable { onOpenCurveGraph(KeyframeProperty.POSITION_X) },
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.ShowChart, contentDescription = "Curve Graph", tint = ElectricBlueBright, modifier = Modifier.size(18.dp))
            }
            Spacer(modifier = Modifier.width(8.dp))
            Icon(Icons.Default.Menu, contentDescription = "Transitions", tint = Color.White, modifier = Modifier.size(20.dp).clickable {
                onSelectTab(SpeedSubTab.TRANSITIONS)
            })
            Spacer(modifier = Modifier.width(6.dp))
            Icon(Icons.Default.MoreVert, contentDescription = "Reset Speed", tint = Color.White, modifier = Modifier.size(20.dp).clickable(onClick = onClearSpeedRamp))
        }

        // 3 Primary Segmented Tabs matching 14-59-59 & 15-00-03: Standard | Curve | Motion Blur
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            listOf(SpeedSubTab.STANDARD, SpeedSubTab.CURVE, SpeedSubTab.MOTION_BLUR).forEach { tab ->
                val selected = tab == activeTab
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (selected) Color(0xFF152038) else Color(0xFF171A23))
                        .border(1.dp, if (selected) ElectricBlue else EditorBorderSubtle, RoundedCornerShape(8.dp))
                        .clickable { onSelectTab(tab) }
                        .padding(vertical = 7.dp)
                        .testTag("speed_tab_${tab.name}"),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = tab.label,
                        color = if (selected) Color.White else TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1
                    )
                }
            }
        }

        if (clip == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Select a clip on the timeline first", color = TextSecondary, fontSize = 13.sp)
            }
            return
        }

        when (activeTab) {
            SpeedSubTab.STANDARD -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 10.dp, vertical = 4.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    // Presets row: 0.25x, 0.5x, 0.75x, 1.0x, 1.5x matching 14-59-59
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text("Presets", color = TextSecondary, fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                        listOf(0.25f, 0.5f, 0.75f, 1.0f, 1.5f).forEach { sp ->
                            val isMatch = kotlin.math.abs(clip.speed - sp) < 0.04f
                            Box(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (isMatch) Color(0xFF10213E) else Color(0xFF151821))
                                    .border(1.dp, if (isMatch) ElectricBlue else EditorBorderSubtle, RoundedCornerShape(8.dp))
                                    .clickable { onUpdateSpeed(sp) }
                                    .padding(vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("${sp}x", color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }

                    // Speed ruler slider matching 14-59-59
                    RulerParameterRow(
                        label = "Speed",
                        valueText = if (clip.speed == 1.0f) "1" else "%.2f".format(clip.speed),
                        value = clip.speed,
                        minVal = 0.25f,
                        maxVal = 2.0f,
                        selected = true,
                        onSelectRow = {},
                        onValueChange = onUpdateSpeed,
                        onReset = { onUpdateSpeed(1.0f) },
                        leftLabelText = "0.5",
                        rightLabelText = "1.5"
                    )

                    // Time Remap ruler slider matching 14-59-59
                    RulerParameterRow(
                        label = "Time Remap",
                        valueText = "%.1f".format(clip.timeRemapOffset),
                        value = clip.timeRemapOffset,
                        minVal = -10f,
                        maxVal = 10f,
                        selected = false,
                        showDotWhenUnselected = true,
                        onSelectRow = {},
                        onValueChange = onUpdateTimeRemap,
                        onReset = { onUpdateTimeRemap(0f) },
                        leftLabelText = "-10",
                        rightLabelText = "10"
                    )

                    // Reverse button
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (clip.isReversed) Color(0xFF182A4A) else Color(0xFF171A23))
                            .border(1.dp, if (clip.isReversed) ElectricBlue else EditorBorderSubtle, RoundedCornerShape(8.dp))
                            .clickable(onClick = onToggleReverse)
                            .padding(horizontal = 14.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.FastRewind, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Reverse", color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                    }

                    // Slow-Mo dropdown row matching 14-59-59
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Text("Slow-Mo", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Box {
                            Row(
                                modifier = Modifier
                                    .width(140.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(0xFF171A23))
                                    .border(1.dp, EditorBorderSubtle, RoundedCornerShape(8.dp))
                                    .clickable { slowMoDropdown = true }
                                    .padding(horizontal = 12.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(clip.slowMoMode.label, color = TextSecondary, fontSize = 12.5.sp)
                                Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(16.dp))
                            }
                            DropdownMenu(
                                expanded = slowMoDropdown,
                                onDismissRequest = { slowMoDropdown = false },
                                containerColor = EditorCardBg
                            ) {
                                SlowMoMode.entries.forEach { mode ->
                                    DropdownMenuItem(
                                        text = { Text(mode.label, color = TextPrimary) },
                                        onClick = {
                                            onUpdateSlowMo(mode)
                                            slowMoDropdown = false
                                        }
                                    )
                                }
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                }
            }

            SpeedSubTab.CURVE -> {
                // Speed Ramp Presets Grid + Sticky Bake Footer matching 15-00-03!
                Column(modifier = Modifier.fillMaxSize()) {
                    Text(
                        text = "Speed Ramp Presets",
                        color = TextSecondary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 4.dp)
                    )
                    LazyVerticalGrid(
                        columns = GridCells.Fixed(4),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(7.dp),
                        verticalArrangement = Arrangement.spacedBy(7.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(SpeedRampPreset.entries) { preset ->
                            SpeedRampCard(
                                preset = preset,
                                selected = clip.speedRampPreset == preset,
                                onClick = { onApplySpeedRamp(preset) }
                            )
                        }
                    }

                    // Bottom Bake bar matching 15-00-03: Bake | [0%] | [▶ Bake] | [🗑]
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF0E1118))
                            .border(0.5.dp, EditorDivider)
                            .padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Bake", color = TextSecondary, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.weight(1f))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(7.dp))
                                .background(Color(0xFF171A23))
                                .border(1.dp, EditorBorderSubtle, RoundedCornerShape(7.dp))
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            val pctText = if (clip.speedRampBaked && !isBaking) "100%" else "$bakeProgressPct%"
                            Text(pctText, color = Color.White, fontSize = 11.5.sp, fontFamily = JetBrainsMonoFontFamily)
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(7.dp))
                                .background(Color(0xFF14274E))
                                .border(1.dp, ElectricBlue, RoundedCornerShape(7.dp))
                                .clickable(onClick = onBakeSpeedRamp)
                                .padding(horizontal = 12.dp, vertical = 6.dp)
                                .testTag("speed_bake_button"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(Icons.Default.PlayArrow, contentDescription = null, tint = ElectricBlueBright, modifier = Modifier.size(14.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(if (isBaking) "Baking..." else "Bake", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Spacer(modifier = Modifier.width(6.dp))
                        Box(
                            modifier = Modifier
                                .size(32.dp)
                                .clip(RoundedCornerShape(7.dp))
                                .background(Color(0xFF171A23))
                                .border(1.dp, EditorBorderSubtle, RoundedCornerShape(7.dp))
                                .clickable(onClick = onClearSpeedRamp),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(Icons.Default.Delete, contentDescription = "Clear Speed Ramp", tint = TextSecondary, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }

            SpeedSubTab.MOTION_BLUR -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    LabeledSlider("Motion Blur Intensity", clip.effects.motionBlur, 0f..100f, "%") {
                        onUpdateMotionBlur(it, clip.shutterAngleDeg)
                    }
                    LabeledSlider("Shutter Angle", clip.shutterAngleDeg, 0f..360f, "°") {
                        onUpdateMotionBlur(clip.effects.motionBlur, it)
                    }
                    Text(
                        text = "Higher shutter angles produce smoother directional motion trails during fast camera or speed-ramp transitions.",
                        color = TextSecondary,
                        fontSize = 11.5.sp
                    )
                }
            }

            SpeedSubTab.TRANSITIONS -> {
                Column(
                    modifier = Modifier
                        .fillMaxSize()
                        .verticalScroll(rememberScrollState())
                        .padding(horizontal = 14.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Transition In", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TransitionType.entries.forEach { tr ->
                            val act = (clip.transitionIn?.type ?: TransitionType.NONE) == tr
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (act) ElectricBlue else EditorCardBg)
                                    .clickable { onUpdateTransitionIn(if (tr == TransitionType.NONE) null else ClipTransition(tr, 600L)) }
                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                Text(tr.label, color = Color.White, fontSize = 11.5.sp)
                            }
                        }
                    }
                    Text("Transition Out", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        TransitionType.entries.forEach { tr ->
                            val act = (clip.transitionOut?.type ?: TransitionType.NONE) == tr
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(if (act) ElectricBlue else EditorCardBg)
                                    .clickable { onUpdateTransitionOut(if (tr == TransitionType.NONE) null else ClipTransition(tr, 600L)) }
                                    .padding(horizontal = 10.dp, vertical = 7.dp)
                            ) {
                                Text(tr.label, color = Color.White, fontSize = 11.5.sp)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun SpeedRampCard(
    preset: SpeedRampPreset,
    selected: Boolean,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(if (selected) Color(0xFF14213D) else Color(0xFF151821))
            .border(1.dp, if (selected) ElectricBlue else EditorBorderSubtle, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .padding(6.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .clip(RoundedCornerShape(6.dp))
                .background(Color(0xFF0B0E14))
        ) {
            val pad = 8.dp.toPx()
            val w = (size.width - pad * 2).coerceAtLeast(1f)
            val h = (size.height - pad * 2).coerceAtLeast(1f)

            // Center dashed baseline
            drawLine(
                color = Color(0xFF2D3342),
                start = Offset(0f, size.height / 2f),
                end = Offset(size.width, size.height / 2f),
                strokeWidth = 1.dp.toPx(),
                pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 4f))
            )

            if (preset == SpeedRampPreset.NONE) {
                drawLine(ElectricBlue, Offset(0f, size.height / 2f), Offset(size.width, size.height / 2f), strokeWidth = 2.dp.toPx())
                drawLine(PlayheadRed, Offset(pad + 6.dp.toPx(), size.height - pad), Offset(size.width - pad - 6.dp.toPx(), pad), strokeWidth = 2.dp.toPx(), cap = StrokeCap.Round)
            } else {
                val pts = preset.points.map { (t, spd) ->
                    val yNorm = ((spd - 0.25f) / 2.4f).coerceIn(0f, 1f)
                    Offset(pad + t * w, pad + (1f - yNorm) * h)
                }
                val path = Path().apply {
                    moveTo(pts.first().x, pts.first().y)
                    for (i in 0 until pts.size - 1) {
                        val a = pts[i]
                        val b = pts[i + 1]
                        val mx = (a.x + b.x) / 2f
                        cubicTo(mx, a.y, mx, b.y, b.x, b.y)
                    }
                }
                val fillPath = Path().apply {
                    addPath(path)
                    lineTo(pts.last().x, size.height)
                    lineTo(pts.first().x, size.height)
                    close()
                }
                drawPath(fillPath, Brush.verticalGradient(listOf(ElectricBlue.copy(alpha = 0.25f), Color.Transparent)))
                drawPath(path, ElectricBlueBright, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round))
                pts.forEach { p ->
                    drawCircle(Color.White, radius = 3.dp.toPx(), center = p)
                    drawCircle(ElectricBlueBright, radius = 1.5.dp.toPx(), center = p)
                }
            }
        }
        Spacer(modifier = Modifier.height(5.dp))
        Text(
            text = preset.label,
            color = Color.White,
            fontSize = 10.5.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
fun ClipStudioToolsPanel(
    clip: TimelineClip?,
    project: VideoProject,
    activeTab: ClipToolSubTab,
    onSelectTab: (ClipToolSubTab) -> Unit,
    onBack: () -> Unit,
    onUpdateBlendMode: (BlendMode) -> Unit,
    onUpdatePuppetPin: (Float, Float) -> Unit,
    onToggleTracker: () -> Unit,
    onLinkToNull: (String?) -> Unit,
    onApplyPlugin: (String) -> Unit,
    onApplyAiAgent: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth().background(EditorPanelBg)) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .background(Color(0xFF141720))
                .padding(horizontal = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White, modifier = Modifier.size(22.dp).clickable(onClick = onBack))
            Spacer(modifier = Modifier.width(12.dp))
            Text(activeTab.label, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
            Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = AmberMarker, modifier = Modifier.size(18.dp))
        }

        // Scrollable Tool Tabs
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 10.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            ClipToolSubTab.entries.forEach { tab ->
                val act = tab == activeTab
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (act) ElectricBlue else EditorCardBg)
                        .border(1.dp, if (act) ElectricBlue else EditorBorderSubtle, RoundedCornerShape(8.dp))
                        .clickable { onSelectTab(tab) }
                        .padding(horizontal = 12.dp, vertical = 6.dp)
                ) {
                    Text(tab.label, color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }

        if (clip == null) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text("Select a clip on the timeline first", color = TextSecondary, fontSize = 13.sp)
            }
            return
        }

        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            when (activeTab) {
                ClipToolSubTab.BLEND -> {
                    Text("Compositing Blend Mode", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    BlendMode.entries.forEach { mode ->
                        val act = clip.blendMode == mode
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (act) Color(0xFF152544) else EditorCardBg)
                                .border(1.dp, if (act) ElectricBlue else EditorBorderSubtle, RoundedCornerShape(10.dp))
                                .clickable { onUpdateBlendMode(mode) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(mode.label, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            if (act) Text("Active", color = CyanAccent, fontSize = 12.sp)
                        }
                    }
                }
                ClipToolSubTab.PUPPET -> {
                    Text("Puppet Mesh Warp Pin", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(140.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF161922))
                            .border(1.dp, EditorBorderSubtle, RoundedCornerShape(10.dp))
                            .pointerInput(clip.id, clip.puppetPinOffsetX, clip.puppetPinOffsetY) {
                                detectDragGestures { change, dragAmount ->
                                    change.consume()
                                    onUpdatePuppetPin(
                                        (clip.puppetPinOffsetX + dragAmount.x * 0.5f).coerceIn(-120f, 120f),
                                        (clip.puppetPinOffsetY + dragAmount.y * 0.5f).coerceIn(-120f, 120f)
                                    )
                                }
                            }
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cx = size.width / 2f
                            val cy = size.height / 2f
                            val px = cx + clip.puppetPinOffsetX
                            val py = cy + clip.puppetPinOffsetY
                            drawLine(Color(0xFF2B3140), Offset(cx, 0f), Offset(cx, size.height), 1.dp.toPx())
                            drawLine(Color(0xFF2B3140), Offset(0f, cy), Offset(size.width, cy), 1.dp.toPx())
                            drawLine(CyanAccent, Offset(cx, cy), Offset(px, py), 2.dp.toPx())
                            drawCircle(AmberMarker, radius = 7.dp.toPx(), center = Offset(px, py))
                        }
                        Text(
                            text = "Pin (${clip.puppetPinOffsetX.toInt()}, ${clip.puppetPinOffsetY.toInt()})",
                            color = TextSecondary,
                            fontSize = 11.sp,
                            modifier = Modifier.align(Alignment.BottomEnd).padding(8.dp)
                        )
                    }
                }
                ClipToolSubTab.TRACKER -> {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(EditorCardBg)
                            .border(1.dp, EditorBorderSubtle, RoundedCornerShape(10.dp))
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text("2D Planar Motion Tracker", color = TextPrimary, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
                            Text("Tracks subject position & locks text/null pins", color = TextSecondary, fontSize = 11.sp)
                        }
                        Switch(checked = clip.trackerEnabled, onCheckedChange = { onToggleTracker() })
                    }
                }
                ClipToolSubTab.NULL_LINK -> {
                    val nullClips = project.tracks.flatMap { it.clips }.filter { it.type == ClipType.NULL_OBJECT && it.id != clip.id }
                    Text("Parent to Null Control Layer", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (clip.parentNullClipId == null) Color(0xFF152544) else EditorCardBg)
                            .clickable { onLinkToNull(null) }
                            .padding(12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text("None (Independent)", color = Color.White, fontSize = 13.sp)
                        if (clip.parentNullClipId == null) Text("Active", color = CyanAccent, fontSize = 12.sp)
                    }
                    nullClips.forEach { n ->
                        val act = clip.parentNullClipId == n.id
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (act) Color(0xFF152544) else EditorCardBg)
                                .clickable { onLinkToNull(n.id) }
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(n.title, color = Color.White, fontSize = 13.sp)
                            if (act) Text("Linked", color = MintGreen, fontSize = 12.sp)
                        }
                    }
                    if (nullClips.isEmpty()) {
                        Text("Tip: Add a Null Object from Add > Control > Null Object to parent layers.", color = TextSecondary, fontSize = 11.5.sp)
                    }
                }
                ClipToolSubTab.PLUGIN -> {
                    Text("GPU Shader Plugins", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    listOf("Prism RGB", "Cyber Glitch", "Neon Bloom", "VHS Tape", "Camera Shake", "Reset Plugins").forEach { plug ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(EditorCardBg)
                                .border(1.dp, EditorBorderSubtle, RoundedCornerShape(10.dp))
                                .clickable { onApplyPlugin(plug) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(plug, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            Text("Apply", color = CyanAccent, fontSize = 12.sp)
                        }
                    }
                }
                ClipToolSubTab.AI_AGENT -> {
                    Text("Smart Motion & Color Actions", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                    listOf(
                        "Auto Color" to "Balances contrast, saturation & sharpness",
                        "Smart Stabilize" to "Smooths camera jitter & adds subtle motion blur",
                        "Dynamic Punch" to "Adds smooth Ease-Out pop-in keyframes",
                        "Beat Sync Ramp" to "Applies Hero Time variable speed ramp"
                    ).forEach { (title, desc) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(10.dp))
                                .background(EditorCardBg)
                                .border(1.dp, EditorBorderSubtle, RoundedCornerShape(10.dp))
                                .clickable { onApplyAiAgent(title) }
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.Bold)
                                Text(desc, color = TextSecondary, fontSize = 11.sp)
                            }
                            Text("Run", color = AmberMarker, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }
    }
}
