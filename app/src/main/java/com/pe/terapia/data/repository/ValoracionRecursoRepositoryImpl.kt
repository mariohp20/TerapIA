package com.pe.terapia.data.repository

import android.content.Context
import androidx.core.content.edit
import com.pe.terapia.domain.repository.ValoracionRecursoRepository

class ValoracionRecursoRepositoryImpl(context: Context) : ValoracionRecursoRepository {
    private val applicationContext = context.applicationContext

    override fun obtenerValoraciones(usuarioId: String): Map<String, Boolean> {
        if (usuarioId.isBlank()) return emptyMap()

        return preferenciasUsuario(usuarioId).all.mapNotNull { (recursoId, fueUtil) ->
            (fueUtil as? Boolean)?.let { recursoId to it }
        }.toMap()
    }

    override fun guardarValoracion(usuarioId: String, recursoId: String, fueUtil: Boolean) {
        if (usuarioId.isBlank() || recursoId.isBlank()) return
        preferenciasUsuario(usuarioId).edit { putBoolean(recursoId, fueUtil) }
    }

    private fun preferenciasUsuario(usuarioId: String) = applicationContext.getSharedPreferences(
        "${PREFERENCIAS}_$usuarioId",
        Context.MODE_PRIVATE
    )

    private companion object {
        const val PREFERENCIAS = "valoraciones_recursos"
    }
}
