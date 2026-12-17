package com.example.sensordemesa

import org.junit.Assert.*
import org.junit.Test

class EstadoSaleroTest {
    private fun saleroPreparado(cantidad: Int = EstadoSalero.CAPACIDAD): EstadoSalero {
        return EstadoSalero(cantidad).apply {
            actualizarInclinacion(120f, 0L)
            actualizarInclinacion(120f, 250L)
        }
    }

    @Test fun unaPizcaConsumeSal() {
        val salero = saleroPreparado()
        assertTrue(salero.servir(1000L))
        assertEquals(EstadoSalero.CAPACIDAD - 1, salero.cantidad)
    }

    @Test fun tapaCerradaImpideServir() {
        val salero = saleroPreparado()
        salero.tapa_cerrada = true
        assertFalse(salero.servir(1000L))
        assertEquals(EstadoSalero.CAPACIDAD, salero.cantidad)
        salero.tapa_cerrada = false
        assertTrue(salero.servir(1000L))
    }

    @Test fun unaSacudidaNoVaciaElSaleroInstantaneamente() {
        val salero = saleroPreparado()
        for (tiempo in 1000L..1400L step 20) salero.servir(tiempo)
        assertEquals(EstadoSalero.CAPACIDAD - 1, salero.cantidad)
        assertTrue(salero.servir(1450L))
    }

    @Test fun saleroVacioNoSirveYSePuedeRellenar() {
        val salero = saleroPreparado(1)
        assertTrue(salero.servir(1000L))
        assertFalse(salero.servir(1500L))
        assertEquals(0, salero.cantidad)
        salero.rellenar()
        assertTrue(salero.servir(1500L))
        assertEquals(EstadoSalero.CAPACIDAD - 1, salero.cantidad)
    }

    @Test fun rellenarRespetaLaTapaCerrada() {
        val salero = saleroPreparado(0)
        salero.tapa_cerrada = true
        salero.rellenar()
        assertEquals(EstadoSalero.CAPACIDAD, salero.cantidad)
        assertFalse(salero.servir(1000L))
    }

    @Test fun cantidadGuardadaSeLimitaAlRangoDelSalero() {
        assertEquals(0, EstadoSalero(-1).cantidad)
        assertEquals(EstadoSalero.CAPACIDAD, EstadoSalero(999).cantidad)
    }

    @Test fun dePieNoSirveAunqueSeIntenteMuchasVeces() {
        val salero = EstadoSalero()
        for (tiempo in 0L..3000L step 20L) {
            salero.actualizarInclinacion(0f, tiempo)
            assertFalse(salero.servir(tiempo))
        }
        assertEquals(EstadoSalero.CAPACIDAD, salero.cantidad)
    }

    @Test fun apoyadoPlanoNoSirve() {
        val salero = EstadoSalero()
        salero.actualizarInclinacion(90f, 0L)
        salero.actualizarInclinacion(90f, 1000L)
        assertFalse(salero.servir(1000L))
    }

    @Test fun unPicoDeInclinacionNoAbreElVertido() {
        val salero = EstadoSalero()
        salero.actualizarInclinacion(130f, 1000L)
        salero.actualizarInclinacion(130f, 1100L)
        assertFalse(salero.servir(1100L))
        salero.actualizarInclinacion(0f, 1150L)
        salero.actualizarInclinacion(130f, 1200L)
        assertFalse(salero.servir(1250L))
    }

    @Test fun volverAHorizontalDetieneElVertido() {
        val salero = saleroPreparado()
        assertTrue(salero.inclinado)
        salero.actualizarInclinacion(90f, 1000L)
        assertFalse(salero.servir(1000L))
    }

    @Test fun soloCaePorGravedadCasiBocaAbajo() {
        val salero = saleroPreparado()
        assertFalse(salero.cae_por_gravedad)
        salero.actualizarInclinacion(155f, 1000L)
        assertTrue(salero.cae_por_gravedad)
        salero.tapa_cerrada = true
        assertFalse(salero.servir(1000L))
    }

    @Test fun reiniciarODatosInvalidosImpidenElVertido() {
        val salero = saleroPreparado()
        salero.reiniciarOrientacion()
        assertFalse(salero.servir(1000L))
        salero.actualizarInclinacion(Float.NaN, 2000L)
        assertFalse(salero.servir(2000L))
    }
}
