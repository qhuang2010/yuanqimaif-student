package com.tcm.clinical.data.api

import com.tcm.clinical.data.model.Patient
import com.tcm.clinical.data.model.MedicalRecord
import com.tcm.clinical.data.model.AnnotationSaveResponse
import com.tcm.clinical.data.model.PrescriptionRecognitionResponse
import com.tcm.clinical.data.model.Practitioner
import com.tcm.clinical.data.model.RecordPhotoUploadResponse
import com.tcm.clinical.data.model.RecordSaveResponse
import okhttp3.MultipartBody
import okhttp3.RequestBody
import retrofit2.Response
import retrofit2.http.*

interface TcmApiService {

    // 患者相关
    @GET("patients/search")
    suspend fun searchPatients(
        @Query("query") query: String? = null
    ): Response<List<Patient>>

    @GET("patients/by_date")
    suspend fun getPatientsByDate(
        @Query("start_date") startDate: String? = null,
        @Query("end_date") endDate: String? = null
    ): Response<List<Patient>>

    @GET("patients/{id}")
    suspend fun getPatient(@Path("id") id: Int): Response<Patient>

    @POST("patients")
    suspend fun createPatient(@Body patient: Map<String, Any>): Response<Patient>

    // 病历相关
    @GET("records")
    suspend fun getRecords(
        @Query("skip") skip: Int = 0,
        @Query("limit") limit: Int = 100
    ): Response<List<MedicalRecord>>

    @GET("records/{id}")
    suspend fun getRecord(@Path("id") id: Int): Response<MedicalRecord>

    @GET("patients/{patient_id}/records")
    suspend fun getPatientRecords(
        @Path("patient_id") patientId: Int
    ): Response<List<MedicalRecord>>

    @POST("records")
    suspend fun createRecord(@Body record: Map<String, Any>): Response<MedicalRecord>

    @POST("records/save")
    suspend fun saveRecord(@Body record: Map<String, Any>): Response<RecordSaveResponse>

    @Multipart
    @POST("records/photos/upload")
    suspend fun uploadRecordPhoto(
        @Part file: MultipartBody.Part,
        @Part("source") source: RequestBody
    ): Response<RecordPhotoUploadResponse>

    // 医师相关
    @GET("practitioners")
    suspend fun getPractitioners(): Response<List<Practitioner>>

    @GET("practitioners/{id}")
    suspend fun getPractitioner(@Path("id") id: Int): Response<Practitioner>

    @Multipart
    @POST("prescription/recognize")
    suspend fun recognizePrescription(
        @Part file: MultipartBody.Part
    ): Response<PrescriptionRecognitionResponse>

    @Multipart
    @POST("prescription/save-annotation")
    suspend fun savePrescriptionAnnotation(
        @Part file: MultipartBody.Part,
        @Part("annotations") annotations: RequestBody
    ): Response<AnnotationSaveResponse>
}
