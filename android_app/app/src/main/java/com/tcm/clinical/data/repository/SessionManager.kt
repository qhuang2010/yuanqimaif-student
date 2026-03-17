package com.tcm.clinical.data.repository

object SessionManager {
    @Volatile
    var authToken: String? = null
}
