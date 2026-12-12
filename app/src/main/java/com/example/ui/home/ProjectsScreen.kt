package com.example.ui.home

import android.content.Intent
import android.net.Uri
import android.text.format.DateUtils
import android.text.format.Formatter
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Share
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.core.content.FileProvider
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.database.ExportHistoryEntity
import com.example.data.models.ClipType
import com.example.data.models.ProjectCreationMode
import com.example.data.models.VideoProject
import com.example.ui.components.AfterMotionBottomBar
import com.example.ui.components.BottomNavTab
import com.example.ui.components.NewProjectModalDialog
import com.example.ui.components.RenameProjectDialog
import com.example.ui.components.SettingsSideDrawerOverlay
import com.example.ui.theme.EditorBorderSubtle
import com.example.ui.theme.EditorCardBg
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.EmeraldProxyText
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.io.File
import java.util.Locale

private val ProjectsGlassCardFill = Brush.verticalGradient(
    listOf(Color(0x9E0E1525), Color(0xC2090D16))
)

private val ProjectsGlassBorder = Brush.verticalGradient(
    listOf(Color(0x38FFFFFF), Color(0x163B82F6))
)

@Composable
fun ProjectsScreen(
    viewModel: HomeViewModel,
    onOpenProject: (String) -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateExplore: (Int) -> Unit,
    onNavigateSelectMedia: () -> Unit
) {
    val context = LocalContext.current
    val projects by viewModel.filteredProjects.collectAsStateWithLifecycle()
    val allProjects by viewModel.recentProjects.collectAsStateWithLifecycle()
    val exports by viewModel.exportHistory.collectAsStateWithLifecycle()
    val query by viewModel.searchQuery.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    // 0=All, 1=Video, 2=Motion, 3=Drafts, 4=Exports
    var selectedSegment by remember { mutableIntStateOf(0) }
    var showNewModal by remember { mutableStateOf(false) }
    var showSettingsDrawer by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<VideoProject?>(null) }

    val videoProjectsCount = projects.count { p -> p.tracks.any { t -> t.clips.any { it.type == ClipType.VIDEO } } }
    val motionProjectsCount = projects.count { p ->
        p.projectMode != ProjectCreationMode.PROJECT || p.tracks.any { t -> t.clips.any { it.keyframes.isNotEmpty() || it.type == ClipType.SHAPE || it.type == ClipType.TEXT } }
    }

    val displayedProjects = when (selectedSegment) {
        1 -> projects.filter { p -> p.tracks.any { t -> t.clips.any { it.type == ClipType.VIDEO } } }
        2 -> projects.filter { p ->
            p.projectMode != ProjectCreationMode.PROJECT || p.tracks.any { t -> t.clips.any { it.keyframes.isNotEmpty() || it.type == ClipType.SHAPE || it.type == ClipType.TEXT } }
        }
        3 -> projects.filter { it.isDraft }
        else -> projects
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Electric-blue silk wave background matching Reference New Image 3
        Image(
            painter = painterResource(id = R.drawable.img_home_wave_bg_1797067619642),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color(0xA802050D), Color(0x4002050D), Color(0xCC02050D))
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
        ) {
            // Header: "Projects  1 items" + "+ New Project" button matching Reference New Image 3
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp, vertical = 14.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.Bottom) {
                    Text(
                        text = "Projects",
                        fontSize = 27.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Text(
                        text = "${projects.size} items",
                        fontSize = 14.sp,
                        color = TextSecondary,
                        modifier = Modifier.padding(bottom = 3.dp)
                    )
                }

                Row(
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .background(ElectricBlue)
                        .clickable { showNewModal = true }
                        .padding(horizontal = 14.dp, vertical = 10.dp)
                        .testTag("projects_header_new_button"),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = Color.White, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("New Project", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                }
            }

            // Frosted Glass Search Input
            OutlinedTextField(
                value = query,
                onValueChange = viewModel::setSearchQuery,
                placeholder = { Text("Search projects by name...", color = TextSecondary, fontSize = 14.sp) },
                leadingIcon = { Icon(Icons.Default.Search, contentDescription = "Search", tint = TextSecondary, modifier = Modifier.size(18.dp)) },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = Color.White,
                    unfocusedTextColor = Color.White,
                    focusedContainerColor = Color(0x8A0F1420),
                    unfocusedContainerColor = Color(0x7A0F1420),
                    focusedBorderColor = ElectricBlue,
                    unfocusedBorderColor = Color(0x28FFFFFF)
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 18.dp)
                    .testTag("projects_search_input")
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Filter Chips Row: All | Video | Motion | Drafts | Exports
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val chips = listOf(
                    "All" to projects.size.toString(),
                    "Video" to videoProjectsCount.toString(),
                    "Motion" to motionProjectsCount.toString(),
                    "Drafts" to null,
                    "Exports" to exports.size.toString()
                )
                chips.forEachIndexed { idx, (label, countText) ->
                    val active = selectedSegment == idx
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(11.dp))
                            .background(if (active) ElectricBlue else Color(0x88111622))
                            .border(
                                width = 1.dp,
                                color = if (active) ElectricBlueBright else Color(0x26FFFFFF),
                                shape = RoundedCornerShape(11.dp)
                            )
                            .clickable { selectedSegment = idx }
                            .padding(horizontal = 14.dp, vertical = 9.dp)
                            .testTag("projects_chip_$label"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = label,
                            color = Color.White,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (countText != null) {
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = countText,
                                color = if (active) Color(0xFFE0ECFF) else TextSecondary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Medium
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Box(modifier = Modifier.weight(1f)) {
                if (selectedSegment == 4) {
                    if (exports.isEmpty()) {
                        EmptyListNotice("No exported videos yet", "Export any project from the editor to view and share MP4 renders here.")
                    } else {
                        LazyColumn(
                            contentPadding = PaddingValues(horizontal = 18.dp, vertical = 6.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            items(exports, key = { it.id }) { exp ->
                                ExportHistoryCard(
                                    export = exp,
                                    onShare = {
                                        val shareUri = exp.mediaStoreUri?.let { Uri.parse(it) }
                                            ?: File(exp.outputPath).takeIf { it.exists() }?.let { file ->
                                                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                                            }
                                        if (shareUri != null) {
                                            val intent = Intent(Intent.ACTION_SEND).apply {
                                                type = "video/mp4"
                                                putExtra(Intent.EXTRA_STREAM, shareUri)
                                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                            }
                                            context.startActivity(Intent.createChooser(intent, "Share Video"))
                                        }
                                    },
                                    onPlay = {
                                        val playUri = exp.mediaStoreUri?.let { Uri.parse(it) }
                                            ?: File(exp.outputPath).takeIf { it.exists() }?.let { file ->
                                                FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
                                            }
                                        if (playUri != null) {
                                            val intent = Intent(Intent.ACTION_VIEW).apply {
                                                setDataAndType(playUri, "video/mp4")
                                                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                            }
                                            runCatching { context.startActivity(intent) }
                                        }
                                    },
                                    onDelete = { viewModel.deleteExportRecord(exp.id) }
                                )
                            }
                        }
                    }
                } else if (displayedProjects.isEmpty()) {
                    EmptyListNotice("No matching projects", "Tap + New Project above to start a fresh timeline.")
                } else {
                    LazyColumn(
                        contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 4.dp, bottom = 20.dp),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(displayedProjects, key = { it.id }) { project ->
                            ProjectListRowCard(
                                project = project,
                                onOpen = { onOpenProject(project.id) },
                                onRename = { renameTarget = project },
                                onDuplicate = { viewModel.duplicateProject(project.id) },
                                onDelete = { viewModel.deleteProject(project.id) }
                            )
                        }
                    }
                }
            }

            AfterMotionBottomBar(
                selectedTab = BottomNavTab.PROJECTS,
                centerCloseAction = if (showNewModal) ({ showNewModal = false }) else null,
                onSelectTab = { tab ->
                    when (tab) {
                        BottomNavTab.HOME -> onNavigateHome()
                        BottomNavTab.PROJECTS -> Unit
                        BottomNavTab.EXPLORE -> onNavigateExplore(0)
                        BottomNavTab.SETTINGS -> showSettingsDrawer = true
                    }
                }
            )
        }

        if (showSettingsDrawer) {
            SettingsSideDrawerOverlay(
                viewModel = viewModel,
                settings = settings,
                onDismiss = { showSettingsDrawer = false },
                onOpenTutorials = { onNavigateExplore(1) }
            )
        }
    }

    if (showNewModal) {
        NewProjectModalDialog(
            defaultProjectName = "Untitled Project ${allProjects.size + 1}",
            defaultFps = settings.defaultFps,
            onDismiss = { showNewModal = false },
            onNext = { config ->
                showNewModal = false
                viewModel.startProjectDraft(config)
                onNavigateSelectMedia()
            }
        )
    }

    renameTarget?.let { target ->
        RenameProjectDialog(
            currentName = target.name,
            onDismiss = { renameTarget = null },
            onConfirm = { newName ->
                viewModel.renameProject(target.id, newName)
                renameTarget = null
            }
        )
    }
}

@Composable
private fun ProjectListRowCard(
    project: VideoProject,
    onOpen: () -> Unit,
    onRename: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }
    val relTime = DateUtils.getRelativeTimeSpanString(
        project.updatedAt,
        System.currentTimeMillis(),
        DateUtils.MINUTE_IN_MILLIS
    )
    val totalSeconds = (project.durationMs / 1000L).coerceAtLeast(0L)
    val durBadge = String.format(Locale.US, "%02d:%02d", totalSeconds / 60L, totalSeconds % 60L)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .background(ProjectsGlassCardFill)
            .border(1.dp, ProjectsGlassBorder, RoundedCornerShape(18.dp))
            .clickable(onClick = onOpen)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(width = 118.dp, height = 74.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(Color(0xFF0C111B))
        ) {
            val thumb = project.thumbnailPath?.let { File(it) }?.takeIf { it.exists() }
            if (thumb != null) {
                AsyncImage(
                    model = thumb,
                    contentDescription = project.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            } else {
                Image(
                    painter = painterResource(id = R.drawable.img_template_cinema_1797067620343),
                    contentDescription = project.name,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.fillMaxSize()
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.BottomEnd)
                    .padding(6.dp)
                    .clip(RoundedCornerShape(5.dp))
                    .background(Color(0xCC06080E))
                    .padding(horizontal = 6.dp, vertical = 2.dp)
            ) {
                Text(
                    text = durBadge,
                    color = Color.White,
                    fontFamily = JetBrainsMonoFontFamily,
                    fontSize = 10.sp,
                    fontWeight = FontWeight.Bold
                )
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = project.name,
                color = Color.White,
                fontSize = 16.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .clip(RoundedCornerShape(6.dp))
                        .background(Color(0xFF14213D))
                        .border(1.dp, Color(0xFF28488E), RoundedCornerShape(6.dp))
                        .padding(horizontal = 8.dp, vertical = 2.dp)
                ) {
                    Text(
                        text = project.aspectLabel,
                        color = Color(0xFF60A5FA),
                        fontFamily = JetBrainsMonoFontFamily,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Edited $relTime",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }

        Box {
            IconButton(onClick = { menuOpen = true }) {
                Icon(Icons.Default.MoreVert, contentDescription = "More", tint = Color(0xFFD1D5DB))
            }
            DropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }, containerColor = EditorCardBg) {
                DropdownMenuItem(text = { Text("Rename", color = TextPrimary) }, onClick = { menuOpen = false; onRename() })
                DropdownMenuItem(text = { Text("Duplicate", color = TextPrimary) }, onClick = { menuOpen = false; onDuplicate() })
                DropdownMenuItem(text = { Text("Delete", color = Color(0xFFEF4444)) }, onClick = { menuOpen = false; onDelete() })
            }
        }
    }
}

@Composable
private fun ExportHistoryCard(
    export: ExportHistoryEntity,
    onShare: () -> Unit,
    onPlay: () -> Unit,
    onDelete: () -> Unit
) {
    val context = LocalContext.current
    val sizeStr = Formatter.formatShortFileSize(context, export.fileSizeBytes)

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .background(ProjectsGlassCardFill)
            .border(1.dp, ProjectsGlassBorder, RoundedCornerShape(16.dp))
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(44.dp)
                .clip(RoundedCornerShape(10.dp))
                .background(Color(0xFF0E291C))
                .clickable(onClick = onPlay),
            contentAlignment = Alignment.Center
        ) {
            Icon(Icons.Default.PlayArrow, contentDescription = "Play Export", tint = EmeraldProxyText)
        }
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(export.projectName, color = TextPrimary, fontWeight = FontWeight.Bold, fontSize = 14.sp)
            Text(
                "${export.resolutionLabel} · ${export.fps}fps · ${export.codec} · $sizeStr",
                color = TextSecondary,
                fontSize = 12.sp
            )
        }
        IconButton(onClick = onShare) {
            Icon(Icons.Default.Share, contentDescription = "Share Export", tint = ElectricBlueBright)
        }
        IconButton(onClick = onDelete) {
            Icon(Icons.Default.Delete, contentDescription = "Remove History", tint = TextSecondary)
        }
    }
}

@Composable
private fun EmptyListNotice(title: String, subtitle: String) {
    Box(
        modifier = Modifier.fillMaxSize().padding(32.dp),
        contentAlignment = Alignment.Center
    ) {
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text(title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
            Spacer(modifier = Modifier.height(6.dp))
            Text(subtitle, color = TextSecondary, fontSize = 13.sp)
        }
    }
}
