package com.moodle.lms

import android.text.Html
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import com.moodle.lms.ui.theme.BlueColor
import com.moodle.lms.ui.theme.BlueLightColor
import com.moodle.lms.ui.theme.PinkColor
import com.moodle.lms.ui.theme.PurpleColor
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.TimeZone


fun Long.toFormattedDate(): String {
    val date = Date(this * 1000) // convert seconds → milliseconds

    val format = SimpleDateFormat("dd-MMMM-yyyy", Locale.getDefault())
    format.timeZone = TimeZone.getDefault()

    return format.format(date)
}

fun String.fromHtmlToPlainText(): String {
    return Html.fromHtml(this, Html.FROM_HTML_MODE_LEGACY).toString()
}

fun headerGradientForIndex(index: Int): Brush {
    return if (index % 2 == 0) {
        Brush.linearGradient(
            colors = listOf(
                BlueColor.copy(alpha = 0.85f),
                BlueLightColor.copy(alpha = 0.55f)
            ),
            start = Offset.Zero,
            end = Offset.Infinite
        )
    } else {
        Brush.linearGradient(
            colors = listOf(
                PinkColor,
                PurpleColor
            ),
            start = Offset.Zero,
            end = Offset.Infinite
        )
    }
}

