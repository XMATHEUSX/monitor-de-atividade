package com.example.monitordeatividade.ui

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import com.example.monitordeatividade.data.AuthRepository
import com.example.monitordeatividade.ui.login.LoginActivity

// Base das telas que só abrem com usuário logado.
// Toda tela, menos a de login, herda desta classe em vez de AppCompatActivity.
open class TelaComLoginActivity : AppCompatActivity() {

    override fun onStart() {
        super.onStart()
        // Sem usuário logado, a tela não fica aberta: volta para o login.
        if (AuthRepository().usuarioLogado() == null) {
            navigateToLoginScreen()
        }
    }

    protected fun navigateToLoginScreen() {
        val intent = Intent(this, LoginActivity::class.java)
        // Estas flags impedem o usuário de voltar para a tela anterior com o botão Voltar.
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }
}
