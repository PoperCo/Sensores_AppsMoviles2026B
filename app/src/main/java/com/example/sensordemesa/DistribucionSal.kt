package com.example.sensordemesa

import kotlin.math.abs
import kotlin.math.sqrt

// Recorta el volumen del frasco con una superficie perpendicular a la gravedad.
// Conserva la cantidad de sal al cambiar de orientación, sin asignar memoria al dibujar.
class DistribucionSal {
    private val contorno = floatArrayOf(
        84f, 133f, 276f, 133f, 286f, 161f, 330f, 213f, 330f, 606f,
        292f, 648f, 68f, 648f, 30f, 606f, 30f, 213f, 74f, 161f
    )
    val puntos = FloatArray(28)
    var cantidad_puntos = 0
        private set
    val area_total = area(contorno, contorno.size / 2)
    val area_sal: Float
        get() = area(puntos, cantidad_puntos)

    fun actualizar(gravedad_x: Float, gravedad_y: Float, cantidad: Float) {
        if (cantidad <= 0f) {
            cantidad_puntos = 0
            return
        }
        var x = gravedad_x
        var y = gravedad_y
        val norma = sqrt(x * x + y * y)
        if (norma < 0.12f) {
            x = 0f
            y = 1f
        } else {
            x /= norma
            y /= norma
        }
        var minimo = Float.POSITIVE_INFINITY
        var maximo = Float.NEGATIVE_INFINITY
        for (i in contorno.indices step 2) {
            val proyeccion = contorno[i] * x + contorno[i + 1] * y
            minimo = minOf(minimo, proyeccion)
            maximo = maxOf(maximo, proyeccion)
        }
        val objetivo = area_total * cantidad.coerceIn(0f, 1f) * 0.88f
        // La búsqueda mantiene el área constante incluso con el frasco de lado o invertido.
        repeat(16) {
            val corte = (minimo + maximo) / 2f
            recortar(x, y, corte)
            if (area_sal > objetivo) minimo = corte else maximo = corte
        }
        recortar(x, y, (minimo + maximo) / 2f)
    }

    private fun recortar(x: Float, y: Float, corte: Float) {
        cantidad_puntos = 0
        var px = contorno[contorno.size - 2]
        var py = contorno[contorno.size - 1]
        var dp = px * x + py * y - corte
        for (i in contorno.indices step 2) {
            val cx = contorno[i]
            val cy = contorno[i + 1]
            val dc = cx * x + cy * y - corte
            if ((dp >= 0f) != (dc >= 0f)) {
                val t = dp / (dp - dc)
                agregar(px + (cx - px) * t, py + (cy - py) * t)
            }
            if (dc >= 0f) agregar(cx, cy)
            px = cx
            py = cy
            dp = dc
        }
    }

    private fun agregar(x: Float, y: Float) {
        puntos[cantidad_puntos * 2] = x
        puntos[cantidad_puntos * 2 + 1] = y
        cantidad_puntos++
    }

    private fun area(vertices: FloatArray, cantidad: Int): Float {
        if (cantidad < 3) return 0f
        var suma = 0f
        for (i in 0 until cantidad) {
            val siguiente = (i + 1) % cantidad
            suma += vertices[i * 2] * vertices[siguiente * 2 + 1] - vertices[siguiente * 2] * vertices[i * 2 + 1]
        }
        return abs(suma) / 2f
    }
}
