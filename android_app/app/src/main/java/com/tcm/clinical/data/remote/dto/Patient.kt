package com.tcm.clinical.data.remote.dto

import com.google.gson.annotations.SerializedName

data class Patient(
    @SerializedName("id")
    val id: Int,

    @SerializedName("name")
    val name: String,

    @SerializedName("age")
    val age: Int?,

    @SerializedName("gender")
    val gender: String?,

    @SerializedName("phone")
    val phone: String?,

    @SerializedName("latest_visit_date")
    val latestVisitDate: String?
)
