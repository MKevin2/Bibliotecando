package com.example.bibliotecando

import android.app.AlertDialog
import android.graphics.BitmapFactory
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.ProgressBar
import android.widget.RatingBar
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import java.io.File
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DetalhesLivro : AppCompatActivity() {

    // Conexão com o banco de dados Firebase Firestore
    private val db = FirebaseFirestore.getInstance()

    // Identificação do livro selecionado e localização da capa
    private var livroId: String = ""
    private var capaUriAtual: String? = null

    // Variáveis que controlam as informações da leitura
    private var paginasLidas = 0
    private var totalPaginas = 0
    private var statusAtual = "Lendo"
    private var notaAtual = 0.0f
    private val listaComentarios = mutableListOf<String>()

    // Componentes visuais da tela
    private lateinit var imgCapa: ImageView
    private lateinit var tvTitulo: TextView
    private lateinit var tvAutor: TextView
    private lateinit var tvProgresso: TextView
    private lateinit var tvPorcentagem: TextView
    private lateinit var progressLeitura: ProgressBar
    private lateinit var tvStatusAtual: TextView
    private lateinit var ratingBarNota: RatingBar
    private lateinit var tvValorNota: TextView
    private lateinit var tvSemComentarios: TextView
    private lateinit var containerComentarios: LinearLayout

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalhes_livro)

        // Vincula os componentes do XML às variáveis do Kotlin
        val btVoltar = findViewById<TextView>(R.id.btVoltar)
        imgCapa = findViewById(R.id.imgCapa)
        tvTitulo = findViewById(R.id.tvTitulo)
        tvAutor = findViewById(R.id.tvAutor)

        tvStatusAtual = findViewById(R.id.tvStatusAtual)
        tvProgresso = findViewById(R.id.tvProgresso)
        tvPorcentagem = findViewById(R.id.tvPorcentagem)
        progressLeitura = findViewById(R.id.progressLeitura)

        ratingBarNota = findViewById(R.id.ratingBarNota)
        tvValorNota = findViewById(R.id.tvValorNota)

        tvSemComentarios = findViewById(R.id.tvSemComentarios)
        containerComentarios = findViewById(R.id.containerComentarios)
        val btAdicionarComentario = findViewById<TextView>(R.id.btAdicionarComentario)
        val btAtualizarProgresso = findViewById<Button>(R.id.btAtualizarProgresso)
        val btExcluirLivro = findViewById<ImageView>(R.id.btExcluirLivro)

        // Recebe o ID do livro enviado pela tela MinhaEstante
        livroId = intent.getStringExtra("livroId") ?: ""

        // Verifica se o ID foi recebido para carregar os dados do livro
        if (livroId.isNotEmpty()) {
            carregarDadosDoLivro()
        } else {
            Toast.makeText(this, "Livro não encontrado!", Toast.LENGTH_SHORT).show()
            finish()
        }

        // Retorna para a tela anterior
        btVoltar.setOnClickListener {
            finish()
        }

        // Salva a avaliação do livro no Firestore quando as estrelas são alteradas
        ratingBarNota.setOnRatingBarChangeListener { _, rating, fromUser ->
            if (fromUser && livroId.isNotEmpty()) {
                notaAtual = rating
                tvValorNota.text = String.format("%.1f / 5.0", notaAtual)

                db.collection("livros").document(livroId)
                    .update("nota", notaAtual)
                    .addOnSuccessListener {
                        Toast.makeText(this, "Nota Atualizada!", Toast.LENGTH_SHORT).show()
                    }
                    .addOnFailureListener {
                        Toast.makeText(this, "Erro ao salvar nota!", Toast.LENGTH_SHORT).show()
                    }
            }
        }

        // Abre uma janela para o usuário adicionar um comentário sobre o livro
        btAdicionarComentario.setOnClickListener {
            val container = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(48, 24, 48, 8)
            }

            val campoComentario = EditText(this).apply {
                setBackgroundResource(R.drawable.bg_input)
                hint = "Escreva uma nova anotação sobre o livro..."
                minLines = 3
                gravity = Gravity.TOP or Gravity.START
                setPadding(32, 24, 32, 24)
            }

            container.addView(campoComentario)

            AlertDialog.Builder(this)
                .setTitle("Novo Comentário")
                .setView(container)
                .setPositiveButton("Salvar") { _, _ ->
                    val textoDigitado = campoComentario.text.toString().trim()

                    // Impede salvar comentários vazios
                    if (textoDigitado.isEmpty()) {
                        Toast.makeText(this, "Digite um comentário antes de salvar!", Toast.LENGTH_SHORT).show()
                        return@setPositiveButton
                    }

                    // Registra a data e a página atual junto ao comentário
                    val dataHoje = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
                    val comentarioFormatado = "$dataHoje (Pág. $paginasLidas) • $textoDigitado"

                    // Salva o comentário no banco de dados
                    if (livroId.isNotEmpty()) {
                        db.collection("livros").document(livroId)
                            .update("comentarios", FieldValue.arrayUnion(comentarioFormatado))
                            .addOnSuccessListener {
                                listaComentarios.add(comentarioFormatado)
                                renderizarComentarios()
                                Toast.makeText(this, "Comentário Adicionado!", Toast.LENGTH_SHORT).show()
                            }
                            .addOnFailureListener {
                                Toast.makeText(this, "Erro ao adicionar comentário!", Toast.LENGTH_SHORT).show()
                            }
                    }
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }

        // Abre a janela para alterar o status e a quantidade de páginas lidas
        btAtualizarProgresso.setOnClickListener {
            val container = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(48, 24, 48, 8)
            }

            val labelStatus = TextView(this).apply {
                text = "Status de Leitura:"
                setTextColor(Color.parseColor("#374151"))
                textSize = 14f
                setPadding(0, 0, 0, 12)
            }

            // Opções disponíveis para o status do livro
            val opcoesStatus = arrayOf("Lendo", "Lido", "Quero ler", "Minha Estante")
            val campoStatus = AutoCompleteTextView(this).apply {
                setBackgroundResource(R.drawable.bg_input)
                isFocusable = false
                isClickable = true
                inputType = InputType.TYPE_NULL
                setPadding(32, 24, 32, 24)
                setText(statusAtual, false)
            }

            val adapterStatus = ArrayAdapter(this, R.layout.item_dropdown, opcoesStatus)
            campoStatus.setAdapter(adapterStatus)
            campoStatus.setOnClickListener { campoStatus.showDropDown() }

            val labelPaginas = TextView(this).apply {
                text = "Páginas Lidas (máx. $totalPaginas):"
                setTextColor(Color.parseColor("#374151"))
                textSize = 14f
                setPadding(0, 28, 0, 12)
            }

            val campoPaginas = EditText(this).apply {
                setBackgroundResource(R.drawable.bg_input)
                inputType = InputType.TYPE_CLASS_NUMBER
                hint = "Quantidade de páginas lidas"
                setText(paginasLidas.toString())
                setPadding(32, 24, 32, 24)
            }

            // Ajusta automaticamente as páginas conforme o status escolhido
            campoStatus.setOnItemClickListener { _, _, position, _ ->
                when (opcoesStatus[position]) {
                    "Lido" -> campoPaginas.setText(totalPaginas.toString())
                    "Minha Estante", "Quero ler" -> campoPaginas.setText("0")
                    "Lendo" -> {
                        val atual = campoPaginas.text.toString().toIntOrNull() ?: 0
                        if (atual <= 0 || atual >= totalPaginas) {
                            campoPaginas.setText("1")
                        }
                    }
                }
            }

            container.addView(labelStatus)
            container.addView(campoStatus)
            container.addView(labelPaginas)
            container.addView(campoPaginas)

            AlertDialog.Builder(this)
                .setTitle("Atualizar Leitura")
                .setView(container)
                .setPositiveButton("Atualizar") { _, _ ->
                    val novaPagina = campoPaginas.text.toString().toIntOrNull()
                    val novoStatus = campoStatus.text.toString().trim()

                    // Valida se a quantidade de páginas está dentro do limite do livro
                    if (novaPagina == null || novaPagina < 0 || novaPagina > totalPaginas) {
                        Toast.makeText(
                            this,
                            "Informe um número entre 0 e $totalPaginas!",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        paginasLidas = novaPagina

                        // Define o status automaticamente de acordo com o progresso
                        statusAtual = when {
                            paginasLidas == totalPaginas -> "Lido"
                            paginasLidas > 0 -> "Lendo"
                            novoStatus == "Quero ler" -> "Quero ler"
                            else -> "Minha Estante"
                        }

                        // Atualiza as informações exibidas na tela
                        atualizarTela()

                        // Salva o novo progresso e status no Firestore
                        if (livroId.isNotEmpty()) {
                            db.collection("livros").document(livroId)
                                .update(
                                    mapOf(
                                        "paginasLidas" to paginasLidas,
                                        "status" to statusAtual
                                    )
                                )
                                .addOnSuccessListener {
                                    Toast.makeText(this, "Progresso e Status Atualizados!", Toast.LENGTH_SHORT).show()
                                }
                                .addOnFailureListener {
                                    Toast.makeText(this, "Erro ao atualizar leitura!", Toast.LENGTH_SHORT).show()
                                }
                        }
                    }
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }

        // Solicita confirmação antes de excluir o livro
        btExcluirLivro.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Excluir Livro")
                .setMessage("Tem certeza de que deseja remover \"${tvTitulo.text}\" da sua estante?")
                .setPositiveButton("Excluir") { _, _ ->
                    excluirLivro()
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }

    // Busca no Firestore os dados do livro selecionado e preenche a tela
    private fun carregarDadosDoLivro() {
        db.collection("livros").document(livroId)
            .get()
            .addOnSuccessListener { doc ->
                val livro = doc.toObject(Livro::class.java)
                if (livro != null) {
                    tvTitulo.text = livro.titulo
                    tvAutor.text = livro.autor
                    totalPaginas = livro.totalPaginas
                    paginasLidas = livro.paginasLidas
                    statusAtual = livro.status
                    notaAtual = livro.nota
                    capaUriAtual = livro.capaUri

                    // Preenche a avaliação e o valor da nota
                    ratingBarNota.rating = notaAtual
                    tvValorNota.text = String.format("%.1f / 5.0", notaAtual)

                    // Recupera os comentários salvos, incluindo o campo antigo se necessário
                    listaComentarios.clear()
                    listaComentarios.addAll(livro.comentarios)
                    if (listaComentarios.isEmpty() && livro.comentario.isNotBlank()) {
                        listaComentarios.add(livro.comentario)
                    }

                    // Exibe os comentários e a capa do livro
                    renderizarComentarios()
                    carregarCapaComSeguranca(livro.capaUri)

                    // Atualiza o progresso e o status na interface
                    atualizarTela()
                } else {
                    Toast.makeText(this, "Dados do livro indisponíveis.", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Erro ao carregar detalhes: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    // Monta visualmente a lista de comentários na tela
    private fun renderizarComentarios() {
        containerComentarios.removeAllViews()

        // Exibe uma mensagem quando não existem comentários
        if (listaComentarios.isEmpty()) {
            tvSemComentarios.visibility = View.VISIBLE
            containerComentarios.visibility = View.GONE
            return
        }

        tvSemComentarios.visibility = View.GONE
        containerComentarios.visibility = View.VISIBLE

        // Cria um componente visual para cada comentário
        listaComentarios.forEachIndexed { index, textoComentario ->
            val itemLayout = LinearLayout(this).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setBackgroundResource(R.drawable.bg_input)
                setPadding(24, 16, 16, 16)
                val params = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                )
                if (index > 0) params.topMargin = 14
                layoutParams = params
            }

            val tvItem = TextView(this).apply {
                text = textoComentario
                setTextColor(Color.parseColor("#374151"))
                textSize = 12f
                layoutParams = LinearLayout.LayoutParams(
                    0,
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    1f
                )
            }

            // Botão para remover um comentário específico
            val btRemoverItem = TextView(this).apply {
                text = "×"
                setTextColor(Color.parseColor("#9CA3AF"))
                textSize = 18f
                setPadding(16, 4, 8, 4)
                setOnClickListener {
                    removerComentario(textoComentario)
                }
            }

            itemLayout.addView(tvItem)
            itemLayout.addView(btRemoverItem)
            containerComentarios.addView(itemLayout)
        }
    }

    // Remove um comentário do Firestore após a confirmação do usuário
    private fun removerComentario(comentarioParaRemover: String) {
        AlertDialog.Builder(this)
            .setTitle("Remover Comentário")
            .setMessage("Deseja apagar este comentário?")
            .setPositiveButton("Remover") { _, _ ->
                db.collection("livros").document(livroId)
                    .update("comentarios", FieldValue.arrayRemove(comentarioParaRemover))
                    .addOnSuccessListener {
                        listaComentarios.remove(comentarioParaRemover)
                        renderizarComentarios()
                        Toast.makeText(this, "Comentário removido!", Toast.LENGTH_SHORT).show()
                    }
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    // Exclui o registro do livro no Firestore e tenta apagar sua capa local
    private fun excluirLivro() {
        if (livroId.isEmpty()) return

        db.collection("livros").document(livroId)
            .delete()
            .addOnSuccessListener {

                // Apaga também a cópia local da capa, se existir
                try {
                    capaUriAtual?.let { uriStr ->
                        val uri = Uri.parse(uriStr)
                        if (uri.scheme == "file" && uri.path != null) {
                            File(uri.path!!).delete()
                        }
                    }
                } catch (_: Exception) {
                }

                Toast.makeText(this, "Livro excluído com sucesso!", Toast.LENGTH_SHORT).show()
                finish()
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Erro ao excluir livro: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    // Carrega a imagem da capa usando o endereço armazenado
    private fun carregarCapaComSeguranca(capaUriString: String?) {
        imgCapa.setImageDrawable(null)
        if (!capaUriString.isNullOrEmpty()) {
            try {
                val uri = Uri.parse(capaUriString)
                contentResolver.openInputStream(uri)?.use { stream ->
                    val bitmap = BitmapFactory.decodeStream(stream)
                    imgCapa.setImageBitmap(bitmap)
                }
            } catch (e: Exception) {
                imgCapa.setImageDrawable(null)
            }
        }
    }

    // Atualiza o progresso, a porcentagem, a barra e a cor do status na tela
    private fun atualizarTela() {
        val porcentagem = if (totalPaginas > 0) (paginasLidas * 100) / totalPaginas else 0

        tvProgresso.text = "Progresso: $paginasLidas / $totalPaginas pág."
        tvPorcentagem.text = "$porcentagem%"

        progressLeitura.max = totalPaginas
        progressLeitura.progress = paginasLidas

        tvStatusAtual.text = statusAtual

        // Define uma cor diferente para cada status de leitura
        val corStatus = when (statusAtual) {
            "Lendo" -> Color.parseColor("#1976D2")
            "Lido" -> Color.parseColor("#2E7D32")
            "Quero ler" -> Color.parseColor("#F57C00")
            else -> Color.parseColor("#8E24AA")
        }

        tvStatusAtual.setTextColor(corStatus)
    }
}