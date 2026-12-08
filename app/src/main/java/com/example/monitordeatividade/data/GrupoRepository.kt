package com.example.monitordeatividade.data

import com.example.monitordeatividade.data.model.Grupo
import com.example.monitordeatividade.data.model.Usuario
import com.google.firebase.Firebase
import com.google.firebase.Timestamp
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.firestore

// Acesso aos grupos no Cloud Firestore.
//
// São duas coleções:
//   Grupo         um documento por grupo (codigo, nome e quem criou)
//   Participacao  um documento para cada pessoa em cada grupo
//
// Com a participação em coleção própria, uma pessoa pode estar em vários grupos
// e as duas buscas necessárias se resolvem com whereEqualTo:
//   "de quais grupos eu participo?"  -> whereEqualTo("uid", ...)
//   "quem participa deste grupo?"    -> whereEqualTo("grupoCodigo", ...)
//
// O grupo tem um administrador (criadorUid): no começo é quem criou. Só ele
// edita o nome e exclui. Qualquer participante pode sair; se quem sai é o
// administrador, a administração passa para quem está há mais tempo no grupo.
// O app mostra a cada um só os botões que ele pode usar, mas quem garante de
// verdade são as regras do Firestore.
class GrupoRepository {

    private val bd = Firebase.firestore

    // Cria o grupo e já coloca o criador como participante.
    // As duas gravações vão em um lote (batch): ou as duas acontecem, ou nenhuma.
    // Assim não sobra um grupo sem participante se a segunda gravação falhar.
    fun criarGrupo(
        nome: String,
        usuario: Usuario,
        aoConcluir: (Grupo) -> Unit,
        aoFalhar: (Exception) -> Unit
    ) {
        val grupo = Grupo(gerarCodigo(), nome, usuario.uid)

        val dadosDoGrupo = hashMapOf(
            FirestoreSchema.CAMPO_CODIGO to grupo.codigo,
            FirestoreSchema.CAMPO_NOME to grupo.nome,
            FirestoreSchema.CAMPO_CRIADOR_UID to grupo.criadorUid
        )

        bd.runBatch { batch ->
            batch.set(documentoDoGrupo(grupo.codigo), dadosDoGrupo)
            batch.set(documentoDaParticipacao(grupo, usuario), dadosDaParticipacao(grupo, usuario))
        }
            .addOnSuccessListener {
                aoConcluir(grupo)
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
                        registro.get(FirestoreSchema.CAMPO_NOME) as? String ?: "",
                        registro.get(FirestoreSchema.CAMPO_CRIADOR_UID) as? String ?: ""
                    )
                    entrarSeAindaNaoParticipa(grupo, usuario, aoConcluir, aoFalhar)
                }
            }
            .addOnFailureListener { e ->
                aoFalhar(e)
            }
    }

    // Quem já participa não é gravado de novo: assim a data de entrada, que decide
    // quem herda a administração, não volta para "agora".
    private fun entrarSeAindaNaoParticipa(
        grupo: Grupo,
        usuario: Usuario,
        aoConcluir: (Grupo) -> Unit,
        aoFalhar: (Exception) -> Unit
    ) {
        documentoDaParticipacao(grupo, usuario)
            .get()
            .addOnSuccessListener { document ->
                if (document.exists()) {
                    aoConcluir(grupo)
                } else {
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
                    val criadorUid = document.data.get(FirestoreSchema.CAMPO_CRIADOR_UID) as? String
                    if (codigo != null) {
                        grupos.add(Grupo(codigo, nome ?: "", criadorUid ?: ""))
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

    // Muda o nome do grupo.
    // O nome está em dois lugares: no documento do Grupo e na Participacao de cada
    // pessoa (é de lá que a tela "Meus grupos" lê). O lote atualiza todos juntos,
    // para ninguém ficar vendo o nome antigo.
    fun renomearGrupo(
        grupo: Grupo,
        novoNome: String,
        aoConcluir: () -> Unit,
        aoFalhar: (Exception) -> Unit
    ) {
        bd.collection(FirestoreSchema.COLECAO_PARTICIPACOES)
            .whereEqualTo(FirestoreSchema.CAMPO_GRUPO_CODIGO, grupo.codigo)
            .get()
            .addOnSuccessListener { result ->
                bd.runBatch { batch ->
                    batch.update(
                        documentoDoGrupo(grupo.codigo),
                        FirestoreSchema.CAMPO_NOME, novoNome
                    )
                    for (document in result) {
                        batch.update(
                            document.reference,
                            FirestoreSchema.CAMPO_GRUPO_NOME, novoNome
                        )
                    }
                }
                    .addOnSuccessListener {
                        aoConcluir()
                    }
                    .addOnFailureListener { e ->
                        aoFalhar(e)
                    }
            }
            .addOnFailureListener { e ->
                aoFalhar(e)
            }
    }

    // Exclui o grupo e a participação de todo mundo nele, em um lote só.
    // Os registros de atividade e os totais das pessoas não são apagados:
    // elas só deixam de aparecer no ranking deste grupo.
    fun excluirGrupo(
        grupo: Grupo,
        aoConcluir: () -> Unit,
        aoFalhar: (Exception) -> Unit
    ) {
        bd.collection(FirestoreSchema.COLECAO_PARTICIPACOES)
            .whereEqualTo(FirestoreSchema.CAMPO_GRUPO_CODIGO, grupo.codigo)
            .get()
            .addOnSuccessListener { result ->
                bd.runBatch { batch ->
                    for (document in result) {
                        batch.delete(document.reference)
                    }
                    batch.delete(documentoDoGrupo(grupo.codigo))
                }
                    .addOnSuccessListener {
                        aoConcluir()
                    }
                    .addOnFailureListener { e ->
                        aoFalhar(e)
                    }
            }
            .addOnFailureListener { e ->
                aoFalhar(e)
            }
    }

    // Tira o usuário do grupo.
    // Participante comum: apaga só a participação dele.
    // Administrador: a administração passa para quem está há mais tempo no grupo;
    // se ele era a única pessoa, o grupo é excluído, porque ficaria vazio.
    fun sairDoGrupo(
        grupo: Grupo,
        usuario: Usuario,
        aoConcluir: () -> Unit,
        aoFalhar: (Exception) -> Unit
    ) {
        if (grupo.criadorUid != usuario.uid) {
            documentoDaParticipacao(grupo, usuario)
                .delete()
                .addOnSuccessListener {
                    aoConcluir()
                }
                .addOnFailureListener { e ->
                    aoFalhar(e)
                }
            return
        }

        bd.collection(FirestoreSchema.COLECAO_PARTICIPACOES)
            .whereEqualTo(FirestoreSchema.CAMPO_GRUPO_CODIGO, grupo.codigo)
            .get()
            .addOnSuccessListener { result ->
                // Quando cada pessoa entrou no grupo.
                val entradas = HashMap<String, Long?>()
                for (document in result) {
                    val uid = document.data.get(FirestoreSchema.CAMPO_UID) as? String
                    val entrouEm = document.data.get(FirestoreSchema.CAMPO_ENTROU_EM) as? Timestamp
                    if (uid != null) {
                        entradas.put(uid, entrouEm?.toDate()?.time)
                    }
                }

                val sucessor = SucessaoDoGrupo.escolherSucessor(entradas, usuario.uid)

                // Tudo em um lote: ou a troca inteira acontece, ou nada muda.
                bd.runBatch { batch ->
                    batch.delete(documentoDaParticipacao(grupo, usuario))

                    if (sucessor == null) {
                        batch.delete(documentoDoGrupo(grupo.codigo))
                    } else {
                        batch.update(
                            documentoDoGrupo(grupo.codigo),
                            FirestoreSchema.CAMPO_CRIADOR_UID, sucessor
                        )
                        // A participação de cada um guarda quem administra o grupo
                        // (é o que mostra ou esconde os botões na lista).
                        for (document in result) {
                            val uid = document.data.get(FirestoreSchema.CAMPO_UID) as? String
                            if (uid != usuario.uid) {
                                batch.update(
                                    document.reference,
                                    FirestoreSchema.CAMPO_CRIADOR_UID, sucessor
                                )
                            }
                        }
                    }
                }
                    .addOnSuccessListener {
                        aoConcluir()
                    }
                    .addOnFailureListener { e ->
                        aoFalhar(e)
                    }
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
        documentoDaParticipacao(grupo, usuario)
            .set(dadosDaParticipacao(grupo, usuario))
            .addOnSuccessListener {
                aoConcluir(grupo)
            }
            .addOnFailureListener { e ->
                aoFalhar(e)
            }
    }

    // O código do grupo é o código do documento.
    private fun documentoDoGrupo(codigo: String): DocumentReference {
        return bd.collection(FirestoreSchema.COLECAO_GRUPOS).document(codigo)
    }

    // Com este código de documento, entrar duas vezes no mesmo grupo
    // regrava o mesmo documento em vez de duplicar a participação.
    private fun documentoDaParticipacao(grupo: Grupo, usuario: Usuario): DocumentReference {
        return bd.collection(FirestoreSchema.COLECAO_PARTICIPACOES)
            .document("${grupo.codigo}_${usuario.uid}")
    }

    private fun dadosDaParticipacao(grupo: Grupo, usuario: Usuario): HashMap<String, Any> {
        return hashMapOf(
            FirestoreSchema.CAMPO_GRUPO_CODIGO to grupo.codigo,
            FirestoreSchema.CAMPO_GRUPO_NOME to grupo.nome,
            FirestoreSchema.CAMPO_CRIADOR_UID to grupo.criadorUid,
            FirestoreSchema.CAMPO_UID to usuario.uid,
            FirestoreSchema.CAMPO_NOME to usuario.nome,
            FirestoreSchema.CAMPO_ENTROU_EM to Timestamp.now()
        )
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
