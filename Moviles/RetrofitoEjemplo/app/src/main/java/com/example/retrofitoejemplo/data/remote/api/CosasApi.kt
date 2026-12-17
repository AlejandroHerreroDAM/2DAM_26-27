package com.example.retrofitoejemplo.data.remote.api

import com.example.retrofitoejemplo.domain.model.Cosa
import retrofit2.http.GET

interface CosasApi {

    @GET("api/cosas")
    suspend fun getCosas(): List<Cosa>

}