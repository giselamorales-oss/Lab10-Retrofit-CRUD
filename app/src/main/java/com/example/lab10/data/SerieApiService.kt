package com.example.lab10.data

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.Headers
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

interface SerieApiService {

    @GET("producto/")
    suspend fun selectSeries(): ArrayList<SerieModel>

    @GET("producto/{id}/")
    suspend fun selectSerie(@Path("id") id: String): Response<SerieModel>

    @Headers("Content-Type: application/json")
    @POST("producto/")
    suspend fun insertSerie(@Body serie: SerieModel): Response<SerieModel>

    @PUT("producto/{id}/")
    suspend fun updateSerie(
        @Path("id") id: String,
        @Body serie: SerieModel
    ): Response<SerieModel>

    @DELETE("producto/{id}/")
    suspend fun deleteSerie(@Path("id") id: String): Response<Unit>
}