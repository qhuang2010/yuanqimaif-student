package com.tcm.clinical.data.repository

import com.tcm.clinical.data.api.RetrofitClient
import com.tcm.clinical.data.model.Patient
import com.tcm.clinical.data.model.MedicalRecord
import com.tcm.clinical.data.model.Practitioner
import com.tcm.clinical.data.model.RecordPhotoUploadResponse
import com.tcm.clinical.data.model.RecordSaveResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

class TcmRepository {

    private val apiService = RetrofitClient.apiService

    // 获取患者列表（使用搜索API，query为空返回所有）
    suspend fun getPatients(query: String? = null): Result<List<Patient>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.searchPatients(query)
                if (response.isSuccessful && response.body() != null) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("获取患者列表失败: ${response.code()} - ${response.message()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    // 按日期获取患者
    suspend fun getPatientsByDate(startDate: String? = null, endDate: String? = null): Result<List<Patient>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getPatientsByDate(startDate, endDate)
                if (response.isSuccessful && response.body() != null) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("获取患者列表失败: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    // 获取单个患者
    suspend fun getPatient(id: Int): Result<Patient> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getPatient(id)
                if (response.isSuccessful && response.body() != null) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("获取患者信息失败: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    // 创建患者
    suspend fun createPatient(patientData: Map<String, Any>): Result<Patient> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.createPatient(patientData)
                if (response.isSuccessful && response.body() != null) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("创建患者失败: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    // 获取病历列表
    suspend fun getRecords(skip: Int = 0, limit: Int = 100): Result<List<MedicalRecord>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getRecords(skip, limit)
                if (response.isSuccessful && response.body() != null) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("获取病历列表失败: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    // 获取患者的病历
    suspend fun getPatientRecords(patientId: Int): Result<List<MedicalRecord>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getPatientRecords(patientId)
                if (response.isSuccessful && response.body() != null) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("获取患者病历失败: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    // 创建病历
    suspend fun createRecord(recordData: Map<String, Any>): Result<MedicalRecord> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.createRecord(recordData)
                if (response.isSuccessful && response.body() != null) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("创建病历失败: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun saveRecord(recordData: Map<String, Any>): Result<RecordSaveResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.saveRecord(recordData)
                if (response.isSuccessful && response.body() != null) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("保存病历失败: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    suspend fun uploadRecordPhoto(
        filePart: MultipartBody.Part,
        source: RequestBody
    ): Result<RecordPhotoUploadResponse> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.uploadRecordPhoto(filePart, source)
                if (response.isSuccessful && response.body() != null) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("上传病案照片失败: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }

    // 获取医师列表
    suspend fun getPractitioners(): Result<List<Practitioner>> {
        return withContext(Dispatchers.IO) {
            try {
                val response = apiService.getPractitioners()
                if (response.isSuccessful && response.body() != null) {
                    Result.success(response.body()!!)
                } else {
                    Result.failure(Exception("获取医师列表失败: ${response.code()}"))
                }
            } catch (e: Exception) {
                Result.failure(e)
            }
        }
    }
}
