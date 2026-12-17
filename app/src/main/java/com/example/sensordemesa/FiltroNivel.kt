package com.example.sensordemesa

import kotlin.math.acos
import kotlin.math.atan2
import kotlin.math.exp
import kotlin.math.sqrt

// Estima la dirección de la gravedad: giroscopio para seguir el giro y
// acelerómetro para corregir gradualmente la deriva. No necesita magnetómetro.
class FiltroNivel {
    private val gravedad = floatArrayOf(0f, 0f, 1f)
    private var tiempo_giro = 0L
    private var tiempo_aceleracion = 0L
    var listo = false
        private set

    val lateral: Float
        get() = Math.toDegrees(atan2(gravedad[0], gravedad[2]).toDouble()).toFloat()
    val longitudinal: Float
        get() = Math.toDegrees(atan2(gravedad[1], gravedad[2]).toDouble()).toFloat()
    val inclinacion: Float
        get() = Math.toDegrees(acos(gravedad[2].coerceIn(-1f, 1f)).toDouble()).toFloat()

    fun reiniciar() {
        tiempo_giro = 0L
        tiempo_aceleracion = 0L
        listo = false
    }

    fun actualizarAcelerometro(x: Float, y: Float, z: Float, tiempo: Long) {
        val norma = sqrt(x * x + y * y + z * z)
        // Descarta muestras con aceleración fuerte: no representan bien la gravedad.
        if (norma !in 8f..11.6f) return
        val lectura = floatArrayOf(x / norma, y / norma, z / norma)
        if (!listo) {
            lectura.copyInto(gravedad)
            listo = true
        } else {
            val segundos = ((tiempo - tiempo_aceleracion) / 1_000_000_000f).coerceIn(0f, 0.1f)
            val correccion = 1f - exp(-segundos / 0.5f)
            for (i in 0..2) {
                gravedad[i] = (1f - correccion) * gravedad[i] + correccion * lectura[i]
            }
            normalizar()
        }
        tiempo_aceleracion = tiempo
    }

    fun actualizarGiroscopio(x: Float, y: Float, z: Float, tiempo: Long) {
        val segundos = (tiempo - tiempo_giro) / 1_000_000_000f
        val hay_intervalo = tiempo_giro != 0L && segundos > 0f && segundos <= 0.1f
        tiempo_giro = tiempo
        if (!listo || !hay_intervalo) return
        // El vector observado gira en sentido opuesto al teléfono.
        // Integración para intervalos cortos; los valores del giroscopio están en rad/s.
        val gx = gravedad[0]
        val gy = gravedad[1]
        val gz = gravedad[2]
        gravedad[0] += (gy * z - gz * y) * segundos
        gravedad[1] += (gz * x - gx * z) * segundos
        gravedad[2] += (gx * y - gy * x) * segundos
        normalizar()
    }

    private fun normalizar() {
        val norma = sqrt(gravedad.sumOf { (it * it).toDouble() }).toFloat()
        if (norma > 0.0001f) {
            for (i in 0..2) gravedad[i] /= norma
        }
    }
}
