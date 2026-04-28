package com.moodle.lms.data.model

import com.google.gson.annotations.SerializedName

data class GradeItemDto(
    @SerializedName("itemname")
    val itemName: String? = null,
    @SerializedName("gradeformatted")
    val gradeFormatted: String? = null,
    @SerializedName("percentageformatted")
    val percentageFormatted: String? = null
)
