package com.example.sensordemesa

// La proximidad indica presencia continua, no cuenta gestos.
class EstadoSalero(cantidad_inicial: Int = CAPACIDAD) {
    var cantidad = cantidad_inicial.coerceIn(0, CAPACIDAD)
        private set
    var tapa_cerrada = false
    private var tiempo_ultima_pizca = -INTERVALO

    fun servir(tiempo: Long): Boolean {
        if (tapa_cerrada || cantidad == 0 || tiempo - tiempo_ultima_pizca < INTERVALO) return false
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
