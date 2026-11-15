package com.example.bibliotecando

import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.Typeface
import android.os.Bundle
import android.view.View
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.floatingactionbutton.FloatingActionButton

class MinhaEstante : AppCompatActivity() {

    // Cores individuais de cada categoria
    private val corLendo = Color.parseColor("#1976D2")
    private val corLidos = Color.parseColor("#2E7D32")
    private val corQueroLer = Color.parseColor("#F57C00")
    private val corMinhaEstante = Color.parseColor("#8E24AA")
    private val corInativa = Color.parseColor("#A0A4B0")

    private lateinit var btSair: LinearLayout
    private lateinit var fabAdd: FloatingActionButton
    private lateinit var cardBook: CardView

    // Abas
    private lateinit var tabLendo: LinearLayout
    private lateinit var tabLidos: LinearLayout
    private lateinit var tabQueroLer: LinearLayout
    private lateinit var tabMinhaEstante: LinearLayout

    // Textos das abas
    private lateinit var txtLendo: TextView
    private lateinit var txtLidos: TextView
    private lateinit var txtQueroLer: TextView
    private lateinit var txtMinhaEstante: TextView

    // Linhas indicadoras das abas
    private lateinit var lineLendo: View
    private lateinit var lineLidos: View
    private lateinit var lineQueroLer: View
    private lateinit var lineMinhaEstante: View

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_minha_estante)

        // Ajuste das margens da tela
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val lateralPadding = (32 * resources.displayMetrics.density).toInt()

            v.setPadding(
                lateralPadding,
                systemBars.top,
                lateralPadding,
                systemBars.bottom
            )

            insets
        }

        // Referências principais
        btSair = findViewById(R.id.layoutLogout)
        fabAdd = findViewById(R.id.fabAdd)
        cardBook = findViewById(R.id.cardBook)

        // Referências das 4 abas
        tabLendo = findViewById(R.id.tabLendo)
        tabLidos = findViewById(R.id.tabLidos)
        tabQueroLer = findViewById(R.id.tabQueroLer)
        tabMinhaEstante = findViewById(R.id.tabMinhaEstante)

        txtLendo = findViewById(R.id.txtLendo)
        txtLidos = findViewById(R.id.txtLidos)
        txtQueroLer = findViewById(R.id.txtQueroLer)
        txtMinhaEstante = findViewById(R.id.txtMinhaEstante)

        lineLendo = findViewById(R.id.lineLendo)
        lineLidos = findViewById(R.id.lineLidos)
        lineQueroLer = findViewById(R.id.lineQueroLer)
        lineMinhaEstante = findViewById(R.id.lineMinhaEstante)

        // Cliques nas abas com suas respectivas cores (sempre após o findViewById)
        tabLendo.setOnClickListener { selecionarAba(txtLendo, lineLendo, corLendo) }
        tabLidos.setOnClickListener { selecionarAba(txtLidos, lineLidos, corLidos) }
        tabQueroLer.setOnClickListener { selecionarAba(txtQueroLer, lineQueroLer, corQueroLer) }
        tabMinhaEstante.setOnClickListener { selecionarAba(txtMinhaEstante, lineMinhaEstante, corMinhaEstante) }

        // Ação do botão de adicionar livro
        fabAdd.setOnClickListener {
            val intent = Intent(this, NovoLivro::class.java)
            startActivity(intent)
        }

        // Ação do cartão do livro
        cardBook.setOnClickListener {
            val intent = Intent(this, DetalhesLivro::class.java).apply {
                putExtra("titulo", "Clean Code")
                putExtra("autor", "Robert C. Martin")
                putExtra("totalPaginas", 450)
                putExtra("paginasLidas", 120)
            }
            startActivity(intent)
        }

        // Ação do botão de sair
        btSair.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Encerrar Sessão")
                .setMessage("Tem certeza de que deseja sair da sua conta?")
                .setPositiveButton("Sim") { _, _ ->
                    val intent = Intent(this, Login::class.java)
                    intent.flags =
                        Intent.FLAG_ACTIVITY_NEW_TASK or
                                Intent.FLAG_ACTIVITY_CLEAR_TASK
                    startActivity(intent)
                    finish()
                }
                .setNegativeButton("Cancelar", null)
                .show()
        }
    }

    private fun selecionarAba(textoAtivo: TextView, linhaAtiva: View, corAtiva: Int) {
        val todosTextos = listOf(txtLendo, txtLidos, txtQueroLer, txtMinhaEstante)
        val todasLinhas = listOf(lineLendo, lineLidos, lineQueroLer, lineMinhaEstante)

        // Desativa todas as abas
        todosTextos.forEach {
            it.setTextColor(corInativa)
            it.setTypeface(null, Typeface.NORMAL)
        }
        todasLinhas.forEach {
            it.setBackgroundColor(Color.TRANSPARENT)
        }

        // Ativa apenas a aba clicada com a cor específica dela
        textoAtivo.setTextColor(corAtiva)
        textoAtivo.setTypeface(null, Typeface.BOLD)
        linhaAtiva.setBackgroundColor(corAtiva)
    }
}