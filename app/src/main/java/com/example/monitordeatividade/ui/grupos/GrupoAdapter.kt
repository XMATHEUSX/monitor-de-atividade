package com.example.monitordeatividade.ui.grupos

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.monitordeatividade.data.model.Grupo
import com.example.monitordeatividade.databinding.ItemGrupoBinding

// Liga a lista "Meus grupos" ao RecyclerView: cria as linhas e preenche cada uma.
// O administrador do grupo vê Editar e Excluir; todos veem Sair.
class GrupoAdapter(
    private val uidLogado: String,
    private val aoEditar: (Grupo) -> Unit,
    private val aoExcluir: (Grupo) -> Unit,
    private val aoSair: (Grupo) -> Unit
) : RecyclerView.Adapter<GrupoAdapter.GrupoViewHolder>() {

    private var grupos: List<Grupo> = ArrayList()

    // Guarda as views de uma linha (item_grupo.xml).
    class GrupoViewHolder(val binding: ItemGrupoBinding) :
        RecyclerView.ViewHolder(binding.root)

    fun atualizar(novosGrupos: List<Grupo>) {
        grupos = novosGrupos
        notifyDataSetChanged() // avisa a lista de que os dados mudaram
    }

    // Cria uma linha vazia.
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): GrupoViewHolder {
        val binding = ItemGrupoBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return GrupoViewHolder(binding)
    }

    // Preenche a linha com os dados de uma posição da lista.
    override fun onBindViewHolder(holder: GrupoViewHolder, position: Int) {
        val grupo = grupos[position]
        holder.binding.tvNome.text = grupo.nome
        holder.binding.tvCodigo.text = "Código: ${grupo.codigo}"

        val souAdministrador = grupo.criadorUid.isNotEmpty() && grupo.criadorUid == uidLogado
        val visibilidade = if (souAdministrador) View.VISIBLE else View.GONE
        holder.binding.btEditar.visibility = visibilidade
        holder.binding.btExcluir.visibility = visibilidade
        if (souAdministrador) {
            holder.binding.tvCodigo.text = "Código: ${grupo.codigo} · você administra"
        }

        holder.binding.btEditar.setOnClickListener {
            aoEditar(grupo)
        }
        holder.binding.btExcluir.setOnClickListener {
            aoExcluir(grupo)
        }
        holder.binding.btSair.setOnClickListener {
            aoSair(grupo)
        }
    }

    override fun getItemCount(): Int {
        return grupos.size
    }
}
