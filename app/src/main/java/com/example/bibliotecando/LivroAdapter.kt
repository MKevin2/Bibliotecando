package com.example.bibliotecando

import android.graphics.BitmapFactory
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

class LivroAdapter(
    private var listaLivros: List<Livro>,
    private val onLivroClick: (Livro) -> Unit
) : RecyclerView.Adapter<LivroAdapter.LivroViewHolder>() {

    class LivroViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivCapa: ImageView = itemView.findViewById(R.id.ivCapaItem)
        val tvTitulo: TextView = itemView.findViewById(R.id.tvTituloItem)
        val tvSubtitulo: TextView = itemView.findViewById(R.id.tvSubtituloItem)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LivroViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_livro, parent, false)
        return LivroViewHolder(view)
    }

    override fun onBindViewHolder(holder: LivroViewHolder, position: Int) {
        val livro = listaLivros[position]

        holder.tvTitulo.text = livro.titulo
        holder.tvSubtitulo.text = "${livro.autor} • Pág. ${livro.paginasLidas}/${livro.totalPaginas}"

        // Limpa a imagem anterior (evita imagens trocadas ao rolar a lista)
        holder.ivCapa.setImageDrawable(null)

        if (!livro.capaUri.isNullOrEmpty()) {
            try {
                val uri = Uri.parse(livro.capaUri)
                holder.itemView.context.contentResolver.openInputStream(uri)?.use { stream ->
                    val bitmap = BitmapFactory.decodeStream(stream)
                    holder.ivCapa.setImageBitmap(bitmap)
                }
            } catch (e: Exception) {
                // Caso a URI temporária tenha expirado, mantém apenas o fundo cinza sem quebrar o app
                holder.ivCapa.setImageDrawable(null)
            }
        }

        holder.itemView.setOnClickListener {
            onLivroClick(livro)
        }
    }

    override fun getItemCount(): Int = listaLivros.size

    fun atualizarLista(novaLista: List<Livro>) {
        listaLivros = novaLista
        notifyDataSetChanged()
    }
}