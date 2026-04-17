package com.example.thenewsapp.api

import com.example.thenewsapp.models.NewsResponse
import com.example.thenewsapp.util.Constants.Companion.API_KEY
import retrofit2.Response
import retrofit2.http.GET
import retrofit2.http.Query

interface NewsApi {

    @GET("latest")
    suspend fun getHeadlines(
        @Query("country") country: String = "us",
        @Query("category") category: String = "top",
        @Query("page") page: String? = null,
        @Query("apikey") apiKey: String = API_KEY
    ): Response<NewsResponse>

    @GET("news")
    suspend fun searchForNews(
        @Query("q") searchQuery: String,
        @Query("page") page: String? = null,
        @Query("apikey") apiKey: String = API_KEY
    ): Response<NewsResponse>
}
