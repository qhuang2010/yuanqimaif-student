package com.tcm.clinical.data.model

data class LoginResponse(
    val access_token: String,
    val token_type: String,
    val role: String?,
    val account_type: String?,
    val username: String?,
    val real_name: String?
)

data class RegisterRequest(
    val username: String,
    val password: String,
    val email: String? = null,
    val real_name: String? = null,
    val organization: String? = null,
    val phone: String? = null,
    val account_type: String = "practitioner"
)

data class UserProfile(
    val id: Int,
    val username: String,
    val email: String?,
    val real_name: String?,
    val organization: String?,
    val phone: String?,
    val account_type: String,
    val is_active: Boolean,
    val role: String
)
