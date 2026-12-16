package com.example.sensordemesa

import org.junit.Assert.*
import org.junit.Test

class SensibilidadTest {
    @Test fun unaSacudidaSuaveSigueSiendoDetectada() {
        val detector = DetectorMovimiento()
        detector.actualizar(0f, 0f, 9.81f, 20_000_000L)
        detector.actualizar(1.8f, 0f, 9.81f, 40_000_000L)
        assertTrue(detector.hay_sacudida)
        // Es una aceleración menor que el umbral anterior de 3,2 m/s².
        assertTrue(detector.intensidad < 3.2f)
    }

    @Test fun elRuidoPequenoNoSirveSal() {
        val detector = DetectorMovimiento()
        detector.actualizar(0f, 0f, 9.81f, 20_000_000L)
        for (i in 2..100) {
            detector.actualizar(if (i % 2 == 0) 0.15f else -0.15f, 0f, 9.81f, i * 20_000_000L)
            assertFalse(detector.hay_sacudida)
        }
    }
}
