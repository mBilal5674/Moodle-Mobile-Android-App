package com.moodle.lms.data.model

import com.google.gson.annotations.SerializedName

data class CourseDto(
    @SerializedName("id")
    val id: Int,
    @SerializedName("fullname")
    val fullName: String,
    @SerializedName("courseimage")
    val courseimage: String,
    @SerializedName("shortname")
    val shortName: String,
    @SerializedName("summary")
    val summary: String,
    @SerializedName("startdate")
    val startDate: Long,
    @SerializedName("progress")
    val progress: Int? = null,
    @SerializedName("overviewfiles")
    val overviewFiles: List<OverviewFileDto> = emptyList()
)

data class OverviewFileDto(
    @SerializedName("fileurl")
    val fileUrl: String? = null
)
