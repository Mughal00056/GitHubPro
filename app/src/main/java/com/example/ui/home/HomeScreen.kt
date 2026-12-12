package com.example.ui.home

import android.net.Uri
import android.text.format.DateUtils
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.MoreVert
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.PlayCircle
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import coil.compose.AsyncImage
import com.example.R
import com.example.data.models.VideoProject
import com.example.ui.components.AfterMotionBottomBar
import com.example.ui.components.BottomNavTab
import com.example.ui.components.NewProjectModalDialog
import com.example.ui.components.RenameProjectDialog
import com.example.ui.components.SettingsSideDrawerOverlay
import com.example.ui.onboarding.ReleaseNotesDialog
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EditorCardBg
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import java.io.File

private val GlassCardFillBrush = Brush.verticalGradient(
    listOf(Color(0x8C182238), Color(0xAA0C111E))
)

private val GlassCardBorderBrush = Brush.verticalGradient(
    listOf(Color(0x4DFFFFFF), Color(0x183B82F6))
)

@Composable
fun HomeScreen(
    viewModel: HomeViewModel,
    onOpenProject: (String) -> Unit,
    onNavigateProjects: () -> Unit,
    onNavigateExplore: (Int) -> Unit, // 0 = Templates, 1 = Tutorials
    onNavigateSelectMedia: () -> Unit,
    onNavigateReviewTrim: () -> Unit,
    onOpenOnboarding: () -> Unit = {}
) {
    val context = LocalContext.current
    val projects by viewModel.recentProjects.collectAsStateWithLifecycle()
    val exportHistory by viewModel.exportHistory.collectAsStateWithLifecycle()
    val settings by viewModel.settings.collectAsStateWithLifecycle()

    var showNewProjectModal by remember { mutableStateOf(false) }
    var showSettingsDrawer by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<VideoProject?>(null) }
    var showStudioStatsDialog by remember { mutableStateOf(false) }
    var releaseNotesSessionDismissed by remember { mutableStateOf(false) }

    val directImportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 12)
    ) { uris: List<Uri> ->
        if (uris.isNotEmpty()) {
            viewModel.startProjectDraft(
                PendingProjectConfig(
                    name = "Untitled Project ${projects.size + 1}",
                    fps = settings.defaultFps
                )
            )
            viewModel.addStagedMediaUris(uris) { uri ->
                context.contentResolver.getType(uri)?.startsWith("image/") == true
            }
            onNavigateReviewTrim()
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // Full-bleed electric-blue silk wave background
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
                        listOf(
                            Color(0x99020612),
                            Color(0x22020612),
                            Color(0xCC020612)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Column(
                modifier = Modifier
                    .weight(1f)
                    .widthIn(max = 600.dp)
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(modifier = Modifier.height(10.dp))

                // Top circular glass utility buttons
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassCircleButton(
                        icon = Icons.Default.Person,
                        contentDescription = "Studio Profile",
                        testTag = "home_profile_button",
                        onClick = { showStudioStatsDialog = true }
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        GlassCircleButton(
                            icon = Icons.Outlined.VideoLibrary,
                            contentDescription = "Export History",
                            testTag = "home_exports_button",
                            onClick = onNavigateProjects
                        )
                        GlassCircleButton(
                            icon = Icons.Default.Settings,
                            contentDescription = "App Settings",
                            testTag = "home_top_settings_button",
                            onClick = { showSettingsDrawer = true }
                        )
                    }
                }

                Spacer(modifier = Modifier.height(18.dp))

                // Centered Hero Title & Subtitle
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "AFTER MOTION",
                        fontFamily = SpaceGroteskFontFamily,
                        fontWeight = FontWeight.Bold,
                        fontSize = 27.sp,
                        letterSpacing = 3.2.sp,
                        color = Color.White
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Create · Edit · Bring to Life",
                        fontSize = 13.sp,
                        color = Color(0xFFB4C3DC),
                        letterSpacing = 0.4.sp
                    )
                }

                Spacer(modifier = Modifier.height(26.dp))

                // Projects Header Row ("Projects" + "See all >")
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Projects",
                        fontSize = 19.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    Row(
                        modifier = Modifier
                            .clip(RoundedCornerShape(8.dp))
                            .clickable(onClick = onNavigateProjects)
                            .padding(horizontal = 4.dp, vertical = 4.dp)
                            .testTag("home_see_all_projects"),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "See all",
                            fontSize = 14.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = ElectricBlueBright
                        )
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = null,
                            tint = ElectricBlueBright,
                            modifier = Modifier.size(18.dp)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(12.dp))

                if (projects.isEmpty()) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(128.dp)
                            .clip(RoundedCornerShape(18.dp))
                            .background(GlassCardFillBrush)
                            .border(1.dp, GlassCardBorderBrush, RoundedCornerShape(18.dp))
                            .clickable { showNewProjectModal = true }
                            .padding(18.dp),
                        contentAlignment = Alignment.CenterStart
                    ) {
                        Column {
                            Text(
                                text = "Ready for your first edit",
                                color = Color.White,
                                fontSize = 16.sp,
                                fontWeight = FontWeight.SemiBold
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Tap New Project or Import below to launch the multitrack timeline.",
                                color = Color(0xFFB4C3DC),
                                fontSize = 13.sp
                            )
                        }
                    }
                } else {
                    LazyRow(
                        horizontalArrangement = Arrangement.spacedBy(14.dp),
                        contentPadding = PaddingValues(end = 8.dp)
                    ) {
                        items(projects.take(10), key = { it.id }) { project ->
                            HomeProjectCard(
                                project = project,
                                onOpen = { onOpenProject(project.id) },
                                onRename = { renameTarget = project },
                                onDuplicate = { viewModel.duplicateProject(project.id) },
                                onDelete = { viewModel.deleteProject(project.id) }
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(26.dp))

                // 2x2 Glassmorphic Action Grid
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    GlassActionTile(
                        title = "New Project",
                        icon = Icons.Default.Add,
                        iconTint = Color.White,
                        badgeBrush = Brush.linearGradient(listOf(Color(0xFF3B82F6), Color(0xFF1D4ED8))),
                        testTag = "home_new_project_card",
                        modifier = Modifier.weight(1f),
                        onClick = { showNewProjectModal = true }
                    )
                    GlassActionTile(
                        title = "Import",
                        icon = Icons.Outlined.FolderOpen,
                        iconTint = Color(0xFF60A5FA),
                        badgeBrush = Brush.linearGradient(listOf(Color(0xCC1E3A8A), Color(0xCC0F172A))),
                        testTag = "home_import_card",
                        modifier = Modifier.weight(1f),
                        onClick = {
                            directImportLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo)
                            )
                        }
                    )
                }

                Spacer(modifier = Modifier.height(14.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    GlassActionTile(
                        title = "Templates",
                        icon = Icons.Default.AutoAwesome,
                        iconTint = CyanAccent,
                        badgeBrush = Brush.linearGradient(listOf(Color(0xCC0E7490), Color(0xCC0F172A))),
                        testTag = "home_templates_card",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateExplore(0) }
                    )
                    GlassActionTile(
                        title = "Tutorials",
                        icon = Icons.Outlined.PlayCircle,
                        iconTint = Color(0xFF38BDF8),
                        badgeBrush = Brush.linearGradient(listOf(Color(0xCC1E40AF), Color(0xCC0B132B))),
                        testTag = "home_tutorials_card",
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigateExplore(1) }
                    )
                }

                Spacer(modifier = Modifier.height(16.dp))
            }

            // Floating pill bottom bar + circular Settings button
            AfterMotionBottomBar(
                selectedTab = BottomNavTab.HOME,
                centerCloseAction = if (showNewProjectModal) ({ showNewProjectModal = false }) else null,
                onSelectTab = { tab ->
                    when (tab) {
                        BottomNavTab.HOME -> Unit
                        BottomNavTab.PROJECTS -> onNavigateProjects()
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
                onOpenTutorials = { onNavigateExplore(1) },
                onOpenOnboarding = {
                    showSettingsDrawer = false
                    onOpenOnboarding()
                }
            )
        }
    }

    if (settings.onboardingCompleted && !settings.releaseNotesDismissed && !releaseNotesSessionDismissed) {
        ReleaseNotesDialog(
            onDismiss = { dontShowAgain ->
                releaseNotesSessionDismissed = true
                if (dontShowAgain) {
                    viewModel.setReleaseNotesDismissed(true)
                }
            }
        )
    }

    if (showNewProjectModal) {
        NewProjectModalDialog(
            defaultProjectName = "Untitled Project ${projects.size + 1}",
            defaultFps = settings.defaultFps,
            onDismiss = { showNewProjectModal = false },
            onNext = { config ->
                showNewProjectModal = false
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

    if (showStudioStatsDialog) {
        AlertDialog(
            onDismissRequest = { showStudioStatsDialog = false },
            containerColor = EditorCardBg,
            title = { Text("After Motion Studio", color = TextPrimary, fontWeight = FontWeight.Bold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    Text("Projects saved locally: ${projects.size}", color = TextSecondary)
                    Text("Completed MP4 exports: ${exportHistory.size}", color = TextSecondary)
                    Text("Default preview proxy: ${settings.previewQuality}", color = TextSecondary)
                    Text("Hardware GLSL & Media3 Transformer active", color = CyanAccent, fontSize = 13.sp)
                }
            },
            confirmButton = {
                TextButton(onClick = { showStudioStatsDialog = false }) {
                    Text("Done", color = ElectricBlueBright)
                }
            }
        )
    }
}

@Composable
private fun GlassCircleButton(
    icon: ImageVector,
    contentDescription: String,
    testTag: String,
    onClick: () -> Unit
) {
    Box(
        modifier = Modifier
            .size(44.dp)
            .clip(CircleShape)
            .background(GlassCardFillBrush)
            .border(1.dp, GlassCardBorderBrush, CircleShape)
            .clickable(onClick = onClick)
            .testTag(testTag),
        contentAlignment = Alignment.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = Color.White,
            modifier = Modifier.size(20.dp)
        )
    }
}

@Composable
private fun HomeProjectCard(
    project: VideoProject,
    onOpen: () -> Unit,
    onRename: () -> Unit,
    onDuplicate: () -> Unit,
    onDelete: () -> Unit
) {
    var menuOpen by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .width(184.dp)
            .clickable(onClick = onOpen)
            .testTag("home_project_card_${project.id}")
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(106.dp)
                .clip(RoundedCornerShape(16.dp))
                .background(Color(0xFF101522))
                .border(1.dp, GlassCardBorderBrush, RoundedCornerShape(16.dp))
        ) {
            val thumbFile = project.thumbnailPath?.let { File(it) }?.takeIf { it.exists() }
            if (thumbFile != null) {
                AsyncImage(
                    model = thumbFile,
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
                    .align(Alignment.BottomStart)
                    .padding(8.dp)
                    .size(26.dp)
                    .clip(CircleShape)
                    .background(Color(0x99000000))
                    .border(0.8.dp, Color(0x44FFFFFF), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.PlayArrow,
                    contentDescription = "Open Project",
                    tint = Color.White,
                    modifier = Modifier.size(16.dp)
                )
            }

            Box(
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(6.dp)
            ) {
                IconButton(
                    onClick = { menuOpen = true },
                    modifier = Modifier
                        .size(28.dp)
                        .clip(CircleShape)
                        .background(Color(0x99000000))
                ) {
                    Icon(
                        imageVector = Icons.Default.MoreVert,
                        contentDescription = "Project Actions",
                        tint = Color.White,
                        modifier = Modifier.size(16.dp)
                    )
                }
                DropdownMenu(
                    expanded = menuOpen,
                    onDismissRequest = { menuOpen = false },
                    containerColor = EditorCardBg
                ) {
                    DropdownMenuItem(
                        text = { Text("Rename", color = TextPrimary) },
                        onClick = { menuOpen = false; onRename() }
                    )
                    DropdownMenuItem(
                        text = { Text("Duplicate", color = TextPrimary) },
                        onClick = { menuOpen = false; onDuplicate() }
                    )
                    DropdownMenuItem(
                        text = { Text("Delete", color = Color(0xFFEF4444)) },
                        onClick = { menuOpen = false; onDelete() }
                    )
                }
            }
        }

        Spacer(modifier = Modifier.height(8.dp))
        Text(
            text = project.name,
            color = Color.White,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        val relTime = DateUtils.getRelativeTimeSpanString(
            project.updatedAt,
            System.currentTimeMillis(),
            DateUtils.MINUTE_IN_MILLIS
        ).toString()
        Text(
            text = "Edited $relTime",
            color = Color(0xFF60A5FA),
            fontSize = 12.5.sp,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun GlassActionTile(
    title: String,
    icon: ImageVector,
    iconTint: Color,
    badgeBrush: Brush,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .height(114.dp)
            .clip(RoundedCornerShape(20.dp))
            .background(GlassCardFillBrush)
            .border(1.dp, GlassCardBorderBrush, RoundedCornerShape(20.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalArrangement = Arrangement.SpaceBetween
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(CircleShape)
                .background(badgeBrush)
                .border(0.8.dp, Color(0x44FFFFFF), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
        }
        Text(
            text = title,
            color = Color.White,
            fontSize = 16.sp,
            fontWeight = FontWeight.Bold
        )
    }
}
