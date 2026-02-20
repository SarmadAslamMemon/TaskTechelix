package com.task.tasktec.data.repository

import com.task.tasktec.data.remote.api.ContactApiService
import com.task.tasktec.data.remote.mapper.toDomain
import com.task.tasktec.domain.model.ClassRoster
import com.task.tasktec.domain.repository.ContactRepository
import com.task.tasktec.domain.util.Resource
import javax.inject.Inject

class ContactRepositoryImpl @Inject constructor(
    private val apiService: ContactApiService
) : ContactRepository {

    override suspend fun getRosters(): Resource<List<ClassRoster>> {
        return try {
            val response = apiService.getContacts()
            if (response.hasErrors) {
                Resource.Error("API error: ${response.error}")
            } else {
                Resource.Success(response.result.map { it.toDomain() })
            }
        } catch (e: Exception) {
            Resource.Error(e.message ?: "Unknown error")
        }
    }
}