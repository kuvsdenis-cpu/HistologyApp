package com.vet.histology.sync

import retrofit2.http.*

interface DataSyncService {
    @GET("data/{path}")
    suspend fun getData(
        @Path("path") path: String,
        @Header("Authorization") auth: String
    ): String

    @PUT("data/{path}")
    suspend fun putData(
        @Path("path") path: String,
        @Header("Authorization") auth: String,
        @Body body: String
    ): retrofit2.Response<Unit>

    @DELETE("data/{path}")
    suspend fun deleteData(
        @Path("path") path: String,
        @Header("Authorization") auth: String
    ): retrofit2.Response<Unit>
}