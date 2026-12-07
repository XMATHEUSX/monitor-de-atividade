package com.example.monitordeatividade.sensor

import kotlin.math.abs
import kotlin.math.sqrt

// Transforma as leituras do acelerômetro em um nível de movimento.
// É Kotlin puro (nenhum import do Android), para poder ser testada sem aparelho.
//
// A ideia:
//   1. Parado, o acelerômetro mede só a gravidade (9,81 m/s²), dividida entre os
//      eixos X, Y e Z conforme a posição do aparelho.
//   2. A intensidade total é o tamanho do vetor: raiz de (x² + y² + z²).
//      Ela dá 9,81 com o aparelho parado em qualquer posição.
//   3. O movimento de uma leitura é o quanto essa intensidade se afasta de 9,81.
//   4. O nível é a média do movimento das leituras acumuladas.
class CalculadoraNivel {

    private val gravidade = 9.80665

    private var soma = 0.0
    private var leituras = 0

    // Quanto uma leitura se afasta da gravidade, em m/s². Parado dá perto de zero.
    fun movimento(x: Float, y: Float, z: Float): Double {
        val intensidade = sqrt((x * x + y * y + z * z).toDouble())
        return abs(intensidade - gravidade)
    }

    fun adicionarLeitura(x: Float, y: Float, z: Float) {
        soma += movimento(x, y, z)
        leituras++
    }

    fun quantidadeDeLeituras(): Int {
        return leituras
    }

    // Média do movimento das leituras acumuladas desde o último reiniciar().
    fun nivelMedio(): Double {
        if (leituras == 0) {
            return 0.0
        }
        return soma / leituras
    }

    fun reiniciar() {
        soma = 0.0
        leituras = 0
    }

    // Nome da faixa em que o nível cai, para mostrar na tela.
    fun classificar(nivel: Double): String {
        return if (nivel < 0.3) {
            "Parado"
        } else if (nivel < 1.5) {
            "Leve"
        } else if (nivel < 4.0) {
            "Moderado"
        } else {
            "Intenso"
        }
    }
}
