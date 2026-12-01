package com.example.monitordeatividade.data.model

import com.google.firebase.Timestamp

// Uma medição enviada ao servidor: quem, quanto se movimentou, por quanto tempo e quando.
data class RegistroAtividade(
    val uid: String,
    val nome: String,
    val nivel: Double,       // nível médio de movimento no intervalo
    val duracao: Long,       // duração do intervalo, em segundos
    val dataHora: Timestamp
) {
    // Pontos que este registro vale no ranking: nível médio × minutos medidos.
    // Assim 5 minutos de caminhada valem mais que 5 segundos de sacudida.
    fun pontos(): Double {
        return nivel * duracao / 60.0
    }
}
