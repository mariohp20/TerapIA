package com.pe.terapia.data.remote.firebase

import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.ai.type.RequestOptions
import com.google.firebase.ai.type.ThinkingLevel
import com.google.firebase.ai.type.content
import com.google.firebase.ai.type.generationConfig
import com.google.firebase.ai.type.thinkingConfig

/** Envía únicamente el tema elegido y las opciones del catálogo; no recibe datos clínicos. */
class GeminiRecomendadorDataSource {
    private val modelo by lazy {
        Firebase.ai(
            backend = GenerativeBackend.googleAI(),
            useLimitedUseAppCheckTokens = true
        ).generativeModel(
            modelName = "gemini-3.5-flash-lite",
            generationConfig = generationConfig {
                maxOutputTokens = 60
                thinkingConfig { thinkingLevel = ThinkingLevel.MINIMAL }
            },
            systemInstruction = content {
                text(
                    "Eres un selector de material psicoeducativo general. " +
                        "No diagnostiques, no hagas terapia ni prescribas tratamientos. " +
                        "Selecciona exactamente dos IDs del catálogo recibido, pertinentes al tema. " +
                        "Responde solo con los dos IDs separados por una coma; no agregues texto."
                )
            },
            requestOptions = RequestOptions(timeoutInMillis = 30_000L)
        )
    }

    suspend fun seleccionarIds(temaId: String, temaTitulo: String, catalogo: String): String {
        val prompt = """
            Tema elegido por el usuario: $temaTitulo (id: $temaId).
            Catálogo cerrado de recursos permitidos:
            $catalogo

            Devuelve dos IDs distintos existentes en el catálogo, separados por coma.
        """.trimIndent()
        return modelo.generateContent(prompt).text.orEmpty()
    }
}
