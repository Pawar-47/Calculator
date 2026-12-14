package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PeopleScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ToolDetailScreen
import com.example.ui.screens.ToolsScreen
import com.example.ui.theme.AgeMasterTheme
import com.example.ui.viewmodel.AgeMasterViewModel
import java.util.Date

sealed class Screen(val route: String, val title: String, val icon: ImageVector) {
    object Home : Screen("home", "Home", Icons.Default.Cake)
    object Tools : Screen("tools", "Tools", Icons.Default.Calculate)
    object People : Screen("people", "People", Icons.Default.Group)
    object Settings : Screen("settings", "Settings", Icons.Default.Settings)
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: AgeMasterViewModel = viewModel()
            val darkMode by viewModel.darkMode.collectAsStateWithLifecycle()
            val accentTheme by viewModel.accentTheme.collectAsStateWithLifecycle()
            val timeFormat24 by viewModel.timeFormat24.collectAsStateWithLifecycle()

            val dob by viewModel.dob.collectAsStateWithLifecycle()
            val referenceDate by viewModel.referenceDate.collectAsStateWithLifecycle()
            val ageResult by viewModel.ageResult.collectAsStateWithLifecycle()
            val profiles by viewModel.profiles.collectAsStateWithLifecycle()

            val navController = rememberNavController()
            val navBackStackEntry by navController.currentBackStackEntryAsState()
            val currentRoute = navBackStackEntry?.destination?.route

            val items = listOf(Screen.Home, Screen.Tools, Screen.People, Screen.Settings)

            AgeMasterTheme(darkTheme = darkMode, accentTheme = accentTheme) {
                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    bottomBar = {
                        if (currentRoute == Screen.Home.route || currentRoute == Screen.Tools.route || currentRoute == Screen.People.route || currentRoute == Screen.Settings.route) {
                            NavigationBar {
                                items.forEach { screen ->
                                    NavigationBarItem(
                                        icon = { Icon(screen.icon, contentDescription = screen.title) },
                                        label = { Text(screen.title) },
                                        selected = currentRoute == screen.route,
                                        onClick = {
                                            navController.navigate(screen.route) {
                                                popUpTo(navController.graph.findStartDestination().id) {
                                                    saveState = true
                                                }
                                                launchSingleTop = true
                                                restoreState = true
                                            }
                                        }
                                    )
                                }
                            }
                        }
                    }
                ) { innerPadding ->
                    NavHost(
                        navController = navController,
                        startDestination = Screen.Home.route,
                        modifier = Modifier.padding(innerPadding)
                    ) {
                        composable(Screen.Home.route) {
                            HomeScreen(
                                dob = dob,
                                referenceDate = referenceDate,
                                ageResult = ageResult,
                                profiles = profiles,
                                onDobChanged = { viewModel.setDob(it) },
                                onReferenceDateChanged = { viewModel.setReferenceDate(it) },
                                onNavigateToTool = { toolId ->
                                    navController.navigate("tool_detail/$toolId")
                                },
                                onSelectProfile = { profile ->
                                    viewModel.setDob(Date(profile.dateOfBirthMillis))
                                }
                            )
                        }
                        composable(Screen.Tools.route) {
                            ToolsScreen(
                                onSelectTool = { toolId ->
                                    navController.navigate("tool_detail/$toolId")
                                }
                            )
                        }
                        composable(Screen.People.route) {
                            PeopleScreen(
                                profiles = profiles,
                                onAddProfile = { viewModel.addProfile(it) },
                                onDeleteProfile = { viewModel.deleteProfile(it) },
                                onSelectProfile = { profile ->
                                    viewModel.setDob(Date(profile.dateOfBirthMillis))
                                    navController.navigate(Screen.Home.route)
                                }
                            )
                        }
                        composable(Screen.Settings.route) {
                            SettingsScreen(
                                darkMode = darkMode,
                                accentTheme = accentTheme,
                                timeFormat24 = timeFormat24,
                                onDarkModeChanged = { viewModel.setDarkMode(it) },
                                onAccentThemeChanged = { viewModel.setAccentTheme(it) },
                                onTimeFormatChanged = { viewModel.setTimeFormat24(it) }
                            )
                        }
                        composable(
                            route = "tool_detail/{toolId}",
                            arguments = listOf(navArgument("toolId") { type = NavType.StringType })
                        ) { backStackEntry ->
                            val toolId = backStackEntry.arguments?.getString("toolId") ?: "date_diff"
                            ToolDetailScreen(
                                toolId = toolId,
                                activeDob = dob,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
            }
        }
    }
}
