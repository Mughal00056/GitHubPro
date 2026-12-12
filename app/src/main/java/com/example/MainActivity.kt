package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.annotation.OptIn
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.media3.common.util.UnstableApi
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.example.data.preferences.AppSettings
import com.example.ui.editor.EditorScreen
import com.example.ui.editor.EditorViewModel
import com.example.ui.home.ExploreScreen
import com.example.ui.home.HomeScreen
import com.example.ui.home.HomeViewModel
import com.example.ui.home.ProjectsScreen
import com.example.ui.importflow.ReviewAndTrimScreen
import com.example.ui.importflow.SelectMediaScreen
import com.example.ui.navigation.EditorRoute
import com.example.ui.navigation.ExploreRoute
import com.example.ui.navigation.HomeRoute
import com.example.ui.navigation.OnboardingRoute
import com.example.ui.navigation.ProjectsRoute
import com.example.ui.navigation.ReviewTrimRoute
import com.example.ui.navigation.SelectMediaRoute
import com.example.ui.navigation.SettingsRoute
import com.example.ui.onboarding.OnboardingScreen
import com.example.ui.settings.SettingsScreen
import com.example.ui.theme.AfterMotionTheme
import com.example.ui.theme.EditorVoidBlack
import kotlinx.coroutines.flow.first

class MainActivity : ComponentActivity() {
    @OptIn(UnstableApi::class)
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT),
            navigationBarStyle = SystemBarStyle.dark(android.graphics.Color.TRANSPARENT)
        )
        val container = (application as AfterMotionApp).container

        setContent {
            val initialResolvedSettings by produceState<AppSettings?>(initialValue = null) {
                value = container.preferencesRepository.settingsFlow.first()
            }
            val settings by container.preferencesRepository.settingsFlow
                .collectAsStateWithLifecycle(initialValue = initialResolvedSettings ?: AppSettings())

            AfterMotionTheme(darkTheme = settings.darkTheme) {
                val resolved = initialResolvedSettings
                if (resolved == null) {
                    Box(
                        modifier = androidx.compose.ui.Modifier
                            .fillMaxSize()
                            .background(EditorVoidBlack)
                    )
                    return@AfterMotionTheme
                }

                val navController = rememberNavController()
                var exploreInitialTab by remember { mutableIntStateOf(0) }

                val homeViewModel: HomeViewModel = viewModel(
                    factory = HomeViewModel.Factory(
                        projectRepository = container.projectRepository,
                        preferencesRepository = container.preferencesRepository,
                        mediaProbeAndCache = container.mediaProbeAndCache
                    )
                )

                val startDest: Any = if (resolved.onboardingCompleted) HomeRoute else OnboardingRoute

                NavHost(
                    navController = navController,
                    startDestination = startDest
                ) {
                    composable<OnboardingRoute> {
                        OnboardingScreen(
                            initialTimelineLocked = settings.defaultTimelineLocked,
                            initialViewMode = settings.timelineViewMode,
                            onFinish = { locked, viewMode ->
                                homeViewModel.completeOnboarding(locked, viewMode)
                                navController.navigate(HomeRoute) {
                                    popUpTo<OnboardingRoute> { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        )
                    }

                    composable<HomeRoute> {
                        HomeScreen(
                            viewModel = homeViewModel,
                            onOpenProject = { id -> navController.navigate(EditorRoute(id)) },
                            onNavigateProjects = { navController.navigate(ProjectsRoute) },
                            onNavigateExplore = { tabIdx ->
                                exploreInitialTab = tabIdx
                                navController.navigate(ExploreRoute)
                            },
                            onNavigateSelectMedia = { navController.navigate(SelectMediaRoute) },
                            onNavigateReviewTrim = { navController.navigate(ReviewTrimRoute) },
                            onOpenOnboarding = { navController.navigate(OnboardingRoute) }
                        )
                    }

                    composable<ProjectsRoute> {
                        ProjectsScreen(
                            viewModel = homeViewModel,
                            onOpenProject = { id -> navController.navigate(EditorRoute(id)) },
                            onNavigateHome = {
                                navController.navigate(HomeRoute) {
                                    popUpTo<HomeRoute> { inclusive = true }
                                }
                            },
                            onNavigateExplore = { tabIdx ->
                                exploreInitialTab = tabIdx
                                navController.navigate(ExploreRoute)
                            },
                            onNavigateSelectMedia = { navController.navigate(SelectMediaRoute) }
                        )
                    }

                    composable<SelectMediaRoute> {
                        SelectMediaScreen(
                            viewModel = homeViewModel,
                            onBack = { navController.popBackStack() },
                            onClose = { navController.popBackStack() },
                            onSkipCreateProject = { id ->
                                navController.popBackStack()
                                navController.navigate(EditorRoute(id))
                            },
                            onNextReview = { navController.navigate(ReviewTrimRoute) }
                        )
                    }

                    composable<ReviewTrimRoute> {
                        ReviewAndTrimScreen(
                            viewModel = homeViewModel,
                            onBack = { navController.popBackStack() },
                            onClose = {
                                navController.popBackStack(HomeRoute, inclusive = false)
                            },
                            onImportComplete = { id ->
                                navController.popBackStack(HomeRoute, inclusive = false)
                                navController.navigate(EditorRoute(id))
                            }
                        )
                    }

                    composable<ExploreRoute> {
                        ExploreScreen(
                            initialTab = exploreInitialTab,
                            viewModel = homeViewModel,
                            onOpenProject = { id -> navController.navigate(EditorRoute(id)) },
                            onNavigateHome = {
                                navController.navigate(HomeRoute) {
                                    popUpTo<HomeRoute> { inclusive = true }
                                }
                            },
                            onNavigateProjects = { navController.navigate(ProjectsRoute) },
                            onNavigateSettings = { navController.navigate(SettingsRoute) }
                        )
                    }

                    composable<SettingsRoute> {
                        SettingsScreen(
                            viewModel = homeViewModel,
                            onNavigateBack = { navController.popBackStack() },
                            onOpenTutorials = {
                                exploreInitialTab = 1
                                navController.navigate(ExploreRoute)
                            },
                            onOpenOnboarding = {
                                navController.navigate(OnboardingRoute)
                            }
                        )
                    }

                    composable<EditorRoute> { backStackEntry ->
                        val route = backStackEntry.toRoute<EditorRoute>()
                        val editorViewModel: EditorViewModel = viewModel(
                            key = "editor_${route.projectId}",
                            factory = EditorViewModel.Factory(
                                projectId = route.projectId,
                                projectRepository = container.projectRepository,
                                preferencesRepository = container.preferencesRepository,
                                mediaProbeAndCache = container.mediaProbeAndCache,
                                audioToolsEngine = container.audioToolsEngine,
                                exportEngine = container.exportEngine
                            )
                        )
                        EditorScreen(
                            viewModel = editorViewModel,
                            onNavigateBack = { navController.popBackStack() },
                            onNavigateAppSettings = { navController.navigate(SettingsRoute) }
                        )
                    }
                }
            }
        }
    }
}
