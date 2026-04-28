package com.moodle.lms.ui.navigation

import android.net.Uri
import androidx.compose.animation.animateColorAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.systemBarsPadding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.BarChart
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Color.Companion.White
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavDestination
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.moodle.lms.data.repository.MoodleRepository
import com.moodle.lms.domain.model.Course
import com.moodle.lms.ui.screen.CourseDetailsScreen
import com.moodle.lms.ui.screen.CoursesScreen
import com.moodle.lms.ui.screen.GradesScreen
import com.moodle.lms.ui.theme.MoodleOrange
import com.moodle.lms.ui.theme.fontFamilyMulish
import com.moodle.lms.ui.viewmodel.AppViewModelFactory
import com.moodle.lms.ui.viewmodel.CourseDetailViewModel
import com.moodle.lms.ui.viewmodel.CoursesViewModel
import com.moodle.lms.ui.viewmodel.GradesViewModel

@Composable
fun AppNavHost(repository: MoodleRepository) {
    val navController = rememberNavController()
    val backStackEntry = navController.currentBackStackEntryAsState()

    val bottomItems = listOf(Screen.Courses, Screen.Grades)

    Scaffold(modifier = Modifier.systemBarsPadding(),
        containerColor = Color.Transparent,
        bottomBar = {
            val currentDestination = backStackEntry.value?.destination

            val shouldShowBottomBar = bottomItems.any { item ->
                currentDestination?.hierarchy?.any { it.route == item.route } == true
            }

            if (shouldShowBottomBar) {
                Box(
                    modifier = Modifier
                        .background(Color.Transparent)
                        .fillMaxWidth()
                        .padding(bottom = 20.dp),
                    contentAlignment = Alignment.Center
                ) {
                    FloatingNavBar(
                        items = bottomItems,
                        currentDestination = currentDestination,
                        onItemClick = { screen ->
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
    ) { innerPadding ->
        val factory = AppViewModelFactory(repository)
        NavHost(
            navController = navController,
            startDestination = Screen.Courses.route,
            modifier = Modifier
        ) {
            composable(Screen.Courses.route) {
                val viewModel: CoursesViewModel = viewModel(factory = factory)
                CoursesScreen(
                    viewModel = viewModel,
                    onCourseClick = { course ->
                        navController.navigate(
                            Screen.CourseDetails.createRoute(
                                courseId = course.id,
                                courseTitle = course.title,
                                shortName = course.shortName ?: "",
                                courseimage = course.courseimage ?: "",
                                summary = course.summary ?: "",
                                startDate = course.startDate ?: 0,
                                progress = course.progress ?: 0
                            )
                        )
                    }
                )
            }
            composable(Screen.Grades.route) {
                val viewModel: GradesViewModel = viewModel(factory = factory)
                GradesScreen(viewModel = viewModel)
            }
            composable(Screen.CourseDetails.route) { entry ->
                val courseId = entry.arguments?.getString("courseId")?.toIntOrNull() ?: return@composable
                val encodedTitle = entry.arguments?.getString("courseTitle").orEmpty()
                val shortName = entry.arguments?.getString("shortName").orEmpty()
                val courseimage = entry.arguments?.getString("courseimage").orEmpty()
                val summary = entry.arguments?.getString("summary").orEmpty()
                val startDate = entry.arguments?.getString("startDate")
                val progress = entry.arguments?.getString("progress")
                val courseTitle = Uri.decode(encodedTitle)

                val detailsViewModel: CourseDetailViewModel = viewModel(factory = factory
                )

                CourseDetailsScreen(
                    course = Course(
                        id = courseId, title = courseTitle, progress = progress?.toIntOrNull() ?: 0, courseimage = courseimage, shortName = shortName,
                        startDate = startDate?.toLongOrNull(), summary = summary, gradeItems = arrayListOf()),
                        viewModel = detailsViewModel,
                    navController = navController
                    )
            }
        }
    }
}


@Composable
fun FloatingNavBar(
    items: List<Screen>,
    currentDestination: NavDestination?,
    onItemClick: (Screen) -> Unit
) {
    Row(
        modifier = Modifier
            .clip(RoundedCornerShape(50))
            .background(White)
            .padding(6.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        items.forEach { screen ->

            val selected = currentDestination?.hierarchy
                ?.any { it.route == screen.route } == true

            val backgroundColor by animateColorAsState(
                if (selected) Color(0xFFF2F2F2) else Color.Transparent,
                label = ""
            )

            Column (
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(backgroundColor)
                    .clickable { onItemClick(screen) }
                    .padding(horizontal = 24.dp, vertical = 2.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {

                val icon = when (screen) {
                    Screen.Courses -> Icons.Default.MenuBook
                    Screen.Grades -> Icons.Default.BarChart
                    else -> Icons.Default.Home
                }

                val label = when (screen) {
                    Screen.Courses -> "Courses"
                    Screen.Grades -> "Grades"
                    else -> ""
                }

                Icon(
                    icon,
                    contentDescription = label,
                    tint = if (selected) MoodleOrange else Color.Gray
                )

                if (selected) {
                    Text(
                        text = label,
                        color = MoodleOrange,
                        fontWeight = FontWeight.Bold,
                        fontFamily = fontFamilyMulish,
                        fontSize = 12.sp
                    )
                }
            }
        }
    }
}