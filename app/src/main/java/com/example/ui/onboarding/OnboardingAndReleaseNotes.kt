package com.example.ui.onboarding

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.BlurOn
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.DesktopWindows
import androidx.compose.material.icons.filled.Grain
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.PhoneAndroid
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.filled.ViewStream
import androidx.compose.material.icons.filled.Waves
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.ui.theme.AmberMarker
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.CyanGraph
import com.example.ui.theme.EditorBorderSubtle
import com.example.ui.theme.EditorCardBg
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LavenderAxis
import com.example.ui.theme.MintGreen
import com.example.ui.theme.PlayheadRed
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun OnboardingScreen(
    initialTimelineLocked: Boolean = true,
    initialViewMode: String = "TRACK",
    onFinish: (timelineLocked: Boolean, viewMode: String) -> Unit
) {
    var step by remember { mutableIntStateOf(0) } // 0..5 (6 steps)
    var centerLocked by remember { mutableStateOf(initialTimelineLocked) }
    var viewMode by remember { mutableStateOf(initialViewMode) }

    val badgeLabel = when (step) {
        0 -> "WORKFLOW SETUP"
        1 -> "TIMELINE LAYOUT"
        2 -> "MULTI-TRACK TIMELINE"
        3 -> "BÉZIER GRAPH EDITOR"
        4 -> "EFFECT LIBRARY"
        else -> "3D WORKSPACE"
    }

    val title = when (step) {
        0 -> "Timeline Navigation Style"
        1 -> "Timeline View Mode"
        2 -> "Professional Timeline"
        3 -> "Bézier Keyframe Graph"
        4 -> "Visual FX & Shaders"
        else -> "3D Camera & Depth"
    }

    val subtitle = when (step) {
        0 -> "Choose your preferred playhead behavior. You can switch this at any time in the editor toolbar."
        1 -> "Choose how layers and tracks are structured in your project. You can switch this at any time in the editor."
        2 -> "Multi-track sequencing with adjustable height, magnetic snapping, and frame-accurate layer alignment."
        3 -> "Design cinematic physics and velocity curves with interactive tangent handles and instant flow presets."
        4 -> "Elevate your edits with categorized effects: Blur, Distortion, 3D Transforms, Color, and Light shaders."
        else -> "Position and rotate layers in full 3D space with real-time camera orbits, depth of field, and perspective."
    }

    val featureChips = when (step) {
        2 -> listOf("Multi-Track", "Snapping", "Precision Trim")
        3 -> listOf("Velocity Curves", "Tangents", "Flow Presets")
        4 -> listOf("GPU Shaders", "Chroma Key", "Color Grading")
        5 -> listOf("3D Camera", "Z-Depth", "Orbit & Pan")
        else -> emptyList()
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF04070D))
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        // Top Header: [AM] AFTER MOTION ... Skip
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(width = 34.dp, height = 26.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF101520))
                        .border(1.dp, Color(0xFF283248), RoundedCornerShape(6.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "AM",
                        color = Color.White,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.ExtraBold,
                        fontStyle = FontStyle.Italic
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Text(
                    text = "AFTER MOTION",
                    fontFamily = SpaceGroteskFontFamily,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.4.sp,
                    color = Color.White
                )
            }

            Text(
                text = "Skip",
                color = Color(0xFF94A3B8),
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable { onFinish(centerLocked, viewMode) }
                    .padding(horizontal = 10.dp, vertical = 6.dp)
                    .testTag("onboarding_skip")
            )
        }

        // Main Centered Body
        Column(
            modifier = Modifier
                .weight(1f)
                .widthIn(max = 540.dp)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            if (step <= 1) {
                // Step badge pill above title (steps 0 and 1 match reference 00:00-00:03)
                StepCategoryBadge(label = badgeLabel, showLock = step == 0)
                Spacer(modifier = Modifier.height(16.dp))
                Text(
                    text = title,
                    fontFamily = SpaceGroteskFontFamily,
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = subtitle,
                    color = Color(0xFF94A3B8),
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 12.dp)
                )
                Spacer(modifier = Modifier.height(26.dp))

                if (step == 0) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        WorkflowSelectableCard(
                            title = "Center-Locked",
                            description = "Playhead fixed at center. Tracks scroll under needle.",
                            selected = centerLocked,
                            icon = Icons.Default.PhoneAndroid,
                            isCenterLockedPreview = true,
                            onClick = { centerLocked = true },
                            testTag = "onboarding_center_locked",
                            modifier = Modifier.weight(1f)
                        )
                        WorkflowSelectableCard(
                            title = "Classic Desktop",
                            description = "Needle glides across tracks. Standard PC / AE style.",
                            selected = !centerLocked,
                            icon = Icons.Default.DesktopWindows,
                            isCenterLockedPreview = false,
                            onClick = { centerLocked = false },
                            testTag = "onboarding_classic_desktop",
                            modifier = Modifier.weight(1f)
                        )
                    }
                } else {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        ViewModeSelectableCard(
                            title = "Track Mode",
                            description = "Multiple clips on shared tracks. Premiere & CapCut style.",
                            selected = viewMode == "TRACK",
                            icon = Icons.Default.ViewStream,
                            isTrackMode = true,
                            onClick = { viewMode = "TRACK" },
                            testTag = "onboarding_track_mode",
                            modifier = Modifier.weight(1f)
                        )
                        ViewModeSelectableCard(
                            title = "Layer Mode",
                            description = "One dedicated layer per row. After Effects compositing style.",
                            selected = viewMode == "LAYER",
                            icon = Icons.Default.Layers,
                            isTrackMode = false,
                            onClick = { viewMode = "LAYER" },
                            testTag = "onboarding_layer_mode",
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            } else {
                // Steps 2..5: Framed Preview Graphic on top, then badge, title, description, 3 feature chips
                OnboardingShowcaseCard(step = step)
                Spacer(modifier = Modifier.height(20.dp))
                StepCategoryBadge(label = badgeLabel, showLock = false)
                Spacer(modifier = Modifier.height(14.dp))
                Text(
                    text = title,
                    fontFamily = SpaceGroteskFontFamily,
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(10.dp))
                Text(
                    text = subtitle,
                    color = Color(0xFF94A3B8),
                    fontSize = 13.5.sp,
                    lineHeight = 19.sp,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 8.dp)
                )
                Spacer(modifier = Modifier.height(18.dp))
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    featureChips.forEach { chip ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(10.dp))
                                .background(Color(0xFF0E131E))
                                .border(1.dp, Color(0xFF20283A), RoundedCornerShape(10.dp))
                                .padding(horizontal = 12.dp, vertical = 7.dp)
                        ) {
                            Text(
                                text = chip,
                                color = Color(0xFFD1D5DB),
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }
        }

        // 6 Step Indicator Dots
        Row(
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.padding(vertical = 16.dp)
        ) {
            repeat(6) { idx ->
                val active = idx == step
                Box(
                    modifier = Modifier
                        .height(6.dp)
                        .width(if (active) 22.dp else 6.dp)
                        .clip(CircleShape)
                        .background(if (active) ElectricBlueBright else Color(0xFF2A3244))
                )
            }
        }

        // Bottom Controls: [<- Back] [Next -> / Get Started ->]
        Row(
            modifier = Modifier
                .widthIn(max = 540.dp)
                .fillMaxWidth()
                .padding(bottom = 18.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            if (step < 5) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xFF0E131D))
                        .border(1.dp, Color(0xFF1F2738), RoundedCornerShape(14.dp))
                        .clickable(enabled = step > 0) { if (step > 0) step-- }
                        .testTag("onboarding_back"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = if (step > 0) Color.White else Color(0xFF4B5563),
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Back",
                        color = if (step > 0) Color.White else Color(0xFF4B5563),
                        fontSize = 15.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(ElectricBlue)
                        .clickable { step++ }
                        .testTag("onboarding_next"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Next", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                }
            } else {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(52.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(ElectricBlue)
                        .clickable { onFinish(centerLocked, viewMode) }
                        .testTag("onboarding_get_started"),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Get Started", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(18.dp))
                }
            }
        }
    }
}

@Composable
private fun StepCategoryBadge(label: String, showLock: Boolean) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(10.dp))
            .background(Color(0xFF101D38))
            .border(1.dp, Color(0xFF1F3868), RoundedCornerShape(10.dp))
            .padding(horizontal = 14.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showLock) {
            Icon(Icons.Default.Lock, contentDescription = null, tint = Color(0xFF60A5FA), modifier = Modifier.size(13.dp))
            Spacer(modifier = Modifier.width(6.dp))
        }
        Text(
            text = label,
            color = Color(0xFF60A5FA),
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Bold,
            letterSpacing = 1.sp
        )
    }
}

@Composable
private fun WorkflowSelectableCard(
    title: String,
    description: String,
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isCenterLockedPreview: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) Color(0xFF0C152B) else Color(0xFF0B0E16))
            .border(1.5.dp, if (selected) ElectricBlue else Color(0xFF1F2536), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(12.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF080A10))
                .border(1.dp, Color(0xFF1A2030), RoundedCornerShape(10.dp))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                val trackColors = listOf(Color(0xFF2563EB), Color(0xFF10B981), Color(0xFFEC4899))
                val yPositions = listOf(0.28f, 0.52f, 0.74f)
                yPositions.forEachIndexed { idx, frac ->
                    val y = size.height * frac
                    val startX = if (isCenterLockedPreview) size.width * (0.14f + idx * 0.1f) else size.width * 0.1f
                    val barW = size.width * (0.52f - idx * 0.06f)
                    drawRoundRect(
                        color = trackColors[idx].copy(alpha = 0.75f),
                        topLeft = Offset(startX, y),
                        size = Size(barW, 10.dp.toPx()),
                        cornerRadius = CornerRadius(3.dp.toPx(), 3.dp.toPx())
                    )
                }
                val phX = if (isCenterLockedPreview) size.width * 0.5f else size.width * 0.34f
                drawLine(AmberMarker, Offset(phX, 8.dp.toPx()), Offset(phX, size.height), strokeWidth = 2.dp.toPx())
                drawCircle(AmberMarker, radius = 4.dp.toPx(), center = Offset(phX, 8.dp.toPx()))
            }

            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(ElectricBlueBright),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = if (selected) ElectricBlueBright else TextSecondary, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(title, color = if (selected) Color(0xFF60A5FA) else Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = description,
            color = TextSecondary,
            fontSize = 11.sp,
            lineHeight = 15.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun ViewModeSelectableCard(
    title: String,
    description: String,
    selected: Boolean,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    isTrackMode: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .background(if (selected) Color(0xFF0C152B) else Color(0xFF0B0E16))
            .border(1.5.dp, if (selected) ElectricBlue else Color(0xFF1F2536), RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .padding(12.dp)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(84.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF080A10))
                .border(1.dp, Color(0xFF1A2030), RoundedCornerShape(10.dp))
        ) {
            Canvas(modifier = Modifier.fillMaxSize()) {
                if (isTrackMode) {
                    drawRoundRect(Color(0xFF2563EB), Offset(10.dp.toPx(), size.height * 0.34f), Size(size.width * 0.35f, 12.dp.toPx()), CornerRadius(4f, 4f))
                    drawRoundRect(Color(0xFF10B981), Offset(size.width * 0.48f, size.height * 0.34f), Size(size.width * 0.32f, 12.dp.toPx()), CornerRadius(4f, 4f))
                    drawRoundRect(Color(0xFFEC4899), Offset(size.width * 0.2f, size.height * 0.58f), Size(size.width * 0.5f, 12.dp.toPx()), CornerRadius(4f, 4f))
                } else {
                    listOf(Color(0xFF2563EB), Color(0xFFEC4899), Color(0xFF10B981)).forEachIndexed { idx, col ->
                        val y = size.height * (0.28f + idx * 0.2f)
                        drawRoundRect(col, Offset(size.width * (0.14f + idx * 0.1f), y), Size(size.width * 0.55f, 10.dp.toPx()), CornerRadius(4f, 4f))
                    }
                }
                val phX = size.width * 0.5f
                drawLine(PlayheadRed, Offset(phX, 8.dp.toPx()), Offset(phX, size.height), strokeWidth = 2.dp.toPx())
                drawCircle(AmberMarker, radius = 4.dp.toPx(), center = Offset(phX, 8.dp.toPx()))
            }

            if (selected) {
                Box(
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(6.dp)
                        .size(18.dp)
                        .clip(CircleShape)
                        .background(ElectricBlueBright),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(Icons.Default.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(12.dp))
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, contentDescription = null, tint = if (selected) ElectricBlueBright else TextSecondary, modifier = Modifier.size(15.dp))
            Spacer(modifier = Modifier.width(6.dp))
            Text(title, color = if (selected) Color(0xFF60A5FA) else Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.Bold)
        }
        Spacer(modifier = Modifier.height(6.dp))
        Text(
            text = description,
            color = TextSecondary,
            fontSize = 11.sp,
            lineHeight = 15.sp,
            textAlign = TextAlign.Center
        )
    }
}

@Composable
private fun OnboardingShowcaseCard(step: Int) {
    Box(
        modifier = Modifier
            .width(236.dp)
            .height(292.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(Color(0xFF0D111A))
            .border(1.dp, Color(0xFF232C40), RoundedCornerShape(20.dp))
            .padding(10.dp)
    ) {
        Column(modifier = Modifier.fillMaxSize()) {
            // Mock top bar matching screenshots in video
            Row(
                modifier = Modifier.fillMaxWidth().height(22.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text("Untitled...", color = Color.White, fontSize = 10.sp, fontWeight = FontWeight.Bold)
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(5.dp))
                        .background(ElectricBlue)
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                ) {
                    Text("Export", color = Color.White, fontSize = 8.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(6.dp))

            when (step) {
                2 -> {
                    // Multitrack showcase
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF070A12))
                            .border(1.dp, Color(0xFF1E2638), RoundedCornerShape(8.dp)),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text("AFTER MOTION", color = CyanAccent, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                            Text("Multi-Track Composition", color = TextSecondary, fontSize = 9.sp)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(5.dp), modifier = Modifier.weight(0.9f)) {
                        listOf(
                            Triple("T1", ElectricBlue, 0.72f),
                            Triple("T2", CyanGraph, 0.56f),
                            Triple("T3", MintGreen, 0.64f),
                            Triple("A1", LavenderAxis, 0.80f)
                        ).forEach { (label, col, frac) ->
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(label, color = TextSecondary, fontSize = 9.sp, fontFamily = JetBrainsMonoFontFamily, modifier = Modifier.width(24.dp))
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth(frac)
                                        .height(16.dp)
                                        .clip(RoundedCornerShape(4.dp))
                                        .background(col.copy(alpha = 0.35f))
                                        .border(1.dp, col, RoundedCornerShape(4.dp))
                                )
                            }
                        }
                    }
                }
                3 -> {
                    // Bezier Curve showcase
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF070A12)),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(68.dp)
                                .border(1.dp, ElectricBlueBright, RoundedCornerShape(6.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("KEY", color = CyanAccent, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Canvas(modifier = Modifier.fillMaxWidth().weight(1f).clip(RoundedCornerShape(8.dp)).background(Color(0xFF090C14))) {
                        val h = size.height
                        val w = size.width
                        drawLine(ElectricBlueBright.copy(alpha = 0.4f), Offset(0f, h * 0.6f), Offset(w, h * 0.6f), strokeWidth = 1.5f)
                        val p = Path().apply {
                            moveTo(w * 0.1f, h * 0.8f)
                            cubicTo(w * 0.32f, h * 0.12f, w * 0.68f, h * 0.12f, w * 0.9f, h * 0.4f)
                        }
                        drawPath(p, CyanAccent, style = Stroke(width = 3.dp.toPx(), cap = StrokeCap.Round))
                        drawCircle(AmberMarker, radius = 5.dp.toPx(), center = Offset(w * 0.1f, h * 0.8f))
                        drawCircle(AmberMarker, radius = 5.dp.toPx(), center = Offset(w * 0.9f, h * 0.4f))
                    }
                }
                4 -> {
                    // Effect Library 3x3 grid showcase
                    val fxIcons = listOf(
                        "Blur" to Icons.Default.BlurOn,
                        "Glow" to Icons.Default.AutoFixHigh,
                        "Wave" to Icons.Default.Waves,
                        "Grade" to Icons.Default.ColorLens,
                        "Grain" to Icons.Default.Grain,
                        "Chroma" to Icons.Default.Layers,
                        "Curves" to Icons.Default.ShowChart,
                        "3D" to Icons.Default.ViewInAr,
                        "Camera" to Icons.Default.CameraAlt
                    )
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.weight(1f)) {
                        Text("Effects Library", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        fxIcons.chunked(3).forEach { row ->
                            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                row.forEach { (fxLabel, fxIcon) ->
                                    Column(
                                        modifier = Modifier
                                            .weight(1f)
                                            .height(62.dp)
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(Color(0xFF141A28))
                                            .border(1.dp, Color(0xFF26304A), RoundedCornerShape(10.dp)),
                                        horizontalAlignment = Alignment.CenterHorizontally,
                                        verticalArrangement = Arrangement.Center
                                    ) {
                                        Icon(fxIcon, contentDescription = null, tint = CyanAccent, modifier = Modifier.size(18.dp))
                                        Spacer(modifier = Modifier.height(4.dp))
                                        Text(fxLabel, color = Color.White, fontSize = 9.sp)
                                    }
                                }
                            }
                        }
                    }
                }
                else -> {
                    // 3D Workspace showcase
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(0xFF070A12)),
                        contentAlignment = Alignment.Center
                    ) {
                        Canvas(modifier = Modifier.fillMaxSize()) {
                            val cx = size.width * 0.5f
                            val cy = size.height * 0.5f
                            drawRect(ElectricBlueBright.copy(alpha = 0.25f), Offset(cx - 45f, cy - 30f), Size(90f, 60f))
                            drawRect(CyanAccent, Offset(cx - 45f, cy - 30f), Size(90f, 60f), style = Stroke(2.dp.toPx()))
                            drawLine(Color(0xFFEF4444), Offset(cx, cy), Offset(cx + 42f, cy), strokeWidth = 2.5f)
                            drawLine(Color(0xFF22C55E), Offset(cx, cy), Offset(cx, cy - 42f), strokeWidth = 2.5f)
                            drawLine(Color(0xFF3B82F6), Offset(cx, cy), Offset(cx - 28f, cy + 28f), strokeWidth = 2.5f)
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        listOf("Rotation X" to "0.0°", "Rotation Y" to "24.0°", "Z-Depth" to "420").forEach { (k, v) ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(6.dp))
                                    .background(Color(0xFF141824))
                                    .padding(horizontal = 8.dp, vertical = 5.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(k, color = TextSecondary, fontSize = 9.5.sp)
                                Text(v, color = CyanAccent, fontSize = 9.5.sp, fontFamily = JetBrainsMonoFontFamily)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun ReleaseNotesDialog(
    onDismiss: (dontShowAgain: Boolean) -> Unit
) {
    var dontShowAgain by remember { mutableStateOf(false) }

    Dialog(
        onDismissRequest = { onDismiss(dontShowAgain) },
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xAA02050D))
                .padding(horizontal = 20.dp),
            contentAlignment = Alignment.Center
        ) {
            Column(
                modifier = Modifier
                    .widthIn(max = 460.dp)
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(Color(0xFF171A22))
                    .border(1.dp, Color(0xFF2B3242), RoundedCornerShape(20.dp))
                    .padding(20.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            text = "Release Notes",
                            color = Color.White,
                            fontSize = 18.sp,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(0xFF1E3A8A))
                                .padding(horizontal = 8.dp, vertical = 3.dp)
                        ) {
                            Text("v2.7.9", color = Color(0xFF60A5FA), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    IconButton(
                        onClick = { onDismiss(dontShowAgain) },
                        modifier = Modifier.size(30.dp)
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Close", tint = TextSecondary, modifier = Modifier.size(18.dp))
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                HorizontalDivider(color = Color(0xFF252B3B))
                Spacer(modifier = Modifier.height(12.dp))

                Column(
                    modifier = Modifier
                        .height(260.dp)
                        .verticalScroll(rememberScrollState()),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text("Fixed:", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                    val notes = listOf(
                        "Particle World & Deep Glow (2D/3D): Fixed CC Particle World disappearing under Deep Glow on solid layers, improved natural 2D blending, and restored visibility in the 3D environment",
                        "3D Export Camera Angle: Fixed 3D objects exporting from the free-fly viewport angle — exports now always follow the scene camera, or the default front 2D view when no camera is present",
                        "3D Depth Compositing, Mesh Effects & Motion Paths: Depth-sorted 3D layers in 2D Active Camera view to match the 3D workspace and export, and fixed 3D mesh effects, motion blur compositing, and motion paths",
                        "Export Motion Blur Rotation & Parent Transforms: Switched export motion blur rotation to shortest-arc quaternion slerp to prevent Euler flip spins near ±90° and baked composed Null parent world transforms accurately"
                    )
                    notes.forEach { bullet ->
                        Text(
                            text = "• $bullet",
                            color = Color(0xFFD1D5DB),
                            fontSize = 12.5.sp,
                            lineHeight = 18.sp
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))
                HorizontalDivider(color = Color(0xFF252B3B))
                Spacer(modifier = Modifier.height(8.dp))

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { dontShowAgain = !dontShowAgain },
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = dontShowAgain,
                        onCheckedChange = { dontShowAgain = it },
                        colors = CheckboxDefaults.colors(
                            checkedColor = ElectricBlue,
                            uncheckedColor = TextSecondary
                        )
                    )
                    Text("Don't show again", color = TextPrimary, fontSize = 13.5.sp)
                }

                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = { onDismiss(dontShowAgain) },
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                    modifier = Modifier
                        .align(Alignment.CenterHorizontally)
                        .width(108.dp)
                        .height(40.dp)
                        .testTag("release_notes_ok")
                ) {
                    Text("OK", color = Color.White, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
