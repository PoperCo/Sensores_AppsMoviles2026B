package com.example.sensordemesa

import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.os.SystemClock
import android.view.HapticFeedbackConstants
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity(), SensorEventListener {
    private lateinit var txt_tapa: TextView
    private lateinit var txt_estado: TextView
    private lateinit var btn_rellenar: Button
    private lateinit var v_salero: SaleroView
    private lateinit var administrador: SensorManager
    private lateinit var estado: EstadoSalero
    private var sensor_acelerometro: Sensor? = null
    private var sensor_proximidad: Sensor? = null
    private var movimiento_disponible = false
    private var proximidad_disponible = false
    private val detector = DetectorMovimiento()
    private val manejador = Handler(Looper.getMainLooper())
    private val terminar_aviso = Runnable { actualizarSalero() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        txt_tapa = findViewById(R.id.txt_tapa)
        txt_tapa.compoundDrawablePadding = (6f * resources.displayMetrics.density).toInt()
        txt_estado = findViewById(R.id.txt_estado)
        btn_rellenar = findViewById(R.id.btn_rellenar)
        v_salero = findViewById(R.id.v_salero)
        administrador = getSystemService(SENSOR_SERVICE) as SensorManager
        sensor_acelerometro = administrador.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        sensor_proximidad = administrador.getDefaultSensor(Sensor.TYPE_PROXIMITY)
        estado = EstadoSalero(getSharedPreferences("salero", MODE_PRIVATE)
            .getInt("cantidad", EstadoSalero.CAPACIDAD))
        v_salero.setOnClickListener { servirSal() }
        btn_rellenar.setOnClickListener {
            estado.rellenar()
            guardarCantidad()
            manejador.removeCallbacks(terminar_aviso)
            v_salero.rellenar()
            actualizarSalero()
            txt_estado.setText(R.string.sal_rellenada)
            manejador.postDelayed(terminar_aviso, 850L)
        }
    }

    override fun onResume() {
        super.onResume()
        detector.reiniciar()
        movimiento_disponible = sensor_acelerometro?.let {
            administrador.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
        } ?: false
        proximidad_disponible = sensor_proximidad?.let {
            administrador.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
        } ?: false
        estado.tapa_cerrada = false
        actualizarSalero()
    }

    override fun onPause() {
        administrador.unregisterListener(this)
        manejador.removeCallbacks(terminar_aviso)
        v_salero.detenerAnimacion()
        guardarCantidad()
        super.onPause()
    }

    private fun guardarCantidad() {
        getSharedPreferences("salero", MODE_PRIVATE).edit().putInt("cantidad", estado.cantidad).apply()
    }

    private fun servirSal() {
        if (!estado.servir(SystemClock.elapsedRealtime())) return
        guardarCantidad()
        actualizarSalero()
        v_salero.servir()
        v_salero.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY)
        txt_estado.setText(R.string.salando)
        manejador.removeCallbacks(terminar_aviso)
        manejador.postDelayed(terminar_aviso, 850L)
    }

    private fun actualizarSalero() {
        txt_tapa.setText(when {
            !proximidad_disponible -> R.string.tapa_no_disponible
            estado.tapa_cerrada -> R.string.tapa_cerrada
            else -> R.string.tapa_abierta
        })
        txt_tapa.setBackgroundResource(if (estado.tapa_cerrada) R.drawable.bg_tapa_cerrada else R.drawable.bg_etiqueta)
        txt_tapa.setTextColor(getColor(if (estado.tapa_cerrada) R.color.blanco else R.color.texto))
        txt_tapa.setCompoundDrawablesRelativeWithIntrinsicBounds(if (estado.tapa_cerrada) R.drawable.ic_candado else 0, 0, 0, 0)
        txt_tapa.setTypeface(null, if (estado.tapa_cerrada) android.graphics.Typeface.BOLD else android.graphics.Typeface.NORMAL)
        txt_estado.setText(when {
            estado.tapa_cerrada -> R.string.cerrado_titulo
            estado.cantidad == 0 -> R.string.vacio_titulo
            !movimiento_disponible -> R.string.ayuda_boton
            else -> R.string.listo
        })
        v_salero.isEnabled = estado.cantidad > 0 && !estado.tapa_cerrada
        v_salero.contentDescription = getString(when {
            estado.tapa_cerrada -> R.string.salero_cerrado_descripcion
            estado.cantidad == 0 -> R.string.salero_vacio_descripcion
            else -> R.string.salero_descripcion
        })
        v_salero.actualizar(estado.cantidad.toFloat() / EstadoSalero.CAPACIDAD, estado.tapa_cerrada)
    }

    override fun onSensorChanged(evento: SensorEvent) {
        if (evento.sensor.type == Sensor.TYPE_PROXIMITY) {
            val cerrada = evento.values[0] < minOf(evento.sensor.maximumRange, 5f)
            if (cerrada != estado.tapa_cerrada) {
                estado.tapa_cerrada = cerrada
                if (cerrada) v_salero.detenerAnimacion()
                manejador.removeCallbacks(terminar_aviso)
                actualizarSalero()
            }
        } else if (evento.sensor.type == Sensor.TYPE_ACCELEROMETER) {
            detector.actualizar(evento.values[0], evento.values[1], evento.values[2], evento.timestamp)
            v_salero.mover(evento.values[0], detector.intensidad)
            if (detector.hay_sacudida) servirSal()
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, exactitud: Int) = Unit
}
