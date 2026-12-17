package com.example.sensordemesa

import kotlin.math.acos
import kotlin.math.exp
import kotlin.math.sqrt

// El eje Y apunta a la tapa física del teléfono; estar boca abajo invierte ese eje.
class OrientacionSalero {
    private val gravedad = FloatArray(3)
    private var tiempo_anterior = 0L
    private var tiempo_valido = 0L
    private var inicializado = false
    var x = 0f
        private set
    var y = 1f
        private set

    val angulo: Float
        get() = Math.toDegrees(acos(y.coerceIn(-1f, 1f)).toDouble()).toFloat()

    fun reiniciar() {
        tiempo_anterior = 0L
        tiempo_valido = 0L
        inicializado = false
        x = 0f
        y = 1f
    }

    fun actualizar(ax: Float, ay: Float, az: Float, tiempo: Long): Boolean {
        val norma = sqrt(ax * ax + ay * ay + az * az)
        val segundos = ((tiempo - tiempo_anterior) / 1_000_000_000f).coerceIn(0f, 0.1f)
        val pausa = tiempo_anterior != 0L && tiempo - tiempo_anterior > 500_000_000L
        tiempo_anterior = tiempo
        if (pausa) inicializado = false
        // Una aceleración brusca no debe hacerse pasar por un cambio de orientación.
        if (norma in 8f..11.6f) {
            if (!inicializado) {
                gravedad[0] = ax
                gravedad[1] = ay
                gravedad[2] = az
                inicializado = true
            } else {
                val alfa = exp(-segundos / 0.18f)
                gravedad[0] = alfa * gravedad[0] + (1f - alfa) * ax
                gravedad[1] = alfa * gravedad[1] + (1f - alfa) * ay
                gravedad[2] = alfa * gravedad[2] + (1f - alfa) * az
            }
            tiempo_valido = tiempo
        }
        if (!inicializado || tiempo - tiempo_valido > 350_000_000L) return false
        val longitud = sqrt(gravedad.sumOf { (it * it).toDouble() }).toFloat()
        if (longitud < 4f) return false
        x = gravedad[0] / longitud
        y = gravedad[1] / longitud
        return true
    }
}
