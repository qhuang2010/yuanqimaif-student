package com.tcm.clinical.data.remote.dto

import com.google.gson.annotations.SerializedName

data class MedicalRecord(
    @SerializedName("record_id")
    val recordId: Int?,

    @SerializedName("patient_info")
    val patientInfo: PatientInfo,

    @SerializedName("chief_complaint")
    val chiefComplaint: String?,

    @SerializedName("diagnosis")
    val diagnosis: String?,

    @SerializedName("prescription")
    val prescription: List<Herb>?,

    @SerializedName("pulse_data")
    val pulseData: Map<String, Any>?,

    @SerializedName("created_at")
    val createdAt: String?
)

data class PatientInfo(
    @SerializedName("name")
    val name: String,

    @SerializedName("age")
    val age: Int?,

    @SerializedName("gender")
    val gender: String?,

    @SerializedName("phone")
    val phone: String?
)

data class Herb(
    @SerializedName("name")
    val name: String,

    @SerializedName("dosage")
    val dosage: String?
)
