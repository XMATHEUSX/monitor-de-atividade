package com.example.monitordeatividade.ui.grupos

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.monitordeatividade.data.model.Grupo
import com.example.monitordeatividade.databinding.ItemGrupoBinding

// Liga a lista "Meus grupos" ao RecyclerView: cria as linhas e preenche cada uma.
// Os botões Editar e Excluir só aparecem para quem criou o grupo.
class GrupoAdapter(
    private val uidLogado: String,
    private val aoEditar: (Grupo) -> Unit,
    private val aoExcluir: (Grupo) -> Unit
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

        val souOCriador = grupo.criadorUid.isNotEmpty() && grupo.criadorUid == uidLogado
        val visibilidade = if (souOCriador) View.VISIBLE else View.GONE
        holder.binding.btEditar.visibility = visibilidade
        holder.binding.btExcluir.visibility = visibilidade

        holder.binding.btEditar.setOnClickListener {
            aoEditar(grupo)
        }
        holder.binding.btExcluir.setOnClickListener {
            aoExcluir(grupo)
        }
    }

    override fun getItemCount(): Int {
        return grupos.size
    }
}
