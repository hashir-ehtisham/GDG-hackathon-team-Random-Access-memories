package com.example.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.unit.LayoutDirection
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.example.ui.screens.*
import com.example.ui.theme.SafeerEMohallaTheme
import com.example.ui.viewmodel.CitizenViewModel
import com.example.ui.viewmodel.GovernmentViewModel
import com.example.ui.viewmodel.MainViewModel

object Routes {
    const val ENTRY = "entry"
    const val CITIZEN_SETUP = "citizen_setup"
    const val CITIZEN_HOME = "citizen_home"
    const val GOVERNMENT_DASHBOARD = "government_dashboard"
    const val SETTINGS = "settings"
}

@Composable
fun AppNavigation(
    mainViewModel: MainViewModel = viewModel(),
    citizenViewModel: CitizenViewModel = viewModel(),
    governmentViewModel: GovernmentViewModel = viewModel()
) {
    val navController = rememberNavController()
    val themeMode by mainViewModel.themeMode.collectAsState()
    val language by mainViewModel.language.collectAsState()
    val currentRole by mainViewModel.currentRole.collectAsState()
    val currentUserId by mainViewModel.currentUserId.collectAsState()

    val isUrdu = language == "UR"
    val layoutDirection = if (isUrdu) LayoutDirection.Rtl else LayoutDirection.Ltr

    SafeerEMohallaTheme(themeMode = themeMode) {
        CompositionLocalProvider(LocalLayoutDirection provides layoutDirection) {
            val startDestination = when {
                currentRole == "GOVERNMENT" -> Routes.GOVERNMENT_DASHBOARD
                currentRole == "CITIZEN" && currentUserId.isNotBlank() -> Routes.CITIZEN_HOME
                else -> Routes.ENTRY
            }

            NavHost(
                navController = navController,
                startDestination = startDestination
            ) {
                composable(Routes.ENTRY) {
                    EntryScreen(
                        onCitizenLoginSelected = { userId ->
                            mainViewModel.selectUserSession(userId, "CITIZEN")
                            navController.navigate(Routes.CITIZEN_HOME) {
                                popUpTo(Routes.ENTRY) { inclusive = true }
                            }
                        },
                        onCitizenNewProfileSelected = {
                            navController.navigate(Routes.CITIZEN_SETUP)
                        },
                        onGovernmentLoginSelected = {
                            mainViewModel.selectUserSession("admin_gov", "GOVERNMENT")
                            navController.navigate(Routes.GOVERNMENT_DASHBOARD) {
                                popUpTo(Routes.ENTRY) { inclusive = true }
                            }
                        },
                        isUrdu = isUrdu
                    )
                }

                composable(Routes.CITIZEN_SETUP) {
                    CitizenSetupScreen(
                        citizenViewModel = citizenViewModel,
                        onRegistrationSuccess = {
                            navController.navigate(Routes.CITIZEN_HOME) {
                                popUpTo(Routes.ENTRY) { inclusive = true }
                            }
                        },
                        onBack = {
                            if (!navController.popBackStack()) {
                                navController.navigate(Routes.ENTRY)
                            }
                        },
                        isUrdu = isUrdu
                    )
                }

                composable(Routes.CITIZEN_HOME) {
                    CitizenHomeScreen(
                        citizenViewModel = citizenViewModel,
                        onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                        onToggleUrdu = { mainViewModel.setLanguage(if (isUrdu) "EN" else "UR") },
                        isUrdu = isUrdu
                    )
                }

                composable(Routes.GOVERNMENT_DASHBOARD) {
                    GovernmentDashboardScreen(
                        governmentViewModel = governmentViewModel,
                        onOpenSettings = { navController.navigate(Routes.SETTINGS) },
                        onBack = {
                            if (!navController.popBackStack()) {
                                navController.navigate(Routes.ENTRY)
                            }
                        },
                        isUrdu = isUrdu
                    )
                }

                composable(Routes.SETTINGS) {
                    SettingsScreen(
                        mainViewModel = mainViewModel,
                        onBackToEntry = {
                            navController.navigate(Routes.ENTRY) {
                                popUpTo(0) { inclusive = true }
                            }
                        },
                        onBackToHome = {
                            val dest = if (currentRole == "GOVERNMENT") Routes.GOVERNMENT_DASHBOARD else Routes.CITIZEN_HOME
                            navController.navigate(dest) {
                                popUpTo(Routes.SETTINGS) { inclusive = true }
                            }
                        }
                    )
                }
            }
        }
    }
}
