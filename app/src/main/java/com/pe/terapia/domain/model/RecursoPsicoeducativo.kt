package com.pe.terapia.domain.model

data class TemaPsicoeducativo(
    val id: String,
    val titulo: String,
    val descripcion: String
)

data class RecursoPsicoeducativo(
    val id: String,
    val temaId: String,
    val titulo: String,
    val descripcion: String,
    val duracion: String
)
