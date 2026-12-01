package com.example.monitordeatividade.data.model

import com.google.firebase.Timestamp
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class RegistroAtividadeTest {

    private val margem = 0.001

    private fun registro(nivel: Double, duracaoSegundos: Long): RegistroAtividade {
        return RegistroAtividade("u1", "Ana", nivel, duracaoSegundos, Timestamp(0, 0))
    }

    @Test
    fun pontosSaoNivelVezesMinutos() {
        // Nível 2,0 durante 90 segundos (1,5 minuto) = 3,0 pontos
        assertEquals(3.0, registro(2.0, 90).pontos(), margem)
    }

    @Test
    fun sacudidaCurtaValeMenosQueCaminhadaLonga() {
        // Nível intenso (8,0) por 5 segundos contra nível leve (1,0) por 5 minutos
        val sacudida = registro(8.0, 5).pontos()
        val caminhada = registro(1.0, 300).pontos()
        assertTrue(caminhada > sacudida)
    }
}
