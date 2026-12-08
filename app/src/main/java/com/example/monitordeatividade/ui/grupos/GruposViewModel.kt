package com.example.monitordeatividade.ui.grupos

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.monitordeatividade.data.AuthRepository
import com.example.monitordeatividade.data.GrupoRepository
import com.example.monitordeatividade.data.model.Grupo

class GruposViewModel : ViewModel() {

    private val authRepository = AuthRepository()
    private val grupoRepository = GrupoRepository()

    // Grupos de que o usuário logado participa.
    private val _grupos = MutableLiveData<List<Grupo>>()
    val grupos: LiveData<List<Grupo>> = _grupos

    // Verdadeiro enquanto um pedido ao servidor está em andamento.
    // A tela desliga os botões, para um toque duplo não criar dois grupos.
    private val _ocupado = MutableLiveData(false)
    val ocupado: LiveData<Boolean> = _ocupado

    // Aviso para a tela mostrar em um Toast.
    private val _mensagem = MutableLiveData<String?>()
    val mensagem: LiveData<String?> = _mensagem

    init {
        carregarGrupos()
    }

    fun carregarGrupos() {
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

    // Devolve verdadeiro se o pedido foi enviado (a tela então limpa o campo).
    fun criarGrupo(nome: String): Boolean {
        val usuario = authRepository.usuarioLogado()
        if (usuario == null || _ocupado.value == true) {
            return false
        }

        if (nome.isEmpty()) {
            _mensagem.value = "Informe o nome do grupo."
            return false
        }

        _ocupado.value = true
        grupoRepository.criarGrupo(
            nome,
            usuario,
            aoConcluir = { grupo ->
                _ocupado.value = false
                _mensagem.value = "Grupo criado. Código para convidar: ${grupo.codigo}"
                carregarGrupos()
            },
            aoFalhar = { e ->
                _ocupado.value = false
                _mensagem.value = "Erro ao criar o grupo: ${e.localizedMessage}"
            }
        )
        return true
    }

    // Devolve verdadeiro se o pedido foi enviado (a tela então limpa o campo).
    fun entrarNoGrupo(codigo: String): Boolean {
        val usuario = authRepository.usuarioLogado()
        if (usuario == null || _ocupado.value == true) {
            return false
        }

        if (codigo.isEmpty()) {
            _mensagem.value = "Informe o código do grupo."
            return false
        }

        _ocupado.value = true
        grupoRepository.entrarNoGrupo(
            codigo,
            usuario,
            aoConcluir = { grupo ->
                _ocupado.value = false
                _mensagem.value = "Você entrou no grupo ${grupo.nome}."
                carregarGrupos()
            },
            aoNaoEncontrar = {
                _ocupado.value = false
                _mensagem.value = "Grupo não encontrado."
            },
            aoFalhar = { e ->
                _ocupado.value = false
                _mensagem.value = "Erro ao entrar no grupo: ${e.localizedMessage}"
            }
        )
        return true
    }

    // uid de quem está logado. A lista usa para mostrar Editar e Excluir só ao criador.
    fun uidLogado(): String {
        return authRepository.usuarioLogado()?.uid ?: ""
    }

    fun renomearGrupo(grupo: Grupo, novoNome: String) {
        if (_ocupado.value == true) {
            return
        }

        if (novoNome.isEmpty()) {
            _mensagem.value = "Informe o nome do grupo."
            return
        }

        _ocupado.value = true
        grupoRepository.renomearGrupo(
            grupo,
            novoNome,
            aoConcluir = {
                _ocupado.value = false
                _mensagem.value = "Nome do grupo alterado."
                carregarGrupos()
            },
            aoFalhar = { e ->
                _ocupado.value = false
                _mensagem.value = "Erro ao alterar o grupo: ${e.localizedMessage}"
            }
        )
    }

    fun excluirGrupo(grupo: Grupo) {
        if (_ocupado.value == true) {
            return
        }

        _ocupado.value = true
        grupoRepository.excluirGrupo(
            grupo,
            aoConcluir = {
                _ocupado.value = false
                _mensagem.value = "Grupo ${grupo.nome} excluído."
                carregarGrupos()
            },
            aoFalhar = { e ->
                _ocupado.value = false
                _mensagem.value = "Erro ao excluir o grupo: ${e.localizedMessage}"
            }
        )
    }

    fun sairDoGrupo(grupo: Grupo) {
        val usuario = authRepository.usuarioLogado()
        if (usuario == null || _ocupado.value == true) {
            return
        }

        _ocupado.value = true
        grupoRepository.sairDoGrupo(
            grupo,
            usuario,
            aoConcluir = {
                _ocupado.value = false
                _mensagem.value = "Você saiu do grupo ${grupo.nome}."
                carregarGrupos()
            },
            aoFalhar = { e ->
                _ocupado.value = false
                _mensagem.value = "Erro ao sair do grupo: ${e.localizedMessage}"
            }
        )
    }

    // A tela chama depois de mostrar o aviso, para ele não reaparecer ao girar o aparelho.
    fun mensagemExibida() {
        _mensagem.value = null
    }
}
