package com.example.ui.components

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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.FormatListBulleted
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Movie
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.preferences.AppSettings
import com.example.ui.home.HomeViewModel
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EditorBorderSubtle
import com.example.ui.theme.EditorCardBg
import com.example.ui.theme.EditorDivider
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

private enum class SettingsSubDialog {
    GENERAL, EXPORT, STORAGE, PRIVACY, ABOUT, TOUR
}

/**
 * Right-aligned slide-over Settings Drawer matching Reference New Image 2.
 */
@Composable
fun SettingsSideDrawerOverlay(
    viewModel: HomeViewModel,
    settings: AppSettings,
    onDismiss: () -> Unit,
    onOpenTutorials: () -> Unit,
    onOpenOnboarding: () -> Unit = {}
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0x9902050D))
            .clickable(onClick = onDismiss)
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .fillMaxWidth(0.79f)
                .fillMaxHeight()
                .background(Color(0xFF0A0D14))
                .border(1.dp, Color(0x1EFFFFFF))
                .clickable(enabled = false) {}
        ) {
            SettingsMenuBody(
                viewModel = viewModel,
                settings = settings,
                onClose = onDismiss,
                onOpenTutorials = {
                    onDismiss()
                    onOpenTutorials()
                },
                onOpenOnboarding = {
                    onDismiss()
                    onOpenOnboarding()
                }
            )
        }
    }
}

@Composable
fun SettingsMenuBody(
    viewModel: HomeViewModel,
    settings: AppSettings,
    onClose: () -> Unit,
    onOpenTutorials: () -> Unit,
    onOpenOnboarding: () -> Unit = {}
) {
    val context = LocalContext.current
    var activeDialog by remember { mutableStateOf<SettingsSubDialog?>(null) }
    var cacheClearedBanner by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp)
    ) {
        Spacer(modifier = Modifier.height(8.dp))

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = "Settings",
                color = Color.White,
                fontSize = 22.sp,
                fontWeight = FontWeight.Bold
            )
            IconButton(
                onClick = onClose,
                modifier = Modifier.size(36.dp).testTag("settings_close_button")
            ) {
                Icon(Icons.Default.Close, contentDescription = "Close Settings", tint = TextSecondary)
            }
        }

        Spacer(modifier = Modifier.height(10.dp))
        HorizontalDivider(color = Color(0xFF1A2030))

        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
        ) {
            Spacer(modifier = Modifier.height(18.dp))
            Text(
                text = "APP SETTINGS",
                color = TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.6.sp
            )
            Spacer(modifier = Modifier.height(12.dp))

            SettingsRowItem(
                icon = Icons.Default.Settings,
                title = "General Preferences",
                subtitle = "Interface, theme, and language",
                onClick = { activeDialog = SettingsSubDialog.GENERAL }
            )
            SettingsRowItem(
                icon = Icons.Default.Movie,
                title = "Export Preferences",
                subtitle = "Default format, resolution, and path",
                onClick = { activeDialog = SettingsSubDialog.EXPORT }
            )
            SettingsRowItem(
                icon = Icons.Default.FormatListBulleted,
                title = "Storage & Cache",
                subtitle = if (cacheClearedBanner) "Proxy & thumbnail cache cleared" else "Clean extracted clips and proxy media",
                onClick = { activeDialog = SettingsSubDialog.STORAGE }
            )
            SettingsRowItem(
                icon = Icons.Default.VerifiedUser,
                title = "Privacy & Analytics",
                subtitle = "Usage data, crash reports & controls",
                onClick = { activeDialog = SettingsSubDialog.PRIVACY }
            )

            Spacer(modifier = Modifier.height(12.dp))
            HorizontalDivider(color = Color(0xFF1A2030))
            Spacer(modifier = Modifier.height(18.dp))

            Text(
                text = "ABOUT",
                color = TextSecondary,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.6.sp
            )
            Spacer(modifier = Modifier.height(12.dp))

            SettingsRowItem(
                icon = Icons.Default.Info,
                title = "About After Motion",
                subtitle = "Version 2.7.9 (Stable)",
                onClick = { activeDialog = SettingsSubDialog.ABOUT }
            )
            SettingsRowItem(
                icon = Icons.Default.PlayCircle,
                title = "Video Tutorials & Guide",
                subtitle = "Interactive guides & keyframe walkthroughs",
                onClick = onOpenTutorials
            )
            SettingsRowItem(
                icon = Icons.Default.Explore,
                title = "App Tour & Onboarding",
                subtitle = "Replay app introduction & studio overview",
                onClick = onOpenOnboarding
            )

            Spacer(modifier = Modifier.height(24.dp))
            Column(
                modifier = Modifier.fillMaxWidth().padding(bottom = 16.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    text = "After Motion v2.7.9",
                    color = Color(0xFF6B7280),
                    fontSize = 12.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "© 2026 After Motion Studio.",
                    color = Color(0xFF4B5563),
                    fontSize = 11.sp
                )
            }
        }
    }

    when (activeDialog) {
        SettingsSubDialog.GENERAL -> {
            AlertDialog(
                onDismissRequest = { activeDialog = null },
                containerColor = EditorCardBg,
                title = { Text("General Preferences", color = TextPrimary, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Preview Proxy Quality", color = TextSecondary, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("360p", "540p", "720p").forEach { q ->
                                SettingsChip(q, settings.previewQuality == q, Modifier.weight(1f)) {
                                    viewModel.updatePreviewQuality(q)
                                }
                            }
                        }
                        SettingsSwitchRow("Snap to Playhead & Clips", settings.snapEnabled, viewModel::updateSnap)
                        SettingsSwitchRow("Magnetic Timeline", settings.magneticTimeline, viewModel::updateMagnetic)
                        SettingsSwitchRow("Safe-Area Grid Default", settings.showGridByDefault, viewModel::updateGrid)
                        SettingsSwitchRow("Haptic Scrubbing Feedback", settings.hapticsEnabled, viewModel::updateHaptics)
                        SettingsSwitchRow("Dark Studio Theme", settings.darkTheme, viewModel::updateDarkTheme)
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { activeDialog = null },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                    ) { Text("Done", color = Color.White) }
                }
            )
        }
        SettingsSubDialog.EXPORT -> {
            AlertDialog(
                onDismissRequest = { activeDialog = null },
                containerColor = EditorCardBg,
                title = { Text("Export Preferences", color = TextPrimary, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                        Text("Default Frame Rate", color = TextSecondary, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf(24, 30, 60).forEach { fps ->
                                SettingsChip("$fps FPS", settings.defaultFps == fps, Modifier.weight(1f)) {
                                    viewModel.updateDefaultFps(fps)
                                }
                            }
                        }
                        Text("Default Export Resolution", color = TextSecondary, fontSize = 12.sp)
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("RES_720P" to "720p", "RES_1080P" to "1080p", "RES_2K" to "2K", "RES_4K" to "4K").forEach { (k, label) ->
                                SettingsChip(label, settings.defaultExportResolution == k, Modifier.weight(1f)) {
                                    viewModel.updateDefaultExportRes(k)
                                }
                            }
                        }
                        SettingsSwitchRow("Smart Proxy Caching (4GB Safe)", settings.proxyEnabled, viewModel::updateProxy)
                    }
                },
                confirmButton = {
                    Button(
                        onClick = { activeDialog = null },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                    ) { Text("Save", color = Color.White) }
                }
            )
        }
        SettingsSubDialog.STORAGE -> {
            val cacheBytes = remember(activeDialog) {
                (context.cacheDir.walkTopDown().sumOf { it.length() })
            }
            AlertDialog(
                onDismissRequest = { activeDialog = null },
                containerColor = EditorCardBg,
                title = { Text("Storage & Cache", color = TextPrimary, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            "Temporary cache size: ${android.text.format.Formatter.formatShortFileSize(context, cacheBytes)}",
                            color = TextSecondary,
                            fontSize = 13.sp
                        )
                        Text("Clearing temporary thumbnails and proxy bitmaps frees memory without removing your saved projects.", color = TextSecondary, fontSize = 12.sp)
                    }
                },
                confirmButton = {
                    Button(
                        onClick = {
                            viewModel.clearCachedThumbnails()
                            runCatching { context.cacheDir.listFiles()?.forEach { it.deleteRecursively() } }
                            cacheClearedBanner = true
                            activeDialog = null
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
                    ) { Text("Clear Cache", color = Color.White) }
                },
                dismissButton = {
                    TextButton(onClick = { activeDialog = null }) { Text("Close", color = TextSecondary) }
                }
            )
        }
        SettingsSubDialog.PRIVACY -> {
            AlertDialog(
                onDismissRequest = { activeDialog = null },
                containerColor = EditorCardBg,
                title = { Text("Privacy & Analytics", color = TextPrimary, fontWeight = FontWeight.Bold) },
                text = {
                    Text(
                        "All video timelines, audio recordings, subtitles, and exports stay private on your device. Photo Picker grants access only to media items you explicitly select.",
                        color = TextSecondary,
                        fontSize = 13.sp
                    )
                },
                confirmButton = {
                    TextButton(onClick = { activeDialog = null }) { Text("OK", color = ElectricBlueBright) }
                }
            )
        }
        SettingsSubDialog.ABOUT -> {
            AlertDialog(
                onDismissRequest = { activeDialog = null },
                containerColor = EditorCardBg,
                title = { Text("About After Motion", color = TextPrimary, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("After Motion v2.7.9 (Stable)", color = TextPrimary, fontWeight = FontWeight.SemiBold)
                        Text("Native Kotlin + Jetpack Compose multitrack video editor powered by Media3 Transformer, OpenGL ES 2.0 shaders, MediaCodec, and Cubic Bezier Keyframes.", color = TextSecondary, fontSize = 12.sp)
                    }
                },
                confirmButton = {
                    TextButton(onClick = { activeDialog = null }) { Text("Close", color = ElectricBlueBright) }
                }
            )
        }
        SettingsSubDialog.TOUR -> {
            AlertDialog(
                onDismissRequest = { activeDialog = null },
                containerColor = EditorCardBg,
                title = { Text("After Motion Studio Tour", color = CyanAccent, fontWeight = FontWeight.Bold) },
                text = {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text("1. Create or Import: Choose aspect ratio, FPS ruler, canvas background, and stage sequence/multitrack clips.", color = TextSecondary, fontSize = 12.sp)
                        Text("2. Multitrack & Keyframes: Lock/unlock the timeline playhead, expand Color Grading / Transform trees, and sculpt Bezier easing curves.", color = TextSecondary, fontSize = 12.sp)
                        Text("3. GL Effects & Export: Apply real-time LUTs, Chroma Key, Masking, Text/SRT subtitles, Audio mixing, and export MP4s to Gallery.", color = TextSecondary, fontSize = 12.sp)
                    }
                },
                confirmButton = {
                    TextButton(onClick = { activeDialog = null }) { Text("Got it", color = ElectricBlueBright) }
                }
            )
        }
        null -> Unit
    }
}

@Composable
private fun SettingsRowItem(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(RoundedCornerShape(11.dp))
                .background(Color(0xFF132242)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = Color(0xFF2F7BFF),
                modifier = Modifier.size(20.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = TextSecondary,
                fontSize = 12.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
        Icon(
            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
            contentDescription = null,
            tint = TextSecondary,
            modifier = Modifier.size(18.dp)
        )
    }
}

@Composable
private fun SettingsSwitchRow(label: String, checked: Boolean, onToggle: (Boolean) -> Unit) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(label, color = TextPrimary, fontSize = 13.sp, modifier = Modifier.weight(1f))
        Switch(
            checked = checked,
            onCheckedChange = onToggle,
            colors = SwitchDefaults.colors(checkedThumbColor = Color.White, checkedTrackColor = ElectricBlue)
        )
    }
}

@Composable
private fun SettingsChip(label: String, selected: Boolean, modifier: Modifier, onClick: () -> Unit) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(8.dp))
            .background(if (selected) ElectricBlue else Color(0xFF1F2430))
            .border(1.dp, if (selected) ElectricBlueBright else EditorBorderSubtle, RoundedCornerShape(8.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(label, color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
    }
}
