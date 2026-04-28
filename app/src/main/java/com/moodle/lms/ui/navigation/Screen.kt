package com.moodle.lms.ui.navigation

import android.net.Uri

sealed class Screen(val route: String) {
    data object Courses : Screen("courses")
    data object Grades : Screen("grades")
    data object CourseDetails : Screen("course_details/{courseId}/{courseTitle}/{shortName}/{courseimage}/{summary}/{startDate}/{progress}") {
        fun createRoute(courseId: Int, courseTitle: String,shortName: String, courseimage: String, summary: String, startDate: Long?, progress: Int?): String {
            return "course_details/$courseId/" +
                    "${encode(courseTitle)}/" +
                    "${encode(shortName)}/" +
                    "${encode(courseimage)}/" +
                    "${encode(summary)}/" +
                    "${encode(startDate?.toString() ?: "")}/" +
                    "${encode(progress?.toString() ?: "")}"

        }
    }
}
fun encode(value: String): String? = Uri.encode(value)
