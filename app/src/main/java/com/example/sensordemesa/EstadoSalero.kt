package com.example.sensordemesa

// Estado de la experiencia: la proximidad indica presencia, nunca cuenta gestos.
class EstadoSalero(cantidad_inicial: Int = CAPACIDAD) {
    var cantidad = cantidad_inicial.coerceIn(0, CAPACIDAD)
        private set
    var tapa_cerrada = false
    var inclinado = false
        private set
    private var angulo_actual = 0f
    private var tiempo_inclinacion = -1L
    private var tiempo_ultima_pizca = -INTERVALO

    val cae_por_gravedad: Boolean
        get() = inclinado && angulo_actual >= 150f

    fun reiniciarOrientacion() {
        inclinado = false
        angulo_actual = 0f
        tiempo_inclinacion = -1L
    }

    fun actualizarInclinacion(angulo: Float, tiempo: Long) {
        if (!angulo.isFinite() || angulo !in 0f..180f) {
            reiniciarOrientacion()
            return
        }
        angulo_actual = angulo
        if (angulo <= 90f) {
            inclinado = false
            tiempo_inclinacion = -1L
        } else if (angulo >= 100f) {
            if (tiempo_inclinacion < 0L) tiempo_inclinacion = tiempo
            if (tiempo - tiempo_inclinacion >= 200L) inclinado = true
        } else if (!inclinado) {
            tiempo_inclinacion = -1L
        }
    }

    fun servir(tiempo: Long): Boolean {
        if (tapa_cerrada || !inclinado || cantidad == 0 || tiempo - tiempo_ultima_pizca < INTERVALO) return false
        cantidad--
        tiempo_ultima_pizca = tiempo
        return true
    }

    fun rellenar() {
        cantidad = CAPACIDAD
        tiempo_ultima_pizca = -INTERVALO
    }

    companion object {
        const val CAPACIDAD = 24
        private const val INTERVALO = 450L
    }
}
