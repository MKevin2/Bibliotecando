package com.example.bibliotecando

import com.google.firebase.firestore.Exclude

data class Livro(
    @get:Exclude var id: String = "",
    var titulo: String = "",
    var autor: String = "",
    var totalPaginas: Int = 0,
    var paginasLidas: Int = 0,
    var status: String = "",
    var comentario: String = "",
    var nota: Int = 0,
    var capaUri: String = ""
)