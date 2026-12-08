package com.example.monitordeatividade.data

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class SucessaoDoGrupoTest {

    @Test
    fun escolheQuemEntrouPrimeiro() {
        val entradas = mapOf<String, Long?>("criador" to 100L, "ana" to 300L, "bia" to 200L)
        assertEquals("bia", SucessaoDoGrupo.escolherSucessor(entradas, "criador"))
    }

    @Test
    fun naoEscolheQuemEstaSaindo() {
        // O criador é o mais antigo, mas é ele quem está saindo.
        val entradas = mapOf<String, Long?>("criador" to 1L, "ana" to 500L)
        assertEquals("ana", SucessaoDoGrupo.escolherSucessor(entradas, "criador"))
    }

    @Test
    fun semMaisNinguemDevolveNulo() {
        val entradas = mapOf<String, Long?>("criador" to 100L)
        assertNull(SucessaoDoGrupo.escolherSucessor(entradas, "criador"))
    }

    @Test
    fun quemNaoTemDataFicaPorUltimo() {
        val entradas = mapOf<String, Long?>("criador" to 100L, "antigo" to null, "ana" to 900L)
        assertEquals("ana", SucessaoDoGrupo.escolherSucessor(entradas, "criador"))
    }

    @Test
    fun empateSeResolvePelaOrdemDoUid() {
        val entradas = mapOf<String, Long?>("criador" to 100L, "zeca" to 200L, "ana" to 200L)
        assertEquals("ana", SucessaoDoGrupo.escolherSucessor(entradas, "criador"))
    }
}
