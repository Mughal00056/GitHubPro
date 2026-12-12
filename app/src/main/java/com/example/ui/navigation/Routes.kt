package com.example.ui.navigation

import kotlinx.serialization.Serializable

@Serializable
data object OnboardingRoute

@Serializable
data object HomeRoute

@Serializable
data object ProjectsRoute

@Serializable
data object ExploreRoute

@Serializable
data object SettingsRoute

@Serializable
data object SelectMediaRoute

@Serializable
data object ReviewTrimRoute

@Serializable
data class EditorRoute(val projectId: String)
