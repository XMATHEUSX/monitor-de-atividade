package com.example.monitordeatividade.data

import com.example.monitordeatividade.data.model.RegistroAtividade
import com.example.monitordeatividade.data.model.TotalAtividade
import com.google.firebase.Firebase
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.firestore

// Acesso aos registros de atividade no Cloud Firestore.
// A gravação é da parte de monitoramento (dev 2) e a leitura é da parte de ranking (dev 3).
class AtividadeRepository {

    private val bd = Firebase.firestore

    // ---------------------------------------------------------------------
    // Gravação (dev 2, issue #13)
    // ---------------------------------------------------------------------

    // Envia um registro de atividade ao servidor e soma os pontos dele
    // no total da pessoa.
    fun gravarRegistro(
        registro: RegistroAtividade,
        aoConcluir: () -> Unit,
        aoFalhar: (Exception) -> Unit
    ) {
        val dados = hashMapOf(
            FirestoreSchema.CAMPO_UID to registro.uid,
            FirestoreSchema.CAMPO_NOME to registro.nome,
            FirestoreSchema.CAMPO_NIVEL to registro.nivel,
            FirestoreSchema.CAMPO_DURACAO to registro.duracao,
            FirestoreSchema.CAMPO_DATA_HORA to registro.dataHora
        )

        // FieldValue.increment soma no valor que já está no servidor,
        // sem precisar ler o total antes. Se o documento ainda não existe,
        // ele é criado com o próprio valor somado.
        val total = hashMapOf(
            FirestoreSchema.CAMPO_UID to registro.uid,
            FirestoreSchema.CAMPO_NOME to registro.nome,
            FirestoreSchema.CAMPO_TOTAL to FieldValue.increment(registro.pontos())
        )

        // Código do documento: quem enviou e em que instante, em milissegundos.
        val codigo = "${registro.uid}_${registro.dataHora.toDate().time}"

        // O batch grava os dois documentos juntos: ou os dois entram, ou nenhum.
        // Assim o total nunca fica diferente da soma dos registros.
        bd.runBatch { batch ->
            batch.set(
                bd.collection(FirestoreSchema.COLECAO_REGISTROS).document(codigo),
                dados
            )
            batch.set(
                bd.collection(FirestoreSchema.COLECAO_TOTAIS).document(registro.uid),
                total,
                SetOptions.merge() // mantém o que já existe e só atualiza estes campos
            )
        }
            .addOnSuccessListener {
                aoConcluir()
            }
            .addOnFailureListener { e ->
                aoFalhar(e)
            }
    }

    // ---------------------------------------------------------------------
    // Leitura (dev 3, issue #14)
    // ---------------------------------------------------------------------

    // Lê o total de pontos de cada pessoa.
    // É um documento por pessoa, então a leitura continua barata mesmo depois
    // de um dia inteiro de registros.
    fun listarTotais(
        aoConcluir: (List<TotalAtividade>) -> Unit,
        aoFalhar: (Exception) -> Unit
    ) {
        bd.collection(FirestoreSchema.COLECAO_TOTAIS)
            .get() // recupera tudo
            .addOnSuccessListener { result ->
                val totais = ArrayList<TotalAtividade>()
                for (document in result) {
                    // O "as?" devolve null se o campo não existir ou tiver outro tipo
                    // (por exemplo, um documento de teste criado errado no console).
                    val uid = document.data.get(FirestoreSchema.CAMPO_UID) as? String
                    val nome = document.data.get(FirestoreSchema.CAMPO_NOME) as? String
                    val total = document.data.get(FirestoreSchema.CAMPO_TOTAL) as? Number

                    if (uid != null) {
                        totais.add(TotalAtividade(uid, nome ?: "", total?.toDouble() ?: 0.0))
                    }
                }
                aoConcluir(totais)
            }
            .addOnFailureListener { e ->
                aoFalhar(e)
            }
    }
}
