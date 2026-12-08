package com.example.monitordeatividade.ui.ranking

import com.example.monitordeatividade.data.model.TotalAtividade

// Monta o ranking a partir do total de pontos de cada pessoa.
// Fica separada do ViewModel, sem nada do Firebase nem das telas,
// para poder ser testada sem aparelho.
class CalculadoraRanking {

    // Ordena do maior para o menor total e numera as posições.
    // Se uidsDoGrupo vier preenchido, só entram as pessoas daquele grupo;
    // se vier null, entra todo mundo (ranking geral).
    fun montarRanking(
        totais: List<TotalAtividade>,
        uidsDoGrupo: List<String>?
    ): List<ItemRanking> {
        val participantes = ArrayList<TotalAtividade>()
        for (total in totais) {
            if (uidsDoGrupo == null || uidsDoGrupo.contains(total.uid)) {
                participantes.add(total)
            }
        }

        // O professor não ensina orderBy no Firestore: a ordenação é feita aqui, em memória.
        val ordenados = participantes.sortedByDescending { it.total }

        val ranking = ArrayList<ItemRanking>()
        var posicao = 1
        for (total in ordenados) {
            ranking.add(ItemRanking(posicao, total.nome, total.total))
            posicao++
        }
        return ranking
    }
}
