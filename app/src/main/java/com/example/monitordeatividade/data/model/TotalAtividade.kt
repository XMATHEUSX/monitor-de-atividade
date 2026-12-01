package com.example.monitordeatividade.data.model

// Soma dos pontos de uma pessoa. É o que o ranking lê: um documento por pessoa,
// em vez de todos os registros de todo mundo.
data class TotalAtividade(
    val uid: String,
    val nome: String,
    val total: Double
)
