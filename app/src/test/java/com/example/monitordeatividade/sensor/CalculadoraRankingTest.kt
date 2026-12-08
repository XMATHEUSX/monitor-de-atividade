package com.example.monitordeatividade.ui.ranking

import com.example.monitordeatividade.data.model.TotalAtividade
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class CalculadoraRankingTest {

    private val calculadora = CalculadoraRanking()

    // Margem de erro aceita nas comparações de números com vírgula.
    private val margem = 0.001

    private val totais = listOf(
        TotalAtividade("u1", "Ana", 3.5),
        TotalAtividade("u2", "Bruno", 6.0),
        TotalAtividade("u3", "Carla", 0.5)
    )

    @Test
    fun semTotaisORankingFicaVazio() {
        val ranking = calculadora.montarRanking(ArrayList(), null)
        assertTrue(ranking.isEmpty())
    }

    @Test
    fun ordenaDoMaiorParaOMenorENumeraAsPosicoes() {
        val ranking = calculadora.montarRanking(totais, null)

        assertEquals(3, ranking.size)
        assertEquals("Bruno", ranking[0].nome)
        assertEquals(1, ranking[0].posicao)
        assertEquals(6.0, ranking[0].total, margem)
        assertEquals("Ana", ranking[1].nome)
        assertEquals(2, ranking[1].posicao)
        assertEquals("Carla", ranking[2].nome)
        assertEquals(3, ranking[2].posicao)
    }

    @Test
    fun filtroPorGrupoSoMostraQuemParticipaDele() {
        // Grupo com Ana (u1) e Carla (u3); o Bruno fica de fora.
        val ranking = calculadora.montarRanking(totais, listOf("u1", "u3"))

        assertEquals(2, ranking.size)
        assertEquals("Ana", ranking[0].nome)
        assertEquals(1, ranking[0].posicao)
        assertEquals("Carla", ranking[1].nome)
        assertEquals(2, ranking[1].posicao)
    }

    @Test
    fun grupoSemNinguemComPontosFicaVazio() {
        val ranking = calculadora.montarRanking(totais, listOf("u9"))
        assertTrue(ranking.isEmpty())
    }
}
