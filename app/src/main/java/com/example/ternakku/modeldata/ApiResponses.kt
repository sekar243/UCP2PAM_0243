package com.example.ternakku.modeldata

import kotlinx.serialization.Serializable

@Serializable
data class BaseResponse<T>(
    val success: Boolean = false,
    val message: String? = null,
    val data: T? = null
)

@Serializable
data class MessageResponse(
    val success: Boolean = false,
    val message: String? = null
)

@Serializable
data class ApiError(
    val message: String? = null,
    val errors: List<FieldError>? = null
)

@Serializable
data class FieldError(
    val msg: String? = null,
    val path: String? = null
)
sealed class Resource<out T> {
    data class Success<T>(val data: T) : Resource<T>()
    data class Error(val message: String, val code: Int? = null) : Resource<Nothing>()
}