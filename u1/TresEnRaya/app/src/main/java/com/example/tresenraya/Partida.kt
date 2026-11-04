package com.example.tresenraya

/** Lógica del juego, sin dependencias de Android. Casillas numeradas 0..8 por filas. */
class Partida(tableroInicial: String = VACIO.repeat(9), turnoInicial: Char = 'X') {
    var tablero: String = tableroInicial
        private set
    var turno: Char = turnoInicial
        private set

    val ganador: Char? get() = LINEAS
        .map { (a, b, c) -> tablero[a] to (tablero[a] == tablero[b] && tablero[b] == tablero[c]) }
        .firstOrNull { (ficha, completa) -> completa && ficha != VACIO[0] }
        ?.first

    val hayEmpate: Boolean get() = ganador == null && !tablero.contains(VACIO)

    val haTerminado: Boolean get() = ganador != null || hayEmpate

    /** Marca la casilla con el turno actual. Devuelve false si no se pudo (ocupada o partida acabada). */
    fun marcar(posicion: Int): Boolean {
        if (haTerminado || posicion !in 0..8 || tablero[posicion] != VACIO[0]) return false
        tablero = tablero.substring(0, posicion) + turno + tablero.substring(posicion + 1)
        if (ganador == null) turno = if (turno == 'X') 'O' else 'X'
        return true
    }

    fun reiniciar() {
        tablero = VACIO.repeat(9)
        turno = 'X'
    }

    companion object {
        const val VACIO = " "
        private val LINEAS = listOf(
            Triple(0, 1, 2), Triple(3, 4, 5), Triple(6, 7, 8),
            Triple(0, 3, 6), Triple(1, 4, 7), Triple(2, 5, 8),
            Triple(0, 4, 8), Triple(2, 4, 6)
        )
    }
}
