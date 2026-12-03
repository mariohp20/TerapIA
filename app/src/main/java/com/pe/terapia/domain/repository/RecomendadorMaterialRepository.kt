package com.pe.terapia.domain.repository

import com.pe.terapia.domain.model.RecursoPsicoeducativo
import com.pe.terapia.domain.model.TemaPsicoeducativo

interface RecomendadorMaterialRepository {
    fun obtenerTemas(): List<TemaPsicoeducativo>
    suspend fun recomendar(
        temaId: String,
        valoraciones: Map<String, Boolean>
    ): Result<List<RecursoPsicoeducativo>>
}
