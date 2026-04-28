package com.moodle.lms.data.remote

import com.google.gson.annotations.SerializedName
import com.moodle.lms.data.model.CourseContentSectionDto
import com.moodle.lms.data.model.CourseDto
import com.moodle.lms.data.model.GradeItemDto
import retrofit2.http.GET
import retrofit2.http.Query

interface MoodleApi {

    @GET("webservice/rest/server.php")
    suspend fun getCourses(
        @Query("wstoken") token: String,
        @Query("wsfunction") function: String = "core_enrol_get_users_courses",
        @Query("moodlewsrestformat") format: String = "json",
        @Query("userid") userId: Int
    ): List<CourseDto>

    @GET("webservice/rest/server.php")
    suspend fun getCourseContent(
        @Query("wstoken") token: String,
        @Query("wsfunction") function: String = "core_course_get_contents",
        @Query("moodlewsrestformat") format: String = "json",
        @Query("courseid") courseId: Int
    ): List<CourseContentSectionDto>

    @GET("webservice/rest/server.php")
    suspend fun getGrades(
        @Query("wstoken") token: String,
        @Query("wsfunction") function: String = "gradereport_user_get_grade_items",
        @Query("moodlewsrestformat") format: String = "json",
        @Query("userid") userId: Int,
        @Query("courseid") courseId: Int
    ): GradeResponseDto
}

data class GradeResponseDto(
    @SerializedName("usergrades")
    val userGrades: List<UserGradeDto> = emptyList()
)

data class UserGradeDto(
    @SerializedName("gradeitems")
    val gradeItems: List<GradeItemDto> = emptyList()
)
