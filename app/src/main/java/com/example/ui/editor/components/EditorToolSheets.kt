package com.example.ui.editor.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.AcUnit
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.Category
import androidx.compose.material.icons.filled.CenterFocusWeak
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.ContentCut
import androidx.compose.material.icons.filled.CropRotate
import androidx.compose.material.icons.filled.CropFree
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Extension
import androidx.compose.material.icons.filled.FilterBAndW
import androidx.compose.material.icons.filled.FirstPage
import androidx.compose.material.icons.filled.Grid4x4
import androidx.compose.material.icons.filled.Hd
import androidx.compose.material.icons.filled.Image
import androidx.compose.material.icons.filled.KeyboardTab
import androidx.compose.material.icons.filled.LastPage
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.MusicNote
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.PushPin
import androidx.compose.material.icons.filled.Speed
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material.icons.filled.Subtitles
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Videocam
import androidx.compose.material.icons.filled.ViewInAr
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Switch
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.Canvas
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.material.icons.filled.CropSquare
import com.example.data.models.ShapeType
import kotlin.math.cos
import kotlin.math.sin
import com.example.data.models.AudioClipConfig
import com.example.data.models.BuiltInCatalog
import com.example.data.models.ChromaKeyConfig
import com.example.data.models.ClipEffects
import com.example.data.models.ClipType
import com.example.data.models.ColorGrading
import com.example.data.models.LutPreset
import com.example.data.models.MaskConfig
import com.example.data.models.MaskType
import com.example.data.models.MusicTrackAsset
import com.example.data.models.TextAlignmentMode
import com.example.data.models.TextAnimationType
import com.example.data.models.TextLayerStyle
import com.example.data.models.TimelineClip
import com.example.ui.theme.AmberMarker
import com.example.ui.theme.CoralControl
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EditorBorderSubtle
import com.example.ui.theme.EditorCardBg
import com.example.ui.theme.EditorDivider
import com.example.ui.theme.EditorFontChoice
import com.example.ui.theme.EditorPanelBg
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.MintGreen
import com.example.ui.theme.OrangeShape
import com.example.ui.theme.PlayheadRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun EditorBottomToolbar(
    quickTools: List<String>,
    onToolSelected: (String) -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF0B0D12))
            .navigationBarsPadding()
            .horizontalScroll(rememberScrollState())
            .padding(horizontal = 8.dp, vertical = 8.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        val defaultTools = listOf(
            Triple("Add", Icons.Default.AddCircleOutline, "tool_add"),
            Triple("3D +", Icons.Default.ViewInAr, "tool_3d"),
            Triple("Text", Icons.Default.TextFields, "tool_text"),
            Triple("Shape", Icons.Default.Category, "tool_shape"),
            Triple("Camera", Icons.Default.Videocam, "tool_camera"),
            Triple("3D Mesh", Icons.Default.Grid4x4, "tool_3d_mesh"),
            Triple("Marker", Icons.Default.BookmarkBorder, "tool_marker"),
            Triple("Color", Icons.Default.Palette, "tool_color"),
            Triple("FX", Icons.Default.AutoFixHigh, "tool_fx"),
            Triple("Audio", Icons.Default.MusicNote, "tool_audio"),
            Triple("Chroma", Icons.Default.FilterBAndW, "tool_chroma"),
            Triple("Speed", Icons.Default.Speed, "tool_speed"),
            Triple("SRT", Icons.Default.Subtitles, "tool_srt")
        ).filter { it.first == "Add" || quickTools.isEmpty() || quickTools.contains(it.first) || it.first in listOf("Color", "FX", "Audio", "Chroma", "Speed", "SRT") }

        defaultTools.forEach { (label, icon, tag) ->
            Column(
                modifier = Modifier
                    .width(56.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .clickable { onToolSelected(label) }
                    .padding(vertical = 4.dp)
                    .testTag(tag),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(icon, contentDescription = label, tint = Color(0xFFE5E7EB), modifier = Modifier.size(22.dp))
                Spacer(modifier = Modifier.height(3.dp))
                Text(label, color = Color(0xFFD1D5DB), fontSize = 10.5.sp, maxLines = 1)
            }
        }
    }
}

@Composable
fun QuickAddLayerBottomToolbar(
    onBack: () -> Unit,
    onMedia: () -> Unit,
    onAudio: () -> Unit,
    onSolid: () -> Unit,
    onAdjustment: () -> Unit,
    onNull: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF0B0D12))
            .navigationBarsPadding()
            .padding(horizontal = 6.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onBack)
                .testTag("quick_add_back"),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Close Quick Add", tint = Color.White, modifier = Modifier.size(20.dp))
        }
        val items = listOf(
            Triple("Media", Icons.Default.Image, ElectricBlueBright to onMedia),
            Triple("Audio", Icons.Default.MusicNote, MintGreen to onAudio),
            Triple("Solid", Icons.Default.CropSquare, Color(0xFFD946EF) to onSolid),
            Triple("Adjustment", Icons.Default.Layers, Color(0xFFEC4899) to onAdjustment),
            Triple("Null", Icons.Default.CenterFocusWeak, Color(0xFFF97316) to onNull)
        )
        Row(
            modifier = Modifier.weight(1f),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { (label, icon, tintAndAction) ->
                Column(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { tintAndAction.second() }
                        .padding(horizontal = 8.dp, vertical = 4.dp)
                        .testTag("quick_add_${label.lowercase()}"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(icon, contentDescription = label, tint = tintAndAction.first, modifier = Modifier.size(21.dp))
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(label, color = Color(0xFFD1D5DB), fontSize = 10.5.sp, maxLines = 1)
                }
            }
        }
    }
}

@Composable
fun ContextualClipBottomToolbar(
    isShapeClip: Boolean = false,
    onDeselectClip: () -> Unit,
    onToolSelected: (String) -> Unit
) {
    val clipTools = buildList {
        add("Edit" to Icons.Default.ContentCut)
        add("Transform" to Icons.Default.CropRotate)
        add("Speed" to Icons.Default.Speed)
        add("Transition" to Icons.Default.SwapHoriz)
        add("Effects" to Icons.Default.AutoFixHigh)
        if (isShapeClip) add("Shape" to Icons.Default.Category)
        add("Filter" to Icons.Default.Palette)
        add("Blend" to Icons.Default.Layers)
        add("Puppet" to Icons.Default.PushPin)
        add("Tracker" to Icons.Default.CropFree)
        add("Null" to Icons.Default.CenterFocusWeak)
        add("Markers" to Icons.Default.BookmarkBorder)
        add("Proxy" to Icons.Default.Hd)
        add("Plugin" to Icons.Default.Extension)
        add("AI Agent" to Icons.Default.Bolt)
        add("Nest" to Icons.Default.KeyboardTab)
        add("Replace" to Icons.Default.SwapHoriz)
        add("Delete" to Icons.Default.Delete)
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .background(Color(0xFF0B0D12))
            .navigationBarsPadding()
            .padding(horizontal = 6.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // Leading Back arrow to return to Add toolbar (matching 14-55-39..52)
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(10.dp))
                .clickable(onClick = onDeselectClip)
                .testTag("clip_toolbar_back"),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Close Clip Toolbar", tint = Color.White, modifier = Modifier.size(20.dp))
        }

        Row(
            modifier = Modifier
                .weight(1f)
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            clipTools.forEach { (label, icon) ->
                val isDelete = label == "Delete"
                val isNest = label == "Nest"
                val hasDot = label == "Transform" || label == "Tracker"
                val hasStar = label == "AI Agent"
                val tint = when {
                    isDelete -> PlayheadRed
                    isNest -> ElectricBlueBright
                    else -> Color(0xFFE5E7EB)
                }
                Column(
                    modifier = Modifier
                        .width(58.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onToolSelected(label) }
                        .padding(vertical = 4.dp)
                        .testTag("clip_tool_${label.lowercase().replace(" ", "_")}"),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Box {
                        Icon(icon, contentDescription = label, tint = tint, modifier = Modifier.size(21.dp))
                        if (hasDot) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(6.dp)
                                    .clip(CircleShape)
                                    .background(CyanAccent)
                            )
                        } else if (hasStar) {
                            Box(
                                modifier = Modifier
                                    .align(Alignment.TopEnd)
                                    .size(11.dp)
                                    .clip(CircleShape)
                                    .background(AmberMarker),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Star, contentDescription = null, tint = Color.Black, modifier = Modifier.size(8.dp))
                            }
                        }
                    }
                    Spacer(modifier = Modifier.height(3.dp))
                    Text(
                        text = label,
                        color = if (isDelete) PlayheadRed else if (isNest) ElectricBlueBright else Color(0xFFD1D5DB),
                        fontSize = 10.5.sp,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@Composable
fun SelectedClipFloatingControls(
    onJumpStart: () -> Unit,
    onTrimLeft: () -> Unit,
    onSplit: () -> Unit,
    onTrimRight: () -> Unit,
    onJumpEnd: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit,
    modifier: Modifier = Modifier
) {
    Box(modifier = modifier.fillMaxWidth().padding(horizontal = 12.dp)) {
        // Floating 5-Button Trim / Split Pill matching 14-55-39..52
        Row(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .clip(RoundedCornerShape(26.dp))
                .background(Color(0xEE181B24))
                .border(1.dp, EditorBorderSubtle, RoundedCornerShape(26.dp))
                .padding(horizontal = 8.dp, vertical = 5.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            TrimPillIcon(Icons.Default.FirstPage, "Jump Clip Start", false, onJumpStart)
            TrimPillIcon(Icons.Default.KeyboardTab, "Trim Left", false, onTrimLeft)
            TrimPillIcon(Icons.Default.ContentCut, "Split Clip", true, onSplit)
            TrimPillIcon(Icons.Default.KeyboardTab, "Trim Right", false, onTrimRight)
            TrimPillIcon(Icons.Default.LastPage, "Jump Clip End", false, onJumpEnd)
        }

        // Bottom-Right Vertical Pill: Duplicate + Delete matching 14-55-39..52
        Column(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xEE181B24))
                .border(1.dp, EditorBorderSubtle, RoundedCornerShape(22.dp))
                .padding(vertical = 8.dp, horizontal = 8.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Default.ContentCopy,
                contentDescription = "Duplicate Clip",
                tint = Color.White,
                modifier = Modifier.size(20.dp).clickable(onClick = onDuplicate).testTag("floating_duplicate_clip")
            )
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Delete Clip",
                tint = PlayheadRed,
                modifier = Modifier.size(20.dp).clickable(onClick = onDelete).testTag("floating_delete_clip")
            )
        }
    }
}

@Composable
private fun TrimPillIcon(
    icon: ImageVector,
    description: String,
    activeBlue: Boolean,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(38.dp)
            .clip(RoundedCornerShape(10.dp))
            .background(if (activeBlue) Color(0xFF13264D) else Color.Transparent)
            .border(if (activeBlue) 1.5.dp else 0.dp, if (activeBlue) ElectricBlue else Color.Transparent, RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        contentAlignment = Alignment.Center
    ) {
        Icon(icon, contentDescription = description, tint = if (activeBlue) ElectricBlueBright else Color.White, modifier = Modifier.size(19.dp))
    }
}

@Composable
fun AddFloatingMenuPopup(
    onMedia: () -> Unit,
    onAudio: () -> Unit,
    onText: () -> Unit,
    onSelectShape: (ShapeType) -> Unit,
    onOpenSolidColor: () -> Unit,
    onControlLayer: (ClipType) -> Unit,
    onAddTrackAbove: () -> Unit,
    onAddTrackBelow: () -> Unit,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier
) {
    var activeSubMenu by remember { mutableStateOf<String?>(null) }

    // Primary Add Menu + Cascading Submenus ("Shapes >" 15-14-00, "Control >" 14-55-21, "Track >" 14-55-14)
    Row(
        modifier = modifier,
        verticalAlignment = Alignment.Bottom,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Column(
            modifier = Modifier
                .width(196.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF171B24))
                .border(1.dp, EditorBorderSubtle, RoundedCornerShape(14.dp))
        ) {
            AddMenuRow("Media", Icons.Default.Image, ElectricBlueBright, false) { onDismiss(); onMedia() }
            HorizontalDivider(color = EditorDivider)
            AddMenuRow("Audio", Icons.Default.MusicNote, MintGreen, false) { onDismiss(); onAudio() }
            HorizontalDivider(color = EditorDivider)
            AddMenuRow("Text", Icons.Default.TextFields, ElectricBlueBright, false) { onDismiss(); onText() }
            HorizontalDivider(color = EditorDivider)
            AddMenuRow("Shapes", Icons.Default.Category, OrangeShape, true) {
                activeSubMenu = if (activeSubMenu == "Shapes") null else "Shapes"
            }
            HorizontalDivider(color = EditorDivider)
            AddMenuRow("Control", Icons.Default.Tune, CoralControl, true) {
                activeSubMenu = if (activeSubMenu == "Control") null else "Control"
            }
            HorizontalDivider(color = EditorDivider)
            AddMenuRow("Track", Icons.Default.List, ElectricBlueBright, true) {
                activeSubMenu = if (activeSubMenu == "Track") null else "Track"
            }
        }

        if (activeSubMenu == "Shapes") {
            val shapeEntries = listOf(
                ShapeType.SOLID,
                ShapeType.RECTANGLE,
                ShapeType.CIRCLE,
                ShapeType.TRIANGLE,
                ShapeType.STAR,
                ShapeType.POLYGON,
                ShapeType.CAPSULE
            )
            Column(
                modifier = Modifier
                    .width(196.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF171B24))
                    .border(1.dp, EditorBorderSubtle, RoundedCornerShape(14.dp))
            ) {
                shapeEntries.forEachIndexed { idx, st ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable {
                                onDismiss()
                                if (st == ShapeType.SOLID) onOpenSolidColor()
                                else onSelectShape(st)
                            }
                            .padding(horizontal = 14.dp, vertical = 12.dp)
                            .testTag("add_shape_${st.name.lowercase()}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ShapeMenuIconCanvas(shapeType = st)
                        Spacer(modifier = Modifier.width(12.dp))
                        Text(st.label, color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
                    }
                    if (idx < shapeEntries.lastIndex) {
                        HorizontalDivider(color = EditorDivider)
                    }
                }
            }
        } else if (activeSubMenu == "Track") {
            Column(
                modifier = Modifier
                    .width(196.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF171B24))
                    .border(1.dp, EditorBorderSubtle, RoundedCornerShape(14.dp))
            ) {
                AddMenuRow("Add Track Above", Icons.Default.ArrowUpward, CyanAccent, false) {
                    onDismiss(); onAddTrackAbove()
                }
                HorizontalDivider(color = EditorDivider)
                AddMenuRow("Add Track Below", Icons.Default.ArrowDownward, OrangeShape, false) {
                    onDismiss(); onAddTrackBelow()
                }
            }
        } else if (activeSubMenu == "Control") {
            Column(
                modifier = Modifier
                    .width(196.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(Color(0xFF171B24))
                    .border(1.dp, EditorBorderSubtle, RoundedCornerShape(14.dp))
            ) {
                AddMenuRow("Adjustment", Icons.Default.Layers, Color(0xFFEC4899), false) {
                    onDismiss(); onControlLayer(ClipType.ADJUSTMENT)
                }
                HorizontalDivider(color = EditorDivider)
                AddMenuRow("Camera", Icons.Default.Videocam, CyanAccent, false) {
                    onDismiss(); onControlLayer(ClipType.CAMERA)
                }
                HorizontalDivider(color = EditorDivider)
                AddMenuRow("Null Object", Icons.Default.CenterFocusWeak, Color(0xFFF97316), false) {
                    onDismiss(); onControlLayer(ClipType.NULL_OBJECT)
                }
                HorizontalDivider(color = EditorDivider)
                AddMenuRow("3D Mesh", Icons.Default.Grid4x4, CyanAccent, false) {
                    onDismiss(); onControlLayer(ClipType.THREE_D_MESH)
                }
                HorizontalDivider(color = EditorDivider)
                AddMenuRow("Light", Icons.Default.WbSunny, AmberMarker, false) {
                    onDismiss(); onControlLayer(ClipType.LIGHT)
                }
                HorizontalDivider(color = EditorDivider)
                AddMenuRow("Simulation", Icons.Default.AcUnit, ElectricBlueBright, false) {
                    onDismiss(); onControlLayer(ClipType.SIMULATION)
                }
            }
        }
    }
}

@Composable
fun ShapeMenuIconCanvas(shapeType: ShapeType, modifier: Modifier = Modifier) {
    Canvas(modifier = modifier.size(18.dp)) {
        val w = size.width
        val h = size.height
        val cx = w / 2f
        val cy = h / 2f
        val r = w * 0.42f
        when (shapeType) {
            ShapeType.SOLID -> drawRoundRect(
                color = Color(0xFFF59E0B),
                topLeft = Offset(w * 0.1f, h * 0.1f),
                size = Size(w * 0.8f, h * 0.8f),
                cornerRadius = CornerRadius(2.5.dp.toPx())
            )
            ShapeType.RECTANGLE -> drawRoundRect(
                color = Color(0xFFFBBF24),
                topLeft = Offset(w * 0.1f, h * 0.1f),
                size = Size(w * 0.8f, h * 0.8f),
                cornerRadius = CornerRadius(2.5.dp.toPx())
            )
            ShapeType.CIRCLE -> drawCircle(Color(0xFFFB7185), radius = r, center = Offset(cx, cy))
            ShapeType.TRIANGLE -> {
                val p = Path().apply {
                    moveTo(cx, h * 0.14f)
                    lineTo(w * 0.88f, h * 0.84f)
                    lineTo(w * 0.12f, h * 0.84f)
                    close()
                }
                drawPath(p, Color(0xFF4ADE80), style = Stroke(width = 1.8.dp.toPx(), cap = StrokeCap.Round))
            }
            ShapeType.STAR -> {
                val p = Path()
                for (i in 0 until 10) {
                    val rad = if (i % 2 == 0) r * 1.08f else r * 0.48f
                    val a = Math.toRadians((i * 36 - 90).toDouble())
                    val x = cx + (cos(a) * rad).toFloat()
                    val y = cy + (sin(a) * rad).toFloat()
                    if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
                }
                p.close()
                drawPath(p, Color(0xFFFACC15))
            }
            ShapeType.POLYGON -> {
                val p = Path()
                for (i in 0 until 5) {
                    val a = Math.toRadians((i * 72 - 90).toDouble())
                    val x = cx + (cos(a) * r * 1.05f).toFloat()
                    val y = cy + (sin(a) * r * 1.05f).toFloat()
                    if (i == 0) p.moveTo(x, y) else p.lineTo(x, y)
                }
                p.close()
                drawPath(p, Color(0xFF38BDF8))
            }
            ShapeType.CAPSULE -> drawRoundRect(
                color = Color(0xFFEC4899),
                topLeft = Offset(w * 0.1f, h * 0.1f),
                size = Size(w * 0.8f, h * 0.8f),
                cornerRadius = CornerRadius(3.5.dp.toPx()),
                style = Stroke(width = 1.6.dp.toPx(), pathEffect = PathEffect.dashPathEffect(floatArrayOf(4.5f, 3.5f)))
            )
            ShapeType.DIAMOND, ShapeType.ARROW -> drawCircle(OrangeShape, radius = r, center = Offset(cx, cy))
        }
    }
}

@Composable
private fun AddMenuRow(
    label: String,
    icon: ImageVector,
    tint: Color,
    hasChevron: Boolean,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 12.dp)
            .testTag("add_menu_${label.lowercase().replace(" ", "_")}"),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Text(label, color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        if (hasChevron) {
            Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = null, tint = TextSecondary, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
fun ColorAndEffectsPanel(
    clip: TimelineClip?,
    onBack: () -> Unit,
    onUpdateColor: (ColorGrading) -> Unit,
    onUpdateEffects: (ClipEffects) -> Unit,
    modifier: Modifier = Modifier
) {
    var tab by remember { mutableIntStateOf(0) } // 0=Color Grading, 1=LUTs, 2=FX
    Column(modifier = modifier.fillMaxWidth().background(EditorPanelBg)) {
        PanelHeader("Color Grading & FX", onBack) {
            clip?.let {
                onUpdateColor(ColorGrading())
                onUpdateEffects(ClipEffects())
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            listOf("Adjust", "LUTs", "Effects").forEachIndexed { idx, label ->
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(8.dp))
                        .background(if (tab == idx) ElectricBlue else EditorCardBg)
                        .clickable { tab = idx }
                        .padding(vertical = 7.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        if (clip == null) {
            EmptyClipPrompt()
            return
        }
        val cg = clip.colorGrading
        val fx = clip.effects
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            when (tab) {
                0 -> {
                    LabeledSlider("Temperature", cg.temperature, -100f..100f) { onUpdateColor(cg.copy(temperature = it)) }
                    LabeledSlider("Brightness", cg.brightness, -100f..100f) { onUpdateColor(cg.copy(brightness = it)) }
                    LabeledSlider("Contrast", cg.contrast, -100f..100f) { onUpdateColor(cg.copy(contrast = it)) }
                    LabeledSlider("Saturation", cg.saturation, -100f..100f) { onUpdateColor(cg.copy(saturation = it)) }
                    LabeledSlider("Tint", cg.tint, -100f..100f) { onUpdateColor(cg.copy(tint = it)) }
                    LabeledSlider("Highlights", cg.highlights, -100f..100f) { onUpdateColor(cg.copy(highlights = it)) }
                    LabeledSlider("Shadows", cg.shadows, -100f..100f) { onUpdateColor(cg.copy(shadows = it)) }
                    LabeledSlider("Sharpen", cg.sharpen, 0f..100f) { onUpdateColor(cg.copy(sharpen = it)) }
                    LabeledSlider("Blur", cg.blur, 0f..100f) { onUpdateColor(cg.copy(blur = it)) }
                    LabeledSlider("Vignette", cg.vignette, 0f..100f) { onUpdateColor(cg.copy(vignette = it)) }
                }
                1 -> {
                    LutPreset.entries.forEach { lut ->
                        val active = cg.lutPreset == lut
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(vertical = 3.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (active) Color(0xFF152544) else EditorCardBg)
                                .border(1.dp, if (active) ElectricBlue else EditorBorderSubtle, RoundedCornerShape(10.dp))
                                .clickable { onUpdateColor(cg.copy(lutPreset = lut)) }
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(lut.label, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            if (active) Text("Active", color = CyanAccent, fontSize = 12.sp)
                        }
                    }
                }
                else -> {
                    LabeledSlider("Glow", fx.glow, 0f..100f) { onUpdateEffects(fx.copy(glow = it)) }
                    LabeledSlider("RGB Split", fx.rgbSplit, 0f..100f) { onUpdateEffects(fx.copy(rgbSplit = it)) }
                    LabeledSlider("Glitch", fx.glitch, 0f..100f) { onUpdateEffects(fx.copy(glitch = it)) }
                    LabeledSlider("Camera Shake", fx.shake, 0f..100f) { onUpdateEffects(fx.copy(shake = it)) }
                    LabeledSlider("Motion Blur", fx.motionBlur, 0f..100f) { onUpdateEffects(fx.copy(motionBlur = it)) }
                    LabeledSlider("Film Grain", fx.filmGrain, 0f..100f) { onUpdateEffects(fx.copy(filmGrain = it)) }
                    LabeledSlider("VHS Retro", fx.vhs, 0f..100f) { onUpdateEffects(fx.copy(vhs = it)) }
                    LabeledSlider("Chromatic Aberration", fx.chromaticAberration, 0f..100f) { onUpdateEffects(fx.copy(chromaticAberration = it)) }
                    Row(
                        modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text("Video Stabilization", color = TextPrimary, fontSize = 13.sp)
                        Switch(checked = fx.stabilization, onCheckedChange = { onUpdateEffects(fx.copy(stabilization = it)) })
                    }
                }
            }
            Spacer(modifier = Modifier.height(14.dp))
        }
    }
}

@Composable
fun ChromaAndMaskPanel(
    clip: TimelineClip?,
    onBack: () -> Unit,
    onUpdateChroma: (ChromaKeyConfig) -> Unit,
    onUpdateMask: (MaskConfig) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth().background(EditorPanelBg)) {
        PanelHeader("Chroma Key & Masking", onBack) {
            onUpdateChroma(ChromaKeyConfig())
            onUpdateMask(MaskConfig())
        }
        if (clip == null) {
            EmptyClipPrompt()
            return
        }
        val ck = clip.chromaKey
        val mask = clip.mask
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Green Screen / Chroma Key", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                Switch(checked = ck.enabled, onCheckedChange = { onUpdateChroma(ck.copy(enabled = it)) })
            }
            if (ck.enabled) {
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    listOf(0xFF00C853L to "Green", 0xFF1D4ED8L to "Blue", 0xFF111827L to "Black").forEach { (hex, lbl) ->
                        val act = ck.keyColorHex == hex
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (act) ElectricBlue else EditorCardBg)
                                .clickable { onUpdateChroma(ck.copy(keyColorHex = hex)) }
                                .padding(8.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.Center
                        ) {
                            Box(modifier = Modifier.size(14.dp).clip(CircleShape).background(Color(hex)))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(lbl, color = Color.White, fontSize = 11.sp)
                        }
                    }
                }
                LabeledSlider("Similarity", ck.similarity, 0.05f..0.85f) { onUpdateChroma(ck.copy(similarity = it)) }
                LabeledSlider("Smoothness", ck.smoothness, 0.01f..0.6f) { onUpdateChroma(ck.copy(smoothness = it)) }
                LabeledSlider("Spill Suppression", ck.spillSuppression, 0f..1f) { onUpdateChroma(ck.copy(spillSuppression = it)) }
            }

            HorizontalDivider(color = EditorDivider)
            Text("Shape Mask", color = TextPrimary, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                MaskType.entries.forEach { mType ->
                    val act = mask.type == mType
                    Box(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (act) ElectricBlue else EditorCardBg)
                            .clickable { onUpdateMask(mask.copy(type = mType)) }
                            .padding(horizontal = 12.dp, vertical = 7.dp)
                    ) {
                        Text(mType.label, color = Color.White, fontSize = 12.sp)
                    }
                }
            }
            if (mask.type != MaskType.NONE) {
                LabeledSlider("Mask Scale", mask.scale, 0.1f..1.5f) { onUpdateMask(mask.copy(scale = it)) }
                LabeledSlider("Feather", mask.feather, 0f..0.5f) { onUpdateMask(mask.copy(feather = it)) }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Invert Mask", color = TextPrimary, fontSize = 13.sp)
                    Switch(checked = mask.inverted, onCheckedChange = { onUpdateMask(mask.copy(inverted = it)) })
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
fun TextAndSubtitlePanel(
    clip: TimelineClip?,
    onBack: () -> Unit,
    onAddTextLayer: (String) -> Unit,
    onUpdateTextStyle: (TextLayerStyle) -> Unit,
    onImportSrtClick: () -> Unit,
    onExportSrtClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth().background(EditorPanelBg)) {
        PanelHeader("Text, Typography & SRT", onBack, onReset = null)
        val ts = clip?.textStyle
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onAddTextLayer("New Headline") },
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("+ Add Text", color = Color.White, fontSize = 12.sp)
                }
                Button(
                    onClick = onImportSrtClick,
                    colors = ButtonDefaults.buttonColors(containerColor = EditorCardBg),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Import SRT", color = CyanAccent, fontSize = 12.sp)
                }
                Button(
                    onClick = onExportSrtClick,
                    colors = ButtonDefaults.buttonColors(containerColor = EditorCardBg),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Export SRT", color = Color.White, fontSize = 12.sp)
                }
            }

            if (ts != null) {
                OutlinedTextField(
                    value = ts.text,
                    onValueChange = { onUpdateTextStyle(ts.copy(text = it)) },
                    label = { Text("Text Content", color = TextSecondary) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        focusedBorderColor = ElectricBlue,
                        unfocusedBorderColor = EditorBorderSubtle
                    ),
                    modifier = Modifier.fillMaxWidth()
                )
                Text("Font Family", color = TextSecondary, fontSize = 12.sp)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    EditorFontChoice.entries.forEach { font ->
                        val act = ts.fontId == font.id
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (act) ElectricBlue else EditorCardBg)
                                .clickable { onUpdateTextStyle(ts.copy(fontId = font.id)) }
                                .padding(horizontal = 10.dp, vertical = 7.dp)
                        ) {
                            Text(font.displayName, fontFamily = font.fontFamily, color = Color.White, fontSize = 12.sp)
                        }
                    }
                }

                LabeledSlider("Font Size", ts.fontSizeSp, 14f..80f, "sp") { onUpdateTextStyle(ts.copy(fontSizeSp = it)) }
                LabeledSlider("Letter Spacing", ts.letterSpacing, -2f..12f) { onUpdateTextStyle(ts.copy(letterSpacing = it)) }
                LabeledSlider("Stroke Width", ts.strokeWidth, 0f..10f) { onUpdateTextStyle(ts.copy(strokeWidth = it)) }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(0xFFFFFFFFL, 0xFF22D3EEL, 0xFFFACC15L, 0xFFEF4444L, 0xFF3B82F6L).forEach { hex ->
                        Box(
                            modifier = Modifier
                                .size(28.dp)
                                .clip(CircleShape)
                                .background(Color(hex))
                                .border(2.dp, if (ts.colorHex == hex) ElectricBlue else Color.Transparent, CircleShape)
                                .clickable { onUpdateTextStyle(ts.copy(colorHex = hex)) }
                        )
                    }
                    Spacer(modifier = Modifier.weight(1f))
                    TextAlignmentMode.entries.forEach { align ->
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(6.dp))
                                .background(if (ts.alignment == align) ElectricBlue else EditorCardBg)
                                .clickable { onUpdateTextStyle(ts.copy(alignment = align)) }
                                .padding(horizontal = 8.dp, vertical = 5.dp)
                        ) {
                            Text(align.label, color = Color.White, fontSize = 11.sp)
                        }
                    }
                }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Gradient Fill", color = TextPrimary, fontSize = 12.sp)
                    Switch(checked = ts.gradientEnabled, onCheckedChange = { onUpdateTextStyle(ts.copy(gradientEnabled = it)) })
                    Text("Backdrop", color = TextPrimary, fontSize = 12.sp)
                    Switch(checked = ts.backgroundEnabled, onCheckedChange = { onUpdateTextStyle(ts.copy(backgroundEnabled = it)) })
                }

                Text("Animation", color = TextSecondary, fontSize = 12.sp)
                Row(modifier = Modifier.horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    TextAnimationType.entries.forEach { anim ->
                        val act = ts.animation == anim
                        Box(
                            modifier = Modifier
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (act) ElectricBlue else EditorCardBg)
                                .clickable { onUpdateTextStyle(ts.copy(animation = anim)) }
                                .padding(horizontal = 10.dp, vertical = 6.dp)
                        ) {
                            Text(anim.label, color = Color.White, fontSize = 11.sp)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
fun AudioStudioPanel(
    clip: TimelineClip?,
    isRecordingVoice: Boolean,
    onBack: () -> Unit,
    onImportAudioClick: () -> Unit,
    onAddBuiltInAudio: (MusicTrackAsset) -> Unit,
    onToggleVoiceRecord: () -> Unit,
    onExtractVideoAudio: () -> Unit,
    onUpdateAudioConfig: (AudioClipConfig) -> Unit,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier.fillMaxWidth().background(EditorPanelBg)) {
        PanelHeader("Audio Mixer & Voiceover", onBack, onReset = null)
        Column(
            modifier = Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onImportAudioClick,
                    colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Import Audio", color = Color.White, fontSize = 11.5.sp)
                }
                Button(
                    onClick = onToggleVoiceRecord,
                    colors = ButtonDefaults.buttonColors(containerColor = if (isRecordingVoice) PlayheadRed else EditorCardBg),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(if (isRecordingVoice) Icons.Default.Stop else Icons.Default.Mic, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(if (isRecordingVoice) "Stop Rec" else "Record Mic", color = Color.White, fontSize = 11.5.sp)
                }
                Button(
                    onClick = onExtractVideoAudio,
                    colors = ButtonDefaults.buttonColors(containerColor = EditorCardBg),
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Extract Audio", color = CyanAccent, fontSize = 11.sp)
                }
            }

            if (clip != null) {
                val ac = clip.audioConfig
                LabeledSlider("Volume", ac.volume * 100f, 0f..200f, "%") {
                    onUpdateAudioConfig(ac.copy(volume = it / 100f))
                }
                LabeledSlider("Fade In", ac.fadeInMs.toFloat(), 0f..3000f, "ms") {
                    onUpdateAudioConfig(ac.copy(fadeInMs = it.toLong()))
                }
                LabeledSlider("Fade Out", ac.fadeOutMs.toFloat(), 0f..3000f, "ms") {
                    onUpdateAudioConfig(ac.copy(fadeOutMs = it.toLong()))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Noise Reduction", color = TextPrimary, fontSize = 13.sp)
                    Switch(checked = ac.noiseReduction, onCheckedChange = { onUpdateAudioConfig(ac.copy(noiseReduction = it)) })
                }
            }

            Text("Built-In Music & SFX Library", color = TextSecondary, fontSize = 12.sp, fontWeight = FontWeight.Bold)
            BuiltInCatalog.musicAndSfx.forEach { asset ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(EditorCardBg)
                        .border(1.dp, EditorBorderSubtle, RoundedCornerShape(10.dp))
                        .clickable { onAddBuiltInAudio(asset) }
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(asset.title, color = TextPrimary, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                        Text("${asset.category} · ${asset.durationMs / 1000}s", color = TextSecondary, fontSize = 11.sp)
                    }
                    Text("+ Add", color = MintGreen, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@Composable
private fun PanelHeader(title: String, onBack: () -> Unit, onReset: (() -> Unit)?) {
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
        Text(title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        if (onReset != null) {
            Text("Reset", color = CyanAccent, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.clickable(onClick = onReset))
        }
    }
}

@Composable
private fun EmptyClipPrompt() {
    Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Text("Add or select a clip on the timeline first", color = TextSecondary, fontSize = 13.sp)
    }
}
