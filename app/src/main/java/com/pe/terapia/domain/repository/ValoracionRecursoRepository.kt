package com.pe.terapia.domain.repository

interface ValoracionRecursoRepository {
    fun obtenerValoraciones(usuarioId: String): Map<String, Boolean>
    fun guardarValoracion(usuarioId: String, recursoId: String, fueUtil: Boolean)
}
