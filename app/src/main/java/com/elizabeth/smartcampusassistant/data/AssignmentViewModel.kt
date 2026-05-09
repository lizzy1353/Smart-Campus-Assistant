package com.elizabeth.smartcampusassistant.data

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.elizabeth.smartcampusassistant.models.Assignment
import com.elizabeth.smartcampusassistant.models.AssignmentStatus
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

class AssignmentViewModel : ViewModel() {
    private val _allAssignments = MutableStateFlow<List<Assignment>>(emptyList())
    val allAssignments: StateFlow<List<Assignment>> = _allAssignments.asStateFlow()

    fun addAssignment(assignment: Assignment) {
        viewModelScope.launch {
            _allAssignments.value = _allAssignments.value + assignment
        }
    }

    fun updateAssignmentStatus(assignment: Assignment, newStatus: AssignmentStatus) {
        viewModelScope.launch {
            _allAssignments.value = _allAssignments.value.map {
                if (it.id == assignment.id) it.copy(status = newStatus) else it
            }
        }
    }

    fun deleteAssignment(assignment: Assignment) {
        viewModelScope.launch {
            _allAssignments.value = _allAssignments.value.filter { it.id != assignment.id }
        }
    }
}
