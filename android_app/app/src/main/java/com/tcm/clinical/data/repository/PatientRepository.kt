package com.tcm.clinical.data.repository

import com.tcm.clinical.data.remote.api.TcmApi
import com.tcm.clinical.data.remote.dto.MedicalRecord
import com.tcm.clinical.data.remote.dto.Patient

class PatientRepository(
    private val api: TcmApi
) {
    suspend fun searchPatients(query: String): Result<List<Patient>> {
        return try {
            val response = api.searchPatients(query)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("搜索失败: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPatientsByDate(startDate: String?, endDate: String?): Result<List<Patient>> {
        return try {
            val response = api.getPatientsByDate(startDate, endDate)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("获取患者列表失败: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun getPatientLatestRecord(patientId: Int): Result<MedicalRecord> {
        return try {
            val response = api.getPatientLatestRecord(patientId)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("获取病历失败: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
