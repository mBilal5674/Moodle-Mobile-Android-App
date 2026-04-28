package com.moodle.lms.ui.viewmodel

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.moodle.lms.data.repository.MoodleRepository
import com.moodle.lms.domain.model.CourseSection
import com.moodle.lms.ui.state.UiState
import kotlinx.coroutines.launch


class CourseDetailViewModel(
    private val repository: MoodleRepository
) : ViewModel()
{

    var state by mutableStateOf<UiState<List<CourseSection>>>(UiState.Idle)
        private set

    var expandedSections = mutableStateListOf<Int>()

    fun load(courseId: Int) {
        if (state is UiState.Loading) return

        state = UiState.Loading

        viewModelScope.launch {
            try {
                val result = repository.getCourseSections(courseId)
                state = UiState.Loaded(result)

                result.firstOrNull()?.let {
                    expandedSections.add(it.id)
                }

            } catch (e: Exception) {
                state = UiState.Error(e.message ?: "Unknown error")
            }
        }
    }

    fun refresh(courseId: Int) {
        expandedSections.clear()
        load(courseId)
    }

    fun toggleSection(id: Int) {
        if (expandedSections.contains(id)) {
            expandedSections.remove(id)
        } else {
            expandedSections.add(id)
        }
    }

    fun isExpanded(id: Int) = expandedSections.contains(id)

    fun expandAll() {
        val sections = (state as? UiState.Loaded)?.data ?: return
        expandedSections.clear()
        expandedSections.addAll(sections.map { it.id })
    }

    fun collapseAll() {
        expandedSections.clear()
    }

}

