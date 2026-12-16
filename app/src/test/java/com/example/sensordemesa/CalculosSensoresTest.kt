package com.example.sensordemesa

import org.junit.Assert.*
import org.junit.Test

class CalculosSensoresTest {
    @Test fun gravedadConstanteNoEsMovimiento() {
        val detector = DetectorMovimiento()
        for (i in 1..100) detector.actualizar(0f, 0f, 9.81f, i * 20_000_000L)
        assertFalse(detector.hay_movimiento)
        assertEquals(0f, detector.intensidad, 0.01f)
    }

    @Test fun impulsoSeDetectaYLuegoSeEstabiliza() {
        val detector = DetectorMovimiento()
        detector.actualizar(0f, 0f, 9.81f, 20_000_000L)
        detector.actualizar(5f, 0f, 9.81f, 40_000_000L)
        assertTrue(detector.hay_movimiento)
        for (i in 3..200) detector.actualizar(0f, 0f, 9.81f, i * 20_000_000L)
        assertFalse(detector.hay_movimiento)
        assertEquals(0f, detector.intensidad, 0.01f)
    }

    @Test fun reiniciarNoGeneraMovimientoPorLaPosicionInicial() {
        val detector = DetectorMovimiento()
        detector.actualizar(0f, 0f, 9.81f, 20_000_000L)
        detector.reiniciar()
        detector.actualizar(9.81f, 0f, 0f, 60_000_000L)
        assertFalse(detector.hay_movimiento)
        assertEquals(0f, detector.intensidad, 0.01f)
    }

    @Test fun pausaLargaNoGeneraUnSaltoDeMovimiento() {
        val detector = DetectorMovimiento()
        detector.actualizar(0f, 0f, 9.81f, 20_000_000L)
        detector.actualizar(9.81f, 0f, 0f, 2_000_000_000L)
        assertFalse(detector.hay_movimiento)
    }

}
