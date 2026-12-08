package com.example.monitordeatividade.ui.grupos

import android.os.Bundle
import android.view.View
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.appcompat.app.AlertDialog
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.monitordeatividade.data.model.Grupo
import com.example.monitordeatividade.databinding.ActivityGruposBinding
import com.example.monitordeatividade.ui.TelaComLoginActivity

class GruposActivity : TelaComLoginActivity() {
    private lateinit var binding: ActivityGruposBinding
    private lateinit var viewModel: GruposViewModel
    private lateinit var adapter: GrupoAdapter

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

        // Lista dos grupos do usuário. Cada linha avisa a tela quando tocam em
        // Editar, Excluir ou Sair, e a tela abre a caixa de diálogo correspondente.
        adapter = GrupoAdapter(
            viewModel.uidLogado(),
            aoEditar = { grupo -> mostrarDialogoEditar(grupo) },
            aoExcluir = { grupo -> mostrarDialogoExcluir(grupo) },
            aoSair = { grupo -> mostrarDialogoSair(grupo) }
        )
        binding.rvGrupos.layoutManager = LinearLayoutManager(this)
        binding.rvGrupos.adapter = adapter

        viewModel.grupos.observe(this) { grupos ->
            adapter.atualizar(grupos)
            if (grupos.isEmpty()) {
                binding.tvSemGrupos.text = "Você ainda não participa de nenhum grupo."
                binding.tvSemGrupos.visibility = View.VISIBLE
            } else {
                binding.tvSemGrupos.visibility = View.GONE
            }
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

    // Caixa de diálogo com um campo de texto já preenchido com o nome atual.
    private fun mostrarDialogoEditar(grupo: Grupo) {
        val campo = EditText(this)
        campo.setText(grupo.nome)

        AlertDialog.Builder(this)
            .setTitle("Editar grupo")
            .setMessage("Novo nome do grupo ${grupo.codigo}:")
            .setView(campo)
            .setPositiveButton("Salvar") { _, _ ->
                viewModel.renomearGrupo(grupo, campo.text.toString().trim())
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    // Excluir não tem volta, então o app pede confirmação antes.
    private fun mostrarDialogoExcluir(grupo: Grupo) {
        AlertDialog.Builder(this)
            .setTitle("Excluir grupo")
            .setMessage(
                "Excluir o grupo ${grupo.nome}? Todos os participantes saem dele. " +
                        "Os registros de atividade não são apagados."
            )
            .setPositiveButton("Excluir") { _, _ ->
                viewModel.excluirGrupo(grupo)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun mostrarDialogoSair(grupo: Grupo) {
        val mensagem = StringBuilder()
        mensagem.append("Sair do grupo ${grupo.nome}? ")
        if (grupo.criadorUid == viewModel.uidLogado()) {
            // Quem administra o grupo precisa saber o que acontece com ele.
            mensagem.append(
                "Você administra este grupo: a administração passa para quem está há " +
                        "mais tempo nele. Se só você participa, o grupo é excluído."
            )
        } else {
            mensagem.append("Para voltar, você vai precisar do código ${grupo.codigo}.")
        }

        AlertDialog.Builder(this)
            .setTitle("Sair do grupo")
            .setMessage(mensagem.toString())
            .setPositiveButton("Sair") { _, _ ->
                viewModel.sairDoGrupo(grupo)
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun btEntrarOnClick() {
        // O código é gravado em maiúsculas, então a busca também precisa ser.
        val codigo = binding.etCodigo.text.toString().trim().uppercase()
        if (viewModel.entrarNoGrupo(codigo)) {
            binding.etCodigo.text.clear()
        }
    }
}
