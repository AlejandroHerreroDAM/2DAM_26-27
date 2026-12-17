package com.example.retrofitoejemplo.data.repositories


import android.util.Log
import coil.network.HttpException
import com.example.retrofitoejemplo.data.commons.DataConstantes
import com.example.retrofitoejemplo.data.commons.ErrorHandler
import com.example.retrofitoejemplo.data.commons.NetworkResult
import com.example.retrofitoejemplo.data.remote.api.CosasApi
import com.example.retrofitoejemplo.domain.model.Cosa
import javax.inject.Inject



class CosasRepository @Inject constructor(
    private val cosasApi: CosasApi
) {
    suspend fun getCosas(): NetworkResult<List<Cosa>> {
        return try {
            val response = cosasApi.getCosas()
            NetworkResult.Success(response)
        } catch (e: HttpException){
            Log.d(DataConstantes.TAG_EVENTS_REPOSITORY, String.format(DataConstantes.LOG_HTTP_ERROR, 1, "error"))
            NetworkResult.Error(ErrorHandler.getErrorMessage(0))
        } catch (e: Exception) {
            Log.d(DataConstantes.TAG_EVENTS_REPOSITORY, String.format(DataConstantes.LOG_NETWORK_ERROR, e.localizedMessage))
            NetworkResult.Error(ErrorHandler.getNetworkErrorMessage(e))
        }
    }
}