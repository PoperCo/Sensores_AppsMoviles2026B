package com.example.sensordemesa

import org.junit.Assert.*
import org.junit.Test

class EstadoSaleroTest {
    @Test fun unaPizcaConsumeSal() {
        val salero = EstadoSalero()
        assertTrue(salero.servir(1000L))
        assertEquals(EstadoSalero.CAPACIDAD - 1, salero.cantidad)
    }

    @Test fun tapaCerradaImpideServir() {
        val salero = EstadoSalero()
        salero.tapa_cerrada = true
        assertFalse(salero.servir(1000L))
        assertEquals(EstadoSalero.CAPACIDAD, salero.cantidad)
        salero.tapa_cerrada = false
        assertTrue(salero.servir(1000L))
    }

    @Test fun unaSacudidaNoVaciaElSaleroInstantaneamente() {
        val salero = EstadoSalero()
        for (tiempo in 1000L..1400L step 20) salero.servir(tiempo)
        assertEquals(EstadoSalero.CAPACIDAD - 1, salero.cantidad)
        assertTrue(salero.servir(1450L))
    }

    @Test fun saleroVacioNoSirveYSePuedeRellenar() {
        val salero = EstadoSalero(1)
        assertTrue(salero.servir(1000L))
        assertFalse(salero.servir(1500L))
        assertEquals(0, salero.cantidad)
        salero.rellenar()
        assertTrue(salero.servir(1500L))
        assertEquals(EstadoSalero.CAPACIDAD - 1, salero.cantidad)
    }

    @Test fun rellenarRespetaLaTapaCerrada() {
        val salero = EstadoSalero(0)
        salero.tapa_cerrada = true
        salero.rellenar()
        assertEquals(EstadoSalero.CAPACIDAD, salero.cantidad)
        assertFalse(salero.servir(1000L))
    }

    @Test fun cantidadGuardadaSeLimitaAlRangoDelSalero() {
        assertEquals(0, EstadoSalero(-1).cantidad)
        assertEquals(EstadoSalero.CAPACIDAD, EstadoSalero(999).cantidad)
    }
}
