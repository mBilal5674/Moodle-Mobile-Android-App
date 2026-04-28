package com.moodle.lms.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moodle.lms.data.repository.MoodleRepository
import com.moodle.lms.domain.model.Course
import com.moodle.lms.domain.model.GradeItem
import com.moodle.lms.ui.state.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class GradesViewModel(
    private val repository: MoodleRepository
) : ViewModel() {

    private val _courses = MutableStateFlow<List<Course>>(emptyList())
    val courses: StateFlow<List<Course>> = _courses.asStateFlow()

    private val _selectedCourseId = MutableStateFlow<Int?>(null)

    private val _gradesState = MutableStateFlow<UiState<List<GradeItem>>>(UiState.Loading)
    val gradesState: StateFlow<UiState<List<GradeItem>>> = _gradesState.asStateFlow()

    init {
        loadCoursesAndGrades()
    }

    fun loadCoursesAndGrades() {
        _gradesState.value = UiState.Loading
        viewModelScope.launch {
            runCatching { repository.getCourses() }
                .onSuccess { loadedCourses ->
                    _courses.value = loadedCourses
                    val courseId = loadedCourses.firstOrNull()?.id
                    _selectedCourseId.value = courseId
                    if (courseId == null) {
                        _gradesState.value = UiState.Success(emptyList())
                    } else {
                        loadGrades(courseId)
                    }
                }
                .onFailure {
                    _gradesState.value = UiState.Error(it.message ?: "Failed to load grades")
                }
        }
    }



    private fun loadGrades(courseId: Int) {
        _gradesState.value = UiState.Loading
        viewModelScope.launch {
            runCatching { repository.getGrades(courseId) }
                .onSuccess { _gradesState.value = UiState.Success(it) }
                .onFailure {
                    _gradesState.value = UiState.Error(it.message ?: "Failed to load grades")
                }
        }
    }
}
