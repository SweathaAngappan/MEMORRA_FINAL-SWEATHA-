package com.memorra.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.navArgument
import com.memorra.ui.screens.capsule.CapsuleScreen
import com.memorra.ui.screens.detail.DetailScreen
import com.memorra.ui.screens.home.HomeScreen
import com.memorra.ui.screens.map.MapScreen
import com.memorra.ui.screens.profile.ProfileScreen
import com.memorra.ui.screens.record.RecordScreen
import com.memorra.ui.screens.timeline.TimelineScreen
import com.memorra.ui.screens.insights.InsightsScreen

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Record : Screen("record")
    object Timeline : Screen("timeline")
    object Map : Screen("map")
    object Capsule : Screen("capsule")
    object Profile : Screen("profile")
    object Insights : Screen("insights")
    object Detail : Screen("detail/{memoryId}") {
        fun createRoute(memoryId: Long) = "detail/$memoryId"
    }
}

@Composable
fun MeorraNavHost(navController: NavHostController) {
    NavHost(navController = navController, startDestination = Screen.Home.route) {
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToRecord = { navController.navigate(Screen.Record.route) },
                onNavigateToTimeline = { navController.navigate(Screen.Timeline.route) },
                onNavigateToMap = { navController.navigate(Screen.Map.route) },
                onNavigateToCapsule = { navController.navigate(Screen.Capsule.route) },
                onNavigateToProfile = { navController.navigate(Screen.Profile.route) },
                onNavigateToInsights = { navController.navigate(Screen.Insights.route) },
                onMemoryClick = { id -> navController.navigate(Screen.Detail.createRoute(id)) }
            )
        }
        composable(Screen.Record.route) {
            RecordScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Timeline.route) {
            TimelineScreen(
                onBack = { navController.popBackStack() },
                onMemoryClick = { id -> navController.navigate(Screen.Detail.createRoute(id)) }
            )
        }
        composable(Screen.Map.route) {
            MapScreen(
                onBack = { navController.popBackStack() },
                onMemoryClick = { id -> navController.navigate(Screen.Detail.createRoute(id)) }
            )
        }
        composable(Screen.Capsule.route) {
            CapsuleScreen(
                onBack = { navController.popBackStack() },
                onNavigateToDetail = { id -> navController.navigate(Screen.Detail.createRoute(id)) }
            )
        }
        composable(Screen.Profile.route) {
            ProfileScreen(onBack = { navController.popBackStack() })
        }
        composable(Screen.Insights.route) {
            InsightsScreen(
                onBack = { navController.popBackStack() }, 
                onNavigateToRecord = { navController.navigate(Screen.Record.route) },
                onMemoryClick = { id -> navController.navigate(Screen.Detail.createRoute(id)) }
            )
        }
        composable(
            Screen.Detail.route,
            arguments = listOf(navArgument("memoryId") { type = NavType.LongType })
        ) {
            DetailScreen(onBack = { navController.popBackStack() })
        }
    }
}
