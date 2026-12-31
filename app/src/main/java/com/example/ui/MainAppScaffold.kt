package com.example.ui

import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.navigation.AppRoutes
import com.example.ui.navigation.BottomNavDestination
import com.example.ui.screens.CourseDetailScreen
import com.example.ui.screens.CourseFormScreen
import com.example.ui.screens.CoursesScreen
import com.example.ui.screens.GoalsSimulatorScreen
import com.example.ui.screens.OverviewScreen
import com.example.ui.screens.ProfileSettingsScreen
import com.example.ui.screens.SemesterManagementScreen
import com.example.ui.screens.StatisticsScreen

@Composable
fun MainAppScaffold(viewModel: GpaViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val goalsTabIndex by viewModel.goalsTabIndex.collectAsStateWithLifecycle()
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        viewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showTopLevelNav = BottomNavDestination.entries.any { it.route == currentRoute }

    val navigateToTab: (String) -> Unit = { route ->
        navController.navigate(route) {
            popUpTo(navController.graph.findStartDestination().id) {
                saveState = true
            }
            launchSingleTop = true
            restoreState = true
        }
    }

    when (val state = uiState) {
        is GpaUiState.Loading -> {
            Scaffold(contentWindowInsets = WindowInsets.safeDrawing) { innerPadding ->
                BoxWithConstraints(
                    modifier = Modifier.fillMaxSize().padding(innerPadding),
                    contentAlignment = Alignment.Center,
                ) {
                    CircularProgressIndicator(color = MaterialTheme.colorScheme.primary)
                }
            }
        }

        is GpaUiState.Ready -> {
            BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
                val useNavigationRail = maxWidth >= 700.dp

                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    contentWindowInsets = WindowInsets.safeDrawing,
                    snackbarHost = { SnackbarHost(snackbarHostState) },
                    bottomBar = {
                        if (showTopLevelNav && !useNavigationRail) {
                            NavigationBar {
                                BottomNavDestination.entries.forEach { dest ->
                                    val selected = currentRoute == dest.route
                                    NavigationBarItem(
                                        selected = selected,
                                        onClick = { navigateToTab(dest.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = stringResource(dest.labelRes),
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = stringResource(dest.labelRes),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        },
                                        modifier = Modifier.testTag(dest.testTag),
                                    )
                                }
                            }
                        }
                    },
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding),
                    ) {
                        if (showTopLevelNav && useNavigationRail) {
                            NavigationRail {
                                BottomNavDestination.entries.forEach { dest ->
                                    val selected = currentRoute == dest.route
                                    NavigationRailItem(
                                        selected = selected,
                                        onClick = { navigateToTab(dest.route) },
                                        icon = {
                                            Icon(
                                                imageVector = if (selected) dest.selectedIcon else dest.unselectedIcon,
                                                contentDescription = stringResource(dest.labelRes),
                                            )
                                        },
                                        label = {
                                            Text(
                                                text = stringResource(dest.labelRes),
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        },
                                        modifier = Modifier.testTag(dest.testTag),
                                    )
                                }
                            }
                        }

                        NavHost(
                            navController = navController,
                            startDestination = AppRoutes.OVERVIEW,
                            modifier = Modifier.weight(1f),
                        ) {
                            composable(AppRoutes.OVERVIEW) {
                                OverviewScreen(
                                    state = state,
                                    onAddCourse = { navController.navigate(AppRoutes.courseForm()) },
                                    onOpenStatistics = { navigateToTab(AppRoutes.STATISTICS) },
                                    onOpenGoalForecast = {
                                        viewModel.setGoalsTab(0)
                                        navigateToTab(AppRoutes.GOALS)
                                    },
                                    onOpenSimulator = {
                                        viewModel.setGoalsTab(1)
                                        navigateToTab(AppRoutes.GOALS)
                                    },
                                    onOpenCourseDetail = { id ->
                                        navController.navigate(AppRoutes.courseDetail(id))
                                    },
                                )
                            }

                            composable(AppRoutes.COURSES) {
                                CoursesScreen(
                                    state = state,
                                    onAddCourse = { semId ->
                                        navController.navigate(AppRoutes.courseForm(semesterId = semId ?: -1L))
                                    },
                                    onOpenCourseDetail = { id ->
                                        navController.navigate(AppRoutes.courseDetail(id))
                                    },
                                    onOpenSemesterManagement = {
                                        navController.navigate(AppRoutes.SEMESTER_MANAGEMENT)
                                    },
                                )
                            }

                            composable(AppRoutes.STATISTICS) {
                                StatisticsScreen(
                                    state = state,
                                    onOpenCourseDetail = { id ->
                                        navController.navigate(AppRoutes.courseDetail(id))
                                    },
                                    onNavigateToCourses = { navigateToTab(AppRoutes.COURSES) },
                                )
                            }

                            composable(AppRoutes.GOALS) {
                                GoalsSimulatorScreen(
                                    state = state,
                                    selectedTab = goalsTabIndex,
                                    onSelectTab = viewModel::setGoalsTab,
                                    onUpdateGoalInputs = viewModel::updateGoalInputs,
                                    onAddSimulatedCourse = viewModel::addSimulatedCourse,
                                    onUpdateSimulatedCourse = viewModel::updateSimulatedCourse,
                                    onDeleteSimulatedCourse = viewModel::deleteSimulatedCourse,
                                    onConvertSimulatedToReal = viewModel::convertSimulatedToReal,
                                )
                            }

                            composable(AppRoutes.PROFILE) {
                                ProfileSettingsScreen(
                                    state = state,
                                    onSaveProfile = viewModel::updateProfileAndDefaults,
                                    onUpdateRetakePolicy = viewModel::updateRetakePolicy,
                                    onUpdateGradeScale = viewModel::updateGradeScale,
                                    onToggleDarkMode = viewModel::toggleDarkMode,
                                    onCreateSampleData = viewModel::createSampleData,
                                    onClearSampleData = viewModel::clearSampleData,
                                    onClearAllData = viewModel::clearAllData,
                                    onBuildShareReport = viewModel::buildShareReportText,
                                )
                            }

                            composable(
                                route = AppRoutes.COURSE_DETAIL,
                                arguments = listOf(navArgument("courseId") { type = NavType.LongType }),
                            ) { entry ->
                                val courseId = entry.arguments?.getLong("courseId") ?: -1L
                                val course = state.courses.find { it.id == courseId }
                                CourseDetailScreen(
                                    state = state,
                                    courseId = courseId,
                                    onNavigateBack = { navController.popBackStack() },
                                    onEditAttempt = { cId, aId ->
                                        navController.navigate(AppRoutes.courseForm(courseId = cId, attemptId = aId))
                                    },
                                    onAddRetake = { cId ->
                                        navController.navigate(AppRoutes.courseForm(courseId = cId, isRetake = true))
                                    },
                                    onDeleteAttempt = viewModel::deleteAttempt,
                                    onDeleteWholeCourse = {
                                        if (course != null) viewModel.deleteCourse(course)
                                    },
                                )
                            }

                            composable(
                                route = AppRoutes.COURSE_FORM,
                                arguments = listOf(
                                    navArgument("courseId") { type = NavType.LongType; defaultValue = -1L },
                                    navArgument("attemptId") { type = NavType.LongType; defaultValue = -1L },
                                    navArgument("semesterId") { type = NavType.LongType; defaultValue = -1L },
                                    navArgument("isRetake") { type = NavType.BoolType; defaultValue = false },
                                ),
                            ) { entry ->
                                CourseFormScreen(
                                    state = state,
                                    courseIdArg = entry.arguments?.getLong("courseId") ?: -1L,
                                    attemptIdArg = entry.arguments?.getLong("attemptId") ?: -1L,
                                    preselectedSemesterId = entry.arguments?.getLong("semesterId") ?: -1L,
                                    isRetake = entry.arguments?.getBoolean("isRetake") ?: false,
                                    onNavigateBack = { navController.popBackStack() },
                                    onSave = { existingCourseId, existingAttemptId, code, name, credits, semId, isGraded, mode, directScore, specialGrade, components, note, isRetake ->
                                        viewModel.saveCourseAndAttempt(
                                            existingCourseId = existingCourseId,
                                            existingAttemptId = existingAttemptId,
                                            courseCode = code,
                                            courseName = name,
                                            credits = credits,
                                            semesterId = semId,
                                            isGraded = isGraded,
                                            gradeEntryMode = mode,
                                            directScore10 = directScore,
                                            specialGrade = specialGrade,
                                            components = components,
                                            note = note,
                                            isRetake = isRetake,
                                            onSaved = { navController.popBackStack() },
                                        )
                                    },
                                    onQuickAddSemester = { name, year, order ->
                                        viewModel.saveSemester(0L, name, year, order)
                                    },
                                )
                            }

                            composable(AppRoutes.SEMESTER_MANAGEMENT) {
                                SemesterManagementScreen(
                                    state = state,
                                    onNavigateBack = { navController.popBackStack() },
                                    onSaveSemester = viewModel::saveSemester,
                                    onDeleteSemester = viewModel::deleteSemester,
                                    onCountAttemptsInSemester = viewModel::countAttemptsInSemester,
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
