package com.example.nordtafl.core.network

import com.google.gson.annotations.SerializedName

data class ApiErrorResponse(
    @SerializedName("detail") val detail: String,
    @SerializedName("code") val code: String? = null,
    @SerializedName("status") val status: Int? = null
)

class ApiException(val detail: String, val code: String? = null) : Exception(detail)