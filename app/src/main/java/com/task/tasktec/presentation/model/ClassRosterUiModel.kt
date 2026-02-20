package com.task.tasktec.presentation.model

data class ClassRosterUiModel(
    val attendeeId: Long,
    val rosterId: Long,
    val name: String,
    val formattedTime: String,
    val contacts: List<ContactUiModel>
)
