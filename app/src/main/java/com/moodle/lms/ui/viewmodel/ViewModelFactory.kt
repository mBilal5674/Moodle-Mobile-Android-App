package com.moodle.lms.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.moodle.lms.data.repository.MoodleRepository

class AppViewModelFactory(
    private val repository: MoodleRepository,
) : ViewModelProvider.Factory {

    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        return when {
            modelClass.isAssignableFrom(CoursesViewModel::class.java) -> {
                CoursesViewModel(repository) as T
            }

            modelClass.isAssignableFrom(GradesViewModel::class.java) -> {
                GradesViewModel(repository) as T
            }

            // ✅ ADD THIS BLOCK
            modelClass.isAssignableFrom(CourseDetailViewModel::class.java) -> {
                CourseDetailViewModel(repository) as T
            }

            else -> throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
