package com.example.juntavecinos

import androidx.compose.material3.ExperimentalMaterial3Api
import com.example.juntavecinos.util.Validaciones
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

class ValidacionesTest {

    // --- PRUEBAS DE RUT CHILENO ---

    @Test
    fun `esRutValido devuelve true para un RUT chileno correcto con puntos y guion`() {
        assertTrue(Validaciones.esRutValido("12.345.678-5"))
    }

    @Test
    fun `esRutValido devuelve true para un RUT valido con digito verificador K`() {
        assertTrue(Validaciones.esRutValido("11.111.112-K"))
        assertTrue(Validaciones.esRutValido("11.111.112-k"))
    }

    @Test
    fun `esRutValido devuelve false cuando el digito verificador es incorrecto`() {
        assertFalse(Validaciones.esRutValido("12.345.678-9"))
    }

    @Test
    fun `esRutValido devuelve false para RUTs demasiado cortos o con caracteres invalidos`() {
        assertFalse(Validaciones.esRutValido(""))
        assertFalse(Validaciones.esRutValido("123-4"))
        assertFalse(Validaciones.esRutValido("abc-1"))
    }

    @Test
    fun `formatearRut estandariza puntos y guion correctamente`() {
        assertEquals("12.345.678-5", Validaciones.formatearRut("123456785"))
        assertEquals("11.111.112-K", Validaciones.formatearRut("11111112k"))
    }

    // --- PRUEBAS DE FECHAS Y CALENDARIO ---

    @Test
    fun `millisAFechaTexto convierte milisegundos UTC a formato dd-MM-yyyy`() {
        val calendarioUtc = Calendar.getInstance(TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(2026, Calendar.DECEMBER, 25, 0, 0, 0)
        }
        val texto = Validaciones.millisAFechaTexto(calendarioUtc.timeInMillis)
        assertEquals("25/12/2026", texto)
    }

    @Test
    fun `esFechaHoyOFutura devuelve true para la fecha de hoy`() {
        val formato = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault())
        val hoyTexto = formato.format(Calendar.getInstance().time)

        assertTrue("La fecha de hoy ($hoyTexto) debe ser válida", Validaciones.esFechaHoyOFutura(hoyTexto))
    }

    @Test
    fun `esFechaHoyOFutura devuelve true para una fecha futura y false para una pasada`() {
        assertTrue(Validaciones.esFechaHoyOFutura("31/12/2099"))
        assertFalse(Validaciones.esFechaHoyOFutura("01/01/2020"))
    }

    @Test
    fun `esFechaHoyOFutura devuelve false para fechas inexistentes o mal formateadas`() {
        assertFalse(Validaciones.esFechaHoyOFutura("32/13/2026"))
        assertFalse(Validaciones.esFechaHoyOFutura("fecha-invalida"))
        assertFalse(Validaciones.esFechaHoyOFutura(""))
    }

    @OptIn(ExperimentalMaterial3Api::class)
    @Test
    fun `soloDiasPresentesOFuturos bloquea anos pasados y permite el ano actual`() {
        val anioActual = Calendar.getInstance().get(Calendar.YEAR)

        assertFalse(Validaciones.soloDiasPresentesOFuturos.isSelectableYear(anioActual - 1))
        assertTrue(Validaciones.soloDiasPresentesOFuturos.isSelectableYear(anioActual))
        assertTrue(Validaciones.soloDiasPresentesOFuturos.isSelectableYear(anioActual + 1))
    }
}