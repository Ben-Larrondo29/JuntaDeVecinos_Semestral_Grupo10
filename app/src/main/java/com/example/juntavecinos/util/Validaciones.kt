package com.example.juntavecinos.util

import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.SelectableDates
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale
import java.util.TimeZone

object Validaciones {

    private fun obtenerFormatoFecha(): SimpleDateFormat {
        return SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).apply {
            isLenient = false
            timeZone = TimeZone.getTimeZone("UTC")
        }
    }

    // Valida formato y dígito verificador real (Módulo 11) de un RUT chileno.

    fun esRutValido(rutIngresado: String): Boolean {
        val limpio = rutIngresado
            .replace(".", "")
            .replace("-", "")
            .replace(" ", "")
            .trim()
            .uppercase()

        if (limpio.length < 8 || limpio.length > 9) return false

        val cuerpoStr = limpio.dropLast(1)
        val dvIngresado = limpio.last()

        val cuerpo = cuerpoStr.toIntOrNull() ?: return false
        if (cuerpo < 1_000_000) return false

        var suma = 0
        var multiplicador = 2
        var numero = cuerpo

        while (numero > 0) {
            suma += (numero % 10) * multiplicador
            numero /= 10
            multiplicador = if (multiplicador == 7) 2 else multiplicador + 1
        }

        val resto = 11 - (suma % 11)
        val dvEsperado = when (resto) {
            11 -> '0'
            10 -> 'K'
            else -> resto.digitToChar()
        }

        return dvIngresado == dvEsperado
    }

    //Formatea el RUT al estándar XX.XXX.XXX-X si es válido.

    fun formatearRut(rutIngresado: String): String {
        val limpio = rutIngresado
            .replace(".", "")
            .replace("-", "")
            .replace(" ", "")
            .trim()
            .uppercase()

        if (limpio.length < 2) return rutIngresado.trim()

        val cuerpo = limpio.dropLast(1)
        val dv = limpio.last()
        val cuerpoFormateado = cuerpo.reversed().chunked(3).joinToString(".").reversed()
        return "$cuerpoFormateado-$dv"
    }

    // Convierte los milisegundos UTC entregados por DatePickerState a dd/MM/yyyy.

    fun millisAFechaTexto(millis: Long): String {
        return obtenerFormatoFecha().format(Date(millis))
    }

    // Calcula el inicio del día de hoy (00:00:00.000) en UTC según la fecha local del dispositivo.
    private fun inicioDeHoyUtcMillis(): Long {
        val hoyLocal = Calendar.getInstance()
        val hoyUtc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(
                hoyLocal.get(Calendar.YEAR),
                hoyLocal.get(Calendar.MONTH),
                hoyLocal.get(Calendar.DAY_OF_MONTH),
                0, 0, 0
            )
            set(Calendar.MILLISECOND, 0)
        }
        return hoyUtc.timeInMillis
    }

    // Verifica que una fecha en texto dd/MM/yyyy sea hoy o posterior.

    fun esFechaHoyOFutura(fechaTexto: String): Boolean {
        return try {
            val fechaParseada = obtenerFormatoFecha().parse(fechaTexto.trim()) ?: return false
            fechaParseada.time >= inicioDeHoyUtcMillis()
        } catch (e: Exception) {
            false
        }
    }

    // Regla para DatePicker de Material 3: bloquea todos los días anteriores a hoy.

    @OptIn(ExperimentalMaterial3Api::class)
    val soloDiasPresentesOFuturos = object : SelectableDates {
        override fun isSelectableDate(utcTimeMillis: Long): Boolean {
            return utcTimeMillis >= inicioDeHoyUtcMillis()
        }

        override fun isSelectableYear(year: Int): Boolean {
            val anioActual = Calendar.getInstance().get(Calendar.YEAR)
            return year >= anioActual
        }
    }
}