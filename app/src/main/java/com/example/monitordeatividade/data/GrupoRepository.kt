package com.example.monitordeatividade.data

import com.example.monitordeatividade.data.model.Grupo
import com.example.monitordeatividade.data.model.Usuario
import com.google.firebase.Firebase
import com.google.firebase.firestore.firestore

// Acesso aos grupos no Cloud Firestore.
//
// São duas coleções:
//   Grupo         um documento por grupo (codigo e nome)
//   Participacao  um documento para cada pessoa em cada grupo
//
// Com a participação em coleção própria, uma pessoa pode estar em vários grupos
// e as duas buscas necessárias se resolvem com whereEqualTo:
//   "de quais grupos eu participo?"  -> whereEqualTo("uid", ...)
//   "quem participa deste grupo?"    -> whereEqualTo("grupoCodigo", ...)
class GrupoRepository {

    private val bd = Firebase.firestore

    // Cria o grupo e já coloca o criador como participante.
    fun criarGrupo(
        nome: String,
        usuario: Usuario,
        aoConcluir: (Grupo) -> Unit,
        aoFalhar: (Exception) -> Unit
    ) {
        val grupo = Grupo(gerarCodigo(), nome)

        val dados = hashMapOf(
            FirestoreSchema.CAMPO_CODIGO to grupo.codigo,
            FirestoreSchema.CAMPO_NOME to grupo.nome
        )

        bd.collection(FirestoreSchema.COLECAO_GRUPOS)
            .document(grupo.codigo) // o código do grupo é o código do documento
            .set(dados)
            .addOnSuccessListener {
                gravarParticipacao(grupo, usuario, aoConcluir, aoFalhar)
            }
            .addOnFailureListener { e ->
                aoFalhar(e)
            }
    }

    // Procura o grupo pelo código e coloca o usuário como participante.
    fun entrarNoGrupo(
        codigo: String,
        usuario: Usuario,
        aoConcluir: (Grupo) -> Unit,
        aoNaoEncontrar: () -> Unit,
        aoFalhar: (Exception) -> Unit
    ) {
        bd.collection(FirestoreSchema.COLECAO_GRUPOS)
            .whereEqualTo(FirestoreSchema.CAMPO_CODIGO, codigo)
            .get()
            .addOnSuccessListener { result ->
                if (result.isEmpty) {
                    aoNaoEncontrar()
                } else {
                    val registro = result.elementAt(0).data
                    val grupo = Grupo(
                        registro.get(FirestoreSchema.CAMPO_CODIGO) as? String ?: codigo,
                        registro.get(FirestoreSchema.CAMPO_NOME) as? String ?: ""
                    )
                    gravarParticipacao(grupo, usuario, aoConcluir, aoFalhar)
                }
            }
            .addOnFailureListener { e ->
                aoFalhar(e)
            }
    }

    // Lista os grupos de que o usuário participa.
    fun listarGruposDoUsuario(
        uid: String,
        aoConcluir: (List<Grupo>) -> Unit,
        aoFalhar: (Exception) -> Unit
    ) {
        bd.collection(FirestoreSchema.COLECAO_PARTICIPACOES)
            .whereEqualTo(FirestoreSchema.CAMPO_UID, uid)
            .get()
            .addOnSuccessListener { result ->
                val grupos = ArrayList<Grupo>()
                for (document in result) {
                    // O "as?" evita que um campo ausente vire o texto "null" na tela.
                    val codigo = document.data.get(FirestoreSchema.CAMPO_GRUPO_CODIGO) as? String
                    val nome = document.data.get(FirestoreSchema.CAMPO_GRUPO_NOME) as? String
                    if (codigo != null) {
                        grupos.add(Grupo(codigo, nome ?: ""))
                    }
                }
                aoConcluir(grupos)
            }
            .addOnFailureListener { e ->
                aoFalhar(e)
            }
    }

    // Lista o uid de cada pessoa que participa do grupo. O ranking usa para filtrar.
    fun listarUidsDoGrupo(
        codigo: String,
        aoConcluir: (List<String>) -> Unit,
        aoFalhar: (Exception) -> Unit
    ) {
        bd.collection(FirestoreSchema.COLECAO_PARTICIPACOES)
            .whereEqualTo(FirestoreSchema.CAMPO_GRUPO_CODIGO, codigo)
            .get()
            .addOnSuccessListener { result ->
                val uids = ArrayList<String>()
                for (document in result) {
                    val uid = document.data.get(FirestoreSchema.CAMPO_UID) as? String
                    if (uid != null) {
                        uids.add(uid)
                    }
                }
                aoConcluir(uids)
            }
            .addOnFailureListener { e ->
                aoFalhar(e)
            }
    }

    private fun gravarParticipacao(
        grupo: Grupo,
        usuario: Usuario,
        aoConcluir: (Grupo) -> Unit,
        aoFalhar: (Exception) -> Unit
    ) {
        val dados = hashMapOf(
            FirestoreSchema.CAMPO_GRUPO_CODIGO to grupo.codigo,
            FirestoreSchema.CAMPO_GRUPO_NOME to grupo.nome,
            FirestoreSchema.CAMPO_UID to usuario.uid,
            FirestoreSchema.CAMPO_NOME to usuario.nome
        )

        // Com este código de documento, entrar duas vezes no mesmo grupo
        // regrava o mesmo documento em vez de duplicar a participação.
        bd.collection(FirestoreSchema.COLECAO_PARTICIPACOES)
            .document("${grupo.codigo}_${usuario.uid}")
            .set(dados)
            .addOnSuccessListener {
                aoConcluir(grupo)
            }
            .addOnFailureListener { e ->
                aoFalhar(e)
            }
    }

    // Código de 6 caracteres, sem letras e números que se confundem (0 e O, 1 e I).
    private fun gerarCodigo(): String {
        val caracteres = "ABCDEFGHJKLMNPQRSTUVWXYZ23456789"
        val codigo = StringBuilder()
        for (i in 1..6) {
            codigo.append(caracteres.random())
        }
        return codigo.toString()
    }
}
