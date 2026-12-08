package com.example.monitordeatividade.sensor

import org.junit.Assert.assertEquals
import org.junit.Test

class CalculadoraNivelTest {

    private val calculadora = CalculadoraNivel()

    // Margem de erro aceita nas comparações de números com vírgula.
    private val margem = 0.01

    @Test
    fun aparelhoParadoNaMesaTemMovimentoZero() {
        // Deitado na mesa, toda a gravidade aparece no eixo Z.
        assertEquals(0.0, calculadora.movimento(0f, 0f, 9.80665f), margem)
    }

    @Test
    fun aparelhoParadoEmQualquerPosicaoTemMovimentoZero() {
        // Em pé, a gravidade aparece no eixo Y; de lado, no eixo X.
        assertEquals(0.0, calculadora.movimento(0f, 9.80665f, 0f), margem)
        assertEquals(0.0, calculadora.movimento(9.80665f, 0f, 0f), margem)
        // Inclinado, ela se divide entre os eixos (6,93² + 6,93² = 9,81²).
        assertEquals(0.0, calculadora.movimento(6.9344f, 0f, 6.9344f), margem)
    }

    @Test
    fun balancarOAparelhoAumentaOMovimento() {
        // 15 m/s² no eixo Z: 15 - 9,81 = 5,19
        assertEquals(5.19, calculadora.movimento(0f, 0f, 15f), margem)
    }

    @Test
    fun aceleracaoMenorQueAGravidadeTambemContaComoMovimento() {
        // Em queda, o sensor mede zero: 0 - 9,81 = -9,81, e o valor absoluto dá 9,81.
        assertEquals(9.81, calculadora.movimento(0f, 0f, 0f), margem)
    }

    @Test
    fun nivelMedioSemLeiturasEhZero() {
        assertEquals(0.0, calculadora.nivelMedio(), margem)
        assertEquals(0, calculadora.quantidadeDeLeituras())
    }

    @Test
    fun nivelMedioEhAMediaDoMovimentoDasLeituras() {
        calculadora.adicionarLeitura(0f, 0f, 9.80665f) // movimento 0,00
        calculadora.adicionarLeitura(0f, 0f, 15f)      // movimento 5,19
        // (0,00 + 5,19) / 2 = 2,60
        assertEquals(2.60, calculadora.nivelMedio(), margem)
        assertEquals(2, calculadora.quantidadeDeLeituras())
    }

    @Test
    fun reiniciarZeraAsLeituras() {
        calculadora.adicionarLeitura(0f, 0f, 15f)
        calculadora.reiniciar()
        assertEquals(0.0, calculadora.nivelMedio(), margem)
        assertEquals(0, calculadora.quantidadeDeLeituras())
    }

    @Test
    fun classificarSeparaAsFaixasDeNivel() {
        assertEquals("Parado", calculadora.classificar(0.0))
        assertEquals("Parado", calculadora.classificar(0.29))
        assertEquals("Leve", calculadora.classificar(0.3))
        assertEquals("Leve", calculadora.classificar(1.49))
        assertEquals("Moderado", calculadora.classificar(1.5))
        assertEquals("Moderado", calculadora.classificar(3.99))
        assertEquals("Intenso", calculadora.classificar(4.0))
        assertEquals("Intenso", calculadora.classificar(12.0))
    }
}
