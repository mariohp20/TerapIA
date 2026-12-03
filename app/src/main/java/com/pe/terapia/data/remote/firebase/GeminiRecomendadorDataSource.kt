package com.pe.terapia.data.remote.firebase

import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.RequestOptions
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig

/** Envía tema, catálogo y valoraciones generales; no recibe identificadores ni datos clínicos. */
class GeminiRecomendadorDataSource {
    private val modelo by lazy {
        Firebase.ai(
            backend = GenerativeBackend.googleAI(),
            useLimitedUseAppCheckTokens = true
        ).generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                temperature = 0.7f
                maxOutputTokens = 80
                thinkingConfig { thinkingLevel = ThinkingLevel.MINIMAL }
            },
            systemInstruction = content {
                text(
                    "Eres un selector de material psicoeducativo general. " +
                        "No diagnostiques, no hagas terapia ni prescribas tratamientos. " +
                        "Selecciona exactamente dos IDs del catálogo recibido, pertinentes al tema y a las valoraciones. " +
                        "Prioriza recursos marcados como útiles, pero puedes repetirlos si siguen siendo adecuados. " +
                        "Evita los marcados como no útiles cuando haya alternativas pertinentes. " +
                        "Responde solo con los dos IDs separados por una coma; no agregues texto."
                )
            },
            requestOptions = RequestOptions(timeoutInMillis = 30_000L)
        )
    }

    suspend fun seleccionarIds(
        temaId: String,
        temaTitulo: String,
        catalogo: String,
        valoraciones: Map<String, Boolean>
    ): String {
        val resumenValoraciones = valoraciones.entries.joinToString("\n") { (id, fueUtil) ->
            "$id: ${if (fueUtil) "útil" else "no útil"}"
        }.ifBlank { "Todavía no hay valoraciones previas." }
        val prompt = """
            Tema elegido por el usuario: $temaTitulo (id: $temaId).
            Catálogo cerrado de recursos permitidos:
            $catalogo

            Valoraciones locales previas de recursos:
            $resumenValoraciones

            Usa estas valoraciones como preferencia, no como una regla absoluta. Puedes volver a recomendar un recurso útil si es pertinente.
            Devuelve dos IDs distintos existentes en el catálogo, separados por coma.
        """.trimIndent()
        return modelo.generateContent(prompt).text.orEmpty()
    }
}
