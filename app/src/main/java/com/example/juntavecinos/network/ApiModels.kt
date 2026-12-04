package com.example.juntavecinos.network

data class VecinoApi(
    val rut: String,
    val nombre: String,
    val direccion: String?,
    val telefono: String?
)

data class AdminApi(
    val usuario: String,
    val clave: String,
    val nombreCompleto: String,
    val cargo: String
)

data class LoginRequestApi(
    val usuario: String,
    val clave: String
)