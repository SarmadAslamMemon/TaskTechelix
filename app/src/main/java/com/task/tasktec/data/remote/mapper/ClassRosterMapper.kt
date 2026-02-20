package com.task.tasktec.data.remote.mapper

import com.task.tasktec.data.remote.api.dto.ClassRosterDto
import com.task.tasktec.domain.model.ClassRoster

fun ClassRosterDto.toDomain(): ClassRoster = ClassRoster(
    attendeeId = classRosterAttendeeId,
    rosterId = classRosterId,
    name = classRosterName,
    startTime = classStartTime,
    endTime = classEndTime,
    contacts = registeredContacts.map { it.toDomain() }
)