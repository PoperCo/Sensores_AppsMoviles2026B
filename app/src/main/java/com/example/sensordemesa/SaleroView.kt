package com.example.sensordemesa

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.LinearGradient
import android.graphics.Paint
import android.graphics.Path
import android.graphics.RectF
import android.graphics.Shader
import android.graphics.Typeface
import android.os.SystemClock
import android.util.AttributeSet
import android.view.View
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sin
import kotlin.random.Random

// Frasco grande, sal que se desplaza y partículas con velocidad y gravedad.
class SaleroView @JvmOverloads constructor(
    contexto: Context, atributos: AttributeSet? = null
) : View(contexto, atributos) {
    private val pincel = Paint(Paint.ANTI_ALIAS_FLAG)
    private val rectangulo = RectF()
    private val frasco = Path()
    private val sal = Path()
    private val distribucion = DistribucionSal()
    private var gravedad_x_objetivo = 0f
    private var gravedad_y_objetivo = 1f
    private var gravedad_x_actual = 0f
    private var gravedad_y_actual = 1f
    private val letra = Typeface.create("sans-serif-medium", Typeface.NORMAL)
    private val vidrio = LinearGradient(30f, 0f, 330f, 0f,
        intArrayOf(Color.rgb(197, 204, 192), Color.rgb(248, 249, 238),
            Color.rgb(232, 236, 222), Color.rgb(187, 197, 185)),
        floatArrayOf(0f, 0.13f, 0.72f, 1f), Shader.TileMode.CLAMP)
    private val metal = LinearGradient(65f, 0f, 295f, 0f,
        intArrayOf(Color.rgb(117, 130, 115), Color.rgb(225, 229, 210),
            Color.rgb(158, 174, 151), Color.rgb(107, 123, 106)),
        floatArrayOf(0f, 0.3f, 0.75f, 1f), Shader.TileMode.CLAMP)
    private val part_x = FloatArray(96)
    private val part_y = FloatArray(96)
    private val part_vx = FloatArray(96)
    private val part_vy = FloatArray(96)
    private val part_vida = FloatArray(96)
    private var siguiente_particula = 0
    private var proporcion = 1f
    private var tapa_cerrada = false
    private var fuerza = 0f
    private var ultimo_movimiento = 0L
    private var ultimo_cuadro = 0L
    private var inclinacion_objetivo = 0f
    private var inclinacion_actual = 0f

    init {
        // Un solo trazado para el cuello, los hombros y la base del frasco.
        frasco.moveTo(84f, 133f)
        frasco.lineTo(276f, 133f)
        frasco.cubicTo(280f, 161f, 330f, 175f, 330f, 213f)
        frasco.lineTo(330f, 606f)
        frasco.quadTo(330f, 648f, 292f, 648f)
        frasco.lineTo(68f, 648f)
        frasco.quadTo(30f, 648f, 30f, 606f)
        frasco.lineTo(30f, 213f)
        frasco.cubicTo(30f, 175f, 80f, 161f, 84f, 133f)
        frasco.close()
    }

    fun actualizar(cantidad: Float, cerrada: Boolean) {
        proporcion = cantidad.coerceIn(0f, 1f)
        tapa_cerrada = cerrada
        invalidate()
    }

    fun mover(x: Float, y: Float, intensidad: Float) {
        gravedad_x_objetivo = -x
        gravedad_y_objetivo = y
        inclinacion_objetivo = (-x * 3.5f).coerceIn(-3.5f, 3.5f)
        if (intensidad > 0.2f) {
            fuerza = (intensidad / 3f).coerceIn(0f, 1f)
            ultimo_movimiento = SystemClock.uptimeMillis()
        }
        if (isShown) invalidate()
    }

    fun servir() {
        val ahora = SystemClock.uptimeMillis()
        fuerza = maxOf(fuerza, 0.6f)
        ultimo_movimiento = ahora
        // Se reutiliza un grupo fijo de partículas para evitar crear objetos al dibujar.
        for (i in 0 until 32) {
            val indice = siguiente_particula++ % part_x.size
            part_x[indice] = 108f + (i % 5) * 36f + Random.nextFloat() * 6f
            part_y[indice] = 88f
            part_vx[indice] = gravedad_x_objetivo * 150f + (Random.nextFloat() - 0.5f) * 100f
            part_vy[indice] = gravedad_y_objetivo * 150f - 30f - Random.nextFloat() * 65f
            part_vida[indice] = 1.3f + Random.nextFloat() * 0.25f
        }
        invalidate()
    }

    fun rellenar() = detenerAnimacion()

    fun detenerAnimacion() {
        part_vida.fill(0f)
        fuerza = 0f
        ultimo_cuadro = 0L
        inclinacion_actual = 0f
        inclinacion_objetivo = 0f
        invalidate()
    }

    override fun onDetachedFromWindow() {
        detenerAnimacion()
        super.onDetachedFromWindow()
    }

    override fun onDraw(lienzo: Canvas) {
        super.onDraw(lienzo)
        val ahora = SystemClock.uptimeMillis()
        val segundos = if (ultimo_cuadro == 0L) 0.016f else ((ahora - ultimo_cuadro) / 1000f).coerceIn(0f, 0.032f)
        ultimo_cuadro = ahora
        val impulso = fuerza * exp(-(ahora - ultimo_movimiento) / 220f)
        inclinacion_actual += (inclinacion_objetivo - inclinacion_actual) * 0.15f
        gravedad_x_actual += (gravedad_x_objetivo - gravedad_x_actual) * 0.18f
        gravedad_y_actual += (gravedad_y_objetivo - gravedad_y_actual) * 0.18f
        val angulo = inclinacion_actual + sin(ahora / 42f) * impulso * 2.5f

        lienzo.save()
        lienzo.translate(width / 2f, height / 2f)
        // La tapa coincide siempre con el borde superior físico del teléfono.
        val escala = minOf(width / 360f, height / 680f)
        lienzo.scale(escala, escala)
        lienzo.translate(-180f, -340f)
        lienzo.save()
        lienzo.translate(sin(ahora / 37f) * impulso * 4f, sin(ahora / 29f) * impulso * 7f)
        lienzo.rotate(angulo, 180f, 340f)
        pincel.style = Paint.Style.FILL

        // Vidrio y mezcla de granos dentro de su contorno.
        pincel.shader = vidrio
        lienzo.drawPath(frasco, pincel)
        pincel.shader = null
        lienzo.save()
        lienzo.clipPath(frasco)
        if (proporcion > 0f) {
            distribucion.actualizar(gravedad_x_actual, gravedad_y_actual, proporcion)
            sal.reset()
            if (distribucion.cantidad_puntos > 0) {
                sal.moveTo(distribucion.puntos[0], distribucion.puntos[1])
                for (i in 1 until distribucion.cantidad_puntos) {
                    sal.lineTo(distribucion.puntos[i * 2], distribucion.puntos[i * 2 + 1])
                }
                sal.close()
            }
            pincel.color = Color.rgb(249, 244, 222)
            lienzo.drawPath(sal, pincel)
            lienzo.save()
            lienzo.clipPath(sal)
            for (i in 0 until 700) {
                val x = 37f + (i * 53 % 286)
                val y = 150f + (i * 37 % 490) + sin(ahora / 60f + i) * impulso * 5f
                pincel.color = if (i % 3 == 0) Color.rgb(218, 207, 175) else Color.WHITE
                lienzo.drawCircle(x, y, if (i % 2 == 0) 1.5f else 1f, pincel)
            }
            lienzo.restore()
        }
        lienzo.restore()
        pincel.style = Paint.Style.STROKE
        pincel.strokeWidth = 2f
        pincel.color = Color.rgb(164, 178, 159)
        lienzo.drawPath(frasco, pincel)
        pincel.style = Paint.Style.FILL

        // Reflejos y etiqueta, sin información técnica.
        redondeado(lienzo, 44f, 212f, 54f, 581f, 5f, Color.argb(140, 255, 255, 255))
        redondeado(lienzo, 310f, 233f, 315f, 570f, 2f, Color.argb(70, 255, 255, 255))
        redondeado(lienzo, 82f, 343f, 278f, 453f, 16f, Color.rgb(153, 74, 45))
        pincel.color = Color.rgb(255, 250, 235)
        pincel.textSize = 58f
        pincel.typeface = letra
        pincel.textAlign = Paint.Align.CENTER
        lienzo.drawText(context.getString(R.string.sal_etiqueta), 180f, 419f, pincel)

        // Tapa perforada fija; al cerrar se coloca una cubierta sólida encima.
        redondeado(lienzo, 84f, 124f, 276f, 155f, 7f, Color.rgb(185, 195, 175))
        val tapa_y = 90f
        pincel.shader = metal
        rectangulo.set(65f, tapa_y, 295f, tapa_y + 80f)
        lienzo.drawRoundRect(rectangulo, 15f, 15f, pincel)
        pincel.shader = null
        pincel.color = Color.rgb(218, 224, 203)
        rectangulo.set(65f, tapa_y - 13f, 295f, tapa_y + 20f)
        lienzo.drawOval(rectangulo, pincel)
        pincel.color = Color.rgb(89, 107, 85)
        for (i in 0..4) {
            val x = 108f + i * 36f
            rectangulo.set(x - 5f, tapa_y - 2f, x + 5f, tapa_y + 4f)
            lienzo.drawOval(rectangulo, pincel)
        }
        pincel.color = Color.argb(100, 255, 255, 255)
        for (i in 0..12) lienzo.drawRect(77f + i * 17f, tapa_y + 24f, 80f + i * 17f, tapa_y + 65f, pincel)
        if (tapa_cerrada) {
            // Cubierta opaca: oculta todos los orificios y lleva un candado grande.
            redondeado(lienzo, 56f, 70f, 304f, 176f, 20f, Color.rgb(153, 74, 45))
            pincel.color = Color.rgb(183, 102, 67)
            rectangulo.set(56f, 58f, 304f, 90f)
            lienzo.drawOval(rectangulo, pincel)
            pincel.color = Color.rgb(255, 250, 235)
            pincel.style = Paint.Style.STROKE
            pincel.strokeWidth = 5f
            rectangulo.set(163f, 88f, 197f, 122f)
            lienzo.drawArc(rectangulo, 180f, 180f, false, pincel)
            pincel.style = Paint.Style.FILL
            redondeado(lienzo, 154f, 106f, 206f, 143f, 7f, Color.rgb(255, 250, 235))
            pincel.color = Color.rgb(153, 74, 45)
            lienzo.drawCircle(180f, 120f, 4f, pincel)
            lienzo.drawRect(177f, 120f, 183f, 133f, pincel)
            pincel.color = Color.rgb(122, 55, 32)
            lienzo.drawRect(65f, 163f, 295f, 168f, pincel)
        }
        lienzo.restore()

        // Las partículas salen del frasco y recorren el área completa de la pantalla.
        var hay_particulas = false
        for (i in part_vida.indices) {
            if (part_vida[i] <= 0f) continue
            part_vida[i] -= segundos
            part_vx[i] += gravedad_x_actual * 520f * segundos
            part_vy[i] += gravedad_y_actual * 520f * segundos
            part_x[i] += part_vx[i] * segundos
            part_y[i] += part_vy[i] * segundos
            hay_particulas = true
            pincel.color = Color.rgb(176, 156, 112)
            lienzo.drawCircle(part_x[i], part_y[i], 2f, pincel)
            pincel.color = Color.rgb(255, 253, 243)
            lienzo.drawCircle(part_x[i] - 0.4f, part_y[i] - 0.4f, 1.25f, pincel)
        }
        lienzo.restore()
        val asentando = abs(gravedad_x_actual - gravedad_x_objetivo) + abs(gravedad_y_actual - gravedad_y_objetivo) > 0.005f
        if (isShown && (hay_particulas || asentando || impulso > 0.02f || abs(inclinacion_actual - inclinacion_objetivo) > 0.02f)) {
            postInvalidateOnAnimation()
        }
    }

    private fun redondeado(lienzo: Canvas, izquierda: Float, arriba: Float, derecha: Float,
                          abajo: Float, radio: Float, color: Int) {
        pincel.color = color
        rectangulo.set(izquierda, arriba, derecha, abajo)
        lienzo.drawRoundRect(rectangulo, radio, radio, pincel)
    }
}
