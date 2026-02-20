package com.task.tasktec.domain.usecase

import com.task.tasktec.domain.model.ClassRoster
import com.task.tasktec.domain.repository.ContactRepository
import com.task.tasktec.domain.util.Resource
import javax.inject.Inject

class GetRostersUseCase @Inject constructor(
    private val repository: ContactRepository
) {
    suspend operator fun invoke(): Resource<List<ClassRoster>> {
        return repository.getRosters()
    }
}