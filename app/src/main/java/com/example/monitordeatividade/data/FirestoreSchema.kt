package com.example.monitordeatividade.data

// Nomes das coleções e dos campos no Cloud Firestore.
// As três partes do app usam estas constantes, para ninguém digitar um nome diferente.
//
// Tipos dos campos (importa: um número gravado como texto não é achado pelo whereEqualTo):
//
// Usuario            (id do documento = uid)
//   uid: String, nome: String, email: String
//
// Grupo              (id do documento = codigo)
//   codigo: String, nome: String, criadorUid: String (quem pode editar e excluir)
//
// Participacao       (id do documento = codigo do grupo + "_" + uid)
//   grupoCodigo: String, grupoNome: String, criadorUid: String, uid: String, nome: String,
//   entrouEm: Timestamp (quando a pessoa entrou; decide quem herda a administração)
//
// RegistroAtividade  (id do documento = uid + "_" + milissegundos da data/hora)
//   uid: String, nome: String, nivel: Double, duracao: Long (segundos), dataHora: Timestamp
//
// TotalAtividade     (id do documento = uid)
//   uid: String, nome: String, total: Double (soma dos pontos dos registros)
object FirestoreSchema {

    const val COLECAO_USUARIOS = "Usuario"
    const val COLECAO_GRUPOS = "Grupo"
    const val COLECAO_PARTICIPACOES = "Participacao"
    const val COLECAO_REGISTROS = "RegistroAtividade"
    const val COLECAO_TOTAIS = "TotalAtividade"

    // Campos usados em mais de uma coleção
    const val CAMPO_UID = "uid"
    const val CAMPO_NOME = "nome"

    // Usuario
    const val CAMPO_EMAIL = "email"

    // Grupo
    const val CAMPO_CODIGO = "codigo"
    const val CAMPO_CRIADOR_UID = "criadorUid" // também copiado na Participacao

    // Participacao
    const val CAMPO_GRUPO_CODIGO = "grupoCodigo"
    const val CAMPO_GRUPO_NOME = "grupoNome"
    const val CAMPO_ENTROU_EM = "entrouEm"

    // RegistroAtividade
    const val CAMPO_NIVEL = "nivel"
    const val CAMPO_DURACAO = "duracao"
    const val CAMPO_DATA_HORA = "dataHora"

    // TotalAtividade
    const val CAMPO_TOTAL = "total"
}
