package com.example.monitordeatividade.ui.ranking

import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.monitordeatividade.databinding.ActivityRankingBinding
import com.example.monitordeatividade.ui.TelaComLoginActivity

class RankingActivity : TelaComLoginActivity() {
    private lateinit var binding: ActivityRankingBinding
    private lateinit var viewModel: RankingViewModel

    private val adapter = RankingAdapter()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityRankingBinding.inflate(layoutInflater)
        setContentView(binding.root)
        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        viewModel = ViewModelProvider(this)[RankingViewModel::class.java]

        // Lista do ranking, uma linha embaixo da outra
        binding.rvRanking.layoutManager = LinearLayoutManager(this)
        binding.rvRanking.adapter = adapter

        montarFiltro(ArrayList())

        binding.btAtualizar.setOnClickListener {
            viewModel.carregarRanking()
        }

        binding.spFiltro.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long
            ) {
                viewModel.selecionarFiltro(position)
            }

            override fun onNothingSelected(parent: AdapterView<*>?) {

            }
        }

        viewModel.grupos.observe(this) { grupos ->
            val nomes = ArrayList<String>()
            for (grupo in grupos) {
                nomes.add(grupo.nome)
            }
            montarFiltro(nomes)
        }

        viewModel.ranking.observe(this) { ranking ->
            adapter.atualizar(ranking)

            if (ranking.isEmpty()) {
                binding.tvVazio.visibility = View.VISIBLE
            } else {
                binding.tvVazio.visibility = View.GONE
            }
        }

        viewModel.mensagem.observe(this) { mensagem ->
            if (mensagem != null) {
                Toast.makeText(this, mensagem, Toast.LENGTH_LONG).show()
                viewModel.mensagemExibida()
            }
        }
    }

    // Opções do filtro: "Geral" e depois um item para cada grupo do usuário.
    private fun montarFiltro(nomesDosGrupos: List<String>) {
        val opcoes = ArrayList<String>()
        opcoes.add("Geral")
        for (nome in nomesDosGrupos) {
            opcoes.add("Grupo: $nome")
        }

        val spinnerAdapter = ArrayAdapter(this, android.R.layout.simple_spinner_item, opcoes)
        spinnerAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        binding.spFiltro.adapter = spinnerAdapter

        // Mantém a opção que estava escolhida (por exemplo, depois de girar o aparelho).
        if (viewModel.posicaoSelecionada < opcoes.size) {
            binding.spFiltro.setSelection(viewModel.posicaoSelecionada)
        }
    }
}
