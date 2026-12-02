package com.pe.terapia.presentation.recursos

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.pe.terapia.domain.model.RecursoPsicoeducativo
import com.pe.terapia.domain.model.TemaPsicoeducativo
import com.pe.terapia.domain.usecase.recursos.ObtenerRecomendacionesPsicoeducativasUseCase
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

data class RecomendadorPsicoeducativoUiState(
    val temas: List<TemaPsicoeducativo> = emptyList(),
    val temaSeleccionado: String? = null,
    val recursos: List<RecursoPsicoeducativo> = emptyList(),
    val cargando: Boolean = false,
    val error: String? = null
)

class RecomendadorPsicoeducativoViewModel(
    private val obtenerRecomendaciones: ObtenerRecomendacionesPsicoeducativasUseCase
) : ViewModel() {
    private val _uiState = MutableStateFlow(
        RecomendadorPsicoeducativoUiState(temas = obtenerRecomendaciones.obtenerTemas())
    )
    val uiState: StateFlow<RecomendadorPsicoeducativoUiState> = _uiState.asStateFlow()

    fun seleccionarTema(temaId: String) {
        _uiState.value = _uiState.value.copy(temaSeleccionado = temaId, recursos = emptyList(), error = null)
    }

    fun recomendar() {
        val temaId = _uiState.value.temaSeleccionado ?: return
        if (_uiState.value.cargando) return
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(cargando = true, recursos = emptyList(), error = null)
            obtenerRecomendaciones(temaId).fold(
                onSuccess = { recursos -> _uiState.value = _uiState.value.copy(cargando = false, recursos = recursos) },
                onFailure = { error -> _uiState.value = _uiState.value.copy(cargando = false, error = error.message.orEmpty()) }
            )
        }
    }
}
