package com.moodle.lms.domain.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Article
import androidx.compose.material.icons.filled.Chat
import androidx.compose.material.icons.filled.ChatBubble
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.Group
import androidx.compose.material.icons.filled.HelpOutline
import androidx.compose.material.icons.filled.InsertDriveFile
import androidx.compose.material.icons.filled.Label
import androidx.compose.material.icons.filled.Link
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.Star
import androidx.compose.ui.graphics.vector.ImageVector

data class CourseSection(
    val id: Int,
    val name: String,
    val summary: String,
    val visible: Int?,
    val modules: List<CourseModule>?
) {
//    val hasContent: Boolean
//        get() = modules?.isNotEmpty() || summary.isNotEmpty()
}

data class CourseModule(
    val id: Int,
    val name: String,
    val modname: String,
    val description: String?,
    val url: String?,
    val visible: Int
) {

    val icon: ImageVector
        get() = when (modname) {
            "forum" -> Icons.Default.Chat
            "assign" -> Icons.Default.Description
            "quiz" -> Icons.Default.HelpOutline
            "resource" -> Icons.Default.InsertDriveFile
            "url" -> Icons.Default.Link
            "page" -> Icons.Default.Article
            "folder" -> Icons.Default.Folder
            "label" -> Icons.Default.Label
            "book" -> Icons.Default.MenuBook
            "chat" -> Icons.Default.ChatBubble
            "choice" -> Icons.Default.CheckCircle
            "feedback" -> Icons.Default.Star
            "glossary" -> Icons.Default.MenuBook
            "wiki" -> Icons.Default.Public
            "workshop" -> Icons.Default.Group
            "lesson" -> Icons.Default.PlayArrow
            "scorm" -> Icons.Default.PlayCircle
            else -> Icons.Default.GridView
        }

    val moduleTypeName: String
        get() = when (modname) {
            "forum" -> "Forum"
            "assign" -> "Assignment"
            "quiz" -> "Quiz"
            "resource" -> "File"
            "url" -> "URL"
            "page" -> "Page"
            "folder" -> "Folder"
            "label" -> "Label"
            "book" -> "Book"
            "chat" -> "Chat"
            "choice" -> "Choice"
            "feedback" -> "Feedback"
            "glossary" -> "Glossary"
            "wiki" -> "Wiki"
            "workshop" -> "Workshop"
            "lesson" -> "Lesson"
            "scorm" -> "SCORM Package"
            else -> modname.replaceFirstChar { it.uppercase() }
        }
}
