package com.example.monitordeatividade.data.model

// Pessoa que fez login no app. O uid vem do Firebase Authentication.
data class Usuario(
    val uid: String,
    val nome: String,
    val email: String
)
