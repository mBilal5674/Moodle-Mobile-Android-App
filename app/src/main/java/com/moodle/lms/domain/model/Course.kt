package com.moodle.lms.domain.model

data class Course(
    val id: Int,
    val title: String,
    val progress: Int,
    val courseimage: String?,
    val shortName: String?,
    val startDate: Long?,
    val summary: String?,
    val gradeItems: List<GradeItem>?
)
