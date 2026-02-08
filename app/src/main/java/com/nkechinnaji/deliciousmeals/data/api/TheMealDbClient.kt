package com.nkechinnaji.deliciousmeals.data.api

import com.nkechinnaji.deliciousmeals.BuildConfig
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Provides a configured [TheMealDbApi] instance using the API key from BuildConfig.
 * The key is read at build time from local.properties (gitignored), so it never appears in source.
 */
object TheMealDbClient {

    private const val BASE_URL = "https://www.themealdb.com/api/json/v2/"

    val api: TheMealDbApi by lazy {
        val apiKey = BuildConfig.MEAL_DB_API_KEY
        require(apiKey.isNotEmpty()) {
            "MEAL_DB_API_KEY is missing. Add MEAL_DB_API_KEY=your_key to local.properties (see local.properties.example)."
        }
        val baseUrlWithKey = "$BASE_URL$apiKey/"
        Retrofit.Builder()
            .baseUrl(baseUrlWithKey)
            .client(okHttpClient)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(TheMealDbApi::class.java)
    }

    private val okHttpClient: OkHttpClient
        get() = OkHttpClient.Builder()
            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .apply {
                if (BuildConfig.DEBUG) {
                    addInterceptor(
                        HttpLoggingInterceptor().setLevel(HttpLoggingInterceptor.Level.BODY)
                    )
                }
            }
            .build()
}
