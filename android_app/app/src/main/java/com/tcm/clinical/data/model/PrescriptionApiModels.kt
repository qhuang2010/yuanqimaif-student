package com.tcm.clinical.data.model

import com.google.gson.annotations.SerializedName

data class PrescriptionRecognitionResponse(
    @SerializedName("patient_info")
    val patientInfo: RecognizedPatientInfo? = null,
    val method: String? = null,
    val provider: String? = null,
    val model: String? = null,
    @SerializedName("crop_strategy")
    val cropStrategy: String? = null,
    val mock: Boolean? = null,
    @SerializedName("image_width")
    val imageWidth: Int? = null,
    @SerializedName("image_height")
    val imageHeight: Int? = null
)

data class RecognizedPatientInfo(
    val name: String? = null,
    val gender: String? = null,
    val age: String? = null,
    val date: String? = null,
    val diagnosis: String? = null
)

data class AnnotationSaveResponse(
    val message: String? = null,
    @SerializedName("file_id")
    val fileId: String? = null
)
