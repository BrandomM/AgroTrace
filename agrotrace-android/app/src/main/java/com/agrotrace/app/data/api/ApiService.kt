package com.agrotrace.app.data.api

import com.agrotrace.app.data.models.*
import retrofit2.Response
import retrofit2.http.*

/**
 * Interfaz Retrofit que define todos los endpoints de AgroTrace API.
 */
interface ApiService {

    // ─── Autenticación ──────────────────────────────────────────────────────

    @POST("api/auth/register")
    suspend fun register(
        @Body request: RegisterRequest
    ): Response<ApiResponse<AuthData>>

    /**
     * Login usa form-data (x-www-form-urlencoded) porque el backend
     * usa OAuth2PasswordRequestForm de FastAPI.
     */
    @FormUrlEncoded
    @POST("api/auth/login")
    suspend fun login(
        @Field("username") username: String,
        @Field("password") password: String
    ): Response<ApiResponse<AuthData>>

    @GET("api/auth/me")
    suspend fun getMe(): Response<ApiResponse<UserModel>>

    // ─── Lotes (Productor) ──────────────────────────────────────────────────

    @POST("api/lots/")
    suspend fun createLot(
        @Body request: CreateLotRequest
    ): Response<ApiResponse<LotModel>>

    @GET("api/lots/")
    suspend fun getMyLots(): Response<ApiResponse<List<LotModel>>>

    @GET("api/lots/{lot_id}")
    suspend fun getLotDetail(
        @Path("lot_id") lotId: String
    ): Response<ApiResponse<LotModel>>

    @PUT("api/lots/{lot_id}")
    suspend fun updateLot(
        @Path("lot_id") lotId: String,
        @Body request: CreateLotRequest
    ): Response<ApiResponse<LotModel>>

    // ─── Trazabilidad (Productor) ───────────────────────────────────────────

    @POST("api/traceability/{lot_id}/events")
    suspend fun addEvent(
        @Path("lot_id") lotId: String,
        @Body request: CreateEventRequest
    ): Response<ApiResponse<EventModel>>

    @GET("api/traceability/{lot_id}/events")
    suspend fun getLotEvents(
        @Path("lot_id") lotId: String
    ): Response<ApiResponse<List<EventModel>>>

    @DELETE("api/traceability/events/{event_id}")
    suspend fun deleteEvent(
        @Path("event_id") eventId: Int
    ): Response<ApiResponse<Nothing>>

    // ─── Consumidor (público, sin auth) ────────────────────────────────────

    @GET("api/consumer/trace/{lot_id}")
    suspend fun getTrace(
        @Path("lot_id") lotId: String
    ): Response<ApiResponse<LotModel>>
}
