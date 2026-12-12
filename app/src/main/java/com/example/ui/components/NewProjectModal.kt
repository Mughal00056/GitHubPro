package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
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
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.models.ExportResolution
import com.example.data.models.ProjectCreationMode
import com.example.ui.home.PendingProjectConfig
import com.example.ui.theme.EditorBorderSubtle
import com.example.ui.theme.EditorCardBg
import com.example.ui.theme.EditorDivider
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import kotlin.math.roundToInt

private data class AspectOption(val label: String, val wUnits: Float, val hUnits: Float)

@Composable
fun NewProjectModalDialog(
    defaultProjectName: String,
    defaultFps: Int,
    onDismiss: () -> Unit,
    onNext: (PendingProjectConfig) -> Unit
) {
    var mode by remember { mutableStateOf(ProjectCreationMode.PROJECT) }
    var projectName by remember { mutableStateOf(defaultProjectName) }
    var selectedAspectIdx by remember { mutableIntStateOf(0) }
    var inverted by remember { mutableStateOf(false) }
    var resolution by remember { mutableStateOf(ExportResolution.RES_1080P) }
    var resMenuOpen by remember { mutableStateOf(false) }
    var fps by remember { mutableIntStateOf(defaultFps.coerceIn(1, 120)) }
    var customFpsSelected by remember { mutableStateOf(fps !in listOf(24, 30, 60, 120)) }
    // null = Checkerboard transparent, else ARGB hex
    var selectedBgIndex by remember { mutableIntStateOf(0) }
    var customHue by remember { mutableFloatStateOf(210f) }
    var showHueBar by remember { mutableStateOf(false) }

    val baseAspects = listOf(
        AspectOption("16:9", 16f, 9f),
        AspectOption("9:16", 9f, 16f),
        AspectOption("4:5", 4f, 5f),
        AspectOption("5:4", 5f, 4f),
        AspectOption("1:1", 1f, 1f)
    )

    val chosen = baseAspects[selectedAspectIdx]
    val rawW = if (inverted) chosen.hUnits else chosen.wUnits
    val rawH = if (inverted) chosen.wUnits else chosen.hUnits
    val shortSide = when (resolution) {
        ExportResolution.RES_720P -> 720
        ExportResolution.RES_1080P -> 1080
        ExportResolution.RES_2K -> 1440
        ExportResolution.RES_4K -> 2160
    }
    val compW: Int
    val compH: Int
    if (rawW >= rawH) {
        compH = shortSide
        compW = ((shortSide * (rawW / rawH)) / 2f).roundToInt() * 2
    } else {
        compW = shortSide
        compH = ((shortSide * (rawH / rawW)) / 2f).roundToInt() * 2
    }

    val presetBgColors: List<Long?> = listOf(
        null,         // 0 Checkerboard
        0xFF000000L,  // 1 Pure Black
        0xFF3F3F46L,  // 2 Dark Gray
        0xFFD4D4D8L,  // 3 Light Gray
        0xFFFFFFFFL,  // 4 White
        0xFF00E600L   // 5 Chroma Green
    )
    val customRgbLong = android.graphics.Color.HSVToColor(floatArrayOf(customHue, 0.85f, 0.95f)).toLong() and 0xFFFFFFFFL
    val activeBgHex: Long? = if (selectedBgIndex < presetBgColors.size) presetBgColors[selectedBgIndex] else customRgbLong

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0x9902050D))
                .clickable(onClick = onDismiss),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .padding(horizontal = 16.dp)
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(24.dp))
                    .background(Color(0xF511141B))
                    .border(1.dp, Color(0x28FFFFFF), RoundedCornerShape(24.dp))
                    .clickable(enabled = false) {}
                    .padding(horizontal = 20.dp, vertical = 18.dp)
            ) {
                // 3-tab Segmented Bar: PROJECT | ELEMENT | 3D
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF0B0E14))
                        .padding(3.dp)
                ) {
                    ProjectCreationMode.entries.forEach { entry ->
                        val active = mode == entry
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .height(36.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (active) Color(0xFF172546) else Color.Transparent)
                                .clickable { mode = entry }
                                .testTag("new_project_mode_${entry.name}"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = entry.label,
                                color = if (active) Color(0xFF3B82F6) else TextSecondary,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                letterSpacing = 0.6.sp
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Editable Project Title + Clear X
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BasicTextField(
                        value = projectName,
                        onValueChange = { projectName = it },
                        singleLine = true,
                        textStyle = TextStyle(
                            color = Color.White,
                            fontSize = 19.sp,
                            fontWeight = FontWeight.Medium
                        ),
                        cursorBrush = SolidColor(ElectricBlueBright),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("new_project_name_input"),
                        decorationBox = { inner ->
                            if (projectName.isEmpty()) {
                                Text("Untitled Project", color = TextSecondary, fontSize = 19.sp)
                            }
                            inner()
                        }
                    )
                    IconButton(
                        onClick = { projectName = "" },
                        modifier = Modifier.size(32.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Clear Title", tint = TextSecondary, modifier = Modifier.size(18.dp))
                    }
                }
                HorizontalDivider(color = Color(0xFF232836), thickness = 1.dp)

                Spacer(modifier = Modifier.height(16.dp))

                // Aspect Ratio + Invert Button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Aspect Ratio", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF151924))
                            .border(1.dp, Color(0xFF28344E), RoundedCornerShape(10.dp))
                            .clickable { inverted = !inverted }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                            .testTag("new_project_invert_aspect"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Default.SwapHoriz, contentDescription = "Invert", tint = ElectricBlueBright, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("Invert", color = ElectricBlueBright, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                // 5 Aspect Cards matching Reference New Image 1
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    baseAspects.forEachIndexed { idx, opt ->
                        val active = selectedAspectIdx == idx
                        val w = if (inverted) opt.hUnits else opt.wUnits
                        val h = if (inverted) opt.wUnits else opt.hUnits
                        val label = if (inverted && opt.wUnits != opt.hUnits) {
                            "${opt.hUnits.toInt()}:${opt.wUnits.toInt()}"
                        } else opt.label

                        Box(
                            modifier = Modifier
                                .size(width = 74.dp, height = 74.dp)
                                .clip(RoundedCornerShape(14.dp))
                                .background(if (active) Color(0xFF152544) else Color(0xFF171A23))
                                .border(
                                    width = if (active) 1.8.dp else 1.dp,
                                    color = if (active) ElectricBlue else Color(0xFF262B38),
                                    shape = RoundedCornerShape(14.dp)
                                )
                                .clickable { selectedAspectIdx = idx }
                                .padding(10.dp)
                                .testTag("aspect_card_$label"),
                            contentAlignment = Alignment.Center
                        ) {
                            val ratio = w / h
                            Box(
                                modifier = Modifier
                                    .then(
                                        if (ratio >= 1f) Modifier.fillMaxWidth().aspectRatio(ratio)
                                        else Modifier.height(50.dp).aspectRatio(ratio)
                                    )
                                    .clip(RoundedCornerShape(5.dp))
                                    .background(if (active) Color(0xFF183770) else Color(0xFF1E2330))
                                    .border(1.dp, if (active) ElectricBlueBright else Color(0xFF3E4556), RoundedCornerShape(5.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    text = label,
                                    color = if (active) Color.White else TextSecondary,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Resolution Row + Dropdown
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Resolution", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "Composition Size: $compW × $compH",
                            color = TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                    Box {
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .background(Color(0xFF161922))
                                .border(1.dp, Color(0xFF2C3242), RoundedCornerShape(12.dp))
                                .clickable { resMenuOpen = true }
                                .padding(horizontal = 14.dp, vertical = 10.dp)
                                .testTag("new_project_resolution_dropdown"),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(resolution.label, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Medium)
                            Spacer(modifier = Modifier.width(8.dp))
                            Icon(Icons.Default.KeyboardArrowDown, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                        }
                        DropdownMenu(
                            expanded = resMenuOpen,
                            onDismissRequest = { resMenuOpen = false },
                            containerColor = EditorCardBg
                        ) {
                            ExportResolution.entries.forEach { resOpt ->
                                DropdownMenuItem(
                                    text = { Text(resOpt.label, color = TextPrimary) },
                                    onClick = {
                                        resolution = resOpt
                                        resMenuOpen = false
                                    }
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Frame Rate Pills: 24 | 30 | 60 | 120 | Custom
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Frame Rate", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(24, 30, 60, 120).forEach { f ->
                            val active = !customFpsSelected && fps == f
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (active) Color(0xFF152544) else Color(0xFF161922))
                                    .border(
                                        width = if (active) 1.5.dp else 1.dp,
                                        color = if (active) ElectricBlue else Color(0xFF2B3140),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable {
                                        fps = f
                                        customFpsSelected = false
                                    }
                                    .padding(horizontal = 11.dp, vertical = 7.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text("$f", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (customFpsSelected) Color(0xFF152544) else Color(0xFF161922))
                                .border(
                                    width = if (customFpsSelected) 1.5.dp else 1.dp,
                                    color = if (customFpsSelected) ElectricBlue else Color(0xFF2B3140),
                                    shape = RoundedCornerShape(10.dp)
                                )
                                .clickable { customFpsSelected = true }
                                .padding(horizontal = 11.dp, vertical = 7.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("Custom", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // FPS (Max 120) + interactive horizontal tick-mark ruler slider
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("FPS (Max 120)", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                    Text("$fps fps", color = ElectricBlueBright, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }

                Spacer(modifier = Modifier.height(8.dp))

                FpsRulerSlider(
                    fps = fps,
                    onFpsChange = { next ->
                        fps = next
                        customFpsSelected = next !in listOf(24, 30, 60, 120)
                    }
                )

                Spacer(modifier = Modifier.height(16.dp))

                // Background Swatch Circles (Checkerboard, Black, Dark Gray, Light Gray, White, Chroma Green, Rainbow)
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Background", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        presetBgColors.forEachIndexed { idx, hex ->
                            val selected = selectedBgIndex == idx
                            Box(
                                modifier = Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .border(
                                        width = if (selected) 2.2.dp else 1.dp,
                                        color = if (selected) ElectricBlue else Color(0xFF3E4556),
                                        shape = CircleShape
                                    )
                                    .clickable {
                                        selectedBgIndex = idx
                                        showHueBar = false
                                    }
                            ) {
                                if (hex == null) {
                                    Canvas(modifier = Modifier.fillMaxSize()) {
                                        val step = size.width / 4f
                                        for (r in 0..3) {
                                            for (c in 0..3) {
                                                drawRect(
                                                    color = if ((r + c) % 2 == 0) Color(0xFF8B92A0) else Color(0xFF3B404C),
                                                    topLeft = Offset(c * step, r * step),
                                                    size = Size(step, step)
                                                )
                                            }
                                        }
                                    }
                                } else {
                                    Box(modifier = Modifier.fillMaxSize().background(Color(hex)))
                                }
                            }
                        }

                        // Rainbow Wheel Swatch
                        val rainbowSelected = selectedBgIndex == presetBgColors.size
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(
                                    Brush.sweepGradient(
                                        listOf(
                                            Color.Red, Color.Yellow, Color.Green,
                                            Color.Cyan, Color.Blue, Color.Magenta, Color.Red
                                        )
                                    )
                                )
                                .border(
                                    width = if (rainbowSelected) 2.2.dp else 1.dp,
                                    color = if (rainbowSelected) ElectricBlue else Color(0xFF3E4556),
                                    shape = CircleShape
                                )
                                .clickable {
                                    selectedBgIndex = presetBgColors.size
                                    showHueBar = !showHueBar
                                }
                        )
                    }
                }

                if (showHueBar) {
                    Spacer(modifier = Modifier.height(6.dp))
                    Slider(
                        value = customHue,
                        onValueChange = { customHue = it },
                        valueRange = 0f..360f,
                        colors = SliderDefaults.colors(
                            thumbColor = Color(customRgbLong),
                            activeTrackColor = Color(customRgbLong)
                        )
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Bottom-right NEXT button
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                onNext(
                                    PendingProjectConfig(
                                        name = projectName.trim().ifEmpty { defaultProjectName },
                                        width = compW,
                                        height = compH,
                                        fps = fps,
                                        resolution = resolution,
                                        projectMode = mode,
                                        canvasBackgroundHex = activeBgHex
                                    )
                                )
                            }
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .testTag("confirm_create_project_button")
                    ) {
                        Text(
                            text = "NEXT",
                            color = ElectricBlue,
                            fontSize = 15.sp,
                            fontWeight = FontWeight.Bold,
                            letterSpacing = 0.8.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun FpsRulerSlider(
    fps: Int,
    onFpsChange: (Int) -> Unit
) {
    var fractionalFps by remember(fps) { mutableFloatStateOf(fps.toFloat()) }
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(54.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(
                Brush.horizontalGradient(
                    listOf(Color(0xFF0E131D), Color(0xFF172747), Color(0xFF0E131D))
                )
            )
            .border(1.dp, Color(0xFF23324D), RoundedCornerShape(10.dp))
            .pointerInput(Unit) {
                detectHorizontalDragGestures { change, dragAmount ->
                    change.consume()
                    fractionalFps = (fractionalFps - dragAmount * 0.08f).coerceIn(1f, 120f)
                    onFpsChange(fractionalFps.roundToInt())
                }
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxSize()) {
            val midX = size.width / 2f
            val pxPerTick = 10.dp.toPx()
            for (offset in -24..24) {
                val x = midX + offset * pxPerTick
                if (x < 0f || x > size.width) continue
                val major = (fps + offset) % 5 == 0
                drawLine(
                    color = if (major) Color(0xFF6B7280) else Color(0xFF334155),
                    start = Offset(x, 6.dp.toPx()),
                    end = Offset(x, if (major) 20.dp.toPx() else 14.dp.toPx()),
                    strokeWidth = if (major) 1.5.dp.toPx() else 1.dp.toPx()
                )
            }
            drawLine(
                color = ElectricBlue,
                start = Offset(midX, 0f),
                end = Offset(midX, size.height),
                strokeWidth = 2.dp.toPx()
            )
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 44.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.Bottom
        ) {
            Text(
                text = "${(fps - 2.5f).coerceAtLeast(1f)}",
                fontFamily = JetBrainsMonoFontFamily,
                color = TextSecondary,
                fontSize = 10.sp,
                modifier = Modifier.padding(top = 26.dp)
            )
            Box(
                modifier = Modifier
                    .clip(RoundedCornerShape(6.dp))
                    .background(Color(0xFF1D4ED8))
                    .padding(horizontal = 12.dp, vertical = 4.dp)
            ) {
                Text(
                    text = "$fps",
                    fontFamily = JetBrainsMonoFontFamily,
                    color = Color.White,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }
            Text(
                text = "${(fps + 2.5f).coerceAtMost(120f)}",
                fontFamily = JetBrainsMonoFontFamily,
                color = TextSecondary,
                fontSize = 10.sp,
                modifier = Modifier.padding(top = 26.dp)
            )
        }
    }
}
