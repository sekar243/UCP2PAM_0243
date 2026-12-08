package com.example.ternakku.repositori

import android.content.Context
import com.example.ternakku.apiservice.ServiceApiTernak
import com.example.ternakku.local.TokenManager
import com.example.ternakku.modeldata.ApiError
import com.example.ternakku.modeldata.BaseResponse
import com.example.ternakku.modeldata.Resource
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import kotlinx.serialization.json.Json
import okhttp3.Interceptor
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Response
import retrofit2.Retrofit

private val jsonParser = Json {
    ignoreUnknownKeys = true
    coerceInputValues = true
}

class ContainerApp(context: Context) {

    private val baseUrl = "http://10.0.2.2:3000/api/v1/"

    private val tokenManager = TokenManager(context)

    private val authInterceptor = Interceptor { chain ->
        val token = runBlocking { tokenManager.tokenFlow.first() }
        val request = chain.request().newBuilder().apply {
            if (!token.isNullOrBlank()) {
                addHeader("Authorization", "Bearer $token")
            }
        }.build()
        chain.proceed(request)
    }

    private val client = OkHttpClient.Builder()
        .addInterceptor(authInterceptor)
        .addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BODY })
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .build()

    private val retrofit: Retrofit = Retrofit.Builder()
        .baseUrl(baseUrl)
        .client(client)
        .addConverterFactory(jsonParser.asConverterFactory("application/json".toMediaType()))
        .build()

    private val retrofitService: ServiceApiTernak by lazy {
        retrofit.create(ServiceApiTernak::class.java)
    }

    val repositoryAuth: RepositoryAuth by lazy {
        RepositoryAuth(retrofitService, tokenManager)
    }

    val repositoryDataHewan: RepositoryDataHewan by lazy {
        RepositoryDataHewan(retrofitService, tokenManager)
    }
}

suspend fun <T> safeApiCall(
    tokenManager: TokenManager? = null,
    call: suspend () -> Response<T>
): Resource<T> {
    return try {
        val response = call()
        val body = response.body()
        if (response.isSuccessful && body != null) {
            Resource.Success(body)
        } else {
            val code = response.code()
            val message = parseErrorMessage(response.errorBody()?.string(), code)
            if (tokenManager != null && (code == 401 || code == 403)) {
                tokenManager.clearSession()
            }
            Resource.Error(message, code)
        }
    } catch (e: CancellationException) {
        throw e
    } catch (e: IOException) {
        Resource.Error("Tidak dapat terhubung ke server. Pastikan backend sudah berjalan.")
    } catch (e: Exception) {
        Resource.Error(e.message ?: "Terjadi kesalahan tak terduga")
    }
}

private fun parseErrorMessage(raw: String?, code: Int): String {
    val fallback = when (code) {
        401 -> "Sesi tidak valid, silakan login ulang"
        403 -> "Token tidak valid atau kadaluarsa"
        404 -> "Data tidak ditemukan"
        500 -> "Terjadi kesalahan pada server"
        else -> "Terjadi kesalahan ($code)"
    }
    if (raw.isNullOrBlank()) return fallback
    return try {
        val error = jsonParser.decodeFromString(ApiError.serializer(), raw)
        error.errors?.firstOrNull()?.msg ?: error.message ?: fallback
    } catch (e: Exception) {
        fallback
    }
}

fun <T> Resource<BaseResponse<T>>.unwrap(): Resource<T> = when (this) {
    is Resource.Success -> data.data?.let { Resource.Success(it) }
        ?: Resource.Error(data.message ?: "Data kosong dari server")
    is Resource.Error -> this
}