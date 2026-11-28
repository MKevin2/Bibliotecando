package com.example.bibliotecando

import android.graphics.BitmapFactory
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.ImageView
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView

// Adapter responsável por conectar a lista de livros à RecyclerView
class LivroAdapter(
    private var listaLivros: List<Livro>,
    private val onLivroClick: (Livro) -> Unit
) : RecyclerView.Adapter<LivroAdapter.LivroViewHolder>() {

    // Guarda as referências dos componentes visuais de cada item da lista
    class LivroViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val ivCapa: ImageView = itemView.findViewById(R.id.ivCapaItem)
        val tvTitulo: TextView = itemView.findViewById(R.id.tvTituloItem)
        val tvSubtitulo: TextView = itemView.findViewById(R.id.tvSubtituloItem)
    }

    // Cria a estrutura visual de cada livro utilizando o XML item_livro
    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): LivroViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_livro, parent, false)

        return LivroViewHolder(view)
    }

    // Preenche cada item com as informações correspondentes ao livro
    override fun onBindViewHolder(holder: LivroViewHolder, position: Int) {
        val livro = listaLivros[position]

        // Exibe o título, autor e progresso da leitura
        holder.tvTitulo.text = livro.titulo
        holder.tvSubtitulo.text =
            "${livro.autor} • Pág. ${livro.paginasLidas}/${livro.totalPaginas}"

        // Limpa a imagem anterior para evitar capas trocadas ao rolar a lista
        holder.ivCapa.setImageDrawable(null)

        // Verifica se o livro possui uma imagem de capa cadastrada
        if (!livro.capaUri.isNullOrEmpty()) {
            try {
                // Recupera a imagem através do endereço URI salvo no livro
                val uri = Uri.parse(livro.capaUri)

                holder.itemView.context.contentResolver.openInputStream(uri)?.use { stream ->
                    val bitmap = BitmapFactory.decodeStream(stream)
                    holder.ivCapa.setImageBitmap(bitmap)
                }

            } catch (e: Exception) {
                // Caso ocorra um erro ao carregar a imagem, mantém a imagem limpa
                holder.ivCapa.setImageDrawable(null)
            }
        }

        // Detecta o clique no livro e envia seus dados para a função responsável
        holder.itemView.setOnClickListener {
            onLivroClick(livro)
        }
    }

    // Informa quantos livros existem na lista
    override fun getItemCount(): Int = listaLivros.size

    // Recebe uma nova lista de livros e atualiza a RecyclerView
    fun atualizarLista(novaLista: List<Livro>) {
        listaLivros = novaLista
        notifyDataSetChanged()
    }
}