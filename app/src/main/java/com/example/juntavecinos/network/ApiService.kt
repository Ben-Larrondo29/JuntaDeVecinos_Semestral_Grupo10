package com.example.juntavecinos.network

import retrofit2.Response
import retrofit2.http.*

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
}