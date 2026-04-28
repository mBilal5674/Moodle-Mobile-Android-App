package com.moodle.lms.data.model

import com.google.gson.annotations.SerializedName
import com.moodle.lms.domain.model.CourseModule

data class CourseContentSectionDto(
    @SerializedName("id")
    val id: Int,
    @SerializedName("name")
    val name: String?,
    @SerializedName("summary")
val summary: String?,
    @SerializedName("visible")
    val visible: Int?,
    @SerializedName("modules")
    val modules: List<CourseModule>?
)
