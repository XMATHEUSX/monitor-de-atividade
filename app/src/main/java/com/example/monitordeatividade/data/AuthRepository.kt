package com.example.monitordeatividade.data

import android.util.Log
import com.example.monitordeatividade.data.model.Usuario
import com.google.firebase.Firebase
import com.google.firebase.auth.GoogleAuthProvider
import com.google.firebase.auth.auth
import com.google.firebase.firestore.firestore

// Tudo o que o app precisa saber sobre quem está logado.
// As telas não falam direto com o Firebase Authentication: passam por aqui.
class AuthRepository {

    private val auth = Firebase.auth
    private val bd = Firebase.firestore

    // Devolve o usuário logado, ou null se ninguém fez login.
    fun usuarioLogado(): Usuario? {
        val atual = auth.currentUser
        if (atual == null) {
            return null
        }

        val email = atual.email ?: ""
        // O tutorial do professor lê só o e-mail. O nome, exigido pelo enunciado,
        // vem do displayName da conta Google.
        val nomeDaConta = atual.displayName
        val nome = if (nomeDaConta.isNullOrBlank()) email else nomeDaConta

        return Usuario(atual.uid, nome, email)
    }

    // Troca o token de ID do Google por uma credencial do Firebase e faz o login.
    // É a função firebaseAuthWithGoogle do tutorial do Conteúdo 6.
    fun entrarComGoogle(
        idToken: String,
        aoConcluir: (Usuario) -> Unit,
        aoFalhar: (Exception?) -> Unit
    ) {
        val credential = GoogleAuthProvider.getCredential(idToken, null)
        auth.signInWithCredential(credential)
            .addOnCompleteListener { task ->
                val usuario = usuarioLogado()
                if (task.isSuccessful && usuario != null) {
                    Log.d("Login", "signInWithCredential:success")
                    salvarUsuario(usuario)
                    aoConcluir(usuario)
                } else {
                    Log.w("Erro", "signInWithCredential:failure", task.exception)
                    aoFalhar(task.exception)
                }
            }
    }

    // Grava o usuário no Firestore a cada login.
    // Como o código do documento é o uid, o .set() cria o documento no primeiro
    // login e, nos seguintes, só atualiza o nome se ele mudou na conta Google.
    private fun salvarUsuario(usuario: Usuario) {
        val dados = hashMapOf(
            FirestoreSchema.CAMPO_UID to usuario.uid,
            FirestoreSchema.CAMPO_NOME to usuario.nome,
            FirestoreSchema.CAMPO_EMAIL to usuario.email
        )

        bd.collection(FirestoreSchema.COLECAO_USUARIOS)
            .document(usuario.uid) // o uid é o código do documento
            .set(dados)
            .addOnSuccessListener {
                Log.d("Login", "Usuário salvo no Firestore.")
            }
            .addOnFailureListener { e ->
                Log.e("Login", "Erro ao salvar o usuário: ${e.localizedMessage}")
            }
    }

    // Encerra a sessão no Firebase. A limpeza das credenciais do aparelho
    // precisa de uma tela e fica na MainActivity.
    fun sair() {
        auth.signOut()
    }
}
