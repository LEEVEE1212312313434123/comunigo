package com.example.comunigo.repository

import android.content.Context
import com.example.comunigo.data.api.ApiClient
import com.example.comunigo.data.api.ApiService
import com.example.comunigo.data.model.RouteEntity
import com.example.comunigo.data.model.RouteMetadata

class MapsRepository(private val context: Context) {

    private val api: ApiService by lazy {
        ApiClient.getClient(context).create(ApiService::class.java)
    }

    suspend fun getSavedRoutes(): Result<List<RouteEntity>> {
        return try {
            val response = api.getRoutes()
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error al cargar rutas: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveRoute(metadata: RouteMetadata): Result<RouteEntity> {
        return try {
            val response = api.saveRoute(metadata)
            if (response.isSuccessful && response.body() != null) {
                Result.success(response.body()!!)
            } else {
                Result.failure(Exception("Error al guardar ruta: ${response.code()}"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}
