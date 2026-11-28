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

    // Conexão com o banco de dados Firebase Firestore
    private val db = FirebaseFirestore.getInstance()

    // Componentes da tela
    private lateinit var btVoltar: TextView
    private lateinit var btSalvarLivro: Button
    private lateinit var etTitulo: EditText
    private lateinit var etAutor: EditText
    private lateinit var etTotalPaginas: EditText
    private lateinit var spStatus: AutoCompleteTextView
    private lateinit var layoutSelecionarCapa: LinearLayout
    private lateinit var ivCapaPreview: ImageView
    private lateinit var tvTextoCapa: TextView

    // Guarda o endereço da imagem selecionada
    private var capaUri: Uri? = null

    // Abre a galeria e recebe a imagem escolhida pelo usuário
    private val selecionarImagemLauncher = registerForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        if (uri != null) {

            // Copia a imagem para o armazenamento interno do aplicativo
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

    // Copia a imagem selecionada para a memória interna do aplicativo
    private fun copiarImagemParaArmazenamentoInterno(uriOrigem: Uri): Uri? {
        return try {
            val arquivoDestino = java.io.File(filesDir, "capa_${System.currentTimeMillis()}.jpg")

            contentResolver.openInputStream(uriOrigem)?.use { input ->
                arquivoDestino.outputStream().use { output ->
                    input.copyTo(output)
                }
            }

            // Retorna o endereço local da imagem salva
            Uri.fromFile(arquivoDestino)

        } catch (e: Exception) {
            null
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_novo_livro)

        // Conecta os componentes do XML às variáveis Kotlin
        btVoltar = findViewById(R.id.btVoltar)
        btSalvarLivro = findViewById(R.id.btSalvarLivro)
        etTitulo = findViewById(R.id.etTitulo)
        etAutor = findViewById(R.id.etAutor)
        etTotalPaginas = findViewById(R.id.etTotalPaginas)
        spStatus = findViewById(R.id.spStatus)

        layoutSelecionarCapa = findViewById(R.id.layoutSelecionarCapa)
        ivCapaPreview = findViewById(R.id.ivCapaPreview)
        tvTextoCapa = findViewById(R.id.tvTextoCapa)

        // Configura as opções de status disponíveis para o livro
        val opcoesStatus = arrayOf("Lendo", "Lido", "Quero ler", "Minha Estante")
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, opcoesStatus)
        spStatus.setAdapter(adapter)
        spStatus.setText(opcoesStatus[0], false)

        // Abre a lista de opções ao clicar ou selecionar o campo de status
        spStatus.setOnClickListener { spStatus.showDropDown() }
        spStatus.setOnFocusChangeListener { _, hasFocus ->
            if (hasFocus) spStatus.showDropDown()
        }

        // Abre a galeria filtrando apenas imagens
        layoutSelecionarCapa.setOnClickListener {
            selecionarImagemLauncher.launch("image/*")
        }

        // Retorna para a tela anterior
        btVoltar.setOnClickListener {
            finish()
        }

        // Botão responsável por validar e cadastrar o livro
        btSalvarLivro.setOnClickListener {

            // Captura os dados informados pelo usuário
            val titulo = etTitulo.text.toString().trim()
            val autor = etAutor.text.toString().trim()
            val status = spStatus.text.toString().trim()
            val totalPaginas = etTotalPaginas.text.toString().toIntOrNull()

            // Valida os campos obrigatórios
            if (titulo.isEmpty() || autor.isEmpty()) {
                Toast.makeText(this, "Preencha o Título e o Autor!", Toast.LENGTH_SHORT).show()

            } else if (totalPaginas == null || totalPaginas <= 0) {
                Toast.makeText(this, "Informe uma Quantidade Válida de Páginas!", Toast.LENGTH_SHORT).show()

            } else {

                // Desabilita o botão para evitar cliques duplicados durante o cadastro
                btSalvarLivro.isEnabled = false

                // Se o livro já estiver lido, considera todas as páginas como lidas
                val paginasIniciais = if (status == "Lido") totalPaginas else 0

                // Cria um objeto Livro com os dados preenchidos
                val novoLivro = Livro(
                    titulo = titulo,
                    autor = autor,
                    totalPaginas = totalPaginas,
                    paginasLidas = paginasIniciais,
                    status = status,
                    capaUri = capaUri?.toString() ?: ""
                )

                // Envia o novo livro para a coleção "livros" no Firebase
                db.collection("livros")
                    .add(novoLivro)

                    .addOnSuccessListener { documentReference ->

                        // Salva o ID gerado pelo Firebase dentro do próprio documento
                        documentReference.update("id", documentReference.id)

                        Toast.makeText(this, "Livro Cadastrado com Sucesso!", Toast.LENGTH_SHORT).show()

                        // Fecha a tela após o cadastro
                        finish()
                    }

                    .addOnFailureListener { e ->

                        // Reativa o botão e informa caso ocorra um erro no cadastro
                        btSalvarLivro.isEnabled = true
                        Toast.makeText(this, "Erro ao salvar: ${e.message}", Toast.LENGTH_SHORT).show()
                    }
            }
        }
    }
}