package com.example.bibliotecando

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
import com.google.firebase.firestore.FirebaseFirestore

class NovoLivro : AppCompatActivity() {

    private val db = FirebaseFirestore.getInstance()

    private lateinit var btVoltar: TextView
    private lateinit var btSalvarLivro: Button
    private lateinit var etTitulo: EditText
    private lateinit var etAutor: EditText
    private lateinit var etTotalPaginas: EditText
    private lateinit var spStatus: AutoCompleteTextView
    private lateinit var layoutSelecionarCapa: LinearLayout
    private lateinit var ivCapaPreview: ImageView
    private lateinit var tvTextoCapa: TextView

    private var capaUri: Uri? = null

    private val selecionarImagemLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {
            val uriLocal = copiarImagemParaArmazenamentoInterno(uri)
            if (uriLocal != null) {
                capaUri = uriLocal
                ivCapaPreview.setImageURI(uriLocal)
                ivCapaPreview.visibility = View.VISIBLE
                tvTextoCapa.text = "Capa selecionada (Toque para alterar)"
                tvTextoCapa.setTextColor(android.graphics.Color.parseColor("#1F2937"))
            }
        }
    }

    private fun copiarImagemParaArmazenamentoInterno(uriOrigem: Uri): Uri? {
        return try {
            val arquivoDestino = java.io.File(filesDir, "capa_${System.currentTimeMillis()}.jpg")
            contentResolver.openInputStream(uriOrigem)?.use { input ->
                arquivoDestino.outputStream().use { output ->
                    input.copyTo(output)
                }
            }
            Uri.fromFile(arquivoDestino)
        } catch (e: Exception) {
            null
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
                // 3. ENTRA AQUI (substituindo o antigo bloco de Intent/setResult)
                btSalvarLivro.isEnabled = false

                val paginasIniciais = if (status == "Lido") totalPaginas else 0

                val novoLivro = Livro(
                    titulo = titulo,
                    autor = autor,
                    totalPaginas = totalPaginas,
                    paginasLidas = paginasIniciais,
                    status = status,
                    capaUri = capaUri?.toString() ?: ""
                )

                db.collection("livros")
                    .add(novoLivro)
                    .addOnSuccessListener { documentReference ->
                        documentReference.update("id", documentReference.id)

                        Toast.makeText(this, "Livro Cadastrado com Sucesso!", Toast.LENGTH_SHORT).show()
                        finish()
                    }
                    .addOnFailureListener { e ->
                        btSalvarLivro.isEnabled = true
                        Toast.makeText(this, "Erro ao salvar: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
        }
    }
}