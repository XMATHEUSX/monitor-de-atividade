package com.example.monitordeatividade.ui.ranking

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.monitordeatividade.data.AtividadeRepository
import com.example.monitordeatividade.data.AuthRepository
import com.example.monitordeatividade.data.GrupoRepository
import com.example.monitordeatividade.data.model.Grupo
import com.example.monitordeatividade.data.model.TotalAtividade

class RankingViewModel : ViewModel() {

    private val authRepository = AuthRepository()
    private val atividadeRepository = AtividadeRepository()
    private val grupoRepository = GrupoRepository()
    private val calculadora = CalculadoraRanking()

    // Totais lidos do servidor. Trocar o filtro não precisa ler tudo de novo.
    private var totais: List<TotalAtividade> = ArrayList()

    // Opção escolhida no filtro: 0 é o ranking geral; 1 em diante são os grupos do usuário.
    var posicaoSelecionada = 0
        private set

    // Lista já ordenada, com posição, nome e total de cada pessoa.
    private val _ranking = MutableLiveData<List<ItemRanking>>()
    val ranking: LiveData<List<ItemRanking>> = _ranking

    // Grupos do usuário, para montar as opções do filtro.
    private val _grupos = MutableLiveData<List<Grupo>>()
    val grupos: LiveData<List<Grupo>> = _grupos

    // Aviso para a tela mostrar em um Toast.
    private val _mensagem = MutableLiveData<String?>()
    val mensagem: LiveData<String?> = _mensagem

    init {
        carregarRanking()
    }

    private fun carregarGrupos() {
        val usuario = authRepository.usuarioLogado()
        if (usuario == null) {
            return
        }

        grupoRepository.listarGruposDoUsuario(
            usuario.uid,
            aoConcluir = { lista ->
                _grupos.value = lista
            },
            aoFalhar = { e ->
                _mensagem.value = "Erro ao listar os grupos: ${e.localizedMessage}"
            }
        )
    }

    // Lê os totais e os grupos do servidor e monta o ranking com o filtro atual.
    // O botão Atualizar também chama esta função, então um grupo em que a pessoa
    // entrou depois de abrir a tela passa a aparecer no filtro.
    fun carregarRanking() {
        carregarGrupos()
        atividadeRepository.listarTotais(
            aoConcluir = { lista ->
                totais = lista
                aplicarFiltro()
            },
            aoFalhar = { e ->
                _mensagem.value = "Erro ao listar o ranking: ${e.localizedMessage}"
            }
        )
    }

    // Chamada quando o usuário escolhe uma opção do filtro.
    fun selecionarFiltro(posicao: Int) {
        if (posicao == posicaoSelecionada) {
            return
        }
        posicaoSelecionada = posicao
        aplicarFiltro()
    }

    private fun aplicarFiltro() {
        val posicao = posicaoSelecionada
        val gruposDoUsuario = _grupos.value

        // Ranking geral: entra todo mundo.
        if (posicao == 0 || gruposDoUsuario == null || posicao > gruposDoUsuario.size) {
            _ranking.value = calculadora.montarRanking(totais, null)
            return
        }

        // Ranking de um grupo: primeiro descobre quem participa dele.
        val grupo = gruposDoUsuario[posicao - 1]
        grupoRepository.listarUidsDoGrupo(
            grupo.codigo,
            aoConcluir = { uids ->
                // Se o usuário trocou de opção enquanto a resposta vinha, ela é ignorada.
                if (posicao == posicaoSelecionada) {
                    _ranking.value = calculadora.montarRanking(totais, uids)
                }
            },
            aoFalhar = { e ->
                _mensagem.value = "Erro ao filtrar pelo grupo: ${e.localizedMessage}"
            }
        )
    }

    // A tela chama depois de mostrar o aviso, para ele não reaparecer ao girar o aparelho.
    fun mensagemExibida() {
        _mensagem.value = null
    }
}
