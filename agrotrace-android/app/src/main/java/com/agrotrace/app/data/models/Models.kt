package com.agrotrace.app.data.models

import com.google.gson.annotations.SerializedName

// ─── Respuesta genérica de la API ─────────────────────────────────────────────
data class ApiResponse<T>(
    val success: Boolean,
    val message: String,
    val data: T?
)

// ─── Autenticación ────────────────────────────────────────────────────────────
// Nota: el login usa @FormUrlEncoded directamente en ApiService, no un data class.

data class RegisterRequest(
    val username: String,
    val email: String,
    val password: String,
    val role: String,           // "producer" o "consumer"
    @SerializedName("full_name")
    val fullName: String? = null
)

data class AuthData(
    @SerializedName("access_token")
    val accessToken: String,
    @SerializedName("token_type")
    val tokenType: String,
    val user: UserModel
)

data class UserModel(
    val id: Int,
    val username: String,
    val email: String,
    @SerializedName("full_name")
    val fullName: String?,
    val role: String,
    @SerializedName("created_at")
    val createdAt: String
)

// ─── Lotes ────────────────────────────────────────────────────────────────────
data class CreateLotRequest(
    val name: String,
    val description: String? = null,
    val location: String? = null,
    @SerializedName("sowing_date")
    val sowingDate: String? = null,    // ISO 8601: "2024-03-15T08:00:00"
    @SerializedName("harvest_date")
    val harvestDate: String? = null
)

data class LotModel(
    val id: Int,
    @SerializedName("lot_id")
    val lotId: String,
    val name: String,
    val description: String?,
    val location: String?,
    @SerializedName("sowing_date")
    val sowingDate: String?,
    @SerializedName("harvest_date")
    val harvestDate: String?,
    @SerializedName("qr_code_url")
    val qrCodeUrl: String?,
    @SerializedName("producer_id")
    val producerId: Int,
    @SerializedName("created_at")
    val createdAt: String,
    @SerializedName("updated_at")
    val updatedAt: String,
    val events: List<EventModel>? = emptyList(),
    @SerializedName("producer_name")
    val producerName: String? = null
)

// ─── Eventos de Trazabilidad ──────────────────────────────────────────────────
data class CreateEventRequest(
    @SerializedName("event_type")
    val eventType: String,
    val description: String? = null,
    val location: String? = null,
    val timestamp: String? = null
)

data class EventModel(
    val id: Int,
    @SerializedName("lot_id")
    val lotId: String,
    @SerializedName("event_type")
    val eventType: String,
    @SerializedName("event_label")
    val eventLabel: String?,
    val description: String?,
    val location: String?,
    val timestamp: String,
    @SerializedName("producer_id")
    val producerId: Int,
    @SerializedName("created_at")
    val createdAt: String
)

// Tipos de eventos disponibles con sus etiquetas en español
enum class EventType(val value: String, val label: String) {
    SOWING("sowing", "Siembra"),
    FERTILIZATION("fertilization", "Fertilización"),
    IRRIGATION("irrigation", "Riego"),
    PESTICIDE("pesticide", "Aplicación de pesticidas"),
    HARVEST("harvest", "Cosecha"),
    PROCESSING("processing", "Procesamiento"),
    PACKAGING("packaging", "Empaque"),
    TRANSPORT("transport", "Transporte"),
    STORAGE("storage", "Almacenamiento"),
    DISTRIBUTION("distribution", "Distribución");

    companion object {
        fun labels(): Array<String> = values().map { it.label }.toTypedArray()
        fun fromIndex(index: Int): EventType = values()[index]
    }
}
