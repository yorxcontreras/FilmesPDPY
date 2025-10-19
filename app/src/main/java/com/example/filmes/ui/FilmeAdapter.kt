package com.example.filmes.ui

import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.recyclerview.widget.DiffUtil
import androidx.recyclerview.widget.ListAdapter
import androidx.recyclerview.widget.RecyclerView
import com.example.filmes.R
import com.example.filmes.data.Filme

class FilmeAdapter(
    private val onEditClicked: (Filme) -> Unit,
    private val onDeleteClicked: (Filme) -> Unit
) : ListAdapter<Filme, FilmeAdapter.FilmeViewHolder>(FilmeDiffCallback()) {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): FilmeViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_filme, parent, false)
        return FilmeViewHolder(view)
    }

    override fun onBindViewHolder(holder: FilmeViewHolder, position: Int) {
        val filme = getItem(position)
        holder.bind(filme)
    }

    inner class FilmeViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        private val titulo: TextView = itemView.findViewById(R.id.filme_titulo)
        private val detalhes: TextView = itemView.findViewById(R.id.filme_detalhes)
        private val deleteButton: ImageButton = itemView.findViewById(R.id.btn_delete)
        private val container: LinearLayout = itemView.findViewById(R.id.filme_item_container)

        fun bind(filme: Filme) {
            titulo.text = filme.titulo
            detalhes.text = "${filme.genero} (${filme.anoLancamento})"

            // excluirFilme:
            deleteButton.setOnClickListener {
                onDeleteClicked(filme)
            }

            // atualizarFilme: Abre o formulário de edição
            container.setOnClickListener {
                onEditClicked(filme)
            }
        }
    }
}

class FilmeDiffCallback : DiffUtil.ItemCallback<Filme>() {
    override fun areItemsTheSame(oldItem: Filme, newItem: Filme): Boolean {
        return oldItem.id == newItem.id
    }

    override fun areContentsTheSame(oldItem: Filme, newItem: Filme): Boolean {
        return oldItem == newItem
    }
}