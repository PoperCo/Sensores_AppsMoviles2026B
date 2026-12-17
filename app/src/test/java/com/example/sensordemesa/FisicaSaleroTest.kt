package com.example.sensordemesa

import kotlin.math.sin
import org.junit.Assert.*
import org.junit.Test

class FisicaSaleroTest {
    @Test fun reconoceDePieHorizontalYBocaAbajo() {
        val orientacion = OrientacionSalero()
        assertTrue(orientacion.actualizar(0f, 9.81f, 0f, 20_000_000L))
        assertEquals(0f, orientacion.angulo, 0.01f)
        orientacion.reiniciar()
        assertTrue(orientacion.actualizar(0f, 0f, 9.81f, 20_000_000L))
        assertEquals(90f, orientacion.angulo, 0.01f)
        orientacion.reiniciar()
        assertTrue(orientacion.actualizar(0f, -9.81f, 0f, 20_000_000L))
        assertEquals(180f, orientacion.angulo, 0.01f)
    }

    @Test fun agitacionDePieNoConsumeSal() {
        val orientacion = OrientacionSalero()
        val detector = DetectorMovimiento()
        val salero = EstadoSalero()
        var detecto_movimiento = false
        for (i in 1..150) {
            val x = sin(i * 0.7f) * 2f
            val tiempo = i * 20_000_000L
            detector.actualizar(x, 9.81f, 0f, tiempo)
            if (orientacion.actualizar(x, 9.81f, 0f, tiempo)) {
                salero.actualizarInclinacion(orientacion.angulo, tiempo / 1_000_000L)
            }
            if (detector.hay_sacudida) {
                detecto_movimiento = true
                assertFalse(salero.servir(tiempo / 1_000_000L))
            }
        }
        assertTrue(detecto_movimiento)
        assertEquals(EstadoSalero.CAPACIDAD, salero.cantidad)
    }

    @Test fun bocaAbajoPermiteLaSalidaTrasEstabilizarse() {
        val orientacion = OrientacionSalero()
        val salero = EstadoSalero()
        for (i in 1..25) {
            val tiempo = i * 20_000_000L
            assertTrue(orientacion.actualizar(0f, -9.81f, 0f, tiempo))
            salero.actualizarInclinacion(orientacion.angulo, tiempo / 1_000_000L)
        }
        assertTrue(salero.cae_por_gravedad)
        assertTrue(salero.servir(1000L))
    }

    @Test fun unaSacudidaFuerteNoSeHacePasarPorUnaInversion() {
        val orientacion = OrientacionSalero()
        assertTrue(orientacion.actualizar(0f, 9.81f, 0f, 20_000_000L))
        orientacion.actualizar(0f, -35f, 0f, 40_000_000L)
        assertEquals(0f, orientacion.angulo, 0.01f)
    }

    @Test fun datosFuertesProlongadosCaducanLaOrientacion() {
        val orientacion = OrientacionSalero()
        assertTrue(orientacion.actualizar(0f, -9.81f, 0f, 20_000_000L))
        assertFalse(orientacion.actualizar(0f, -35f, 0f, 400_000_000L))
    }

    @Test fun mantieneLaCantidadVisibleAlInclinarOInvertir() {
        val distribucion = DistribucionSal()
        val direcciones = arrayOf(0f to 1f, 1f to 0f, 0f to -1f, 0.7f to -0.7f)
        for (cantidad in listOf(0.1f, 0.5f, 1f)) {
            val objetivo = distribucion.area_total * cantidad * 0.88f
            for ((x, y) in direcciones) {
                distribucion.actualizar(x, y, cantidad)
                assertEquals(objetivo, distribucion.area_sal, distribucion.area_total * 0.001f)
            }
        }
    }

    @Test fun laSalCambiaDelFondoAlCuelloAlInvertir() {
        val distribucion = DistribucionSal()
        distribucion.actualizar(0f, 1f, 0.15f)
        val media_de_pie = (0 until distribucion.cantidad_puntos).map { distribucion.puntos[it * 2 + 1] }.average()
        distribucion.actualizar(0f, -1f, 0.15f)
        val media_invertida = (0 until distribucion.cantidad_puntos).map { distribucion.puntos[it * 2 + 1] }.average()
        assertTrue(media_de_pie > 500.0)
        assertTrue(media_invertida < 300.0)
    }

    @Test fun unSaleroVacioNoDibujaSal() {
        val distribucion = DistribucionSal()
        distribucion.actualizar(0f, -1f, 0f)
        assertEquals(0, distribucion.cantidad_puntos)
        assertEquals(0f, distribucion.area_sal, 0f)
    }
}
