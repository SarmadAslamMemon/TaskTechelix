package com.task.tasktec.presentation.mapper

import com.task.tasktec.domain.model.ClassRoster
import com.task.tasktec.domain.model.Contact
import com.task.tasktec.presentation.model.ClassRosterUiModel
import com.task.tasktec.presentation.model.ContactUiModel
import java.text.SimpleDateFormat
import java.util.Locale

fun ClassRoster.toUiModel(): ClassRosterUiModel = ClassRosterUiModel(
    attendeeId = attendeeId,
    rosterId = rosterId,
    name = name,
    formattedTime = "${parseTime(startTime)} - ${parseTime(endTime)}",
    contacts = contacts.map { it.toUiModel() }
)

fun Contact.toUiModel(): ContactUiModel = ContactUiModel(
    id = id,
    name = name,
    imageUrl = imageUrl,
    contactType = type
)

private fun parseTime(timeString: String): String {
    val inputFormat = SimpleDateFormat("M/d/yyyy h:mm a", Locale.US)
    val outputFormat = SimpleDateFormat("h:mm a", Locale.US)
    return try {
        outputFormat.format(inputFormat.parse(timeString)!!)
    } catch (_: Exception) {
        timeString
    }
}
