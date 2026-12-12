package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.EditorBorderSubtle
import com.example.ui.theme.EditorCardBg
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.LavenderAxis
import com.example.ui.theme.MintGreen
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

enum class BottomNavTab { HOME, PROJECTS, EXPLORE, SETTINGS }

private val GlassPillFillBrush = Brush.verticalGradient(
    listOf(Color(0xA6141B29), Color(0xCC0A0E17))
)

private val GlassBorderBrush = Brush.verticalGradient(
    listOf(Color(0x4DFFFFFF), Color(0x14FFFFFF))
)

private val GlassSelectedCapsuleBrush = Brush.verticalGradient(
    listOf(Color(0x40FFFFFF), Color(0x1E93C5FD))
)

@Composable
fun AfterMotionBottomBar(
    selectedTab: BottomNavTab,
    onSelectTab: (BottomNavTab) -> Unit,
    modifier: Modifier = Modifier,
    centerCloseAction: (() -> Unit)? = null
) {
    Box(
        modifier = modifier
            .fillMaxWidth()
            .navigationBarsPadding()
            .padding(horizontal = 18.dp, vertical = 14.dp),
        contentAlignment = Alignment.Center
    ) {
        Row(
            modifier = Modifier
                .widthIn(max = 560.dp)
                .fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(modifier = Modifier.weight(1f), contentAlignment = Alignment.Center) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(66.dp)
                        .clip(RoundedCornerShape(33.dp))
                        .background(GlassPillFillBrush)
                        .border(1.dp, GlassBorderBrush, RoundedCornerShape(33.dp))
                        .padding(horizontal = 6.dp, vertical = 5.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    BottomPillItem(
                        label = "Home",
                        icon = Icons.Default.Home,
                        iconTint = if (selectedTab == BottomNavTab.HOME) Color.White else Color(0xFF94A3B8),
                        selected = selectedTab == BottomNavTab.HOME && centerCloseAction == null,
                        testTag = "nav_home_button",
                        modifier = Modifier.weight(1f),
                        onClick = { onSelectTab(BottomNavTab.HOME) }
                    )
                    BottomPillItem(
                        label = "Projects",
                        icon = Icons.Default.Folder,
                        iconTint = if (selectedTab == BottomNavTab.PROJECTS) Color.White else MintGreen,
                        selected = selectedTab == BottomNavTab.PROJECTS && centerCloseAction == null,
                        testTag = "nav_projects_button",
                        modifier = Modifier.weight(1f),
                        onClick = { onSelectTab(BottomNavTab.PROJECTS) }
                    )
                    BottomPillItem(
                        label = "Explore",
                        icon = Icons.Default.Explore,
                        iconTint = if (selectedTab == BottomNavTab.EXPLORE) Color.White else LavenderAxis,
                        selected = selectedTab == BottomNavTab.EXPLORE && centerCloseAction == null,
                        testTag = "nav_explore_button",
                        modifier = Modifier.weight(1f),
                        onClick = { onSelectTab(BottomNavTab.EXPLORE) }
                    )
                }

                // Floating center frosted X close circle when New Project Sheet is open (matching Reference New Image 1)
                if (centerCloseAction != null) {
                    Box(
                        modifier = Modifier
                            .size(54.dp)
                            .clip(CircleShape)
                            .background(Color(0xEE181C26))
                            .border(1.dp, GlassBorderBrush, CircleShape)
                            .clickable(onClick = centerCloseAction)
                            .testTag("bottom_bar_close_modal"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.width(12.dp))

            Box(
                modifier = Modifier
                    .size(66.dp)
                    .clip(CircleShape)
                    .background(if (selectedTab == BottomNavTab.SETTINGS) GlassSelectedCapsuleBrush else GlassPillFillBrush)
                    .border(1.dp, GlassBorderBrush, CircleShape)
                    .clickable { onSelectTab(BottomNavTab.SETTINGS) }
                    .testTag("nav_settings_button"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Default.Settings,
                    contentDescription = "Settings",
                    tint = if (selectedTab == BottomNavTab.SETTINGS) Color.White else Color(0xFF7B93B8),
                    modifier = Modifier.size(27.dp)
                )
            }
        }
    }
}

@Composable
private fun BottomPillItem(
    label: String,
    icon: ImageVector,
    iconTint: Color,
    selected: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Column(
        modifier = modifier
            .height(54.dp)
            .clip(RoundedCornerShape(27.dp))
            .then(
                if (selected) {
                    Modifier
                        .background(GlassSelectedCapsuleBrush)
                        .border(0.8.dp, Color(0x40FFFFFF), RoundedCornerShape(27.dp))
                } else Modifier
            )
            .clickable(onClick = onClick)
            .testTag(testTag),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = iconTint,
            modifier = Modifier.size(21.dp)
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = if (selected) Color.White else TextSecondary,
            fontSize = 11.sp,
            fontWeight = if (selected) FontWeight.SemiBold else FontWeight.Medium
        )
    }
}

@Composable
fun RenameProjectDialog(
    currentName: String,
    onDismiss: () -> Unit,
    onConfirm: (String) -> Unit
) {
    var name by remember { mutableStateOf(currentName) }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = EditorCardBg,
        title = { Text("Rename Project", color = TextPrimary, fontWeight = FontWeight.Bold) },
        text = {
            OutlinedTextField(
                value = name,
                onValueChange = { name = it },
                singleLine = true,
                colors = OutlinedTextFieldDefaults.colors(
                    focusedTextColor = TextPrimary,
                    unfocusedTextColor = TextPrimary,
                    focusedBorderColor = ElectricBlue,
                    unfocusedBorderColor = EditorBorderSubtle
                ),
                modifier = Modifier.fillMaxWidth()
            )
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(name) },
                colors = ButtonDefaults.buttonColors(containerColor = ElectricBlue)
            ) {
                Text("Save", color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel", color = TextSecondary)
            }
        }
    )
}
