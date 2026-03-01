package com.deepstudy.browser.data.remote

import com.deepstudy.browser.data.model.SearchResult
import retrofit2.http.GET
import retrofit2.http.Query

interface AhmiaApiService {
    @GET("search/")
    suspend fun search(
        @Query("q") query: String,
        @Query("page") page: Int = 1
    ): List<SearchResult>
}
