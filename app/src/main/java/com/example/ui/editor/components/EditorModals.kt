package com.example.ui.editor.components

import android.content.Intent
import android.net.Uri
import android.text.format.Formatter
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.window.Dialog
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import com.example.data.models.ExportCodec
import com.example.data.models.ExportConfig
import com.example.data.models.ExportResolution
import com.example.data.models.ShapeType
import com.example.data.models.TrackType
import com.example.data.models.VideoProject
import com.example.media.exporter.ExportProgressState
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EditorBorderSubtle
import com.example.ui.theme.EditorCardBg
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.EmeraldProxyText
import com.example.ui.theme.PlayheadRed
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.io.File

@Composable
fun ExportProjectDialog(
    initialConfig: ExportConfig,
    exportState: ExportProgressState,
    onDismiss: () -> Unit,
    onStartExport: (ExportConfig) -> Unit,
    onEnqueueBackgroundExport: (ExportConfig) -> Unit,
    onCancelExport: () -> Unit
) {
    val context = LocalContext.current
    var resolution by remember { mutableStateOf(initialConfig.resolution) }
    var fps by remember { mutableIntStateOf(initialConfig.fps) }
    var codec by remember { mutableStateOf(initialConfig.codec) }
    var bitrateMbps by remember { mutableIntStateOf(initialConfig.bitrateMbps) }

    AlertDialog(
        onDismissRequest = { if (exportState !is ExportProgressState.Running) onDismiss() },
        containerColor = EditorCardBg,
        title = {
            Text(
                text = when (exportState) {
                    is ExportProgressState.Running -> "Rendering MP4..."
                    is ExportProgressState.Completed -> "Export Complete"
                    is ExportProgressState.Failed -> "Export Error"
                    ExportProgressState.Idle -> "Export Video"
                },
                color = TextPrimary,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            when (exportState) {
                is ExportProgressState.Idle -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Resolution", color = TextSecondary, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ExportResolution.entries.forEach { res ->
                                val act = res == resolution
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (act) ElectricBlue else Color(0xFF1F2432))
                                        .clickable {
                                            resolution = res
                                            bitrateMbps = res.defaultBitrateMbps
                                        }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(res.label.substringBefore(" "), color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }

                        Text("Frame Rate", color = TextSecondary, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            listOf(24, 30, 60).forEach { f ->
                                val act = fps == f
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (act) ElectricBlue else Color(0xFF1F2432))
                                        .clickable { fps = f }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text("$f FPS", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }

                        Text("Video Codec", color = TextSecondary, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            ExportCodec.entries.forEach { c ->
                                val act = c == codec
                                Box(
                                    modifier = Modifier
                                        .weight(1f)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(if (act) ElectricBlue else Color(0xFF1F2432))
                                        .clickable { codec = c }
                                        .padding(vertical = 8.dp),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(c.label, color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
                                }
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Text("Bitrate", color = TextSecondary, fontSize = 12.sp)
                            Text("$bitrateMbps Mbps", color = CyanAccent, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                        }
                        Slider(
                            value = bitrateMbps.toFloat(),
                            onValueChange = { bitrateMbps = it.toInt() },
                            valueRange = 4f..40f,
                            colors = SliderDefaults.colors(thumbColor = Color.White, activeTrackColor = ElectricBlue)
                        )
                    }
                }
                is ExportProgressState.Running -> {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text(exportState.stage, color = TextSecondary, fontSize = 13.sp)
                        LinearProgressIndicator(
                            progress = { exportState.progressPercent / 100f },
                            color = ElectricBlue,
                            trackColor = Color(0xFF262B38),
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(RoundedCornerShape(4.dp))
                        )
                        Text("${exportState.progressPercent}%", color = CyanAccent, fontWeight = FontWeight.Bold)
                    }
                }
                is ExportProgressState.Completed -> {
                    val sizeStr = Formatter.formatShortFileSize(context, exportState.fileSizeBytes)
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("Saved MP4 to Gallery ($sizeStr)", color = EmeraldProxyText, fontWeight = FontWeight.Bold)
                        Text(exportState.outputPath, color = TextSecondary, fontSize = 11.sp)
                    }
                }
                is ExportProgressState.Failed -> {
                    Text(exportState.message, color = PlayheadRed, fontSize = 13.sp)
                }
            }
        },
        confirmButton = {
            when (exportState) {
                is ExportProgressState.Idle -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        TextButton(onClick = {
                            onEnqueueBackgroundExport(ExportConfig(resolution, fps, codec, bitrateMbps, initialConfig.previewQuality))
                            onDismiss()
                        }) {
                            Text("Background", color = CyanAccent)
                        }
                        Button(
                            onClick = {
                                onStartExport(ExportConfig(resolution, fps, codec, bitrateMbps, initialConfig.previewQuality))
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue),
                            modifier = Modifier.testTag("confirm_export_button")
                        ) {
                            Text("Export MP4", color = Color.White)
                        }
                    }
                }
                is ExportProgressState.Running -> {
                    Button(
                        onClick = onCancelExport,
                        colors = ButtonDefaults.buttonColors(containerColor = PlayheadRed)
                    ) {
                        Text("Cancel Export", color = Color.White)
                    }
                }
                is ExportProgressState.Completed -> {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = {
                                val uri = exportState.mediaStoreUri?.let { Uri.parse(it) }
                                    ?: FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", File(exportState.outputPath))
                                val share = Intent(Intent.ACTION_SEND).apply {
                                    type = "video/mp4"
                                    putExtra(Intent.EXTRA_STREAM, uri)
                                    addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                }
                                context.startActivity(Intent.createChooser(share, "Share Exported Video"))
                            },
                            colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                        ) {
                            Text("Share", color = Color.White)
                        }
                        TextButton(onClick = onDismiss) {
                            Text("Done", color = TextPrimary)
                        }
                    }
                }
                is ExportProgressState.Failed -> {
                    TextButton(onClick = onDismiss) {
                        Text("Close", color = TextPrimary)
                    }
                }
            }
        },
        dismissButton = {
            if (exportState is ExportProgressState.Idle) {
                TextButton(onClick = onDismiss) {
                    Text("Cancel", color = TextSecondary)
                }
            }
        }
    )
}

@Composable
fun ProjectAssetsDialog(
    project: VideoProject,
    onSelectClip: (trackId: String, clipId: String) -> Unit,
    onDismiss: () -> Unit
) {
    val allClips = project.tracks.flatMap { t -> t.clips.map { t.label to it } }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = EditorCardBg,
        title = { Text("Project Assets (${allClips.size})", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            if (allClips.isEmpty()) {
                Text("No assets in this project yet.", color = TextSecondary)
            } else {
                LazyColumn(modifier = Modifier.height(240.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(allClips) { (trackLabel, clip) ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(8.dp))
                                .background(Color(0xFF1F2432))
                                .clickable { onSelectClip(clip.trackId, clip.id); onDismiss() }
                                .padding(10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text("[$trackLabel] ${clip.title}", color = TextPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
                            Text("${clip.durationMs / 1000.0}s", color = CyanAccent, fontSize = 12.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Close", color = ElectricBlue) }
        }
    )
}

@Composable
fun CompositionSettingsDialog(
    project: VideoProject,
    onSave: (width: Int, height: Int, fps: Int) -> Unit,
    onDismiss: () -> Unit
) {
    var aspectIdx by remember {
        mutableIntStateOf(
            when {
                project.width > project.height -> 1
                project.width == project.height -> 2
                else -> 0
            }
        )
    }
    var fps by remember { mutableIntStateOf(project.fps) }
    val options = listOf(
        Triple("9:16 (1080x1920)", 1080, 1920),
        Triple("16:9 (1920x1080)", 1920, 1080),
        Triple("1:1 (1080x1080)", 1080, 1080)
    )

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = EditorCardBg,
        title = { Text("Composition Settings", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text("Canvas Resolution", color = TextSecondary, fontSize = 12.sp)
                options.forEachIndexed { i, (label, _, _) ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(8.dp))
                            .background(if (aspectIdx == i) ElectricBlue else Color(0xFF1F2432))
                            .clickable { aspectIdx = i }
                            .padding(10.dp)
                    ) {
                        Text(label, color = Color.White, fontSize = 13.sp)
                    }
                }
                Text("Frame Rate", color = TextSecondary, fontSize = 12.sp)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    listOf(24, 30, 60).forEach { f ->
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(8.dp))
                                .background(if (fps == f) ElectricBlue else Color(0xFF1F2432))
                                .clickable { fps = f }
                                .padding(vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text("$f FPS", color = Color.White, fontSize = 12.sp)
                        }
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val (_, w, h) = options[aspectIdx]
                    onSave(w, h, fps)
                    onDismiss()
                },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
            ) { Text("Apply", color = Color.White) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
        }
    )
}

@Composable
fun ShapePickerDialog(
    onSelectShape: (ShapeType) -> Unit,
    onSelectSolidColorFlow: () -> Unit,
    onDismiss: () -> Unit
) {
    val menuShapes = listOf(
        ShapeType.SOLID,
        ShapeType.RECTANGLE,
        ShapeType.CIRCLE,
        ShapeType.TRIANGLE,
        ShapeType.STAR,
        ShapeType.POLYGON,
        ShapeType.CAPSULE
    )
    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(18.dp))
                .background(Color(0xFF1A1D26))
                .border(1.dp, EditorBorderSubtle, RoundedCornerShape(18.dp))
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Text("Add Shape", color = TextPrimary, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            menuShapes.forEach { st ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(Color(0xFF141720))
                        .border(1.dp, EditorBorderSubtle, RoundedCornerShape(10.dp))
                        .clickable {
                            onDismiss()
                            if (st == ShapeType.SOLID) onSelectSolidColorFlow()
                            else onSelectShape(st)
                        }
                        .padding(horizontal = 14.dp, vertical = 11.dp)
                        .testTag("shape_dialog_${st.name.lowercase()}"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    ShapeMenuIconCanvas(shapeType = st)
                    Spacer(modifier = Modifier.width(12.dp))
                    Text(st.label, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) }
            }
        }
    }
}

@Composable
fun ChooseSolidColorDialog(
    onSelectColor: (Long) -> Unit,
    onOpenCustomPicker: () -> Unit,
    onDismiss: () -> Unit
) {
    val row1 = listOf(0xFFFF0000L, 0xFF00FF00L, 0xFF0000FFL, 0xFFFFFF00L, 0xFF00FFFFL)
    val row2 = listOf(0xFFFF00FFL, 0xFF2196F3L, 0xFFFFFFFFL, 0xFF808080L, 0xFF000000L)

    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFF1B1E28))
                .border(1.dp, EditorBorderSubtle, RoundedCornerShape(22.dp))
                .padding(horizontal = 20.dp, vertical = 20.dp)
        ) {
            Text(
                text = "Choose Solid Color",
                color = Color.White,
                fontSize = 21.sp,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.height(18.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row1.forEach { hex ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(28.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(hex))
                            .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(6.dp))
                            .clickable { onSelectColor(hex); onDismiss() }
                            .testTag("solid_color_0x${hex.toString(16)}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                row2.forEach { hex ->
                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .height(28.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(hex))
                            .border(1.dp, Color(0x44FFFFFF), RoundedCornerShape(6.dp))
                            .clickable { onSelectColor(hex); onDismiss() }
                            .testTag("solid_color_0x${hex.toString(16)}")
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            // Rainbow Custom '+' Swatch on Row 3 Col 1 matching Reference Image 15-14-06
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Box(
                    modifier = Modifier
                        .weight(1f)
                        .height(28.dp)
                        .clip(RoundedCornerShape(6.dp))
                        .background(
                            androidx.compose.ui.graphics.Brush.horizontalGradient(
                                listOf(
                                    Color(0xFFFF0000),
                                    Color(0xFFFFFF00),
                                    Color(0xFF00FF00),
                                    Color(0xFF00FFFF),
                                    Color(0xFF0000FF),
                                    Color(0xFFFF0000)
                                )
                            )
                        )
                        .border(1.dp, Color(0x55FFFFFF), RoundedCornerShape(6.dp))
                        .clickable { onDismiss(); onOpenCustomPicker() }
                        .testTag("solid_color_rainbow_plus"),
                    contentAlignment = Alignment.Center
                ) {
                    Text("+", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                }
                repeat(4) {
                    Spacer(modifier = Modifier.weight(1f))
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Cancel",
                    color = Color(0xFFD1D5DB),
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onDismiss)
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Custom",
                    color = Color(0xFF2196F3),
                    fontSize = 14.5.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { onDismiss(); onOpenCustomPicker() }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .testTag("solid_color_custom_button")
                )
            }
        }
    }
}

@Composable
fun ShapeColorPickerDialog(
    initialColorHex: Long,
    savedColors: List<Long>,
    onAddSavedColor: (Long) -> Unit,
    onApplyColor: (Long) -> Unit,
    onDismiss: () -> Unit
) {
    val initA = ((initialColorHex ushr 24) and 0xFF) / 255f
    val initR = ((initialColorHex ushr 16) and 0xFF).toInt()
    val initG = ((initialColorHex ushr 8) and 0xFF).toInt()
    val initB = (initialColorHex and 0xFF).toInt()
    val hsvInit = remember(initialColorHex) {
        FloatArray(3).also { android.graphics.Color.RGBToHSV(initR, initG, initB, it) }
    }

    var hue by remember { mutableStateOf(hsvInit[0]) }
    var sat by remember { mutableStateOf(hsvInit[1]) }
    var value by remember { mutableStateOf(hsvInit[2]) }
    var alpha by remember { mutableStateOf(if (initA <= 0f) 1f else initA) }
    var showRgbMode by remember { mutableStateOf(false) }

    val activeArgbInt = android.graphics.Color.HSVToColor(
        (alpha * 255f).toInt().coerceIn(0, 255),
        floatArrayOf(hue, sat, value)
    )
    val activeColorLong = activeArgbInt.toLong() and 0xFFFFFFFFL
    val hexString = "#%02X%02X%02X".format(
        (activeArgbInt ushr 16) and 0xFF,
        (activeArgbInt ushr 8) and 0xFF,
        activeArgbInt and 0xFF
    )
    val rgbString = "${(activeArgbInt ushr 16) and 0xFF}, ${(activeArgbInt ushr 8) and 0xFF}, ${activeArgbInt and 0xFF}"

    androidx.compose.ui.window.Dialog(onDismissRequest = onDismiss) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .clip(RoundedCornerShape(22.dp))
                .background(Color(0xFF1A1D26))
                .border(1.dp, EditorBorderSubtle, RoundedCornerShape(22.dp))
                .padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Header: Shape Color Picker + [X] close button matching Reference Image 15-16-34
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Shape Color Picker",
                    color = Color.White,
                    fontSize = 18.sp,
                    fontWeight = FontWeight.Bold
                )
                Box(
                    modifier = Modifier
                        .width(34.dp)
                        .height(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF232734))
                        .border(1.dp, EditorBorderSubtle, RoundedCornerShape(8.dp))
                        .clickable(onClick = onDismiss),
                    contentAlignment = Alignment.Center
                ) {
                    Text("✕", color = Color(0xFFD1D5DB), fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }

            // 2D Saturation / Value Color Square
            val pureHueColor = Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, 1f, 1f)))
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(132.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .border(1.dp, EditorBorderSubtle, RoundedCornerShape(10.dp))
                    .pointerInput(Unit) {
                        detectTapGestures { offset ->
                            sat = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                            value = (1f - offset.y / size.height.toFloat()).coerceIn(0f, 1f)
                        }
                    }
                    .pointerInput(Unit) {
                        detectDragGestures { change, _ ->
                            change.consume()
                            sat = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                            value = (1f - change.position.y / size.height.toFloat()).coerceIn(0f, 1f)
                        }
                    }
            ) {
                Canvas(modifier = Modifier.fillMaxWidth().height(132.dp)) {
                    drawRect(
                        brush = Brush.horizontalGradient(
                            listOf(Color.White, pureHueColor)
                        )
                    )
                    drawRect(
                        brush = Brush.verticalGradient(
                            listOf(Color.Transparent, Color.Black)
                        )
                    )
                    val cx = sat * size.width
                    val cy = (1f - value) * size.height
                    drawCircle(
                        color = Color.White,
                        radius = 8.dp.toPx(),
                        center = Offset(cx, cy),
                        style = Stroke(2.5.dp.toPx())
                    )
                    drawCircle(
                        color = Color(activeArgbInt),
                        radius = 6.dp.toPx(),
                        center = Offset(cx, cy)
                    )
                }
            }

            // Hue Bar
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("Hue", color = Color(0xFFE5E7EB), fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(20.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .pointerInput(Unit) {
                            detectTapGestures { offset ->
                                hue = ((offset.x / size.width.toFloat()).coerceIn(0f, 1f)) * 360f
                            }
                        }
                        .pointerInput(Unit) {
                            detectDragGestures { change, _ ->
                                change.consume()
                                hue = ((change.position.x / size.width.toFloat()).coerceIn(0f, 1f)) * 360f
                            }
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxWidth().height(20.dp)) {
                        val trackTop = size.height / 2f - 5.dp.toPx()
                        val trackH = 10.dp.toPx()
                        drawRoundRect(
                            brush = Brush.horizontalGradient(
                                listOf(
                                    Color(0xFFFF0000), Color(0xFFFFFF00), Color(0xFF00FF00),
                                    Color(0xFF00FFFF), Color(0xFF0000FF), Color(0xFFFF00FF), Color(0xFFFF0000)
                                )
                            ),
                            topLeft = Offset(0f, trackTop),
                            size = Size(size.width, trackH),
                            cornerRadius = CornerRadius(5.dp.toPx())
                        )
                        val hx = ((hue / 360f).coerceIn(0f, 1f)) * size.width
                        drawCircle(Color.White, radius = 8.dp.toPx(), center = Offset(hx, size.height / 2f))
                        drawCircle(pureHueColor, radius = 5.5.dp.toPx(), center = Offset(hx, size.height / 2f))
                    }
                }
            }

            // Opacity Bar
            Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
                Text("Opacity", color = Color(0xFFE5E7EB), fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(20.dp)
                        .clip(RoundedCornerShape(10.dp))
                        .pointerInput(Unit) {
                            detectTapGestures { offset ->
                                alpha = (offset.x / size.width.toFloat()).coerceIn(0f, 1f)
                            }
                        }
                        .pointerInput(Unit) {
                            detectDragGestures { change, _ ->
                                change.consume()
                                alpha = (change.position.x / size.width.toFloat()).coerceIn(0f, 1f)
                            }
                        }
                ) {
                    Canvas(modifier = Modifier.fillMaxWidth().height(20.dp)) {
                        val trackTop = size.height / 2f - 5.dp.toPx()
                        val trackH = 10.dp.toPx()
                        drawRoundRect(
                            color = Color(0xFF323745),
                            topLeft = Offset(0f, trackTop),
                            size = Size(size.width, trackH),
                            cornerRadius = CornerRadius(5.dp.toPx())
                        )
                        val opaqueColor = Color(android.graphics.Color.HSVToColor(floatArrayOf(hue, sat, value)))
                        drawRoundRect(
                            brush = Brush.horizontalGradient(
                                listOf(Color.Transparent, opaqueColor)
                            ),
                            topLeft = Offset(0f, trackTop),
                            size = Size(size.width, trackH),
                            cornerRadius = CornerRadius(5.dp.toPx())
                        )
                        val ax = alpha * size.width
                        drawCircle(Color.White, radius = 8.dp.toPx(), center = Offset(ax, size.height / 2f))
                        drawCircle(Color(0xFF2196F3), radius = 5.5.dp.toPx(), center = Offset(ax, size.height / 2f))
                    }
                }
            }

            // [ Hex ] [ #2196F3 ] [ 100% ] Row matching 15-16-34
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .weight(0.9f)
                        .height(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF232734))
                        .border(1.dp, EditorBorderSubtle, RoundedCornerShape(8.dp))
                        .clickable { showRgbMode = !showRgbMode },
                    contentAlignment = Alignment.Center
                ) {
                    Text(if (showRgbMode) "RGB" else "Hex", color = Color(0xFFD1D5DB), fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                }
                Box(
                    modifier = Modifier
                        .weight(1.7f)
                        .height(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF13161F))
                        .border(1.dp, EditorBorderSubtle, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = if (showRgbMode) rgbString else hexString,
                        color = Color.White,
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        fontFamily = com.example.ui.theme.JetBrainsMonoFontFamily
                    )
                }
                Box(
                    modifier = Modifier
                        .weight(1.0f)
                        .height(34.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xFF232734))
                        .border(1.dp, EditorBorderSubtle, RoundedCornerShape(8.dp)),
                    contentAlignment = Alignment.Center
                ) {
                    Text("${(alpha * 100f).toInt()}%", color = Color.White, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold)
                }
            }

            // Saved colors + "+ Add" matching 15-16-34
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Saved colors:", color = Color(0xFFE5E7EB), fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
                Text(
                    text = "+ Add",
                    color = Color(0xFF2196F3),
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .clickable { onAddSavedColor(activeColorLong) }
                        .padding(horizontal = 6.dp, vertical = 2.dp)
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(7.dp)
            ) {
                savedColors.forEach { hex ->
                    Box(
                        modifier = Modifier
                            .width(28.dp)
                            .height(26.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(Color(hex))
                            .border(1.dp, Color(0x44FFFFFF), RoundedCornerShape(6.dp))
                            .clickable {
                                val r = ((hex ushr 16) and 0xFF).toInt()
                                val g = ((hex ushr 8) and 0xFF).toInt()
                                val b = (hex and 0xFF).toInt()
                                val hsv = FloatArray(3)
                                android.graphics.Color.RGBToHSV(r, g, b, hsv)
                                hue = hsv[0]
                                sat = hsv[1]
                                value = hsv[2]
                            }
                    )
                }
            }

            // Cancel / Apply Footer matching 15-16-34
            Row(
                modifier = Modifier.fillMaxWidth().padding(top = 6.dp),
                horizontalArrangement = Arrangement.End,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Cancel",
                    color = Color(0xFFE5E7EB),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable(onClick = onDismiss)
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = "Apply",
                    color = Color(0xFF2196F3),
                    fontSize = 14.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable {
                            onApplyColor(activeColorLong)
                            onDismiss()
                        }
                        .padding(horizontal = 14.dp, vertical = 8.dp)
                        .testTag("shape_color_picker_apply")
                )
            }
        }
    }
}

@Composable
fun TrackCreatorDialog(onSelectTrackType: (TrackType) -> Unit, onDismiss: () -> Unit) {
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = EditorCardBg,
        title = { Text("Add Timeline Track", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    TrackType.VIDEO to "Video / Overlay Track",
                    TrackType.AUDIO to "Audio / Music Track",
                    TrackType.TEXT to "Text / Subtitle Track",
                    TrackType.SHAPE to "Shape / Motion Track"
                ).forEach { (tt, label) ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .background(Color(0xFF1F2432))
                            .clickable { onSelectTrackType(tt); onDismiss() }
                            .padding(12.dp)
                    ) {
                        Text(label, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) } }
    )
}

@Composable
fun CustomizeQuickToolsDialog(
    currentTools: List<String>,
    onSave: (List<String>) -> Unit,
    onDismiss: () -> Unit
) {
    val allTools = listOf("3D +", "Text", "Shape", "Camera", "3D Mesh", "Marker", "Color", "FX", "Audio", "Chroma", "Speed", "SRT")
    var selected by remember { mutableStateOf(currentTools.toSet()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = EditorCardBg,
        title = { Text("Customize Quick Tools", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            LazyColumn(modifier = Modifier.height(260.dp)) {
                items(allTools) { tool ->
                    Row(
                        modifier = Modifier.fillMaxWidth().clickable {
                            selected = if (selected.contains(tool)) selected - tool else selected + tool
                        },
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = selected.contains(tool), onCheckedChange = {
                            selected = if (it) selected + tool else selected - tool
                        })
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(tool, color = TextPrimary, fontSize = 13.sp)
                    }
                }
            }
        },
        confirmButton = {
            Button(onClick = { onSave(listOf("Add") + selected.toList()); onDismiss() }, colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)) {
                Text("Save", color = Color.White)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = TextSecondary) } }
    )
}
