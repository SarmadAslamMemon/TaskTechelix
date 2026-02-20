package com.task.tasktec.data.remote.api.dto

import com.google.gson.annotations.SerializedName

data class ApiResponseDto(
    @SerializedName("message") val message: String?,
    @SerializedName("timestamp") val timestamp: String,
    @SerializedName("result") val result: List<ClassRosterDto>,
    @SerializedName("hasErrors") val hasErrors: Boolean,
    @SerializedName("error") val error: Any?
)