package com.example.ui.importflow

import android.graphics.Bitmap
import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.itemsIndexed
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FolderOpen
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.ViewColumn
import androidx.compose.material.icons.filled.ViewStream
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.RangeSlider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.models.ImportPlacementMode
import com.example.media.decoder.MediaProbeAndCache
import com.example.ui.home.HomeViewModel
import com.example.ui.home.StagedMediaItem
import com.example.ui.theme.EditorBorderSubtle
import com.example.ui.theme.EditorCardBg
import com.example.ui.theme.EditorVoidBlack
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.util.Locale

private enum class MediaFilterTab(val label: String) {
    VIDEOS("VIDEOS"),
    IMAGES("IMAGES"),
    FILES("FILES")
}

@Composable
fun SelectMediaScreen(
    viewModel: HomeViewModel,
    onBack: () -> Unit,
    onClose: () -> Unit,
    onSkipCreateProject: (String) -> Unit,
    onNextReview: () -> Unit
) {
    val context = LocalContext.current
    val staged by viewModel.stagedMedia.collectAsStateWithLifecycle()
    var activeTab by remember { mutableStateOf(MediaFilterTab.VIDEOS) }

    val videoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 12)
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            viewModel.addStagedMediaUris(uris) { uri ->
                context.contentResolver.getType(uri)?.startsWith("image/") == true
            }
        }
    }

    val fileDocPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments()
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            viewModel.addStagedMediaUris(uris) { uri ->
                context.contentResolver.getType(uri)?.startsWith("image/") == true
            }
        }
    }

    val displayedItems = when (activeTab) {
        MediaFilterTab.VIDEOS -> staged.filter { !it.isImage }
        MediaFilterTab.IMAGES -> staged.filter { it.isImage }
        MediaFilterTab.FILES -> staged
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0C10))
    ) {
        // Top Header matching Reference New Image 4
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF141822))
                .statusBarsPadding()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .padding(horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onBack, modifier = Modifier.testTag("select_media_back")) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
                }
                Text(
                    text = "SELECT MEDIA",
                    color = Color.White,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.4.sp,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onClose, modifier = Modifier.testTag("select_media_close")) {
                    Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
                }
            }

            // Tab Strip: VIDEOS | IMAGES | FILES
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 10.dp),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                MediaFilterTab.entries.forEach { tab ->
                    val selected = activeTab == tab
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(10.dp))
                            .background(if (selected) Color(0xFF172546) else if (tab == MediaFilterTab.FILES) Color(0xFF1B1F2B) else Color.Transparent)
                            .border(
                                width = 1.dp,
                                color = if (selected) Color(0xFF28488E) else if (tab == MediaFilterTab.FILES) EditorBorderSubtle else Color.Transparent,
                                shape = RoundedCornerShape(10.dp)
                            )
                            .clickable {
                                activeTab = tab
                                when (tab) {
                                    MediaFilterTab.VIDEOS -> videoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                    )
                                    MediaFilterTab.IMAGES -> videoPicker.launch(
                                        PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                    )
                                    MediaFilterTab.FILES -> fileDocPicker.launch(arrayOf("video/*", "image/*"))
                                }
                            }
                            .padding(horizontal = 14.dp, vertical = 8.dp)
                            .testTag("select_media_tab_${tab.name}"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (tab == MediaFilterTab.FILES) {
                            Icon(Icons.Default.FolderOpen, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                        }
                        Text(
                            text = tab.label,
                            color = if (selected) Color(0xFF3B82F6) else TextSecondary,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
        }

        // Body: Selectable Media Grid or Clean Prompt Empty State
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth(),
            contentAlignment = Alignment.Center
        ) {
            if (displayedItems.isEmpty()) {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.padding(horizontal = 32.dp)
                ) {
                    Text(
                        text = "No items found in this folder.",
                        color = Color(0xFF6B7280),
                        fontSize = 15.sp
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Button(
                        onClick = {
                            when (activeTab) {
                                MediaFilterTab.VIDEOS -> videoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                                )
                                MediaFilterTab.IMAGES -> videoPicker.launch(
                                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                                )
                                MediaFilterTab.FILES -> fileDocPicker.launch(arrayOf("video/*", "image/*"))
                            }
                        },
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF172546)),
                        modifier = Modifier.testTag("select_media_browse_button")
                    ) {
                        Icon(Icons.Default.Add, contentDescription = null, tint = ElectricBlueBright, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = when (activeTab) {
                                MediaFilterTab.VIDEOS -> "Choose Videos from Device"
                                MediaFilterTab.IMAGES -> "Choose Photos from Device"
                                MediaFilterTab.FILES -> "Browse Media Files"
                            },
                            color = ElectricBlueBright,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(3),
                    contentPadding = PaddingValues(12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    itemsIndexed(displayedItems, key = { _, it -> it.id }) { idx, item ->
                        StagedGridCard(
                            index = idx + 1,
                            item = item,
                            mediaProbeAndCache = viewModel.mediaProbeAndCache,
                            onRemove = { viewModel.removeStagedMedia(item.id) }
                        )
                    }
                }
            }
        }

        // Bottom Bar: Cancel | Skip | NEXT ->
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF141822))
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Text(
                text = "Cancel",
                color = Color(0xFF9CA3AF),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                modifier = Modifier
                    .clip(RoundedCornerShape(8.dp))
                    .clickable(onClick = onClose)
                    .padding(horizontal = 8.dp, vertical = 8.dp)
                    .testTag("select_media_cancel")
            )

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(18.dp)
            ) {
                Text(
                    text = "Skip",
                    color = Color(0xFF9CA3AF),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                    modifier = Modifier
                        .clip(RoundedCornerShape(8.dp))
                        .clickable { viewModel.createEmptyPendingProject(onSkipCreateProject) }
                        .padding(horizontal = 8.dp, vertical = 8.dp)
                        .testTag("select_media_skip")
                )

                val hasSelection = staged.isNotEmpty()
                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (hasSelection) ElectricBlue else Color(0xFF1E2330))
                        .clickable {
                            if (hasSelection) onNextReview()
                            else viewModel.createEmptyPendingProject(onSkipCreateProject)
                        }
                        .padding(horizontal = 16.dp, vertical = 10.dp)
                        .testTag("select_media_next"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "NEXT",
                        color = if (hasSelection) Color.White else Color(0xFF9CA3AF),
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowForward,
                        contentDescription = null,
                        tint = if (hasSelection) Color.White else Color(0xFF9CA3AF),
                        modifier = Modifier.size(16.dp)
                    )
                }
            }
        }
    }
}

@Composable
fun ReviewAndTrimScreen(
    viewModel: HomeViewModel,
    onBack: () -> Unit,
    onClose: () -> Unit,
    onImportComplete: (String) -> Unit
) {
    val context = LocalContext.current
    val staged by viewModel.stagedMedia.collectAsStateWithLifecycle()
    val placementMode by viewModel.placementMode.collectAsStateWithLifecycle()
    var focusedIndex by remember { mutableIntStateOf(0) }
    val focusedItem = staged.getOrNull(focusedIndex.coerceIn(0, (staged.size - 1).coerceAtLeast(0)))

    val addMorePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 10)
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            viewModel.addStagedMediaUris(uris) { uri ->
                context.contentResolver.getType(uri)?.startsWith("image/") == true
            }
        }
    }

    val totalSec = staged.sumOf { it.activeDurationMs } / 1000.0

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFF0A0C10))
    ) {
        // Header: <- REVIEW & TRIM x
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF141822))
                .statusBarsPadding()
                .height(54.dp)
                .padding(horizontal = 8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            IconButton(onClick = onBack, modifier = Modifier.testTag("review_trim_back")) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Color.White)
            }
            Text(
                text = "REVIEW & TRIM",
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.4.sp,
                modifier = Modifier.weight(1f)
            )
            IconButton(onClick = onClose, modifier = Modifier.testTag("review_trim_close")) {
                Icon(Icons.Default.Close, contentDescription = "Close", tint = Color.White)
            }
        }

        // Placement Mode Segmented Tabs: Sequence | Multitrack | Flat Stack
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 12.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF141822))
                .border(1.dp, Color(0xFF232836), RoundedCornerShape(14.dp))
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            listOf(
                Triple(ImportPlacementMode.SEQUENCE, Icons.Default.ViewColumn, ElectricBlue),
                Triple(ImportPlacementMode.MULTITRACK, Icons.Default.ViewStream, Color(0xFFEF4444)),
                Triple(ImportPlacementMode.FLAT_STACK, Icons.Default.Layers, Color(0xFF9CA3AF))
            ).forEach { (mode, icon, accentTint) ->
                val active = placementMode == mode
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (active) ElectricBlue else Color.Transparent)
                        .clickable { viewModel.setPlacementMode(mode) }
                        .padding(vertical = 10.dp),
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = if (active) Color.White else accentTint,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = mode.label,
                        color = if (active) Color.White else TextSecondary,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }

        // Large Focused Media Preview Card matching Reference New Image 5
        Box(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .padding(horizontal = 16.dp)
                .clip(RoundedCornerShape(14.dp))
                .background(Color(0xFF06070A))
                .border(1.dp, Color(0xFF252A36), RoundedCornerShape(14.dp)),
            contentAlignment = Alignment.Center
        ) {
            if (focusedItem != null) {
                StagedMediaBitmapPreview(
                    item = focusedItem,
                    mediaProbeAndCache = viewModel.mediaProbeAndCache,
                    maxSize = 720,
                    modifier = Modifier.fillMaxSize()
                )

                val aspectText = formatAspectLabel(focusedItem.width, focusedItem.height)
                Box(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xCC0D1017))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    Text(
                        text = "$aspectText • ${focusedItem.width}×${focusedItem.height}",
                        color = Color.White,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Box(
                    modifier = Modifier
                        .align(Alignment.BottomEnd)
                        .padding(12.dp)
                        .clip(RoundedCornerShape(8.dp))
                        .background(Color(0xCC0D1017))
                        .padding(horizontal = 10.dp, vertical = 6.dp)
                ) {
                    val secText = String.format(Locale.US, "%.1fs", focusedItem.activeDurationMs / 1000.0)
                    Text(
                        text = "${if (focusedItem.isImage) "IMAGE" else "VIDEO"} • $secText",
                        color = Color.White,
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Duration Preset Chips for Image OR Range Trim Bar for Video
        if (focusedItem != null) {
            if (focusedItem.isImage) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 18.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Duration", color = Color(0xFF9CA3AF), fontSize = 15.sp, fontWeight = FontWeight.Medium)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        listOf(2000L to "2s", 3000L to "3s", 5000L to "5s", 10000L to "10s").forEach { (ms, label) ->
                            val active = focusedItem.imageDurationMs == ms
                            Box(
                                modifier = Modifier
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(if (active) ElectricBlue else Color(0xFF191C26))
                                    .border(
                                        width = 1.dp,
                                        color = if (active) ElectricBlueBright else Color(0xFF282D3B),
                                        shape = RoundedCornerShape(10.dp)
                                    )
                                    .clickable { viewModel.updateStagedImageDuration(focusedItem.id, ms) }
                                    .padding(horizontal = 14.dp, vertical = 8.dp),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(label, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                            }
                        }
                    }
                }
            } else {
                val maxDur = focusedItem.sourceDurationMs.coerceAtLeast(1000L).toFloat()
                Column(modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Trim Range", color = TextSecondary, fontSize = 13.sp)
                        Text(
                            text = "${String.format(Locale.US, "%.1fs", focusedItem.trimStartMs / 1000f)} - ${String.format(Locale.US, "%.1fs", focusedItem.trimEndMs / 1000f)}",
                            color = ElectricBlueBright,
                            fontFamily = JetBrainsMonoFontFamily,
                            fontSize = 12.sp
                        )
                    }
                    RangeSlider(
                        value = focusedItem.trimStartMs.toFloat()..focusedItem.trimEndMs.toFloat(),
                        onValueChange = { range ->
                            viewModel.updateStagedVideoTrim(focusedItem.id, range.start.toLong(), range.endInclusive.toLong())
                        },
                        valueRange = 0f..maxDur,
                        colors = SliderDefaults.colors(
                            thumbColor = Color.White,
                            activeTrackColor = ElectricBlue,
                            inactiveTrackColor = Color(0xFF252A36)
                        )
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Bottom Clip Thumbnail Strip + "+ Add" card
        LazyRow(
            contentPadding = PaddingValues(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            itemsIndexed(staged, key = { _, it -> it.id }) { idx, item ->
                val selected = idx == focusedIndex
                Box(
                    modifier = Modifier
                        .size(width = 82.dp, height = 94.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF141822))
                        .border(
                            width = if (selected) 2.dp else 1.dp,
                            color = if (selected) ElectricBlue else Color(0xFF262B38),
                            shape = RoundedCornerShape(12.dp)
                        )
                        .clickable { focusedIndex = idx }
                ) {
                    StagedMediaBitmapPreview(
                        item = item,
                        mediaProbeAndCache = viewModel.mediaProbeAndCache,
                        maxSize = 160,
                        modifier = Modifier.fillMaxSize()
                    )
                    // Numbered blue badge top-left
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopStart)
                            .padding(5.dp)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(ElectricBlue),
                        contentAlignment = Alignment.Center
                    ) {
                        Text("${idx + 1}", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
                    }
                    // Remove X badge top-right
                    Box(
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(5.dp)
                            .size(20.dp)
                            .clip(CircleShape)
                            .background(Color(0xBB000000))
                            .clickable {
                                viewModel.removeStagedMedia(item.id)
                                if (focusedIndex >= staged.size - 1) {
                                    focusedIndex = (staged.size - 2).coerceAtLeast(0)
                                }
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.Close, contentDescription = "Remove", tint = Color.White, modifier = Modifier.size(12.dp))
                    }
                    // Bottom duration overlay
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomCenter)
                            .fillMaxWidth()
                            .background(Color(0xCC06080D))
                            .padding(vertical = 3.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = String.format(Locale.US, "%.1fs", item.activeDurationMs / 1000.0),
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }
            }

            item {
                Column(
                    modifier = Modifier
                        .size(width = 82.dp, height = 94.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .background(Color(0xFF141720))
                        .border(1.dp, Color(0xFF282E3D), RoundedCornerShape(12.dp))
                        .clickable {
                            addMorePicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo))
                        }
                        .testTag("review_trim_add_more"),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add", tint = ElectricBlue, modifier = Modifier.size(26.dp))
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Add", color = Color(0xFF9CA3AF), fontSize = 13.sp, fontWeight = FontWeight.Medium)
                }
            }
        }

        Spacer(modifier = Modifier.height(14.dp))

        // Bottom Summary & Import(N) -> Button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(Color(0xFF10131B))
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "${staged.size} clips • ${String.format(Locale.US, "%.1fs", totalSec)}",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold
            )

            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(ElectricBlue)
                    .clickable { viewModel.finalizeImportFromStaging(onImportComplete) }
                    .padding(horizontal = 20.dp, vertical = 12.dp)
                    .testTag("review_trim_import_button"),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Import (${staged.size})",
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.width(8.dp))
                Icon(Icons.AutoMirrored.Filled.ArrowForward, contentDescription = null, tint = Color.White, modifier = Modifier.size(17.dp))
            }
        }
    }
}

@Composable
private fun StagedGridCard(
    index: Int,
    item: StagedMediaItem,
    mediaProbeAndCache: MediaProbeAndCache,
    onRemove: () -> Unit
) {
    Box(
        modifier = Modifier
            .aspectRatio(1f)
            .clip(RoundedCornerShape(10.dp))
            .background(EditorCardBg)
            .border(1.5.dp, ElectricBlue, RoundedCornerShape(10.dp))
    ) {
        StagedMediaBitmapPreview(
            item = item,
            mediaProbeAndCache = mediaProbeAndCache,
            maxSize = 240,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .padding(6.dp)
                .size(22.dp)
                .clip(CircleShape)
                .background(ElectricBlue),
            contentAlignment = Alignment.Center
        ) {
            Text("$index", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
        }
        Box(
            modifier = Modifier
                .align(Alignment.TopEnd)
                .padding(6.dp)
                .size(22.dp)
                .clip(CircleShape)
                .background(Color(0xBB000000))
                .clickable(onClick = onRemove),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.Close, contentDescription = "Remove", tint = Color.White, modifier = Modifier.size(13.dp))
        }
        Box(
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(6.dp)
                .clip(RoundedCornerShape(4.dp))
                .background(Color(0xCC000000))
                .padding(horizontal = 5.dp, vertical = 2.dp)
        ) {
            Text(
                text = String.format(Locale.US, "%.1fs", item.activeDurationMs / 1000.0),
                color = Color.White,
                fontSize = 10.sp,
                fontFamily = JetBrainsMonoFontFamily
            )
        }
    }
}

@Composable
private fun StagedMediaBitmapPreview(
    item: StagedMediaItem,
    mediaProbeAndCache: MediaProbeAndCache,
    maxSize: Int,
    modifier: Modifier = Modifier
) {
    var bmp by remember(item.id, item.uriString, maxSize) { mutableStateOf<Bitmap?>(null) }
    LaunchedEffect(item.id, item.uriString, maxSize) {
        bmp = if (item.isImage) {
            mediaProbeAndCache.getImageThumbnail(item.uriString, maxSize)
        } else {
            mediaProbeAndCache.getVideoThumbnail(item.uriString, item.trimStartMs * 1000L, maxSize)
        }
    }
    val bitmap = bmp
    if (bitmap != null) {
        Image(
            bitmap = bitmap.asImageBitmap(),
            contentDescription = item.displayName,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Box(modifier = modifier.background(EditorVoidBlack), contentAlignment = Alignment.Center) {
            Text(
                text = item.displayName,
                color = TextSecondary,
                fontSize = 11.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(8.dp)
            )
        }
    }
}

private fun formatAspectLabel(w: Int, h: Int): String {
    if (w <= 0 || h <= 0) return "16:9"
    val r = w.toFloat() / h.toFloat()
    return when {
        kotlin.math.abs(r - 16f / 9f) < 0.08f -> "16:9"
        kotlin.math.abs(r - 9f / 16f) < 0.08f -> "9:16"
        kotlin.math.abs(r - 4f / 5f) < 0.08f -> "4:5"
        kotlin.math.abs(r - 5f / 4f) < 0.08f -> "5:4"
        kotlin.math.abs(r - 1f) < 0.08f -> "1:1"
        else -> "${w}:${h}"
    }
}
