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

    @Test fun nivelInicialUsaLaGravedad() {
        val filtro = FiltroNivel()
        assertFalse(filtro.listo)
        filtro.actualizarAcelerometro(0f, 0f, 9.81f, 20_000_000L)
        assertTrue(filtro.listo)
        assertEquals(0f, filtro.inclinacion, 0.01f)
    }

    @Test fun inclinacionInicialReconoceTreintaGrados() {
        val filtro = FiltroNivel()
        filtro.actualizarAcelerometro(4.905f, 0f, 8.4957f, 20_000_000L)
        assertEquals(30f, filtro.inclinacion, 0.05f)
        assertEquals(30f, filtro.lateral, 0.05f)
    }

    @Test fun giroscopioCambiaElNivelSinNuevasMuestrasDeAcelerometro() {
        val filtro = FiltroNivel()
        filtro.actualizarAcelerometro(0f, 0f, 9.81f, 20_000_000L)
        filtro.actualizarGiroscopio(1f, 0f, 0f, 20_000_000L)
        for (i in 2..51) filtro.actualizarGiroscopio(1f, 0f, 0f, i * 20_000_000L)
        // 1 rad/s durante 1 segundo = aproximadamente 57,3 grados.
        assertEquals(57.3f, filtro.inclinacion, 0.1f)
    }

    @Test fun acelerometroCorrigeLaDeriva() {
        val filtro = FiltroNivel()
        filtro.actualizarAcelerometro(4.905f, 0f, 8.4957f, 20_000_000L)
        for (i in 2..200) filtro.actualizarAcelerometro(0f, 0f, 9.81f, i * 20_000_000L)
        assertEquals(0f, filtro.inclinacion, 0.1f)
    }

    @Test fun bocaAbajoNoEsNiveladoConPantallaHaciaArriba() {
        val filtro = FiltroNivel()
        filtro.actualizarAcelerometro(0f, 0f, -9.81f, 20_000_000L)
        assertEquals(180f, filtro.inclinacion, 0.01f)
    }

    @Test fun noInicializaConUnaSacudidaFuerte() {
        val filtro = FiltroNivel()
        filtro.actualizarAcelerometro(20f, 0f, 0f, 20_000_000L)
        assertFalse(filtro.listo)
    }

    @Test fun pausaLargaNoIntegraElTiempoEnSegundoPlano() {
        val filtro = FiltroNivel()
        filtro.actualizarAcelerometro(0f, 0f, 9.81f, 20_000_000L)
        filtro.actualizarGiroscopio(1f, 0f, 0f, 20_000_000L)
        filtro.actualizarGiroscopio(1f, 0f, 0f, 2_000_000_000L)
        assertEquals(0f, filtro.inclinacion, 0.01f)
    }
}
