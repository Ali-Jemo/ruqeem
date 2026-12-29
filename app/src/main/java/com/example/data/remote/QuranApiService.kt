package com.example.data.remote

import com.squareup.moshi.JsonClass
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

@JsonClass(generateAdapter = true)
data class QuranEditionsResponse(
    val code: Int,
    val status: String,
    val data: List<SurahEditionDto>
)

@JsonClass(generateAdapter = true)
data class SurahEditionDto(
    val number: Int,
    val name: String,
    val ayahs: List<AyahDto>
)

@JsonClass(generateAdapter = true)
data class AyahDto(
    val number: Int,
    val numberInSurah: Int,
    val text: String,
    val audio: String? = null
)

interface QuranApiService {
    @GET("surah/{surahNumber}/editions/quran-uthmani,ar.muyassar,{reciterEdition}")
    suspend fun getSurahWithTafsirAndAudio(
        @Path("surahNumber") surahNumber: Int,
        @Path("reciterEdition") reciterEdition: String
    ): QuranEditionsResponse

    companion object {
        private const val BASE_URL = "https://api.alquran.cloud/v1/"

        fun create(): QuranApiService = Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(NetworkClients.okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(NetworkClients.moshi))
            .build()
            .create(QuranApiService::class.java)
    }
}
