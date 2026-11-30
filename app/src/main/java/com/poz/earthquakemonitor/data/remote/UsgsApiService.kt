package com.poz.earthquakemonitor.data.remote

import com.poz.earthquakemonitor.data.remote.dto.FeatureCollectionDto
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Query
import java.util.concurrent.TimeUnit

interface UsgsApiService {

    @GET("fdsnws/event/1/query")
    suspend fun queryEarthquakes(
        @Query("format") format: String = "geojson",
        @Query("starttime") startTime: String,
        @Query("endtime") endTime: String? = null,
        @Query("minmagnitude") minMagnitude: Double,
        @Query("orderby") orderBy: String = "time",
        @Query("limit") limit: Int = 200,
    ): FeatureCollectionDto

    companion object {
        private const val BASE_URL = "https://earthquake.usgs.gov/"

        fun create(): UsgsApiService {
            val logging = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }
            val client = OkHttpClient.Builder()
                .addInterceptor(logging)
                .connectTimeout(20, TimeUnit.SECONDS)
                .readTimeout(30, TimeUnit.SECONDS)
                .build()
            return Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(UsgsApiService::class.java)
        }
    }
}
