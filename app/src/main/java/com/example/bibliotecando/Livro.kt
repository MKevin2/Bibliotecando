package com.example.bibliotecando

data class Livro(
    var id: String = "",
    val titulo: String = "",
    val autor: String = "",
    val totalPaginas: Int = 0,
    val paginasLidas: Int = 0,
    val status: String = "Lendo",
    val nota: Float = 0.0f,
    val comentario: String = "",
    val comentarios: List<String> = emptyList(),
    val capaUri: String? = null
)