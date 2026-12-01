package com.example.monitordeatividade.ui.login

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData
import androidx.lifecycle.ViewModel
import com.example.monitordeatividade.data.AuthRepository
import com.example.monitordeatividade.data.model.Usuario

class LoginViewModel : ViewModel() {

    private val authRepository = AuthRepository()

    // Preenchido quando o login dá certo. A tela observa e abre o menu.
    private val _usuario = MutableLiveData<Usuario>()
    val usuario: LiveData<Usuario> = _usuario

    // Preenchido quando o login falha. A tela observa e mostra a mensagem.
    private val _erro = MutableLiveData<String?>()
    val erro: LiveData<String?> = _erro

    fun jaEstaLogado(): Boolean {
        return authRepository.usuarioLogado() != null
    }

    fun entrarComGoogle(idToken: String) {
        authRepository.entrarComGoogle(
            idToken,
            aoConcluir = { usuarioLogado ->
                _usuario.value = usuarioLogado
            },
            aoFalhar = {
                _erro.value = "Falha na autenticação."
            }
        )
    }

    // A tela chama depois de mostrar o erro, para ele não reaparecer ao girar o aparelho.
    fun erroExibido() {
        _erro.value = null
    }
}
