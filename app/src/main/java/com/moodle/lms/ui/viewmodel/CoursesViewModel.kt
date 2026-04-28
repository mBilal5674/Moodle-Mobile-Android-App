package com.moodle.lms.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moodle.lms.data.repository.MoodleRepository
import com.moodle.lms.domain.model.Course
import com.moodle.lms.ui.state.UiState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class CoursesViewModel(
    private val repository: MoodleRepository
) : ViewModel() {

    private val _coursesState = MutableStateFlow<UiState<List<Course>>>(UiState.Loading)
    val coursesState: StateFlow<UiState<List<Course>>> = _coursesState.asStateFlow()

    init {
        loadCourses()
    }

    fun loadCourses() {
        _coursesState.value = UiState.Loading
        viewModelScope.launch {
            runCatching { repository.getCourses() }
                .onSuccess { _coursesState.value = UiState.Success(it) }
                .onFailure {
                    _coursesState.value = UiState.Error(it.message ?: "Failed to load courses")
                }
        }
    }
}
