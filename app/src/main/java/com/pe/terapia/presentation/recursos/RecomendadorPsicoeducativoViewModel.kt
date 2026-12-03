package com.pe.terapia.presentation.recursos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pe.terapia.domain.model.RecursoPsicoeducativo
import com.pe.terapia.domain.model.TemaPsicoeducativo
import com.pe.terapia.domain.usecase.auth.ObtenerUidSesionActualUseCase
import com.pe.terapia.domain.usecase.recursos.GuardarValoracionPsicoeducativaUseCase
import com.pe.terapia.domain.usecase.recursos.ObtenerRecomendacionesPsicoeducativasUseCase
import com.pe.terapia.domain.usecase.recursos.ObtenerValoracionesPsicoeducativasUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RecomendadorPsicoeducativoUiState(
    val temas: List<TemaPsicoeducativo> = emptyList(),
    val temaSeleccionado: String? = null,
    val recursos: List<RecursoPsicoeducativo> = emptyList(),
    val valoraciones: Map<String, Boolean> = emptyMap(),
    val cargando: Boolean = false,
    val error: String? = null
)

class RecomendadorPsicoeducativoViewModel(
    private val obtenerRecomendaciones: ObtenerRecomendacionesPsicoeducativasUseCase,
    obtenerValoraciones: ObtenerValoracionesPsicoeducativasUseCase,
    private val guardarValoracion: GuardarValoracionPsicoeducativaUseCase,
    obtenerUidSesionActual: ObtenerUidSesionActualUseCase
) : ViewModel() {
    private val usuarioId = obtenerUidSesionActual()
    private val _uiState = MutableStateFlow(
        RecomendadorPsicoeducativoUiState(
            temas = obtenerRecomendaciones.obtenerTemas(),
            valoraciones = usuarioId?.let(obtenerValoraciones::invoke).orEmpty()
        )
    )
    val uiState: StateFlow<RecomendadorPsicoeducativoUiState> = _uiState.asStateFlow()

    fun seleccionarTema(temaId: String) {
        _uiState.value = _uiState.value.copy(temaSeleccionado = temaId, recursos = emptyList(), error = null)
    }

    fun valorarRecurso(recursoId: String, fueUtil: Boolean) {
        val uid = usuarioId ?: return
        if (_uiState.value.recursos.none { it.id == recursoId }) return

        guardarValoracion(uid, recursoId, fueUtil)
        _uiState.value = _uiState.value.copy(
            valoraciones = _uiState.value.valoraciones + (recursoId to fueUtil)
        )
    }

    fun recomendar() {
        val temaId = _uiState.value.temaSeleccionado ?: return
        if (_uiState.value.cargando) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(cargando = true, recursos = emptyList(), error = null)
            obtenerRecomendaciones(temaId, _uiState.value.valoraciones).fold(
                onSuccess = { recursos -> _uiState.value = _uiState.value.copy(cargando = false, recursos = recursos) },
                onFailure = { error -> _uiState.value = _uiState.value.copy(cargando = false, error = error.message.orEmpty()) }
            )
        }
    }
}
