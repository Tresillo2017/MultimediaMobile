package com.example.ahorcado

enum class Estado { JUGANDO, GANADO, PERDIDO }

enum class Resultado { ACIERTO, FALLO, REPETIDA, INVALIDA, TERMINADA }

/** Partida después de procesar una letra, junto con lo que ha pasado. */
data class Intento(val partida: Ahorcado, val resultado: Resultado)

/**
 * Lógica del juego del ahorcado, sin dependencias de Android.
 *
 * Es inmutable: [probar] devuelve una partida nueva en lugar de modificar la actual.
 */
data class Ahorcado(
    val palabra: String,
    val aciertos: Set<Char> = emptySet(),
    val errores: List<Char> = emptyList()
) {
    init {
        require(palabra.length == LONGITUD && palabra.all { it in ALFABETO }) {
            "La palabra debe tener $LONGITUD letras en mayúsculas: $palabra"
        }
    }

    val intentosRestantes: Int get() = (MAX_INTENTOS - errores.size).coerceAtLeast(0)

    val estado: Estado
        get() = when {
            palabra.all { it in aciertos } -> Estado.GANADO
            errores.size >= MAX_INTENTOS -> Estado.PERDIDO
            else -> Estado.JUGANDO
        }

    /** Una posición por letra: la letra si ya se ha acertado o `null` si sigue oculta. */
    val letrasVisibles: List<Char?> get() = palabra.map { if (it in aciertos) it else null }

    /** La palabra completa, para enseñarla cuando se pierde. */
    val letrasReveladas: List<Char> get() = palabra.toList()

    fun probar(letra: Char): Intento {
        val candidata = normalizar(letra) ?: return Intento(this, Resultado.INVALIDA)
        return when {
            estado != Estado.JUGANDO -> Intento(this, Resultado.TERMINADA)
            candidata in aciertos || candidata in errores -> Intento(this, Resultado.REPETIDA)
            palabra.contains(candidata) -> Intento(copy(aciertos = aciertos + candidata), Resultado.ACIERTO)
            else -> Intento(copy(errores = errores + candidata), Resultado.FALLO)
        }
    }

    companion object {
        const val LONGITUD = 5
        const val MAX_INTENTOS = 6
        private const val ALFABETO = "ABCDEFGHIJKLMNÑOPQRSTUVWXYZ"
        private const val CON_TILDE = "ÁÉÍÓÚÜ"
        private const val SIN_TILDE = "AEIOUU"

        /** Elige una palabra de la lista; por defecto usa un índice al azar entre 0 y el tamaño. */
        fun nueva(
            palabras: List<String>,
            elegirIndice: (Int) -> Int = { tamano -> (0 until tamano).random() }
        ): Ahorcado = Ahorcado(palabras[elegirIndice(palabras.size)].uppercase())

        fun restaurar(palabra: String, aciertos: String, errores: String): Ahorcado =
            Ahorcado(palabra, aciertos.toSet(), errores.toList())

        /**
         * Pasa a mayúsculas y quita la tilde de las vocales, pero conserva la Ñ.
         * Devuelve `null` si no es una letra del alfabeto español.
         */
        private fun normalizar(letra: Char): Char? {
            val mayuscula = letra.uppercaseChar()
            val sinTilde = CON_TILDE.indexOf(mayuscula).let { if (it >= 0) SIN_TILDE[it] else mayuscula }
            return sinTilde.takeIf { it in ALFABETO }
        }
    }
}
