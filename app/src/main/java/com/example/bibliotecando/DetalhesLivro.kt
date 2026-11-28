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

    private val db = FirebaseFirestore.getInstance()
    private var livroId: String = ""
    private var capaUriAtual: String? = null

    // Variáveis de controle do livro
    private var paginasLidas = 0
    private var totalPaginas = 0
    private var statusAtual = "Lendo"
    private var notaAtual = 0.0f
    private val listaComentarios = mutableListOf<String>()

    // Componentes da tela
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

        // Referências do cabeçalho e capa
        val btVoltar = findViewById<TextView>(R.id.btVoltar)
        imgCapa = findViewById(R.id.imgCapa)
        tvTitulo = findViewById(R.id.tvTitulo)
        tvAutor = findViewById(R.id.tvAutor)

        // Referências de progresso, status e nota
        tvStatusAtual = findViewById(R.id.tvStatusAtual)
        tvProgresso = findViewById(R.id.tvProgresso)
        tvPorcentagem = findViewById(R.id.tvPorcentagem)
        progressLeitura = findViewById(R.id.progressLeitura)

        ratingBarNota = findViewById(R.id.ratingBarNota)
        tvValorNota = findViewById(R.id.tvValorNota)

        // Referências de comentários e botões de ação
        tvSemComentarios = findViewById(R.id.tvSemComentarios)
        containerComentarios = findViewById(R.id.containerComentarios)
        val btAdicionarComentario = findViewById<TextView>(R.id.btAdicionarComentario)
        val btAtualizarProgresso = findViewById<Button>(R.id.btAtualizarProgresso)
        val btExcluirLivro = findViewById<ImageView>(R.id.btExcluirLivro)

        // Recupera o ID enviado pela MinhaEstante
        livroId = intent.getStringExtra("livroId") ?: ""
        if (livroId.isNotEmpty()) {
            carregarDadosDoLivro()
        } else {
            Toast.makeText(this, "Livro não encontrado!", Toast.LENGTH_SHORT).show()
            finish()
        }

        // Botão voltar
        btVoltar.setOnClickListener {
            finish()
        }

        // Atualização da nota em estrelas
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

        // Adicionar novo comentário à lista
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
                    if (textoDigitado.isEmpty()) {
                        Toast.makeText(this, "Digite um comentário antes de salvar!", Toast.LENGTH_SHORT).show()
                        return@setPositiveButton
                    }

                    val dataHoje = SimpleDateFormat("dd/MM/yyyy", Locale.getDefault()).format(Date())
                    val comentarioFormatado = "$dataHoje (Pág. $paginasLidas) • $textoDigitado"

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

        // Atualizar Progresso + Status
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

            // <--- ATUALIZADO (Parte 1): Sincroniza páginas ao trocar o status no menu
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

                    if (novaPagina == null || novaPagina < 0 || novaPagina > totalPaginas) {
                        Toast.makeText(
                            this,
                            "Informe um número entre 0 e $totalPaginas!",
                            Toast.LENGTH_SHORT
                        ).show()
                    } else {
                        paginasLidas = novaPagina

                        // <--- ATUALIZADO (Parte 2): Define o status automaticamente pelas páginas lidas
                        statusAtual = when {
                            paginasLidas == totalPaginas -> "Lido"
                            paginasLidas > 0 -> "Lendo"
                            novoStatus == "Quero ler" -> "Quero ler"
                            else -> "Minha Estante"
                        }

                        atualizarTela()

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

        // Botão Excluir Livro com confirmação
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

                    ratingBarNota.rating = notaAtual
                    tvValorNota.text = String.format("%.1f / 5.0", notaAtual)

                    // Carrega a lista de comentários (e aproveita comentário antigo, se existir)
                    listaComentarios.clear()
                    listaComentarios.addAll(livro.comentarios)
                    if (listaComentarios.isEmpty() && livro.comentario.isNotBlank()) {
                        listaComentarios.add(livro.comentario)
                    }
                    renderizarComentarios()

                    carregarCapaComSeguranca(livro.capaUri)
                    atualizarTela()
                } else {
                    Toast.makeText(this, "Dados do livro indisponíveis.", Toast.LENGTH_SHORT).show()
                }
            }
            .addOnFailureListener { e ->
                Toast.makeText(this, "Erro ao carregar detalhes: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    private fun renderizarComentarios() {
        containerComentarios.removeAllViews()

        if (listaComentarios.isEmpty()) {
            tvSemComentarios.visibility = View.VISIBLE
            containerComentarios.visibility = View.GONE
            return
        }

        tvSemComentarios.visibility = View.GONE
        containerComentarios.visibility = View.VISIBLE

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

    private fun atualizarTela() {
        val porcentagem = if (totalPaginas > 0) (paginasLidas * 100) / totalPaginas else 0

        tvProgresso.text = "Progresso: $paginasLidas / $totalPaginas pág."
        tvPorcentagem.text = "$porcentagem%"

        progressLeitura.max = totalPaginas
        progressLeitura.progress = paginasLidas

        tvStatusAtual.text = statusAtual
        val corStatus = when (statusAtual) {
            "Lendo" -> Color.parseColor("#1976D2")
            "Lido" -> Color.parseColor("#2E7D32")
            "Quero ler" -> Color.parseColor("#F57C00")
            else -> Color.parseColor("#8E24AA")
        }
        tvStatusAtual.setTextColor(corStatus)
    }
}