package com.pe.terapia.domain.usecase.recursos

import com.pe.terapia.domain.repository.RecomendadorMaterialRepository

class ObtenerRecomendacionesPsicoeducativasUseCase(
    private val repository: RecomendadorMaterialRepository
) {
    fun obtenerTemas() = repository.obtenerTemas()

    suspend operator fun invoke(temaId: String) = repository.recomendar(temaId)
}
