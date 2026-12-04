package com.example.juntavecinos.network

import retrofit2.Response
import retrofit2.http.*

data class ReservaApi(
    val id: Int? = null,
    val nombreVecino: String,
    val rutVecino: String,
    val fecha: String,
    val horaInicio: String,
    val horaFin: String,
    val motivo: String,
    val estado: String = "PENDIENTE"
)

interface ApiService {

    // Vecinos
    @GET("vecinos")
    suspend fun listarVecinos(): Response<List<VecinoApi>>

    @GET("vecinos/{rut}")
    suspend fun buscarVecino(@Path("rut") rut: String): Response<VecinoApi>

    @POST("vecinos")
    suspend fun crearVecino(@Body vecino: VecinoApi): Response<VecinoApi>

    @PUT("vecinos/{rut}")
    suspend fun actualizarVecino(@Path("rut") rut: String, @Body vecino: VecinoApi): Response<VecinoApi>

    @DELETE("vecinos/{rut}")
    suspend fun eliminarVecino(@Path("rut") rut: String): Response<Unit>

    // Administradores
    @GET("administradores")
    suspend fun listarAdmins(): Response<List<AdminApi>>

    @POST("administradores")
    suspend fun crearAdmin(@Body admin: AdminApi): Response<AdminApi>

    @POST("administradores/login")
    suspend fun loginAdmin(@Body credenciales: LoginRequestApi): Response<AdminApi>

    // Reservas
    @GET("reservas")
    suspend fun listarReservas(): Response<List<ReservaApi>>

    @POST("reservas")
    suspend fun crearReserva(@Body reserva: ReservaApi): Response<ReservaApi>

    @PUT("reservas/{id}/estado")
    suspend fun cambiarEstadoReserva(
        @Path("id") id: Int,
        @Body body: Map<String, String>
    ): Response<ReservaApi>

    @DELETE("reservas/{id}")
    suspend fun eliminarReserva(@Path("id") id: Int): Response<Unit>
}