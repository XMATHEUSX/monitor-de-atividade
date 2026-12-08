package com.example.monitordeatividade.data

// Decide quem passa a administrar o grupo quando o administrador sai.
// Fica separado do Firestore para poder ser testado sem internet.
object SucessaoDoGrupo {

    // entradas: para cada uid, o momento em que a pessoa entrou no grupo, em
    // milissegundos (null se a participação é antiga e não tem essa informação).
    // Devolve o uid de quem está há mais tempo no grupo, sem contar quem está
    // saindo, ou null se não sobra ninguém.
    fun escolherSucessor(entradas: Map<String, Long?>, uidDeQuemSai: String): String? {
        var sucessor: String? = null
        var entradaDoSucessor: Long = Long.MAX_VALUE

        for ((uid, entrouEm) in entradas) {
            if (uid == uidDeQuemSai) {
                continue
            }

            // Sem data de entrada, a pessoa fica por último na fila.
            val entrada = entrouEm ?: Long.MAX_VALUE

            // Em caso de empate, vale a ordem alfabética do uid, para o resultado
            // ser sempre o mesmo.
            val entrouAntes = entrada < entradaDoSucessor
            val empatou = entrada == entradaDoSucessor && sucessor != null && uid < sucessor
            if (sucessor == null || entrouAntes || empatou) {
                sucessor = uid
                entradaDoSucessor = entrada
            }
        }

        return sucessor
    }
}
