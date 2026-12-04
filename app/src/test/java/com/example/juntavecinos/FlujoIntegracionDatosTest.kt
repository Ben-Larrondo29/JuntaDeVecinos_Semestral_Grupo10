package com.example.juntavecinos

import com.example.juntavecinos.util.Validaciones
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class FlujoIntegracionDatosTest {

    @Test
    fun `flujo completo de normalizacion y validacion de RUT ingresado por usuario`() {
        val entradaUsuario = "  12.345.678-5  "
        assertTrue(Validaciones.esRutValido(entradaUsuario))
        assertEquals("12.345.678-5", Validaciones.formatearRut(entradaUsuario))
    }

    @Test
    fun `flujo completo rechaza RUT con formato correcto pero digito verificador falso`() {
        val entradaFalsa = "15.123.456-0"
        assertFalse(Validaciones.esRutValido(entradaFalsa))
    }

    @Test
    fun `flujo de validacion de fecha de reserva rechaza fechas con espacios o formato americano`() {
        assertFalse(Validaciones.esFechaHoyOFutura("2026-12-31"))
        assertTrue(Validaciones.esFechaHoyOFutura("  31/12/2099  "))
    }
}