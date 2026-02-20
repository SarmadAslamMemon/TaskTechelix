package com.task.tasktec.data.remote.api

import com.task.tasktec.data.remote.api.dto.ApiResponseDto
import retrofit2.http.GET

interface ContactApiService {
    @GET("contacts")
    suspend fun getContacts(): ApiResponseDto
}