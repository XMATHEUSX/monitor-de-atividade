package com.example.monitordeatividade.sensor

import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.content.pm.ServiceInfo
import android.os.Build
import android.os.IBinder
import android.os.PowerManager
import androidx.core.app.NotificationChannelCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.app.ServiceCompat
import androidx.core.content.ContextCompat
import com.example.monitordeatividade.R
import com.example.monitordeatividade.data.AtividadeRepository
import com.example.monitordeatividade.data.AuthRepository
import com.example.monitordeatividade.data.model.RegistroAtividade
import com.example.monitordeatividade.ui.monitoramento.MonitoramentoActivity
import com.google.firebase.Timestamp

// Serviço em primeiro plano (foreground service) que faz o monitoramento.
//
// Por que um serviço e não a própria tela?
// Uma Activity só recebe as leituras do sensor enquanto está visível. Com a tela
// do aparelho apagada ou com outro app aberto, ela para. Um serviço em primeiro
// plano continua rodando nesses casos: o Android só exige que ele mostre uma
// notificação fixa, para o usuário saber que algo está medindo.
//
// A tela conversa com o serviço por Intents (iniciar e parar) e acompanha o
// resultado pelo EstadoMonitoramento.
class MonitoramentoService : Service() {

    companion object {
        const val ACAO_INICIAR = "com.example.monitordeatividade.INICIAR"
        const val ACAO_PARAR = "com.example.monitordeatividade.PARAR"

        private const val CANAL = "monitoramento"
        private const val ID_NOTIFICACAO = 1

        // De quanto em quanto tempo o nível acumulado é enviado ao servidor.
        private const val INTERVALO_DE_ENVIO = 60_000L // 1 minuto, em milissegundos

        // A tela chama estas duas funções; elas mandam o pedido ao serviço.
        fun iniciar(context: Context) {
            val intent = Intent(context, MonitoramentoService::class.java)
            intent.action = ACAO_INICIAR
            ContextCompat.startForegroundService(context, intent)
        }

        fun parar(context: Context) {
            val intent = Intent(context, MonitoramentoService::class.java)
            intent.action = ACAO_PARAR
            context.startService(intent)
        }
    }

    private val authRepository = AuthRepository()
    private val atividadeRepository = AtividadeRepository()
    private val calculadora = CalculadoraNivel()
    private lateinit var sensorMovimento: SensorMovimento

    // Mantém o processador acordado com a tela apagada; sem isso, alguns
    // aparelhos param de entregar as leituras do acelerômetro.
    private var wakeLock: PowerManager.WakeLock? = null

    // Momento em que começou o intervalo que está sendo acumulado.
    private var inicioDoIntervalo = 0L
    private var rodando = false

    override fun onCreate() {
        super.onCreate()
        sensorMovimento = SensorMovimento(this) { x, y, z ->
            aoLerEixos(x, y, z)
        }
    }

    // Chamado a cada startService / startForegroundService.
    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        if (intent?.action == ACAO_PARAR) {
            pararMonitoramento()
        } else {
            iniciarMonitoramento()
        }
        // Se o Android matar o serviço, ele não é recriado sozinho.
        return START_NOT_STICKY
    }

    // Este serviço não é "ligado" (bound) a uma tela, então não precisa disto.
    override fun onBind(intent: Intent?): IBinder? {
        return null
    }

    private fun iniciarMonitoramento() {
        if (rodando) {
            return
        }

        // O Android exige que o serviço vire "primeiro plano" logo depois de
        // iniciado, mostrando a notificação.
        mostrarNotificacao()

        if (!sensorMovimento.disponivel()) {
            EstadoMonitoramento.mensagem.value = "Acelerômetro não disponível"
            encerrarServico()
            return
        }

        val powerManager = getSystemService(Context.POWER_SERVICE) as PowerManager
        wakeLock = powerManager.newWakeLock(
            PowerManager.PARTIAL_WAKE_LOCK, // só o processador; a tela pode apagar
            "MonitorDeAtividade:monitoramento"
        )
        wakeLock?.acquire(12 * 60 * 60 * 1000L) // no máximo 12 horas, por segurança

        calculadora.reiniciar()
        inicioDoIntervalo = System.currentTimeMillis()
        sensorMovimento.iniciar()
        rodando = true
        EstadoMonitoramento.monitorando.value = true
    }

    private fun pararMonitoramento() {
        if (rodando) {
            sensorMovimento.parar()
            // Envia o que foi acumulado desde o último envio.
            enviarRegistro()
            rodando = false
        }
        encerrarServico()
    }

    // Chamada pelo SensorMovimento a cada leitura do acelerômetro.
    private fun aoLerEixos(x: Float, y: Float, z: Float) {
        calculadora.adicionarLeitura(x, y, z)

        EstadoMonitoramento.eixos.value = floatArrayOf(x, y, z)
        EstadoMonitoramento.nivelAtual.value = calculadora.nivelMedio()

        val agora = System.currentTimeMillis()
        if (agora - inicioDoIntervalo >= INTERVALO_DE_ENVIO) {
            enviarRegistro()
        }
    }

    // Envia ao servidor o nível médio do intervalo, com o nome do usuário,
    // a duração e a data/hora, e começa um intervalo novo.
    private fun enviarRegistro() {
        val usuario = authRepository.usuarioLogado()
        if (usuario == null) {
            // A pessoa saiu da conta durante a medição: não há para quem enviar.
            sensorMovimento.parar()
            rodando = false
            encerrarServico()
            return
        }

        val duracao = (System.currentTimeMillis() - inicioDoIntervalo) / 1000
        if (calculadora.quantidadeDeLeituras() == 0 || duracao < 1) {
            return
        }

        val registro = RegistroAtividade(
            usuario.uid,
            usuario.nome,
            calculadora.nivelMedio(),
            duracao,
            Timestamp.now()
        )

        calculadora.reiniciar()
        inicioDoIntervalo = System.currentTimeMillis()

        atividadeRepository.gravarRegistro(
            registro,
            aoConcluir = {
                val enviados = EstadoMonitoramento.registrosEnviados.value ?: 0
                EstadoMonitoramento.registrosEnviados.value = enviados + 1
            },
            aoFalhar = { e ->
                EstadoMonitoramento.mensagem.value =
                    "Erro ao enviar o registro: ${e.localizedMessage}"
            }
        )
    }

    private fun mostrarNotificacao() {
        // Canal de notificação (obrigatório a partir do Android 8).
        val canal = NotificationChannelCompat.Builder(
            CANAL,
            NotificationManagerCompat.IMPORTANCE_LOW // sem som nem vibração
        )
            .setName("Monitoramento de atividade")
            .build()
        NotificationManagerCompat.from(this).createNotificationChannel(canal)

        // Tocar na notificação abre a tela de monitoramento.
        val abrirTela = PendingIntent.getActivity(
            this,
            0,
            Intent(this, MonitoramentoActivity::class.java),
            PendingIntent.FLAG_IMMUTABLE
        )

        // Botão "Parar" na própria notificação.
        val pararIntent = Intent(this, MonitoramentoService::class.java)
        pararIntent.action = ACAO_PARAR
        val parar = PendingIntent.getService(
            this,
            1,
            pararIntent,
            PendingIntent.FLAG_IMMUTABLE
        )

        val notificacao = NotificationCompat.Builder(this, CANAL)
            .setSmallIcon(R.drawable.ic_notificacao_atividade)
            .setContentTitle("Monitorando sua atividade")
            .setContentText("Pode apagar a tela e guardar o celular no bolso.")
            .setContentIntent(abrirTela)
            .addAction(0, "Parar", parar)
            .setOngoing(true) // o usuário não consegue dispensar arrastando
            .build()

        // A partir do Android 14 é preciso dizer o tipo do serviço.
        // "health" é o tipo para serviços que medem atividade física.
        val tipo = if (Build.VERSION.SDK_INT >= 34) {
            ServiceInfo.FOREGROUND_SERVICE_TYPE_HEALTH
        } else {
            0
        }
        ServiceCompat.startForeground(this, ID_NOTIFICACAO, notificacao, tipo)
    }

    private fun encerrarServico() {
        wakeLock?.let {
            if (it.isHeld) {
                it.release()
            }
        }
        wakeLock = null
        EstadoMonitoramento.monitorando.value = false
        EstadoMonitoramento.nivelAtual.value = 0.0
        ServiceCompat.stopForeground(this, ServiceCompat.STOP_FOREGROUND_REMOVE)
        stopSelf()
    }

    // Se o sistema encerrar o serviço por conta própria, ainda tenta enviar
    // o trecho acumulado e liberar o sensor.
    override fun onDestroy() {
        if (rodando) {
            sensorMovimento.parar()
            enviarRegistro()
            rodando = false
        }
        wakeLock?.let {
            if (it.isHeld) {
                it.release()
            }
        }
        EstadoMonitoramento.monitorando.value = false
        super.onDestroy()
    }
}
