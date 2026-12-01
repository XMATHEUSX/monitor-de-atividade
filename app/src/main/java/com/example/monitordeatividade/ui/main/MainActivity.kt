package com.example.monitordeatividade.ui.main

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.credentials.ClearCredentialStateRequest
import androidx.credentials.CredentialManager
import androidx.credentials.exceptions.ClearCredentialException
import androidx.lifecycle.lifecycleScope
import com.example.monitordeatividade.data.AuthRepository
import com.example.monitordeatividade.databinding.ActivityMainBinding
import com.example.monitordeatividade.ui.TelaComLoginActivity
import com.example.monitordeatividade.ui.grupos.GruposActivity
import com.example.monitordeatividade.ui.monitoramento.MonitoramentoActivity
import com.example.monitordeatividade.ui.ranking.RankingActivity
import kotlinx.coroutines.launch

class MainActivity : TelaComLoginActivity() {
    private lateinit var binding: ActivityMainBinding

    private val authRepository = AuthRepository()
    private lateinit var credentialManager: CredentialManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        credentialManager = CredentialManager.create(this)

        val usuario = authRepository.usuarioLogado()
        if (usuario != null) {
            binding.tvUsuario.text = "Olá, ${usuario.nome}!"
        }

        binding.btMonitoramento.setOnClickListener {
            btMonitoramentoOnClick()
        }
        binding.btRanking.setOnClickListener {
            btRankingOnClick()
        }
        binding.btGrupos.setOnClickListener {
            btGruposOnClick()
        }
        binding.btSair.setOnClickListener {
            signOut()
        }
    }

    private fun btMonitoramentoOnClick() {
        val intent = Intent(this, MonitoramentoActivity::class.java)
        startActivity(intent)
    }

    private fun btRankingOnClick() {
        val intent = Intent(this, RankingActivity::class.java)
        startActivity(intent)
    }

    private fun btGruposOnClick() {
        val intent = Intent(this, GruposActivity::class.java)
        startActivity(intent)
    }

    private fun signOut() {
        // Firebase sign out
        authRepository.sair()

        // Quando um usuário sai, limpar o estado atual da credencial dele de todos
        // os provedores de credenciais.
        lifecycleScope.launch {
            try {
                val clearRequest = ClearCredentialStateRequest()
                credentialManager.clearCredentialState(clearRequest)
                Log.d("Logout", "Limpando as credenciais do usuário")
                Toast.makeText(
                    this@MainActivity,
                    "Logout realizado com sucesso.",
                    Toast.LENGTH_SHORT
                ).show()

                // Redirecionar para a tela de login
                navigateToLoginScreen()

            } catch (e: ClearCredentialException) {
                // Mesmo que a limpeza falhe, o Firebase já fez o logout.
                Log.e(
                    "Logout",
                    "Não foi possível limpar as credenciais do usuário: ${e.localizedMessage}"
                )
                navigateToLoginScreen()
            } catch (e: Exception) {
                Log.e("Logout", "Erro desconhecido no logout: ${e.localizedMessage}")
                navigateToLoginScreen()
            }
        }
    }
}
