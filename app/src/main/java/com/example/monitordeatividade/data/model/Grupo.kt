package com.example.monitordeatividade.data.model

// Grupo de classificação. O codigo é o que a pessoa digita para entrar no grupo.
// O criadorUid diz quem administra o grupo: no começo é quem criou, e passa para
// outra pessoa se o administrador sair. Só o administrador pode editar e excluir.
// (Grupos criados antes dessa função não têm administrador: fica o texto vazio.)
data class Grupo(
    val codigo: String,
    val nome: String,
    val criadorUid: String = ""
)
