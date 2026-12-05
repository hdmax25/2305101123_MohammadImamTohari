package com.example.mywebserviceapp

import retrofit2.Call
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

data class ServisItem(
    val id: Int,
    val namaPelanggan: String,
    val perangkat: String,
    val keluhan: String,
    val statusServis: String
)

data class PostRequest(
    val namaPelanggan: String,
    val perangkat: String,
    val keluhan: String,
    val statusServis: String
)

data class ApiResponse(
    val message: String,
    val data: List<ServisItem>?
)

interface ApiService {
    @GET("api/data")
    fun getData(): Call<ApiResponse>

    @POST("api/data")
    fun postData(@Body request: PostRequest): Call<ApiResponse>

    @PUT("api/data/{id}")
    fun updateData(
        @Path("id") id: Int,
        @Body request: PostRequest
    ): Call<ApiResponse>

    @DELETE("api/data/{id}")
    fun deleteData(@Path("id") id: Int): Call<ApiResponse>
}
