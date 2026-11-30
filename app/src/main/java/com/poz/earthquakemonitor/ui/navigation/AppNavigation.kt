package com.poz.earthquakemonitor.ui.navigation

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.List
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.poz.earthquakemonitor.ui.detail.EarthquakeDetailScreen
import com.poz.earthquakemonitor.ui.list.EarthquakeListScreen
import com.poz.earthquakemonitor.ui.saved.SavedScreen
import com.poz.earthquakemonitor.ui.settings.SettingsScreen

private enum class Tab(val route: String, val label: String, val icon: ImageVector) {
    LIST("list", "События", Icons.AutoMirrored.Filled.List),
    SAVED("saved", "Сохранённые", Icons.Filled.Star),
    SETTINGS("settings", "Настройки", Icons.Filled.Settings),
}

private const val DETAIL = "detail/{id}"
private fun detailRoute(id: String) = "detail/$id"

@Composable
fun AppNavigation() {
    val nav = rememberNavController()
    val backStack by nav.currentBackStackEntryAsState()
    val current = backStack?.destination
    val showBar = Tab.entries.any { tab -> current?.hierarchy?.any { it.route == tab.route } == true }

    Scaffold(
        bottomBar = {
            if (showBar) {
                NavigationBar {
                    Tab.entries.forEach { tab ->
                        NavigationBarItem(
                            selected = current?.hierarchy?.any { it.route == tab.route } == true,
                            onClick = {
                                nav.navigate(tab.route) {
                                    popUpTo(nav.graph.findStartDestination().id) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            },
                            icon = { Icon(tab.icon, contentDescription = null) },
                            label = { Text(tab.label) },
                        )
                    }
                }
            }
        },
    ) { padding ->
        // Отступ передаётся только по низу: у каждого экрана свой TopAppBar.
        val bottomOnly = PaddingValues(bottom = padding.calculateBottomPadding())
        NavHost(navController = nav, startDestination = Tab.LIST.route) {
            composable(Tab.LIST.route) {
                EarthquakeListScreen(onOpenDetail = { nav.navigate(detailRoute(it)) }, contentPadding = bottomOnly)
            }
            composable(Tab.SAVED.route) {
                SavedScreen(onOpenDetail = { nav.navigate(detailRoute(it)) }, contentPadding = bottomOnly)
            }
            composable(Tab.SETTINGS.route) {
                SettingsScreen(contentPadding = bottomOnly)
            }
            composable(
                DETAIL,
                arguments = listOf(navArgument("id") { type = NavType.StringType }),
            ) { entry ->
                EarthquakeDetailScreen(
                    id = requireNotNull(entry.arguments?.getString("id")),
                    onBack = { nav.popBackStack() },
                )
            }
        }
    }
}
