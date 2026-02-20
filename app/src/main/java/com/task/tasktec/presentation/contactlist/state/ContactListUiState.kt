package com.task.tasktec.presentation.contactlist.state

import com.task.tasktec.presentation.model.ClassRosterUiModel

data class ContactListUiState(
    val isLoading: Boolean = false,
    val rosters: List<ClassRosterUiModel> = emptyList(),
    val error: String? = null
)