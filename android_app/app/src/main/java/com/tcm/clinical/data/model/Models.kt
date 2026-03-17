package com.tcm.clinical.data.model

import com.google.gson.annotations.SerializedName

data class Patient(
    val id: Int,
    val name: String,
    val pinyin: String?,
    val phone: String?,
    val gender: String?,
    val age: Int?,
    @SerializedName("creator_id")
    val creatorId: Int?,
    val info: Map<String, Any>?,
    @SerializedName("created_at")
    val createdAt: String,
    @SerializedName("updated_at")
    val updatedAt: String,
    val uuid: String,
    @SerializedName("sync_status")
    val syncStatus: String?,
    @SerializedName("last_synced_at")
    val lastSyncedAt: String?,
    @SerializedName("is_deleted")
    val isDeleted: Boolean?
)

data class MedicalRecord(
    val id: Int,
    @SerializedName("patient_id")
    val patientId: Int,
    @SerializedName("practitioner_id")
    val practitionerId: Int?,
    @SerializedName("user_id")
    val userId: Int?,
    @SerializedName("visit_date")
    val visitDate: String,
    val complaint: String?,
    val diagnosis: String?,
    val data: Map<String, Any>,
    @SerializedName("created_at")
    val createdAt: String,
    @SerializedName("updated_at")
    val updatedAt: String,
    val uuid: String,
    @SerializedName("sync_status")
    val syncStatus: String?,
    @SerializedName("last_synced_at")
    val lastSyncedAt: String?,
    @SerializedName("is_deleted")
    val isDeleted: Boolean?
)

data class Practitioner(
    val id: Int,
    val name: String,
    val role: String,
    @SerializedName("created_at")
    val createdAt: String,
    val uuid: String,
    @SerializedName("sync_status")
    val syncStatus: String?,
    @SerializedName("last_synced_at")
    val lastSyncedAt: String?,
    @SerializedName("is_deleted")
    val isDeleted: Boolean?
)

data class User(
    val id: Int,
    val username: String,
    val role: String,
    @SerializedName("is_active")
    val isActive: Boolean,
    @SerializedName("real_name")
    val realName: String?,
    val email: String?,
    val phone: String?,
    val organization: String?,
    @SerializedName("account_type")
    val accountType: String,
    @SerializedName("created_at")
    val createdAt: String,
    @SerializedName("updated_at")
    val updatedAt: String
)

data class RecordPhoto(
    val id: Int,
    @SerializedName("record_id")
    val recordId: Int? = null,
    @SerializedName("patient_id")
    val patientId: Int? = null,
    val source: String,
    @SerializedName("original_filename")
    val originalFilename: String,
    @SerializedName("stored_filename")
    val storedFilename: String? = null,
    @SerializedName("file_url")
    val fileUrl: String,
    @SerializedName("mime_type")
    val mimeType: String? = null,
    @SerializedName("size_bytes")
    val sizeBytes: Int? = null,
    @SerializedName("created_at")
    val createdAt: String? = null
)

data class RecordPhotoUploadResponse(
    val status: String,
    val message: String?,
    val photo: RecordPhoto
)

data class RecordSaveResponse(
    val status: String,
    val message: String?,
    @SerializedName("record_id")
    val recordId: Int,
    @SerializedName("patient_id")
    val patientId: Int,
    @SerializedName("practitioner_id")
    val practitionerId: Int? = null
)
