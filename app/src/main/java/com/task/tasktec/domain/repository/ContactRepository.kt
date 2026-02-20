package com.task.tasktec.domain.repository

import com.task.tasktec.domain.model.ClassRoster
import com.task.tasktec.domain.util.Resource

interface ContactRepository {
    suspend fun getRosters(): Resource<List<ClassRoster>>
}