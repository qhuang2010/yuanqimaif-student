package com.tcm.clinical.data.repository

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStoreFile
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.tcm.clinical.data.api.RetrofitClient
import com.tcm.clinical.data.model.RegisterRequest
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.withContext

class LocalAuthRepository(context: Context) {
    private val appContext = context.applicationContext
    private val dataStore = PreferenceDataStoreFactory.create(
        produceFile = { appContext.preferencesDataStoreFile("auth_prefs") }
    )
    private val authApi = RetrofitClient.authApiService
    private val gson = Gson()

    private object Keys {
        val token = stringPreferencesKey("token")
        val username = stringPreferencesKey("username")
        val isLoggedIn = booleanPreferencesKey("is_logged_in")
    }

    val isLoggedIn: Flow<Boolean> = dataStore.data.map { preferences ->
        val token = preferences[Keys.token]
        SessionManager.authToken = token
        (preferences[Keys.isLoggedIn] ?: false) && !token.isNullOrBlank()
    }

    suspend fun login(username: String, password: String): Result<String?> = withContext(Dispatchers.IO) {
        try {
            val response = authApi.login(username.trim(), password)
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                SessionManager.authToken = body.access_token
                dataStore.edit { preferences ->
                    preferences[Keys.token] = body.access_token
                    preferences[Keys.username] = body.username ?: username.trim()
                    preferences[Keys.isLoggedIn] = true
                }
                Result.success(null)
            } else {
                Result.failure(Exception(parseErrorMessage(response.errorBody()?.string(), "登录失败")))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "网络错误，请稍后重试"))
        }
    }

    suspend fun register(username: String, password: String): Result<String?> = withContext(Dispatchers.IO) {
        try {
            if (username.trim().isEmpty()) {
                return@withContext Result.failure(Exception("请输入用户名"))
            }
            if (password.length < 6) {
                return@withContext Result.failure(Exception("密码至少需要 6 位"))
            }

            val response = authApi.register(
                RegisterRequest(
                    username = username.trim(),
                    password = password,
                    real_name = username.trim()
                )
            )
            if (response.isSuccessful) {
                Result.success("注册成功，请等待管理员激活后再登录")
            } else {
                Result.failure(Exception(parseErrorMessage(response.errorBody()?.string(), "注册失败")))
            }
        } catch (e: Exception) {
            Result.failure(Exception(e.message ?: "网络错误，请稍后重试"))
        }
    }

    suspend fun logout() = withContext(Dispatchers.IO) {
        SessionManager.authToken = null
        dataStore.edit { preferences ->
            preferences[Keys.token] = ""
            preferences[Keys.isLoggedIn] = false
        }
    }

    suspend fun hydrateSession() = withContext(Dispatchers.IO) {
        val preferences = dataStore.data.first()
        SessionManager.authToken = preferences[Keys.token]
    }

    private fun parseErrorMessage(raw: String?, fallback: String): String {
        if (raw.isNullOrBlank()) return fallback
        return try {
            val json = gson.fromJson(raw, JsonObject::class.java)
            when {
                json.has("detail") -> json.get("detail").asString
                json.has("message") -> json.get("message").asString
                else -> fallback
            }
        } catch (_: Exception) {
            fallback
        }
    }
}
