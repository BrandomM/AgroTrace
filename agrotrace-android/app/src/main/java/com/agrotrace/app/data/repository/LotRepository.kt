package com.agrotrace.app.data.repository

import com.agrotrace.app.data.api.ApiService
import com.agrotrace.app.data.models.CreateEventRequest
import com.agrotrace.app.data.models.CreateLotRequest
import com.agrotrace.app.data.models.EventModel
import com.agrotrace.app.data.models.LotModel
import com.agrotrace.app.utils.Resource

/**
 * Repositorio de lotes y eventos de trazabilidad.
 */
class LotRepository(private val api: ApiService) {

    // ─── Lotes ──────────────────────────────────────────────────────────────

    suspend fun createLot(request: CreateLotRequest): Resource<LotModel> {
        return try {
            val response = api.createLot(request)
            if (response.isSuccessful && response.body()?.success == true) {
                Resource.Success(response.body()!!.data!!)
            } else {
                Resource.Error(response.body()?.message ?: "Error al crear el lote")
            }
        } catch (e: Exception) {
            Resource.Error("Error de conexión: ${e.localizedMessage}")
        }
    }

    suspend fun getMyLots(): Resource<List<LotModel>> {
        return try {
            val response = api.getMyLots()
            if (response.isSuccessful && response.body()?.success == true) {
                Resource.Success(response.body()!!.data ?: emptyList())
            } else {
                Resource.Error(response.body()?.message ?: "Error al cargar lotes")
            }
        } catch (e: Exception) {
            Resource.Error("Error de conexión: ${e.localizedMessage}")
        }
    }

    suspend fun getLotDetail(lotId: String): Resource<LotModel> {
        return try {
            val response = api.getLotDetail(lotId)
            if (response.isSuccessful && response.body()?.success == true) {
                Resource.Success(response.body()!!.data!!)
            } else {
                Resource.Error(response.body()?.message ?: "Lote no encontrado")
            }
        } catch (e: Exception) {
            Resource.Error("Error de conexión: ${e.localizedMessage}")
        }
    }

    // ─── Eventos ─────────────────────────────────────────────────────────────

    suspend fun addEvent(lotId: String, request: CreateEventRequest): Resource<EventModel> {
        return try {
            val response = api.addEvent(lotId, request)
            if (response.isSuccessful && response.body()?.success == true) {
                Resource.Success(response.body()!!.data!!)
            } else {
                Resource.Error(response.body()?.message ?: "Error al guardar el evento")
            }
        } catch (e: Exception) {
            Resource.Error("Error de conexión: ${e.localizedMessage}")
        }
    }

    // ─── Consumidor ──────────────────────────────────────────────────────────

    suspend fun getTrace(lotId: String): Resource<LotModel> {
        return try {
            val response = api.getTrace(lotId)
            if (response.isSuccessful && response.body()?.success == true) {
                Resource.Success(response.body()!!.data!!)
            } else {
                Resource.Error(response.body()?.message ?: "Producto no encontrado")
            }
        } catch (e: Exception) {
            Resource.Error("Error de conexión: ${e.localizedMessage}")
        }
    }
}
