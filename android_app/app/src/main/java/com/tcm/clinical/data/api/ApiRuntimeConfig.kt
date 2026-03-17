package com.tcm.clinical.data.api

import android.content.Context
import com.tcm.clinical.R

object ApiRuntimeConfig {
    @Volatile
    private var initialized = false

    @Volatile
    private var _apiBaseUrl: String = "http://8.156.93.189/api/"

    @Volatile
    private var _serverBaseUrl: String = "http://8.156.93.189"

    val apiBaseUrl: String
        get() = _apiBaseUrl

    val serverBaseUrl: String
        get() = _serverBaseUrl

    fun initialize(context: Context) {
        if (initialized) return
        synchronized(this) {
            if (initialized) return
            _apiBaseUrl = context.getString(R.string.api_base_url)
            _serverBaseUrl = context.getString(R.string.server_base_url)
            initialized = true
        }
    }
}
