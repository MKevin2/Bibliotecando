package com.example.bibliotecando

import android.content.Intent
import android.os.Bundle
import android.widget.ProgressBar
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.jvm.java

class MainActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        // Localiza a barra de progresso no XML
        val progressBar = findViewById<ProgressBar>(R.id.pgb)

        // Executa o carregamento da Splash Screen
        lifecycleScope.launch {

            // Define o tempo total de carregamento: 3 segundos
            val tempoTotalMs = 3000L
            val passos = 100
            val tempoPorPasso = tempoTotalMs / passos

            // Atualiza a barra de progresso gradualmente
            for (i in 1..passos) {
                delay(tempoPorPasso)
                progressBar.progress = i
            }

            // Abre a tela de Login após o carregamento
            val intent = Intent(this@MainActivity, Login::class.java)
            startActivity(intent)
            finish()
        }
    }
}
