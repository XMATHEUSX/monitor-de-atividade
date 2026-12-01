package com.example.monitordeatividade.ui.grupos

import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import com.example.monitordeatividade.databinding.ActivityGruposBinding
import com.example.monitordeatividade.ui.TelaComLoginActivity

class GruposActivity : TelaComLoginActivity() {
    private lateinit var binding: ActivityGruposBinding
    private lateinit var viewModel: GruposViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityGruposBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        viewModel = ViewModelProvider(this)[GruposViewModel::class.java]

        binding.btCriar.setOnClickListener {
            btCriarOnClick()
        }
        binding.btEntrar.setOnClickListener {
            btEntrarOnClick()
        }

        // Lista dos grupos do usuário
        viewModel.grupos.observe(this) { grupos ->
            val saida = StringBuilder()
            if (grupos.isEmpty()) {
                saida.append("Você ainda não participa de nenhum grupo.")
            } else {
                for (grupo in grupos) {
                    saida.append("${grupo.nome} - código ${grupo.codigo}\n")
                }
            }
            binding.tvMeusGrupos.text = saida.toString()
        }

        // Enquanto o servidor responde, os botões ficam desligados.
        viewModel.ocupado.observe(this) { ocupado ->
            binding.btCriar.isEnabled = !ocupado
            binding.btEntrar.isEnabled = !ocupado
        }

        viewModel.mensagem.observe(this) { mensagem ->
            if (mensagem != null) {
                Toast.makeText(this, mensagem, Toast.LENGTH_LONG).show()
                viewModel.mensagemExibida()
            }
        }
    }

    private fun btCriarOnClick() {
        val nome = binding.etNomeGrupo.text.toString().trim()
        // Só limpa o campo se o pedido foi enviado; com erro, o texto fica para corrigir.
        if (viewModel.criarGrupo(nome)) {
            binding.etNomeGrupo.text.clear()
        }
    }

    private fun btEntrarOnClick() {
        // O código é gravado em maiúsculas, então a busca também precisa ser.
        val codigo = binding.etCodigo.text.toString().trim().uppercase()
        if (viewModel.entrarNoGrupo(codigo)) {
            binding.etCodigo.text.clear()
        }
    }
}
