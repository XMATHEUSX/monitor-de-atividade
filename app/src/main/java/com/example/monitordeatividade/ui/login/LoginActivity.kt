package com.example.monitordeatividade.ui.login

import android.content.Intent
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.credentials.Credential
import androidx.credentials.CredentialManager
import androidx.credentials.CustomCredential
import androidx.credentials.GetCredentialRequest
import androidx.credentials.exceptions.GetCredentialCancellationException
import androidx.credentials.exceptions.NoCredentialException
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.lifecycleScope
import com.example.monitordeatividade.R
import com.example.monitordeatividade.databinding.ActivityLoginBinding
import com.example.monitordeatividade.ui.main.MainActivity
import com.google.android.libraries.identity.googleid.GetGoogleIdOption
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential
import com.google.android.libraries.identity.googleid.GoogleIdTokenCredential.Companion.TYPE_GOOGLE_ID_TOKEN_CREDENTIAL
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.launch

class LoginActivity : AppCompatActivity() {
    private lateinit var binding: ActivityLoginBinding
    private lateinit var viewModel: LoginViewModel
    private lateinit var credentialManager: CredentialManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        viewModel = ViewModelProvider(this)[LoginViewModel::class.java]
        credentialManager = CredentialManager.create(this)

        binding.btLogin.setOnClickListener {
            btLoginOnClick()
        }

        // Login bem-sucedido: chamar a tela principal
        viewModel.usuario.observe(this) { usuario ->
            Toast.makeText(this, "Bem-vindo, ${usuario.nome}!", Toast.LENGTH_SHORT).show()
            abrirMenu()
        }

        // Se o login falhar, exibir uma mensagem ao usuário
        viewModel.erro.observe(this) { erro ->
            if (erro != null) {
                Toast.makeText(this, erro, Toast.LENGTH_SHORT).show()
                viewModel.erroExibido()
            }
        }
    }

    override fun onStart() {
        super.onStart()
        // Verificar se o usuário já está conectado e, nesse caso, pular o login.
        if (viewModel.jaEstaLogado()) {
            Log.d("Login", "Usuário já logado. Redirecionando.")
            abrirMenu()
        }
    }

    private fun btLoginOnClick() {
        launchCredentialManager()
    }

    // Abre o seletor de contas do Google.
    private fun launchCredentialManager() {
        val googleIdOption = GetGoogleIdOption.Builder()
            .setFilterByAuthorizedAccounts(false)
            .setServerClientId(getString(R.string.default_web_client_id))
            .build()

        val request = GetCredentialRequest.Builder()
            .addCredentialOption(googleIdOption)
            .build()

        lifecycleScope.launch {
            try {
                val result = credentialManager.getCredential(
                    context = this@LoginActivity,
                    request = request
                )
                handleSignIn(result.credential)

            } catch (e: NoCredentialException) {
                // O aparelho não tem nenhuma conta Google para oferecer.
                Log.e("Login", "Nenhuma conta Google no aparelho: ${e.localizedMessage}")
                Toast.makeText(
                    this@LoginActivity,
                    "Nenhuma conta Google encontrada. Adicione uma conta nas configurações do aparelho.",
                    Toast.LENGTH_LONG
                ).show()
            } catch (e: GetCredentialCancellationException) {
                // O usuário fechou o seletor de contas: não é erro, só não entrou.
                Log.d("Login", "Seletor de contas fechado pelo usuário.")
            } catch (e: CancellationException) {
                // A tela foi destruída (por exemplo, ao girar o aparelho) enquanto o
                // seletor estava aberto. A corrotina precisa terminar: repassa a exceção.
                throw e
            } catch (e: Exception) {
                Log.e(
                    "Login", "Erro! Não foi possível recuperar as credenciais do usuário:" +
                            "${e.localizedMessage}"
                )
                Toast.makeText(
                    this@LoginActivity,
                    "Erro ao tentar fazer login: ${e.localizedMessage}",
                    Toast.LENGTH_LONG
                ).show()
            }
        }
    }

    // Depois de recuperar a credencial, cria o token de ID do Google a partir dela.
    private fun handleSignIn(credential: Credential) {
        if (credential is CustomCredential && credential.type == TYPE_GOOGLE_ID_TOKEN_CREDENTIAL) {
            val googleIdTokenCredential = GoogleIdTokenCredential.createFrom(credential.data)
            // A autenticação no Firebase (firebaseAuthWithGoogle) fica no AuthRepository.
            viewModel.entrarComGoogle(googleIdTokenCredential.idToken)
        } else {
            Log.w("Login", "A credencial não é do tipo ID do Google!")
        }
    }

    private fun abrirMenu() {
        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }
}
