package com.task.tasktec.domain.model

data class ClassRoster(
    val attendeeId: Long,
    val rosterId: Long,
    val name: String,
    val startTime: String,
    val endTime: String,
    val contacts: List<Contact>
)