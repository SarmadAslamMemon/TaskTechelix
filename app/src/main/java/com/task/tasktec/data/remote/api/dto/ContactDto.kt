package com.task.tasktec.data.remote.api.dto

import com.google.gson.annotations.SerializedName

data class ContactDto(
    @SerializedName("name") val name: String,
    @SerializedName("image") val image: String,
    @SerializedName("contactId") val contactId: Long,
    @SerializedName("contactType") val contactType: String
)