package com.example.bibliotecando

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.view.View
import android.widget.ArrayAdapter
import android.widget.AutoCompleteTextView
import android.widget.Button
import android.widget.EditText
import android.widget.ImageView
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity

class NovoLivro : AppCompatActivity() {

    private lateinit var btVoltar: TextView
    private lateinit var btSalvarLivro: Button
    private lateinit var etTitulo: EditText
    private lateinit var etAutor: EditText
    private lateinit var etTotalPaginas: EditText
    private lateinit var spStatus: AutoCompleteTextView

    private lateinit var layoutSelecionarCapa: LinearLayout
    private lateinit var ivCapaPreview: ImageView
    private lateinit var tvTextoCapa: TextView

    // Guarda o caminho (URI) da imagem selecionada
    private var capaUri: Uri? = null

    // Registra o contrato para abrir a galeria do celular
    private val selecionarImagemLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            capaUri = uri
            ivCapaPreview.setImageURI(uri)
            ivCapaPreview.visibility = View.VISIBLE
            tvTextoCapa.text = "Capa selecionada (toque para alterar)"
            tvTextoCapa.setTextColor(android.graphics.Color.parseColor("#1F2937"))
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_novo_livro)

        // Inicialização dos componentes
        btVoltar = findViewById(R.id.btVoltar)
        btSalvarLivro = findViewById(R.id.btSalvarLivro)
        etTitulo = findViewById(R.id.etTitulo)
        etAutor = findViewById(R.id.etAutor)
        etTotalPaginas = findViewById(R.id.etTotalPaginas)
        spStatus = findViewById(R.id.spStatus)

        layoutSelecionarCapa = findViewById(R.id.layoutSelecionarCapa)
        ivCapaPreview = findViewById(R.id.ivCapaPreview)
        tvTextoCapa = findViewById(R.id.tvTextoCapa)

        // Configuração do Status
        val opcoesStatus = arrayOf("Lendo", "Lido", "Quero ler", "Minha Estante")
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, opcoesStatus)
        spStatus.setAdapter(adapter)
        spStatus.setText(opcoesStatus[0], false)

        spStatus.setOnClickListener { spStatus.showDropDown() }
        spStatus.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) spStatus.showDropDown()
        }

        // Clique para abrir a galeria filtrando apenas imagens
        layoutSelecionarCapa.setOnClickListener {
            selecionarImagemLauncher.launch("image/*")
        }

        // Botão voltar
        btVoltar.setOnClickListener {
            finish()
        }

        // Botão salvar
        btSalvarLivro.setOnClickListener {
            val titulo = etTitulo.text.toString().trim()
            val autor = etAutor.text.toString().trim()
            val status = spStatus.text.toString().trim()
            val totalPaginas = etTotalPaginas.text.toString().toIntOrNull()

            if (titulo.isEmpty() || autor.isEmpty()) {
                Toast.makeText(this, "Preencha o Título e o Autor!", Toast.LENGTH_SHORT).show()
            } else if (totalPaginas == null || totalPaginas <= 0) {
                Toast.makeText(this, "Informe uma Quantidade Válida de Páginas!", Toast.LENGTH_SHORT).show()
            } else {
                val resultado = Intent().apply {
                    putExtra("titulo", titulo)
                    putExtra("autor", autor)
                    putExtra("totalPaginas", totalPaginas)
                    putExtra("status", status)
                    // Envia o endereço da imagem como String (ou null se o usuário não escolheu)
                    putExtra("capaUri", capaUri?.toString())
                }

                setResult(RESULT_OK, resultado)
                Toast.makeText(this, "Livro Cadastrado com Sucesso!", Toast.LENGTH_SHORT).show()
                finish()
            }
        }
    }
}