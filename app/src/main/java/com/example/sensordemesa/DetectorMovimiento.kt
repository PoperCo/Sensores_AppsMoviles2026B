package com.example.sensordemesa

import kotlin.math.exp
import kotlin.math.sqrt

// Filtro de gravedad independiente de la frecuencia real de las lecturas.
class DetectorMovimiento {
    private val gravedad = FloatArray(3)
    private var tiempo_anterior = 0L
    private var tiempo_movimiento = 0L
    var intensidad = 0f
        private set
    var hay_movimiento = false
        private set

    // Responde a una sacudida suave sin tomar el ruido normal como una pizca.
    val hay_sacudida: Boolean
        get() = intensidad >= 1.2f

    fun reiniciar() {
        tiempo_anterior = 0L
        tiempo_movimiento = 0L
        intensidad = 0f
        hay_movimiento = false
    }

    fun actualizar(x: Float, y: Float, z: Float, tiempo: Long) {
        val lectura = floatArrayOf(x, y, z)
        if (tiempo_anterior == 0L || tiempo - tiempo_anterior > 500_000_000L) {
            lectura.copyInto(gravedad)
            tiempo_anterior = tiempo
            tiempo_movimiento = 0L
            intensidad = 0f
            hay_movimiento = false
            return
        }
        val segundos = (tiempo - tiempo_anterior) / 1_000_000_000f
        tiempo_anterior = tiempo
        if (segundos <= 0f) return
        val alfa = exp(-segundos / 0.35f)
        var suma = 0f
        for (i in 0..2) {
            gravedad[i] = alfa * gravedad[i] + (1f - alfa) * lectura[i]
            val lineal = lectura[i] - gravedad[i]
            suma += lineal * lineal
        }
        intensidad = sqrt(suma)
        if (intensidad > 1.5f) tiempo_movimiento = tiempo
        // Mantiene el aviso visible durante 0,7 segundos después del movimiento.
        hay_movimiento = tiempo_movimiento != 0L && tiempo - tiempo_movimiento < 700_000_000L
    }
}
