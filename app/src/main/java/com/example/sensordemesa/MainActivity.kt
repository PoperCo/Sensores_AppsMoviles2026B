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
import android.view.Surface
import android.view.View
import android.widget.Button
import android.widget.FrameLayout
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.appcompat.app.AppCompatActivity

class MainActivity : AppCompatActivity(), SensorEventListener {
    private lateinit var txt_tapa: TextView
    private lateinit var txt_estado: TextView
    private lateinit var txt_mesa_estado: TextView
    private lateinit var btn_rellenar: Button
    private lateinit var btn_mesa: Button
    private lateinit var btn_volver: Button
    private lateinit var fl_salero: FrameLayout
    private lateinit var ll_mesa: LinearLayout
    private lateinit var v_salero: SaleroView
    private lateinit var v_mesa: MesaView
    private lateinit var administrador: SensorManager
    private lateinit var estado: EstadoSalero
    private var sensor_acelerometro: Sensor? = null
    private var sensor_proximidad: Sensor? = null
    private var sensor_giroscopio: Sensor? = null
    private val detector = DetectorMovimiento()
    private val filtro = FiltroNivel()
    private val orientacion = OrientacionSalero()
    private val manejador = Handler(Looper.getMainLooper())
    private val terminar_aviso = Runnable { actualizarSalero() }
    private var mostrando_mesa = false
    private var en_pantalla = false
    private var movimiento_disponible = false
    private var proximidad_disponible = false
    private var tiempo_pantalla = 0L
    private val accion_volver = object : OnBackPressedCallback(false) {
        override fun handleOnBackPressed() = mostrarMesa(false)
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        txt_tapa = findViewById(R.id.txt_tapa)
        txt_tapa.compoundDrawablePadding = (6f * resources.displayMetrics.density).toInt()
        txt_estado = findViewById(R.id.txt_estado)
        txt_mesa_estado = findViewById(R.id.txt_mesa_estado)
        btn_rellenar = findViewById(R.id.btn_rellenar)
        btn_mesa = findViewById(R.id.btn_mesa)
        btn_volver = findViewById(R.id.btn_volver)
        fl_salero = findViewById(R.id.fl_salero)
        ll_mesa = findViewById(R.id.ll_mesa)
        v_salero = findViewById(R.id.v_salero)
        v_mesa = findViewById(R.id.v_mesa)
        administrador = getSystemService(SENSOR_SERVICE) as SensorManager
        sensor_acelerometro = administrador.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)
        sensor_proximidad = administrador.getDefaultSensor(Sensor.TYPE_PROXIMITY)
        sensor_giroscopio = administrador.getDefaultSensor(Sensor.TYPE_GYROSCOPE)
        val preferencias = getSharedPreferences("salero", MODE_PRIVATE)
        estado = EstadoSalero(preferencias.getInt("cantidad", EstadoSalero.CAPACIDAD))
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
        btn_mesa.setOnClickListener { mostrarMesa(true) }
        btn_volver.setOnClickListener { mostrarMesa(false) }
        onBackPressedDispatcher.addCallback(this, accion_volver)
        mostrarMesa(savedInstanceState?.getBoolean("mesa") ?: false)
    }

    override fun onResume() {
        super.onResume()
        en_pantalla = true
        activarSensores()
    }

    override fun onPause() {
        administrador.unregisterListener(this)
        manejador.removeCallbacks(terminar_aviso)
        v_salero.detenerAnimacion()
        en_pantalla = false
        guardarCantidad()
        super.onPause()
    }

    override fun onSaveInstanceState(datos: Bundle) {
        datos.putBoolean("mesa", mostrando_mesa)
        super.onSaveInstanceState(datos)
    }

    private fun guardarCantidad() {
        getSharedPreferences("salero", MODE_PRIVATE).edit().putInt("cantidad", estado.cantidad).apply()
    }

    private fun mostrarMesa(mostrar: Boolean) {
        mostrando_mesa = mostrar
        accion_volver.isEnabled = mostrar
        fl_salero.visibility = if (mostrar) View.GONE else View.VISIBLE
        ll_mesa.visibility = if (mostrar) View.VISIBLE else View.GONE
        manejador.removeCallbacks(terminar_aviso)
        v_salero.detenerAnimacion()
        if (en_pantalla) activarSensores()
    }

    private fun activarSensores() {
        administrador.unregisterListener(this)
        detector.reiniciar()
        orientacion.reiniciar()
        estado.reiniciarOrientacion()
        filtro.reiniciar()
        tiempo_pantalla = 0L
        if (mostrando_mesa) {
            txt_mesa_estado.setTextColor(getColor(R.color.texto))
            val acelerometro = sensor_acelerometro
            val giroscopio = sensor_giroscopio
            val disponible = acelerometro != null && giroscopio != null
            val registrado_a = disponible && administrador.registerListener(this, acelerometro, SensorManager.SENSOR_DELAY_GAME)
            val registrado_g = disponible && administrador.registerListener(this, giroscopio, SensorManager.SENSOR_DELAY_GAME)
            txt_mesa_estado.setText(if (registrado_a && registrado_g) R.string.mesa_esperando else R.string.mesa_no_disponible)
            v_mesa.actualizar(0f, 0f, false, false)
            if (!registrado_a || !registrado_g) administrador.unregisterListener(this)
        } else {
            movimiento_disponible = sensor_acelerometro?.let {
                administrador.registerListener(this, it, SensorManager.SENSOR_DELAY_GAME)
            } ?: false
            proximidad_disponible = sensor_proximidad?.let {
                administrador.registerListener(this, it, SensorManager.SENSOR_DELAY_NORMAL)
            } ?: false
            estado.tapa_cerrada = false
            actualizarSalero()
        }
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
            estado.inclinado -> R.string.listo_para_servir
            else -> R.string.listo
        })
        v_salero.isEnabled = movimiento_disponible && estado.cantidad > 0 && !estado.tapa_cerrada
        v_salero.contentDescription = getString(when {
            estado.tapa_cerrada -> R.string.salero_cerrado_descripcion
            estado.cantidad == 0 -> R.string.salero_vacio_descripcion
            else -> R.string.salero_descripcion
        })
        v_salero.actualizar(estado.cantidad.toFloat() / EstadoSalero.CAPACIDAD, estado.tapa_cerrada)
    }

    override fun onSensorChanged(evento: SensorEvent) {
        if (mostrando_mesa) {
            if (evento.sensor.type == Sensor.TYPE_ACCELEROMETER) {
                filtro.actualizarAcelerometro(evento.values[0], evento.values[1], evento.values[2], evento.timestamp)
            } else if (evento.sensor.type == Sensor.TYPE_GYROSCOPE) {
                filtro.actualizarGiroscopio(evento.values[0], evento.values[1], evento.values[2], evento.timestamp)
                if (filtro.listo && evento.timestamp - tiempo_pantalla >= 100_000_000L) {
                    tiempo_pantalla = evento.timestamp
                    val nivelada = filtro.inclinacion <= 2.5f
                    val x = filtro.lateral
                    val y = filtro.longitudinal
                    @Suppress("DEPRECATION")
                    val giro = windowManager.defaultDisplay.rotation
                    when (giro) {
                        Surface.ROTATION_90 -> v_mesa.actualizar(y, -x, true, nivelada)
                        Surface.ROTATION_180 -> v_mesa.actualizar(-x, -y, true, nivelada)
                        Surface.ROTATION_270 -> v_mesa.actualizar(-y, x, true, nivelada)
                        else -> v_mesa.actualizar(x, y, true, nivelada)
                    }
                    txt_mesa_estado.setTextColor(getColor(if (nivelada) R.color.verde else R.color.texto))
                        val mensaje = getString(if (nivelada) R.string.mesa_nivelada else R.string.mesa_inclinada)
                        if (txt_mesa_estado.text != mensaje) txt_mesa_estado.text = mensaje
                }
            }
        } else if (evento.sensor.type == Sensor.TYPE_PROXIMITY) {
            // Estado continuo cerca/lejos; no interpreta secuencias de gestos.
            val cerrada = evento.values[0] < minOf(evento.sensor.maximumRange, 5f)
            if (cerrada != estado.tapa_cerrada) {
                estado.tapa_cerrada = cerrada
                if (cerrada) v_salero.detenerAnimacion()
                manejador.removeCallbacks(terminar_aviso)
                actualizarSalero()
            }
        } else if (evento.sensor.type == Sensor.TYPE_ACCELEROMETER) {
            detector.actualizar(evento.values[0], evento.values[1], evento.values[2], evento.timestamp)
            val antes = estado.inclinado
            val ahora = SystemClock.elapsedRealtime()
            if (orientacion.actualizar(evento.values[0], evento.values[1], evento.values[2], evento.timestamp)) {
                estado.actualizarInclinacion(orientacion.angulo, ahora)
            } else {
                estado.reiniciarOrientacion()
            }
            v_salero.mover(orientacion.x, orientacion.y, detector.intensidad)
            if (antes != estado.inclinado) actualizarSalero()
            if (estado.inclinado && (detector.hay_sacudida || estado.cae_por_gravedad)) servirSal()
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, exactitud: Int) = Unit
}
