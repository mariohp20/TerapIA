package com.pe.terapia.domain.usecase.recursos

import com.pe.terapia.domain.repository.ValoracionRecursoRepository

class GuardarValoracionPsicoeducativaUseCase(
    private val repository: ValoracionRecursoRepository
) {
    operator fun invoke(usuarioId: String, recursoId: String, fueUtil: Boolean) =
        repository.guardarValoracion(usuarioId, recursoId, fueUtil)
}
