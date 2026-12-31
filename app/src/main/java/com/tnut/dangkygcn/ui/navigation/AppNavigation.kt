package com.tnut.dangkygcn.ui.navigation

import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Assignment
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.tnut.dangkygcn.ui.screens.AuthorScreen
import com.tnut.dangkygcn.ui.screens.HomeScreen
import com.tnut.dangkygcn.ui.screens.RegisterScreen
import com.tnut.dangkygcn.ui.theme.TnutPrimary
import com.tnut.dangkygcn.ui.theme.TnutPrimaryContainer
import com.tnut.dangkygcn.ui.theme.TnutSurface
import com.tnut.dangkygcn.viewmodel.GcnViewModel

sealed class Screen(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    data object Home : Screen(
        route = "home",
        label = "Trang chủ",
        icon = Icons.Rounded.Home
    )

    data object Register : Screen(
        route = "register",
        label = "Đăng ký",
        icon = Icons.Rounded.Assignment
    )

    data object Author : Screen(
        route = "author",
        label = "Tác giả",
        icon = Icons.Rounded.Person
    )
}

private val bottomDestinations = listOf(
    Screen.Home,
    Screen.Register,
    Screen.Author
)

@Composable
fun AppNavigation(
    viewModel: GcnViewModel = viewModel()
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: Screen.Home.route

    fun navigateSingleTop(route: String) {
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    Scaffold(
        bottomBar = {
            NavigationBar(
                containerColor = TnutSurface,
                tonalElevation = 2.dp
            ) {
                bottomDestinations.forEach { destination ->
                    val selected = currentRoute == destination.route
                    NavigationBarItem(
                        selected = selected,
                        onClick = { navigateSingleTop(destination.route) },
                        icon = {
                            Icon(
                                imageVector = destination.icon,
                                contentDescription = destination.label
                            )
                        },
                        label = { Text(text = destination.label) },
                        colors = NavigationBarItemDefaults.colors(
                            selectedIconColor = TnutPrimary,
                            selectedTextColor = TnutPrimary,
                            indicatorColor = TnutPrimaryContainer
                        )
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = Screen.Home.route,
            modifier = Modifier.padding(innerPadding),
            enterTransition = { fadeIn() },
            exitTransition = { fadeOut() }
        ) {
            composable(Screen.Home.route) {
                HomeScreen(
                    isSimulationMode = uiState.isSimulationMode,
                    webhookUrl = uiState.webhookUrl,
                    recentCount = uiState.history.size,
                    onOpenRegister = { navigateSingleTop(Screen.Register.route) },
                    onOpenAuthor = { navigateSingleTop(Screen.Author.route) }
                )
            }

            composable(Screen.Author.route) {
                AuthorScreen(
                    onBackHome = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                inclusive = false
                            }
                            launchSingleTop = true
                        }
                    }
                )
            }

            composable(Screen.Register.route) {
                RegisterScreen(
                    uiState = uiState,
                    onBack = {
                        navController.navigate(Screen.Home.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                inclusive = false
                            }
                            launchSingleTop = true
                        }
                    },
                    onMssvChange = viewModel::onMssvChange,
                    onHoTenChange = viewModel::onHoTenChange,
                    onLoaiGcnChange = viewModel::onLoaiGcnChange,
                    onEmailChange = viewModel::onEmailChange,
                    onWebhookUrlChange = viewModel::onWebhookUrlChange,
                    onSimulationModeChange = viewModel::onSimulationModeChange,
                    onFillSample = viewModel::fillSampleStudent,
                    onSubmit = viewModel::submitRegistration,
                    onSelectHistory = viewModel::selectHistoryItem,
                    onClearHistory = viewModel::clearHistory
                )
            }
        }
    }
}
