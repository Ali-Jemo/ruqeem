package com.example.data.remote

import androidx.compose.runtime.Immutable
import com.example.domain.CalculationMethod
import com.squareup.moshi.JsonClass
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query

@JsonClass(generateAdapter = true)
data class AladhanResponse(
    val code: Int,
    val status: String,
    val data: AladhanDataDto? = null
)

@JsonClass(generateAdapter = true)
data class AladhanDataDto(
    val timings: AladhanTimingsDto? = null,
    val date: AladhanDateDto? = null
)

@JsonClass(generateAdapter = true)
data class AladhanTimingsDto(
    val Fajr: String? = null,
    val Sunrise: String? = null,
    val Dhuhr: String? = null,
    val Asr: String? = null,
    val Maghrib: String? = null,
    val Isha: String? = null,
    val Midnight: String? = null
)

@JsonClass(generateAdapter = true)
data class AladhanDateDto(
    val hijri: AladhanHijriDto? = null
)

@JsonClass(generateAdapter = true)
data class AladhanHijriDto(
    val day: String? = null,
    val year: String? = null,
    val month: AladhanHijriMonthDto? = null
)

@JsonClass(generateAdapter = true)
data class AladhanHijriMonthDto(
    val ar: String? = null
)

@Immutable
data class AladhanVerificationResult(
    val fajr: String,
    val sunrise: String,
    val dhuhr: String,
    val asr: String,
    val maghrib: String,
    val isha: String,
    val hijriLabelAr: String
)

/**
 * Clean-room open public API client for Aladhan.com (zero API key, zero tracking).
 * Used as an optional live verification check alongside Raqeem's offline astronomical engine.
 */
interface AladhanApiService {

    @GET("timings/{dateDdMmYyyy}")
    suspend fun getTimings(
        @Path("dateDdMmYyyy") dateDdMmYyyy: String,
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("method") method: Int
    ): AladhanResponse

    companion object {
        private const val BASE_URL = "https://api.aladhan.com/v1/"

        fun aladhanMethodId(method: CalculationMethod): Int = when (method) {
            CalculationMethod.JAFARI -> 0
            CalculationMethod.JAFARI_LEVA -> 0
            CalculationMethod.TEHRAN -> 7
            CalculationMethod.KARACHI -> 1
            CalculationMethod.ISNA -> 2
            CalculationMethod.MWL -> 3
            CalculationMethod.UMM_AL_QURA -> 4
            CalculationMethod.EGYPT -> 5
        }

        fun create(): AladhanApiService = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(NetworkClients.okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(NetworkClients.moshi))
            .build()
            .create(AladhanApiService::class.java)
    }
}
