package com.example.ahorcado

import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class AhorcadoTest {

    private fun nueva(palabra: String = "LECHE") = Ahorcado(palabra)

    @Test
    fun `una partida nueva empieza con seis intentos y sin letras`() {
        val partida = nueva()

        assertEquals(6, partida.intentosRestantes)
        assertEquals(Estado.JUGANDO, partida.estado)
        assertEquals(listOf<Char?>(null, null, null, null, null), partida.letrasVisibles)
        assertTrue(partida.errores.isEmpty())
    }

    @Test
    fun `un acierto rellena todas las apariciones de la letra`() {
        val intento = nueva("LECHE").probar('e')

        assertEquals(Resultado.ACIERTO, intento.resultado)
        assertEquals(listOf<Char?>(null, 'E', null, null, 'E'), intento.partida.letrasVisibles)
        assertEquals(6, intento.partida.intentosRestantes)
    }

    @Test
    fun `un fallo resta un intento y se anota en los errores`() {
        val intento = nueva("LECHE").probar('a')

        assertEquals(Resultado.FALLO, intento.resultado)
        assertEquals(5, intento.partida.intentosRestantes)
        assertEquals(listOf('A'), intento.partida.errores)
    }

    @Test
    fun `repetir una letra no cuesta intentos ni se duplica en los errores`() {
        val tras = nueva("LECHE").probar('a').partida.probar('a')

        assertEquals(Resultado.REPETIDA, tras.resultado)
        assertEquals(5, tras.partida.intentosRestantes)
        assertEquals(listOf('A'), tras.partida.errores)
    }

    @Test
    fun `repetir un acierto tambien se considera repetida`() {
        val tras = nueva("LECHE").probar('e').partida.probar('E')

        assertEquals(Resultado.REPETIDA, tras.resultado)
        assertEquals(6, tras.partida.intentosRestantes)
    }

    @Test
    fun `se gana al descubrir todas las letras`() {
        val final = "LECH".fold(nueva("LECHE")) { partida, letra -> partida.probar(letra).partida }
            .probar('e').partida

        assertEquals(Estado.GANADO, final.estado)
        assertEquals("LECHE", final.letrasVisibles.joinToString(""))
    }

    @Test
    fun `se pierde al agotar los seis intentos`() {
        val final = "QWXZJK".fold(nueva("LECHE")) { partida, letra -> partida.probar(letra).partida }

        assertEquals(Estado.PERDIDO, final.estado)
        assertEquals(0, final.intentosRestantes)
        assertEquals(listOf('Q', 'W', 'X', 'Z', 'J', 'K'), final.errores)
    }

    @Test
    fun `al perder se puede mostrar la palabra completa`() {
        val final = "QWXZJK".fold(nueva("GORRA")) { partida, letra -> partida.probar(letra).partida }

        assertEquals("GORRA", final.palabra)
        assertEquals("GORRA", final.letrasReveladas.joinToString(""))
    }

    @Test
    fun `terminada la partida no se aceptan mas letras`() {
        val ganada = "LECH".fold(nueva("LECHE")) { partida, letra -> partida.probar(letra).partida }
            .probar('e').partida
        val intento = ganada.probar('z')

        assertEquals(Resultado.TERMINADA, intento.resultado)
        assertEquals(ganada, intento.partida)
    }

    @Test
    fun `la letra se pasa a mayusculas`() {
        assertEquals(listOf<Char?>(null, 'E', null, null, 'E'), nueva("LECHE").probar('e').partida.letrasVisibles)
    }

    @Test
    fun `una letra acentuada cuenta como su letra sin tilde`() {
        val intento = nueva("LECHE").probar('é')

        assertEquals(Resultado.ACIERTO, intento.resultado)
        assertEquals('E', intento.partida.letrasVisibles[1])
    }

    @Test
    fun `la enie se mantiene como enie y no se confunde con la n`() {
        val intento = nueva("SUENO").probar('ñ')

        assertEquals(Resultado.FALLO, intento.resultado)
        assertEquals(listOf('Ñ'), intento.partida.errores)
        assertEquals(Resultado.ACIERTO, nueva("SUEÑO").probar('ñ').resultado)
        assertEquals(Resultado.FALLO, nueva("SUEÑO").probar('n').resultado)
    }

    @Test
    fun `lo que no es una letra se rechaza sin cambiar la partida`() {
        val partida = nueva()

        listOf('1', ' ', '-', '?').forEach { simbolo ->
            val intento = partida.probar(simbolo)
            assertEquals(Resultado.INVALIDA, intento.resultado)
            assertEquals(partida, intento.partida)
        }
    }

    @Test
    fun `nueva elige una palabra de la lista con el indice recibido`() {
        val palabras = listOf("leche", "gorra", "perro")

        assertEquals("GORRA", Ahorcado.nueva(palabras) { 1 }.palabra)
    }

    @Test
    fun `nueva usa un indice valido de la lista por defecto`() {
        val palabras = listOf("leche", "gorra", "perro")

        repeat(50) { assertTrue(Ahorcado.nueva(palabras).palabra in palabras.map { it.uppercase() }) }
    }

    @Test
    fun `la palabra debe tener cinco letras`() {
        assertFalse(runCatching { Ahorcado("GATO") }.isSuccess)
    }

    @Test
    fun `se recompone una partida a partir de lo guardado`() {
        val original = nueva("LECHE").probar('e').partida.probar('z').partida
        val restaurada = Ahorcado.restaurar(original.palabra, original.aciertos.joinToString(""), original.errores.joinToString(""))

        assertEquals(original, restaurada)
    }
}
