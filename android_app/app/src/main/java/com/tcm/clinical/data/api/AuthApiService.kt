package com.tcm.clinical.data.api

import com.tcm.clinical.data.model.LoginResponse
import com.tcm.clinical.data.model.RegisterRequest
import com.tcm.clinical.data.model.UserProfile
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.Field
import retrofit2.http.FormUrlEncoded
import retrofit2.http.GET
import retrofit2.http.POST

interface AuthApiService {
    @FormUrlEncoded
    @POST("auth/login")
    suspend fun login(
        @Field("username") username: String,
        @Field("password") password: String
    ): Response<LoginResponse>

    @POST("auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<UserProfile>

    @GET("auth/me")
    suspend fun me(): Response<UserProfile>
}
