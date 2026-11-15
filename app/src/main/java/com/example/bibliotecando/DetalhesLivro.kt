package com.example.bibliotecando

import android.app.AlertDialog
import android.graphics.Color
import android.net.Uri
import android.os.Bundle
import android.text.InputType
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

class DetalhesLivro : AppCompatActivity() {

    // Variáveis de controle do livro
    private var paginasLidas = 120
    private var totalPaginas = 450
    private var statusAtual = "Lendo"
    private var notaAtual = 0.0f
    private var comentarioAtual = "Leitura obrigatória para engenheiros de software focados em qualidade."

    // Componentes da tela
    private lateinit var tvProgresso: TextView
    private lateinit var tvPorcentagem: TextView
    private lateinit var progressLeitura: ProgressBar
    private lateinit var tvStatusAtual: TextView
    private lateinit var tvComentarios: TextView
    private lateinit var ratingBarNota: RatingBar
    private lateinit var tvValorNota: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_detalhes_livro)

        // Referências do cabeçalho e capa
        val btVoltar = findViewById<TextView>(R.id.btVoltar)
        val imgCapa = findViewById<ImageView>(R.id.imgCapa)
        val tvTitulo = findViewById<TextView>(R.id.tvTitulo)
        val tvAutor = findViewById<TextView>(R.id.tvAutor)

        // Referências de progresso, status, nota e comentários
        tvStatusAtual = findViewById(R.id.tvStatusAtual)
        tvProgresso = findViewById(R.id.tvProgresso)
        tvPorcentagem = findViewById(R.id.tvPorcentagem)
        progressLeitura = findViewById(R.id.progressLeitura)

        ratingBarNota = findViewById(R.id.ratingBarNota)
        tvValorNota = findViewById(R.id.tvValorNota)

        tvComentarios = findViewById(R.id.tvComentarios)
        val btEditarComentario = findViewById<TextView>(R.id.btEditarComentario)
        val btAtualizarProgresso = findViewById<Button>(R.id.btAtualizarProgresso)

        // Recebendo informações do livro via Intent
        tvTitulo.text = intent.getStringExtra("titulo") ?: "Clean Code"
        tvAutor.text = intent.getStringExtra("autor") ?: "Robert C. Martin"
        totalPaginas = intent.getIntExtra("totalPaginas", 450)
        paginasLidas = intent.getIntExtra("paginasLidas", 120)
        statusAtual = intent.getStringExtra("status") ?: "Lendo"
        notaAtual = intent.getFloatExtra("nota", 0.0f)
        comentarioAtual = intent.getStringExtra("comentario") ?: comentarioAtual

        val capaUriString = intent.getStringExtra("capaUri")
        if (!capaUriString.isNullOrEmpty()) {
            imgCapa.setImageURI(Uri.parse(capaUriString))
        }

        // Preenche valores iniciais na tela
        ratingBarNota.rating = notaAtual
        tvValorNota.text = String.format("%.1f / 5.0", notaAtual)
        tvComentarios.text = comentarioAtual
        atualizarTela()

        // Botão voltar
        btVoltar.setOnClickListener {
            finish()
        }

        // 3. Atualização da nota em estrelas
        ratingBarNota.setOnRatingBarChangeListener { _, rating, fromUser ->
            if (fromUser) {
                notaAtual = rating
                tvValorNota.text = String.format("%.1f / 5.0", notaAtual)

            }
        }

        // 2. Diálogo para adicionar ou editar comentários
        btEditarComentario.setOnClickListener {
            val container = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(48, 24, 48, 8)
            }

            val campoComentario = EditText(this).apply {
                setBackgroundResource(R.drawable.bg_input)
                hint = "Escreva suas anotações ou opinião sobre o livro..."
                setText(comentarioAtual)
                minLines = 3
                gravity = android.view.Gravity.TOP or android.view.Gravity.START
                setPadding(32, 24, 32, 24)
            }

            container.addView(campoComentario)

            AlertDialog.Builder(this)
                .setTitle("Comentários")
                .setView(container)
                .setPositiveButton("Salvar") { _, _ ->
                    val novoComentario = campoComentario.text.toString().trim()
                    comentarioAtual = novoComentario.ifEmpty { "Nenhum comentário adicionado." }
                    tvComentarios.text = comentarioAtual
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }

        // 4. Diálogo unificado para atualizar Progresso + Status
        btAtualizarProgresso.setOnClickListener {
            val container = LinearLayout(this).apply {
                orientation = LinearLayout.VERTICAL
                setPadding(48, 24, 48, 8)
            }

            // Label e Seletor de Status (mesmo padrão do NovoLivro)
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

            val adapterStatus = ArrayAdapter(
                this,
                R.layout.item_dropdown,
                opcoesStatus
            )
            campoStatus.setAdapter(adapterStatus)
            campoStatus.setOnClickListener { campoStatus.showDropDown() }

            // Label e Campo de Páginas Lidas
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

            // Se o usuário escolher "Lido", preenche automaticamente com o total de páginas
            campoStatus.setOnItemClickListener { _, _, position, _ ->
                when (opcoesStatus[position]) {
                    "Lido" -> campoPaginas.setText(totalPaginas.toString())
                    "Minha Estante" -> campoPaginas.setText("0")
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

                        statusAtual = when (paginasLidas) {
                            0 -> "Minha Estante"
                            totalPaginas -> "Lido"
                            else -> novoStatus
                        }

                        atualizarTela()
                    }
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }

    // 1. Atualiza progresso, porcentagem e cor do status na tela
    private fun atualizarTela() {
        val porcentagem = if (totalPaginas > 0) (paginasLidas * 100) / totalPaginas else 0

        tvProgresso.text = "Progresso: $paginasLidas / $totalPaginas pág."
        tvPorcentagem.text = "$porcentagem%"

        progressLeitura.max = totalPaginas
        progressLeitura.progress = paginasLidas

        // Atualiza texto e cor da etiqueta de status seguindo a paleta das abas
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