package com.example.data.network

import com.example.security.AppSecurityGuard
import com.example.security.SecurityEventType
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.ConnectionSpec
import okhttp3.OkHttpClient
import retrofit2.Retrofit
import retrofit2.converter.moshi.MoshiConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path
import retrofit2.http.Query
import java.io.IOException
import java.util.concurrent.TimeUnit

@JsonClass(generateAdapter = true)
data class AlAdhanResponse(
    val code: Int,
    val data: AlAdhanData?
)

@JsonClass(generateAdapter = true)
data class AlAdhanData(
    val timings: AlAdhanTimings?,
    val date: AlAdhanDate?,
    val meta: AlAdhanMeta? = null
)

@JsonClass(generateAdapter = true)
data class AlAdhanMeta(
    val timezone: String? = null
)

@JsonClass(generateAdapter = true)
data class AlAdhanTimings(
    val Fajr: String,
    val Sunrise: String,
    val Dhuhr: String,
    val Asr: String,
    val Maghrib: String,
    val Isha: String
)

@JsonClass(generateAdapter = true)
data class AlAdhanDate(
    val readable: String?,
    val hijri: AlAdhanHijri?
)

@JsonClass(generateAdapter = true)
data class AlAdhanHijri(
    val day: String?,
    val year: String?,
    val month: AlAdhanHijriMonth?
)

@JsonClass(generateAdapter = true)
data class AlAdhanHijriMonth(
    val en: String?,
    val ar: String?
)

@JsonClass(generateAdapter = true)
data class AlQuranResponse(
    val code: Int,
    val data: List<AlQuranEditionData>?
)

@JsonClass(generateAdapter = true)
data class AlQuranEditionData(
    val number: Int?,
    val englishName: String?,
    val ayahs: List<AlQuranAyahDto>?
)

@JsonClass(generateAdapter = true)
data class AlQuranAyahDto(
    val numberInSurah: Int,
    val text: String
)

interface AlAdhanApi {
    @GET("v1/timings/{date}")
    suspend fun getTimings(
        @Path("date") date: String,
        @Query("latitude") latitude: Double,
        @Query("longitude") longitude: Double,
        @Query("method") method: Int
    ): AlAdhanResponse
}

interface AlQuranApi {
    @GET("v1/surah/{number}/editions/quran-uthmani,en.sahih")
    suspend fun getSurahWithTranslation(
        @Path("number") surahNumber: Int
    ): AlQuranResponse
}

object NetworkModule {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val okHttpClient: OkHttpClient = OkHttpClient.Builder()
        .connectionSpecs(listOf(ConnectionSpec.MODERN_TLS))
        .followRedirects(true)
        .followSslRedirects(false)
        .connectTimeout(12, TimeUnit.SECONDS)
        .readTimeout(15, TimeUnit.SECONDS)
        .writeTimeout(12, TimeUnit.SECONDS)
        .callTimeout(25, TimeUnit.SECONDS)
        .addInterceptor { chain ->
            val request = chain.request()
            val url = request.url.toString()
            if (!AppSecurityGuard.isTrustedHttpsUrl(url, AppSecurityGuard.TRUSTED_API_HOSTS)) {
                AppSecurityGuard.recordSecurityEvent(SecurityEventType.UNTRUSTED_URL_BLOCKED)
                throw IOException("Blocked untrusted API host.")
            }
            val response = chain.proceed(request)
            val contentLength = response.body?.contentLength() ?: -1L
            if (contentLength > AppSecurityGuard.MAX_API_RESPONSE_BYTES) {
                response.close()
                AppSecurityGuard.recordSecurityEvent(SecurityEventType.INVALID_INPUT_BLOCKED)
                throw IOException("API response exceeded maximum allowed size.")
            }
            response
        }
        .build()

    val alAdhanApi: AlAdhanApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.aladhan.com/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(AlAdhanApi::class.java)
    }

    val alQuranApi: AlQuranApi by lazy {
        Retrofit.Builder()
            .baseUrl("https://api.alquran.cloud/")
            .client(okHttpClient)
            .addConverterFactory(MoshiConverterFactory.create(moshi))
            .build()
            .create(AlQuranApi::class.java)
    }
}
