package com.example.monitordeatividade.data.model

// Grupo de classificação. O codigo é o que a pessoa digita para entrar no grupo.
// O criadorUid diz quem criou o grupo: só essa pessoa pode editar e excluir.
// (Grupos criados antes dessa função não têm criador e ficam com o texto vazio.)
data class Grupo(
    val codigo: String,
    val nome: String,
    val criadorUid: String = ""
)
