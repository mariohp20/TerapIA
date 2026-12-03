package com.pe.terapia.domain.usecase.recursos

import com.pe.terapia.domain.repository.ValoracionRecursoRepository

class ObtenerValoracionesPsicoeducativasUseCase(
    private val repository: ValoracionRecursoRepository
) {
    operator fun invoke(usuarioId: String): Map<String, Boolean> =
        repository.obtenerValoraciones(usuarioId)
}
