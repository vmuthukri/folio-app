package com.foliox.app.data.remote


import com.foliox.app.data.remote.service.FolioXApiService
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object RetrofitClient {
    private const val BASE_URL = "https://api.foliox.co.in/"

    val apiService: FolioXApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FolioXApiService::class.java)
    }
}