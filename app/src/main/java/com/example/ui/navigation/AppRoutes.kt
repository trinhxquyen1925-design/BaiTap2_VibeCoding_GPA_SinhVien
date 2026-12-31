package com.example.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Analytics
import androidx.compose.material.icons.outlined.Flag
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.MenuBook
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.rounded.Analytics
import androidx.compose.material.icons.rounded.Flag
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material.icons.rounded.Person
import androidx.compose.ui.graphics.vector.ImageVector
import com.example.R

object AppRoutes {
    const val OVERVIEW = "overview"
    const val COURSES = "courses"
    const val STATISTICS = "statistics"
    const val GOALS = "goals"
    const val PROFILE = "profile"

    const val COURSE_DETAIL = "course_detail/{courseId}"
    const val COURSE_FORM = "course_form?courseId={courseId}&attemptId={attemptId}&semesterId={semesterId}&isRetake={isRetake}"
    const val SEMESTER_MANAGEMENT = "semester_management"

    fun courseDetail(courseId: Long): String = "course_detail/$courseId"

    fun courseForm(
        courseId: Long = -1L,
        attemptId: Long = -1L,
        semesterId: Long = -1L,
        isRetake: Boolean = false,
    ): String = "course_form?courseId=$courseId&attemptId=$attemptId&semesterId=$semesterId&isRetake=$isRetake"
}

enum class BottomNavDestination(
    val route: String,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String,
) {
    OVERVIEW(
        route = AppRoutes.OVERVIEW,
        labelRes = R.string.nav_overview,
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_overview",
    ),
    COURSES(
        route = AppRoutes.COURSES,
        labelRes = R.string.nav_courses,
        selectedIcon = Icons.Rounded.MenuBook,
        unselectedIcon = Icons.Outlined.MenuBook,
        testTag = "nav_courses",
    ),
    STATISTICS(
        route = AppRoutes.STATISTICS,
        labelRes = R.string.nav_statistics,
        selectedIcon = Icons.Rounded.Analytics,
        unselectedIcon = Icons.Outlined.Analytics,
        testTag = "nav_statistics",
    ),
    GOALS(
        route = AppRoutes.GOALS,
        labelRes = R.string.nav_goals,
        selectedIcon = Icons.Rounded.Flag,
        unselectedIcon = Icons.Outlined.Flag,
        testTag = "nav_goals",
    ),
    PROFILE(
        route = AppRoutes.PROFILE,
        labelRes = R.string.nav_profile,
        selectedIcon = Icons.Rounded.Person,
        unselectedIcon = Icons.Outlined.Person,
        testTag = "nav_profile",
    ),
}
