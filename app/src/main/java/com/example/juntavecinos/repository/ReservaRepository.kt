package com.example.juntavecinos.repository

import android.util.Log
import com.example.juntavecinos.dao.ReservaDao
import com.example.juntavecinos.model.Reserva
import com.example.juntavecinos.network.ReservaApi
import com.example.juntavecinos.network.RetrofitClient
import kotlinx.coroutines.flow.Flow

class ReservaRepository(private val reservaDao: ReservaDao) {

    val todasLasReservas: Flow<List<Reserva>> = reservaDao.obtenerTodasLasReservas()

    suspend fun sincronizarDesdeBackend() {
        try {
            val response = RetrofitClient.api.listarReservas()
            if (response.isSuccessful) {
                val remotas = response.body().orEmpty()
                remotas.forEach { api ->
                    reservaDao.insertarReserva(
                        Reserva(
                            id = api.id ?: 0,
                            nombreVecino = api.nombreVecino,
                            rutVecino = api.rutVecino,
                            fecha = api.fecha,
                            horaInicio = api.horaInicio,
                            horaFin = api.horaFin,
                            motivo = api.motivo,
                            estado = api.estado
                        )
                    )
                }
            }
        } catch (e: Exception) {
            Log.e("ReservaRepo", "Error al sincronizar reservas: ${e.message}")
        }
    }

    suspend fun insertarReserva(reserva: Reserva) {
        try {
            val payload = ReservaApi(
                id = null,
                nombreVecino = reserva.nombreVecino,
                rutVecino = reserva.rutVecino,
                fecha = reserva.fecha,
                horaInicio = reserva.horaInicio,
                horaFin = reserva.horaFin,
                motivo = reserva.motivo,
                estado = reserva.estado
            )
            val response = RetrofitClient.api.crearReserva(payload)
            if (response.isSuccessful && response.body() != null) {
                val creada = response.body()!!
                reservaDao.insertarReserva(reserva.copy(id = creada.id ?: 0, estado = creada.estado))
                return
            }
        } catch (e: Exception) {
            Log.e("ReservaRepo", "Error al crear reserva en backend: ${e.message}")
        }
        reservaDao.insertarReserva(reserva)
    }

    suspend fun actualizarReserva(reserva: Reserva) {
        try {
            val response = RetrofitClient.api.cambiarEstadoReserva(
                id = reserva.id,
                body = mapOf("estado" to reserva.estado)
            )
            if (response.isSuccessful) {
                reservaDao.actualizarReserva(reserva)
                return
            }
        } catch (e: Exception) {
            Log.e("ReservaRepo", "Error al actualizar estado en backend: ${e.message}")
        }
        reservaDao.actualizarReserva(reserva)
    }

    suspend fun eliminarReserva(reserva: Reserva) {
        try {
            val response = RetrofitClient.api.eliminarReserva(reserva.id)
            if (response.isSuccessful) {
                reservaDao.eliminarReserva(reserva)
                return
            }
        } catch (e: Exception) {
            Log.e("ReservaRepo", "Error al eliminar reserva en backend: ${e.message}")
        }
        reservaDao.eliminarReserva(reserva)
    }
}