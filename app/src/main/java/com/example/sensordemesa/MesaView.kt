package com.example.sensordemesa

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.util.AttributeSet
import android.view.View
import kotlin.math.sqrt

class MesaView @JvmOverloads constructor(
    contexto: Context, atributos: AttributeSet? = null
) : View(contexto, atributos) {
    private val pincel = Paint(Paint.ANTI_ALIAS_FLAG)
    private var lateral = 0f
    private var longitudinal = 0f
    private var listo = false
    private var nivelada = false

    fun actualizar(x: Float, y: Float, disponible: Boolean, centrada: Boolean) {
        lateral = x
        longitudinal = y
        listo = disponible
        nivelada = centrada
        invalidate()
    }

    override fun onDraw(lienzo: Canvas) {
        super.onDraw(lienzo)
        val cx = width / 2f
        val cy = height / 2f
        val radio = minOf(width, height) * 0.44f
        val unidad = resources.displayMetrics.density
        pincel.style = Paint.Style.FILL
        pincel.color = Color.rgb(241, 237, 225)
        lienzo.drawCircle(cx, cy, radio, pincel)
        pincel.style = Paint.Style.STROKE
        pincel.strokeWidth = 1.5f * unidad
        pincel.color = Color.rgb(208, 201, 182)
        lienzo.drawCircle(cx, cy, radio, pincel)
        pincel.strokeWidth = unidad
        lienzo.drawLine(cx - radio * 0.75f, cy, cx + radio * 0.75f, cy, pincel)
        lienzo.drawLine(cx, cy - radio * 0.75f, cx, cy + radio * 0.75f, pincel)
        pincel.strokeWidth = 2f * unidad
        pincel.color = if (listo && nivelada) Color.rgb(72, 100, 74) else Color.rgb(176, 165, 140)
        lienzo.drawCircle(cx, cy, radio * 0.21f, pincel)
        if (!listo) return

        var x = lateral / 30f
        var y = -longitudinal / 30f
        val magnitud = sqrt(x * x + y * y)
        if (magnitud > 1f) {
            x /= magnitud
            y /= magnitud
        }
        val burbuja_x = cx + x * radio * 0.7f
        val burbuja_y = cy + y * radio * 0.7f
        pincel.style = Paint.Style.FILL
        pincel.color = Color.argb(30, 48, 44, 39)
        lienzo.drawCircle(burbuja_x, burbuja_y + 3f * unidad, radio * 0.16f, pincel)
        pincel.color = if (nivelada) Color.rgb(90, 126, 91) else Color.rgb(174, 109, 69)
        lienzo.drawCircle(burbuja_x, burbuja_y, radio * 0.16f, pincel)
        pincel.color = Color.argb(130, 255, 255, 240)
        lienzo.drawCircle(burbuja_x - radio * 0.045f, burbuja_y - radio * 0.055f, radio * 0.04f, pincel)
    }
}
