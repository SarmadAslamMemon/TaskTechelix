package com.task.tasktec.data.remote.api.dto

import com.google.gson.annotations.SerializedName

data class ClassRosterDto(
    @SerializedName("classRosterAttendeeID") val classRosterAttendeeId: Long,
    @SerializedName("checkOutToo") val checkOutToo: Boolean,
    @SerializedName("classRosterID") val classRosterId: Long,
    @SerializedName("classRosterName") val classRosterName: String,
    @SerializedName("classDateTime") val classDateTime: String,
    @SerializedName("classStartTime") val classStartTime: String,
    @SerializedName("classEndTime") val classEndTime: String,
    @SerializedName("registeredContacts") val registeredContacts: List<ContactDto>
)