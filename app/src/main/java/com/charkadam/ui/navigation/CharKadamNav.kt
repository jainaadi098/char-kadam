package com.charkadam.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.charkadam.ui.screens.CalendarScreen
import com.charkadam.ui.screens.DashboardScreen
import com.charkadam.ui.screens.FirstLaunchScreen
import com.charkadam.ui.screens.ManageScreen
import com.charkadam.ui.screens.SplashScreen
import com.charkadam.viewmodel.StudyViewModel

enum class CharKadamDestination(
    val route: String,
    val label: String,
    val icon: ImageVector
) {
    Dashboard("dashboard", "Dashboard", Icons.Rounded.Dashboard),
    Calendar("calendar", "Calendar", Icons.Rounded.CalendarMonth),
    Manage("manage", "Manage", Icons.Rounded.Tune)
}

@Composable
fun CharKadamApp(
    viewModel: StudyViewModel
) {
    val hasCompletedSplash by viewModel.hasCompletedSplash.collectAsStateWithLifecycle()
    val hasDomains by viewModel.hasDomains.collectAsStateWithLifecycle()
    val isSetupBypassed by viewModel.isSetupBypassed.collectAsStateWithLifecycle()
    val isLoadingTemplate by viewModel.isLoadingTemplate.collectAsStateWithLifecycle()

    when {
        !hasCompletedSplash -> {
            SplashScreen(onFinished = viewModel::completeSplash)
            return
        }

        hasDomains == null -> {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF070B14)),
                contentAlignment = Alignment.Center
            ) {
                CircularProgressIndicator(color = Color(0xFF06B6D4))
            }
            return
        }

        hasDomains == false && !isSetupBypassed -> {
            FirstLaunchScreen(
                isLoadingTemplate = isLoadingTemplate,
                onStartFresh = viewModel::startFresh,
                onLoadStarterTemplate = viewModel::loadStarterTemplate
            )
            return
        }
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = backStackEntry?.destination

    val domainProgress by viewModel.domainProgress.collectAsStateWithLifecycle()
    val domains by viewModel.domains.collectAsStateWithLifecycle()
    val tasksByDomain by viewModel.tasksByDomain.collectAsStateWithLifecycle()
    val todayCompletedCount by viewModel.todayCompletedCount.collectAsStateWithLifecycle()
    val selectedYearMonth by viewModel.selectedYearMonth.collectAsStateWithLifecycle()
    val calendarTaskCounts by viewModel.calendarTaskCounts.collectAsStateWithLifecycle()
    val calendarIntensityMap by viewModel.calendarIntensityMap.collectAsStateWithLifecycle()
    val selectedDate by viewModel.selectedDate.collectAsStateWithLifecycle()
    val completedTasksForSelectedDate by viewModel.completedTasksForSelectedDate.collectAsStateWithLifecycle()

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background,
        bottomBar = {
            NavigationBar(
                containerColor = MaterialTheme.colorScheme.surface
            ) {
                CharKadamDestination.entries.forEach { destination ->
                    val isSelected = currentDestination?.hierarchy?.any {
                        it.route == destination.route
                    } == true

                    NavigationBarItem(
                        selected = isSelected,
                        onClick = {
                            navController.navigate(destination.route) {
                                popUpTo(navController.graph.findStartDestination().id) {
                                    saveState = true
                                }
                                launchSingleTop = true
                                restoreState = true
                            }
                        },
                        icon = {
                            Icon(
                                imageVector = destination.icon,
                                contentDescription = destination.label
                            )
                        },
                        label = { Text(text = destination.label) }
                    )
                }
            }
        }
    ) { innerPadding ->
        NavHost(
            navController = navController,
            startDestination = CharKadamDestination.Dashboard.route,
            modifier = Modifier.padding(innerPadding)
        ) {
            composable(CharKadamDestination.Dashboard.route) {
                DashboardScreen(
                    domainProgress = domainProgress,
                    tasksByDomain = tasksByDomain,
                    todayCompletedCount = todayCompletedCount,
                    onToggleTask = { task -> viewModel.toggleTaskCompletion(task) },
                    onNavigateToManage = {
                        navController.navigate(CharKadamDestination.Manage.route) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                )
            }

            composable(CharKadamDestination.Calendar.route) {
                CalendarScreen(
                    selectedYearMonth = selectedYearMonth,
                    calendarTaskCounts = calendarTaskCounts,
                    calendarIntensityMap = calendarIntensityMap,
                    selectedDate = selectedDate,
                    completedTasksForSelectedDate = completedTasksForSelectedDate,
                    onPreviousMonth = viewModel::previousMonth,
                    onNextMonth = viewModel::nextMonth,
                    onDateSelected = viewModel::selectDate,
                    onDismissDateSheet = viewModel::clearSelectedDate
                )
            }

            composable(CharKadamDestination.Manage.route) {
                ManageScreen(
                    domains = domains,
                    domainProgress = domainProgress,
                    tasksByDomain = tasksByDomain,
                    onAddDomain = viewModel::addDomain,
                    onUpdateDomain = { id, name, colorHex ->
                        viewModel.updateDomain(id, name, colorHex)
                    },
                    onDeleteDomain = viewModel::deleteDomain,
                    onAddTask = viewModel::addTask,
                    onAddTasksBulk = viewModel::addTasksBulk,
                    onUpdateTask = viewModel::updateTask,
                    onDeleteTask = viewModel::deleteTask,
                    onToggleTask = viewModel::toggleTaskCompletion
                )
            }
        }
    }
}
