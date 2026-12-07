package com.example.monitordeatividade.ui.monitoramento

import android.Manifest
import android.content.pm.PackageManager
import android.os.Build
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.core.app.ActivityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import com.example.monitordeatividade.databinding.ActivityMonitoramentoBinding
import com.example.monitordeatividade.ui.TelaComLoginActivity
import java.util.Locale

class MonitoramentoActivity : TelaComLoginActivity() {
    // Constante para identificar o pedido de permissão de notificação
    private val PERMISSION_REQUEST_CODE = 3

    private lateinit var binding: ActivityMonitoramentoBinding
    private lateinit var viewModel: MonitoramentoViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityMonitoramentoBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        viewModel = ViewModelProvider(this)[MonitoramentoViewModel::class.java]

        binding.btIniciar.setOnClickListener {
            viewModel.iniciar()
        }
        binding.btParar.setOnClickListener {
            viewModel.parar()
        }

        if (!viewModel.sensorDisponivel()) {
            Toast.makeText(
                this, "Acelerômetro não disponível",
                Toast.LENGTH_LONG
            ).show()
            binding.tvEstado.text = "Acelerômetro não encontrado"
            binding.btIniciar.isEnabled = false
            binding.btParar.isEnabled = false
            return
        }

        pedirPermissaoDeNotificacao()

        viewModel.monitorando.observe(this) { monitorando ->
            binding.btIniciar.isEnabled = !monitorando
            binding.btParar.isEnabled = monitorando

            if (monitorando) {
                binding.tvEstado.text = "Monitorando...\nPode apagar a tela e guardar o celular."
            } else {
                binding.tvEstado.text = "Monitoramento parado"
            }
        }

        viewModel.nivelAtual.observe(this) { nivel ->
            binding.tvNivel.text = String.format(
                Locale.getDefault(),
                "%.2f", nivel
            )
            binding.tvClassificacao.text = viewModel.classificar(nivel)
        }

        viewModel.eixos.observe(this) { eixos ->
            binding.tvX.text = String.format(
                Locale.getDefault(),
                "Eixo X: %.2f m/s²", eixos[0]
            )
            binding.tvY.text = String.format(
                Locale.getDefault(),
                "Eixo Y: %.2f m/s²", eixos[1]
            )
            binding.tvZ.text = String.format(
                Locale.getDefault(),
                "Eixo Z: %.2f m/s²", eixos[2]
            )
        }

        viewModel.registrosEnviados.observe(this) { quantidade ->
            binding.tvEnviados.text = "Registros enviados ao servidor: $quantidade"
        }

        viewModel.mensagem.observe(this) { mensagem ->
            if (mensagem != null) {
                Toast.makeText(this, mensagem, Toast.LENGTH_LONG).show()
                viewModel.mensagemExibida()
            }
        }
    }

    // A partir do Android 13, mostrar notificações exige permissão, como no
    // askNotificationPermission do Conteúdo 7. Sem ela o monitoramento funciona
    // igual, só que a notificação "Monitorando" não aparece na barra.
    private fun pedirPermissaoDeNotificacao() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ActivityCompat.checkSelfPermission(
                this,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(Manifest.permission.POST_NOTIFICATIONS),
                PERMISSION_REQUEST_CODE
            )
        }
    }
}
