package com.moodle.lms.data.repository

import com.moodle.lms.data.remote.MoodleApi
import com.moodle.lms.domain.model.Course
import com.moodle.lms.domain.model.CourseSection
import com.moodle.lms.domain.model.GradeItem

class MoodleRepository(
    private val api: MoodleApi,
    private val token: String,
    private val userId: Int
) {

    suspend fun getCourses(): List<Course> {
        return api.getCourses(token = token, userId = userId).map { dto ->
            Course(
                id = dto.id,
                title = dto.fullName,
                shortName = dto.shortName,
                summary = dto.summary,
                startDate = dto.startDate,
                progress = dto.progress ?: 0,
                courseimage = dto.courseimage + "?token=$token",
                gradeItems = getGrades(dto.id)
            )
        }
    }

    suspend fun getCourseSections(courseId: Int): List<CourseSection> {
        return api.getCourseContent(token = token, courseId = courseId).map { dto ->
            CourseSection(
                id = dto.id,
                name = dto.name?.takeIf { it.isNotBlank() } ?: "Untitled Section",
                summary = dto.summary?.takeIf { it.isNotBlank() } ?: "",
                modules = dto.modules,
                visible = dto.visible
            )
        }
    }

    suspend fun getGrades(courseId: Int): List<GradeItem> {
        return api.getGrades(token = token, userId = userId, courseId = courseId)
            .userGrades
            .firstOrNull()
            ?.gradeItems
            ?.map { dto ->
                GradeItem(
                    itemName = dto.itemName?.takeIf { it.isNotBlank() } ?: "Unnamed Item",
                    grade = dto.gradeFormatted?.takeIf { it.isNotBlank() } ?: "-",
                    percentage = dto.percentageFormatted?.takeIf { it.isNotBlank() } ?: "-"
                )
            }
            .orEmpty()
    }
}
