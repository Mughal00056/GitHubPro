package com.example.ui.home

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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.PlayCircle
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.models.BuiltInCatalog
import com.example.ui.components.AfterMotionBottomBar
import com.example.ui.components.BottomNavTab
import com.example.ui.theme.CyanAccent
import com.example.ui.theme.EditorCardBg
import com.example.ui.theme.ElectricBlue
import com.example.ui.theme.ElectricBlueBright
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.SpaceGroteskFontFamily
import com.example.ui.theme.TextSecondary

@Composable
fun ExploreScreen(
    initialTab: Int,
    viewModel: HomeViewModel,
    onOpenProject: (String) -> Unit,
    onNavigateHome: () -> Unit,
    onNavigateProjects: () -> Unit,
    onNavigateSettings: () -> Unit
) {
    var selectedTab by remember(initialTab) { mutableIntStateOf(initialTab.coerceIn(0, 1)) }
    var expandedTutorialId by remember { mutableStateOf<String?>(null) }

    Box(modifier = Modifier.fillMaxSize()) {
        Image(
            painter = painterResource(id = R.drawable.img_home_wave_bg_1797067619642),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            modifier = Modifier.fillMaxSize()
        )
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Brush.verticalGradient(listOf(Color(0xAA040814), Color(0xEE040710))))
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
                    .padding(horizontal = 20.dp)
            ) {
                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Explore Studio",
                        fontFamily = SpaceGroteskFontFamily,
                        fontSize = 24.sp,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                    IconButton(
                        onClick = onNavigateSettings,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                            .background(Color(0x88141B29))
                            .border(1.dp, Color(0x33FFFFFF), CircleShape)
                    ) {
                        Icon(Icons.Default.Settings, contentDescription = "Settings", tint = Color.White, modifier = Modifier.size(20.dp))
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                // Segmented Switch: Templates | Tutorials
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(42.dp)
                        .clip(RoundedCornerShape(14.dp))
                        .background(Color(0xAA111624))
                        .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(14.dp))
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf("Templates", "Tutorials").forEachIndexed { idx, label ->
                        val act = selectedTab == idx
                        Box(
                            modifier = Modifier
                                .weight(1f)
                                .fillMaxSize()
                                .clip(RoundedCornerShape(10.dp))
                                .background(if (act) ElectricBlue else Color.Transparent)
                                .clickable { selectedTab = idx }
                                .testTag("explore_tab_$label"),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                color = if (act) Color.White else TextSecondary,
                                fontSize = 13.5.sp,
                                fontWeight = FontWeight.Bold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(16.dp))

                if (selectedTab == 0) {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 16.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(BuiltInCatalog.templates, key = { it.id }) { tpl ->
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(Color(0xCC111624))
                                    .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(18.dp))
                                    .clickable { viewModel.createFromTemplate(tpl, onOpenProject) }
                                    .padding(16.dp)
                                    .testTag("template_card_${tpl.id}")
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(14.dp)
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(Color(tpl.accentHex).copy(alpha = 0.22f))
                                            .border(1.dp, Color(tpl.accentHex), RoundedCornerShape(14.dp)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(Icons.Default.AutoAwesome, contentDescription = null, tint = Color(tpl.accentHex))
                                    }
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(tpl.title, color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                        Spacer(modifier = Modifier.height(3.dp))
                                        Text(tpl.subtitle, color = TextSecondary, fontSize = 12.sp)
                                        Spacer(modifier = Modifier.height(6.dp))
                                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                            Text("${tpl.width}×${tpl.height}", color = CyanAccent, fontSize = 11.sp, fontFamily = JetBrainsMonoFontFamily)
                                            Text("· ${tpl.durationLabel}", color = TextSecondary, fontSize = 11.sp, fontFamily = JetBrainsMonoFontFamily)
                                        }
                                    }
                                    Box(
                                        modifier = Modifier
                                            .clip(RoundedCornerShape(10.dp))
                                            .background(ElectricBlue)
                                            .padding(horizontal = 12.dp, vertical = 8.dp)
                                    ) {
                                        Text("Use", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    LazyColumn(
                        verticalArrangement = Arrangement.spacedBy(12.dp),
                        contentPadding = PaddingValues(bottom = 16.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        items(BuiltInCatalog.tutorials, key = { it.id }) { tut ->
                            val isExpanded = expandedTutorialId == tut.id
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(EditorCardBg.copy(alpha = 0.9f))
                                    .border(1.dp, Color(0x33FFFFFF), RoundedCornerShape(18.dp))
                                    .clickable { expandedTutorialId = if (isExpanded) null else tut.id }
                                    .padding(16.dp)
                            ) {
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Box(
                                        modifier = Modifier
                                            .size(44.dp)
                                            .clip(CircleShape)
                                            .background(Color(0xFF172546)),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = if (isExpanded) Icons.Default.PlayArrow else Icons.Outlined.PlayCircle,
                                            contentDescription = null,
                                            tint = ElectricBlueBright
                                        )
                                    }
                                    Spacer(modifier = Modifier.width(12.dp))
                                    Column(modifier = Modifier.weight(1f)) {
                                        Text(tut.title, color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                                        Text("${tut.difficulty} · ${tut.durationLabel}", color = CyanAccent, fontSize = 11.5.sp)
                                    }
                                }
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(tut.summary, color = TextSecondary, fontSize = 12.5.sp)
                                if (isExpanded) {
                                    Spacer(modifier = Modifier.height(10.dp))
                                    tut.steps.forEachIndexed { i, step ->
                                        Text(
                                            text = "${i + 1}. $step",
                                            color = Color(0xFFE2E8F0),
                                            fontSize = 12.sp,
                                            modifier = Modifier.padding(vertical = 3.dp)
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }

            AfterMotionBottomBar(
                selectedTab = BottomNavTab.EXPLORE,
                onSelectTab = { tab ->
                    when (tab) {
                        BottomNavTab.HOME -> onNavigateHome()
                        BottomNavTab.PROJECTS -> onNavigateProjects()
                        BottomNavTab.EXPLORE -> Unit
                        BottomNavTab.SETTINGS -> onNavigateSettings()
                    }
                }
            )
        }
    }
}
