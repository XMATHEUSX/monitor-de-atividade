package com.example.monitordeatividade.ui.ranking

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.example.monitordeatividade.databinding.ItemRankingBinding
import java.util.Locale

// Liga a lista do ranking ao RecyclerView: cria as linhas e preenche cada uma.
class RankingAdapter : RecyclerView.Adapter<RankingAdapter.RankingViewHolder>() {

    private var itens: List<ItemRanking> = ArrayList()

    // Guarda as views de uma linha (item_ranking.xml).
    class RankingViewHolder(val binding: ItemRankingBinding) :
        RecyclerView.ViewHolder(binding.root)

    fun atualizar(novosItens: List<ItemRanking>) {
        itens = novosItens
        notifyDataSetChanged() // avisa a lista de que os dados mudaram
    }

    // Cria uma linha vazia.
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RankingViewHolder {
        val binding = ItemRankingBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return RankingViewHolder(binding)
    }

    // Preenche a linha com os dados de uma posição da lista.
    override fun onBindViewHolder(holder: RankingViewHolder, position: Int) {
        val item = itens[position]
        holder.binding.tvPosicao.text = "${item.posicao}º"
        holder.binding.tvNome.text = item.nome
        holder.binding.tvTotal.text = String.format(
            Locale.getDefault(),
            "%.2f", item.total
        )
    }

    override fun getItemCount(): Int {
        return itens.size
    }
}
