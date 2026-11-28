package com.example.bibliotecando

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.firestore.FirebaseFirestore

class MinhaEstante : AppCompatActivity() {

    // Conexão com o banco de dados Firebase Firestore
    private val db = FirebaseFirestore.getInstance()

    // Cores individuais de cada categoria
    private val corLendo = Color.parseColor("#1976D2")
    private val corLidos = Color.parseColor("#2E7D32")
    private val corQueroLer = Color.parseColor("#F57C00")
    private val corMinhaEstante = Color.parseColor("#8E24AA")
    private val corInativa = Color.parseColor("#A0A4B0")

    // Componentes principais da tela
    private lateinit var btSair: LinearLayout
    private lateinit var fabAdd: FloatingActionButton
    private lateinit var rvLivros: RecyclerView
    private lateinit var livroAdapter: LivroAdapter
    private lateinit var txtEmptyState: TextView

    // Abas de categorias
    private lateinit var tabLendo: LinearLayout
    private lateinit var tabLidos: LinearLayout
    private lateinit var tabQueroLer: LinearLayout
    private lateinit var tabMinhaEstante: LinearLayout

    // Textos das abas
    private lateinit var txtLendo: TextView
    private lateinit var txtLidos: TextView
    private lateinit var txtQueroLer: TextView
    private lateinit var txtMinhaEstante: TextView

    // Linhas indicadoras das abas selecionadas
    private lateinit var lineLendo: View
    private lateinit var lineLidos: View
    private lateinit var lineQueroLer: View
    private lateinit var lineMinhaEstante: View

    // Guarda o status da aba selecionada atualmente
    private var statusAbaAtual = "Lendo"

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_minha_estante)

        // Ajusta os espaços da tela para não sobrepor as barras do Android
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val lateralPadding = (24 * resources.displayMetrics.density).toInt()
            v.setPadding(lateralPadding, systemBars.top, lateralPadding, systemBars.bottom)
            insets
        }

        // Conecta os componentes do XML às variáveis Kotlin
        btSair = findViewById(R.id.layoutLogout)
        fabAdd = findViewById(R.id.fabAdd)
        rvLivros = findViewById(R.id.rvLivros)
        txtEmptyState = findViewById(R.id.txtEmptyState)

        // Configura o RecyclerView e o Adapter para exibir os livros
        livroAdapter = LivroAdapter(emptyList()) { livroClicado ->
            // Abre os detalhes do livro selecionado, enviando seu ID
            val intent = Intent(this, DetalhesLivro::class.java).apply {
                putExtra("livroId", livroClicado.id)
            }
            startActivity(intent)
        }
        rvLivros.layoutManager = LinearLayoutManager(this)
        rvLivros.adapter = livroAdapter

        // Localiza as quatro abas de categorias
        tabLendo = findViewById(R.id.tabLendo)
        tabLidos = findViewById(R.id.tabLidos)
        tabQueroLer = findViewById(R.id.tabQueroLer)
        tabMinhaEstante = findViewById(R.id.tabMinhaEstante)

        // Localiza os textos das abas
        txtLendo = findViewById(R.id.txtLendo)
        txtLidos = findViewById(R.id.txtLidos)
        txtQueroLer = findViewById(R.id.txtQueroLer)
        txtMinhaEstante = findViewById(R.id.txtMinhaEstante)

        // Localiza as linhas indicadoras das abas
        lineLendo = findViewById(R.id.lineLendo)
        lineLidos = findViewById(R.id.lineLidos)
        lineQueroLer = findViewById(R.id.lineQueroLer)
        lineMinhaEstante = findViewById(R.id.lineMinhaEstante)

        // Ao clicar em uma aba, altera a seleção e filtra os livros
        tabLendo.setOnClickListener {
            selecionarAba(txtLendo, lineLendo, corLendo)
            carregarLivrosPorAba("Lendo")
        }
        tabLidos.setOnClickListener {
            selecionarAba(txtLidos, lineLidos, corLidos)
            carregarLivrosPorAba("Lido")
        }
        tabQueroLer.setOnClickListener {
            selecionarAba(txtQueroLer, lineQueroLer, corQueroLer)
            carregarLivrosPorAba("Quero ler")
        }
        tabMinhaEstante.setOnClickListener {
            selecionarAba(txtMinhaEstante, lineMinhaEstante, corMinhaEstante)
            carregarLivrosPorAba("Minha Estante")
        }

        // Abre a tela de cadastro de um novo livro
        fabAdd.setOnClickListener {
            startActivity(Intent(this, NovoLivro::class.java))
        }

        // Confirmação antes de encerrar a sessão e voltar ao login
        btSair.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Encerrar Sessão")
                .setMessage("Tem certeza de que deseja sair da sua conta?")
                .setPositiveButton("Sim") { _, _ ->
                    val intent = Intent(this, Login::class.java)
                    intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }

    // Atualiza a lista sempre que o usuário retorna para a estante
    override fun onResume() {
        super.onResume()
        carregarLivrosPorAba(statusAbaAtual)
    }

    // Consulta o Firebase e busca somente os livros do status selecionado
    private fun carregarLivrosPorAba(statusFiltro: String) {
        statusAbaAtual = statusFiltro

        db.collection("livros")
            .whereEqualTo("status", statusFiltro) // Filtro pelo status do livro
            .get()
            .addOnSuccessListener { documentos ->

                // Converte os documentos do Firebase em objetos da classe Livro
                val lista = documentos.mapNotNull { doc ->
                    try {
                        doc.toObject(Livro::class.java).apply { id = doc.id }
                    } catch (e: Exception) {
                        null
                    }
                }

                // Atualiza os dados exibidos no RecyclerView
                livroAdapter.atualizarLista(lista)

                // Exibe uma mensagem quando não existem livros na categoria
                if (lista.isEmpty()) {
                    rvLivros.visibility = View.GONE
                    txtEmptyState.visibility = View.VISIBLE
                    txtEmptyState.text = "Nenhum livro cadastrado em \"$statusFiltro\"."
                } else {
                    rvLivros.visibility = View.VISIBLE
                    txtEmptyState.visibility = View.GONE
                }
            }
            .addOnFailureListener { e ->
                // Informa ao usuário caso ocorra um erro na consulta
                Toast.makeText(this, "Erro ao carregar livros: ${e.message}", Toast.LENGTH_SHORT).show()
            }
    }

    // Controla visualmente qual aba está selecionada
    private fun selecionarAba(textoAtivo: TextView, linhaAtiva: View, corAtiva: Int) {

        val todosTextos = listOf(txtLendo, txtLidos, txtQueroLer, txtMinhaEstante)
        val todasLinhas = listOf(lineLendo, lineLidos, lineQueroLer, lineMinhaEstante)

        // Deixa todas as abas inativas
        todosTextos.forEach {
            it.setTextColor(corInativa)
            it.setTypeface(null, Typeface.NORMAL)
        }
        todasLinhas.forEach {
            it.setBackgroundColor(Color.TRANSPARENT)
        }

        // Destaca a aba selecionada com sua cor e texto em negrito
        textoAtivo.setTextColor(corAtiva)
        textoAtivo.setTypeface(null, Typeface.BOLD)
        linhaAtiva.setBackgroundColor(corAtiva)
    }
}