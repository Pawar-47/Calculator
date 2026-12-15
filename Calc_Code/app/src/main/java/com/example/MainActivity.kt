package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.components.AgeMasterBottomBar
import com.example.ui.components.BottomTab
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.PeopleScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.ToolDetailScreen
import com.example.ui.screens.ToolsScreen
import com.example.ui.theme.AgeMasterTheme
import com.example.ui.viewmodel.AgeMasterViewModel
import java.util.Date

private const val ROUTE_HOME = "home"
private const val ROUTE_TOOLS = "tools"
private const val ROUTE_PEOPLE = "people"
private const val ROUTE_SETTINGS = "settings"
private const val ROUTE_TOOL_DETAIL = "tool_detail"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            AgeMasterApp()
        }
    }
}

@Composable
private fun AgeMasterApp(viewModel: AgeMasterViewModel = viewModel()) {
    val darkMode by viewModel.darkMode.collectAsStateWithLifecycle()
    val accentTheme by viewModel.accentTheme.collectAsStateWithLifecycle()
    val timeFormat24 by viewModel.timeFormat24.collectAsStateWithLifecycle()
    val notificationsEnabled by viewModel.notificationsEnabled.collectAsStateWithLifecycle()
    val reminderHour by viewModel.reminderHour.collectAsStateWithLifecycle()
    val reminderMinute by viewModel.reminderMinute.collectAsStateWithLifecycle()

    val dob by viewModel.dob.collectAsStateWithLifecycle()
    val referenceDate by viewModel.referenceDate.collectAsStateWithLifecycle()
    val ageResult by viewModel.ageResult.collectAsStateWithLifecycle()
    val profiles by viewModel.profiles.collectAsStateWithLifecycle()

    AgeMasterTheme(darkTheme = darkMode, accentTheme = accentTheme) {
        val navController = rememberNavController()
        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route
        val tabs = listOf(
            BottomTab(ROUTE_HOME, "Home", Icons.Default.Home),
            BottomTab(ROUTE_TOOLS, "Tools", Icons.Default.Calculate),
            BottomTab(ROUTE_PEOPLE, "People", Icons.Default.Group),
            BottomTab(ROUTE_SETTINGS, "Settings", Icons.Default.Settings),
        )

        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            bottomBar = {
                if (tabs.any { it.route == currentRoute }) {
                    AgeMasterBottomBar(
                        tabs = tabs,
                        currentRoute = currentRoute,
                        onSelect = { route ->
                            when {
                                route == currentRoute -> Unit
                                // Home is the first screen: come back to it rather than stacking a
                                // second copy, which is what left the tab unresponsive.
                                route == ROUTE_HOME -> {
                                    val returned = navController.popBackStack(ROUTE_HOME, inclusive = false)
                                    if (!returned) {
                                        navController.navigate(ROUTE_HOME) {
                                            popUpTo(navController.graph.id) { inclusive = true }
                                            launchSingleTop = true
                                        }
                                    }
                                }
                                else -> navController.navigate(route) {
                                    popUpTo(ROUTE_HOME) { saveState = true }
                                    launchSingleTop = true
                                    restoreState = true
                                }
                            }
                        },
                    )
                }
            },
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = ROUTE_HOME,
                modifier = Modifier.padding(innerPadding),
            ) {
                composable(ROUTE_HOME) {
                    HomeScreen(
                        dob = dob,
                        referenceDate = referenceDate,
                        ageResult = ageResult,
                        profiles = profiles,
                        onDobChanged = { viewModel.setDob(it) },
                        onReferenceDateChanged = { viewModel.setReferenceDate(it) },
                        onNavigateToTool = { toolId ->
                            navController.navigate("$ROUTE_TOOL_DETAIL/$toolId")
                        },
                        onSelectProfile = { profile ->
                            viewModel.setDob(Date(profile.dateOfBirthMillis))
                        },
                        onOpenTools = { navController.navigate(ROUTE_TOOLS) },
                    )
                }
                composable(ROUTE_TOOLS) {
                    ToolsScreen(
                        onSelectTool = { toolId ->
                            navController.navigate("$ROUTE_TOOL_DETAIL/$toolId")
                        },
                    )
                }
                composable(ROUTE_PEOPLE) {
                    PeopleScreen(
                        profiles = profiles,
                        onAddProfile = { viewModel.addProfile(it) },
                        onUpdateProfile = { viewModel.updateProfile(it) },
                        onAddProfiles = { viewModel.addProfiles(it) },
                        onDeleteProfile = { viewModel.deleteProfile(it) },
                        onSelectProfile = { profile ->
                            viewModel.setDob(Date(profile.dateOfBirthMillis))
                            val returned = navController.popBackStack(ROUTE_HOME, inclusive = false)
                            if (!returned) {
                                navController.navigate(ROUTE_HOME) {
                                    popUpTo(navController.graph.id) { inclusive = true }
                                    launchSingleTop = true
                                }
                            }
                        },
                        defaultReminderHour = reminderHour,
                        defaultReminderMinute = reminderMinute,
                    )
                }
                composable(ROUTE_SETTINGS) {
                    SettingsScreen(
                        darkMode = darkMode,
                        accentTheme = accentTheme,
                        timeFormat24 = timeFormat24,
                        notificationsEnabled = notificationsEnabled,
                        reminderHour = reminderHour,
                        reminderMinute = reminderMinute,
                        onDarkModeChanged = { viewModel.setDarkMode(it) },
                        onAccentThemeChanged = { viewModel.setAccentTheme(it) },
                        onTimeFormatChanged = { viewModel.setTimeFormat24(it) },
                        onNotificationsChanged = { viewModel.setNotificationsEnabled(it) },
                        onReminderTimeChanged = { hour, minute -> viewModel.setReminderTime(hour, minute) },
                    )
                }
                composable(
                    route = "$ROUTE_TOOL_DETAIL/{toolId}",
                    arguments = listOf(navArgument("toolId") { type = NavType.StringType }),
                ) { entry ->
                    ToolDetailScreen(
                        toolId = entry.arguments?.getString("toolId") ?: "date_diff",
                        activeDob = dob,
                        onBack = { navController.popBackStack() },
                    )
                }
            }
        }
    }
}
