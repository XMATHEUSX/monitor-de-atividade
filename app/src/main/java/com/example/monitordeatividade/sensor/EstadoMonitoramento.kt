package com.example.monitordeatividade.sensor

import androidx.lifecycle.LiveData
import androidx.lifecycle.MutableLiveData

// Ponte entre o MonitoramentoService e a tela.
// O serviço escreve aqui; a tela, quando está aberta, observa.
// Como é um "object" (uma única instância no app inteiro), a tela encontra
// o estado atual mesmo se foi fechada e aberta de novo durante a medição.
object EstadoMonitoramento {

    val monitorando = MutableLiveData(false)

    // Última leitura dos eixos X, Y e Z, nesta ordem.
    val eixos = MutableLiveData<FloatArray>()

    // Nível médio do intervalo que está sendo acumulado.
    val nivelAtual = MutableLiveData(0.0)

    // Quantos registros chegaram ao servidor desde que o app abriu.
    val registrosEnviados = MutableLiveData(0)

    // Aviso para a tela mostrar em um Toast.
    val mensagem = MutableLiveData<String?>()

    // Versões só de leitura, para a tela não conseguir alterar o estado.
    fun monitorando(): LiveData<Boolean> = monitorando
    fun eixos(): LiveData<FloatArray> = eixos
    fun nivelAtual(): LiveData<Double> = nivelAtual
    fun registrosEnviados(): LiveData<Int> = registrosEnviados
    fun mensagem(): LiveData<String?> = mensagem
}
