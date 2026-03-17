package com.tcm.clinical.data.remote.api

import com.tcm.clinical.data.remote.dto.MedicalRecord
import com.tcm.clinical.data.remote.dto.Patient
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

interface TcmApi {

    @GET("api/patients/search")
    suspend fun searchPatients(
        @Query("query") query: String
    ): Response<List<Patient>>

    @GET("api/patients/by_date")
    suspend fun getPatientsByDate(
        @Query("start_date") startDate: String?,
        @Query("end_date") endDate: String?
    ): Response<List<Patient>>

    @GET("api/patients/{patient_id}/latest_record")
    suspend fun getPatientLatestRecord(
        @Path("patient_id") patientId: Int
    ): Response<MedicalRecord>
}
