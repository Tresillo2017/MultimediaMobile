package com.example.tresenraya

import org.junit.Assert.*
import org.junit.Test

class PartidaTest {
    @Test
    fun alternaTurnosEmpezandoPorX() {
        val p = Partida()
        assertEquals('X', p.turno)
        p.marcar(0)
        assertEquals('O', p.turno)
    }

    @Test
    fun noPermiteMarcarCasillaOcupada() {
        val p = Partida()
        p.marcar(0)
        assertFalse(p.marcar(0))
        assertEquals('O', p.turno)
    }

    @Test
    fun detectaGanadorYBloqueaTablero() {
        val p = Partida()
        listOf(0, 3, 1, 4, 2).forEach { p.marcar(it) }
        assertEquals('X', p.ganador)
        assertFalse(p.marcar(8))
    }

    @Test
    fun detectaEmpate() {
        val p = Partida()
        listOf(0, 1, 2, 4, 3, 5, 7, 6, 8).forEach { p.marcar(it) }
        assertNull(p.ganador)
        assertTrue(p.hayEmpate)
    }

    @Test
    fun resetVuelveAlEstadoInicial() {
        val p = Partida()
        listOf(0, 3, 1, 4, 2).forEach { p.marcar(it) }
        p.reiniciar()
        assertNull(p.ganador)
        assertEquals('X', p.turno)
        assertTrue(p.marcar(0))
    }
}
