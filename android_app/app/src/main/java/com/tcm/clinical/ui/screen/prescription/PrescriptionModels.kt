package com.tcm.clinical.ui.screen.prescription

import com.tcm.clinical.data.model.RecordPhoto
import com.tcm.clinical.ui.screen.home.Medicine

data class PrescriptionImportData(
    val patientName: String = "",
    val patientGender: String = "",
    val patientAge: String = "",
    val patientPhone: String = "",
    val diagnosis: String = "",
    val experience: String = "",
    val medicines: List<Medicine> = emptyList(),
    val uploadedPhoto: RecordPhoto? = null
)

data class SelectionBox(
    val id: Long,
    val x: Float,
    val y: Float,
    val width: Float,
    val height: Float
)
