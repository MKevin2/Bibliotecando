package com.example.bibliotecando

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import android.util.Patterns
import android.widget.Toast

class Login : AppCompatActivity() {

    private lateinit var etEmail: EditText
    private lateinit var etPassword: EditText
    private lateinit var btLogin: Button
    private lateinit var btSair: LinearLayout
    private lateinit var tvMensagem: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_login)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val lateralPadding = (32 * resources.displayMetrics.density).toInt()
            v.setPadding(lateralPadding, systemBars.top, lateralPadding, systemBars.bottom)
            insets
        }

        // Fazendo o vínculo dos componentes declarados
        btLogin = findViewById(R.id.btLogin)
        btSair = findViewById(R.id.layoutLogout)
        etEmail = findViewById(R.id.etEmail)
        etPassword = findViewById(R.id.etPassword)
        tvMensagem = findViewById(R.id.tvMensagem)

        btLogin.setOnClickListener {
            val usuario = etEmail.text.toString().trim()
            val senha = etPassword.text.toString()

            if (usuario.isEmpty()) {
                Toast.makeText(this, "Por favor, Digite o E-mail!", Toast.LENGTH_SHORT).show()
                etEmail.requestFocus()
            } else if (!usuario.contains("@")) {
                Toast.makeText(this, "Digite um E-mail Válido!", Toast.LENGTH_SHORT).show()
                etEmail.requestFocus()
            } else if (senha.isEmpty()) {
                Toast.makeText(this, "Por favor, Digite a Senha!", Toast.LENGTH_SHORT).show()
                etPassword.requestFocus()
            } else if (usuario == "biblio@mail.com" && senha == "1234") {
                Toast.makeText(this, "Login Realizado com Sucesso!", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, MinhaEstante::class.java)
                startActivity(intent)
                finish()
            } else {
                Toast.makeText(this, "Usuário ou Senha Inválidos!", Toast.LENGTH_SHORT).show()
                etEmail.requestFocus()
                etEmail.selectAll()
            }
        }

        btSair.setOnClickListener {
            AlertDialog.Builder(this)
                .setTitle("Finalizar aplicativo")
                .setMessage("Deseja realmente sair do aplicativo?")
                .setNegativeButton("Cancelar", null)
                .setPositiveButton("Sair") { _, _ ->
                    finishAffinity()
                }
                .show()
        }
    }
}