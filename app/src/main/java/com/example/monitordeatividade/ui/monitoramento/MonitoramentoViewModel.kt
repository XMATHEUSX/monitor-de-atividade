package com.example.monitordeatividade.ui.monitoramento

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.LiveData
import com.example.monitordeatividade.sensor.CalculadoraNivel
import com.example.monitordeatividade.sensor.EstadoMonitoramento
import com.example.monitordeatividade.sensor.MonitoramentoService
import com.example.monitordeatividade.sensor.SensorMovimento

// O monitoramento em si roda no MonitoramentoService, que continua com a tela
// apagada. Este ViewModel só liga e desliga o serviço e entrega à tela o estado
// que ele publica no EstadoMonitoramento.
//
// AndroidViewModel é um ViewModel que recebe a aplicação: precisamos dela para
// iniciar o serviço sem depender da tela, que é destruída ao girar o aparelho.
class MonitoramentoViewModel(application: Application) : AndroidViewModel(application) {

    private val calculadora = CalculadoraNivel()

    val monitorando: LiveData<Boolean> = EstadoMonitoramento.monitorando()
    val eixos: LiveData<FloatArray> = EstadoMonitoramento.eixos()
    val nivelAtual: LiveData<Double> = EstadoMonitoramento.nivelAtual()
    val registrosEnviados: LiveData<Int> = EstadoMonitoramento.registrosEnviados()
    val mensagem: LiveData<String?> = EstadoMonitoramento.mensagem()

    fun sensorDisponivel(): Boolean {
        return SensorMovimento.existeAcelerometro(getApplication())
    }

    fun classificar(nivel: Double): String {
        return calculadora.classificar(nivel)
    }

    fun iniciar() {
        if (monitorando.value != true) {
            MonitoramentoService.iniciar(getApplication())
        }
    }

    fun parar() {
        if (monitorando.value == true) {
            MonitoramentoService.parar(getApplication())
        }
    }

    // A tela chama depois de mostrar o aviso, para ele não reaparecer ao girar o aparelho.
    fun mensagemExibida() {
        EstadoMonitoramento.mensagem.value = null
    }

    // Ao fechar a tela o monitoramento NÃO para: ele continua no serviço,
    // até a pessoa tocar em Parar (aqui ou na notificação).
}
