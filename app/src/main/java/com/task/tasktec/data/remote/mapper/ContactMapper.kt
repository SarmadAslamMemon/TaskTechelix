package com.task.tasktec.data.remote.mapper

import com.task.tasktec.data.remote.api.dto.ContactDto
import com.task.tasktec.domain.model.Contact

fun ContactDto.toDomain(): Contact = Contact(
    id = contactId,
    name = name,
    imageUrl = image,
    type = contactType
)