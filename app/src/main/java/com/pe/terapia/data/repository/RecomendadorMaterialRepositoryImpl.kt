package com.pe.terapia.data.repository

import com.pe.terapia.data.remote.firebase.GeminiRecomendadorDataSource
import com.pe.terapia.domain.model.RecursoPsicoeducativo
import com.pe.terapia.domain.model.TemaPsicoeducativo
import com.pe.terapia.domain.repository.RecomendadorMaterialRepository
import kotlinx.coroutines.CancellationException

class RecomendadorMaterialRepositoryImpl(
    private val dataSource: GeminiRecomendadorDataSource
) : RecomendadorMaterialRepository {
    private val temas = listOf(
        TemaPsicoeducativo("pausas", "Pausas y calma", "Ideas sencillas para hacer una pausa durante el día."),
        TemaPsicoeducativo("descanso", "Descanso", "Hábitos generales para preparar una rutina de descanso."),
        TemaPsicoeducativo("comunicacion", "Comunicación", "Recursos generales para escuchar y expresarte con claridad."),
        TemaPsicoeducativo("autocuidado", "Autocuidado cotidiano", "Pequeñas acciones para organizar momentos de cuidado personal.")
    )

    private val catalogo = listOf(
        RecursoPsicoeducativo(
            id = "pausa-consciente",
            temaId = "pausas",
            titulo = "Pausa consciente",
            descripcion = "Haz una pausa breve: nota tu postura, relaja los hombros y dirige la atención a una actividad tranquila.",
            duracion = "2 minutos"
        ),
        RecursoPsicoeducativo(
            id = "respiracion-suave",
            temaId = "pausas",
            titulo = "Respiración pausada",
            descripcion = "Durante un minuto, respira a un ritmo cómodo y sin forzar; vuelve a tu respiración habitual si sientes incomodidad.",
            duracion = "1 minuto"
        ),
        RecursoPsicoeducativo(
            id = "anclaje-sensorial",
            temaId = "pausas",
            titulo = "Conecta con el entorno",
            descripcion = "Nombra mentalmente algo que ves, algo que escuchas y una sensación física neutral del lugar donde estás.",
            duracion = "2 minutos"
        ),
        RecursoPsicoeducativo(
            id = "rutina-descanso",
            temaId = "descanso",
            titulo = "Rutina para cerrar el día",
            descripcion = "Elige una actividad tranquila antes de dormir y procura mantener horarios de descanso regulares cuando sea posible.",
            duracion = "5 minutos"
        ),
        RecursoPsicoeducativo(
            id = "entorno-descanso",
            temaId = "descanso",
            titulo = "Prepara tu espacio de descanso",
            descripcion = "Prueba reducir estímulos en tu espacio y deja listas las cosas que necesites para el día siguiente.",
            duracion = "5 minutos"
        ),
        RecursoPsicoeducativo(
            id = "cierre-del-dia",
            temaId = "descanso",
            titulo = "Cierre sencillo del día",
            descripcion = "Anota una tarea pendiente para mañana y elige una actividad tranquila para cerrar el día de hoy.",
            duracion = "3 minutos"
        ),
        RecursoPsicoeducativo(
            id = "mensaje-yo",
            temaId = "comunicacion",
            titulo = "Expresar una necesidad con claridad",
            descripcion = "Puedes ensayar: “Cuando ocurre…, me siento…, y me ayudaría…”. Adáptalo a tu manera de hablar.",
            duracion = "3 minutos"
        ),
        RecursoPsicoeducativo(
            id = "escucha-activa",
            temaId = "comunicacion",
            titulo = "Escucha y confirma",
            descripcion = "En una conversación, resume brevemente lo que entendiste y pregunta si lo comprendiste bien.",
            duracion = "3 minutos"
        ),
        RecursoPsicoeducativo(
            id = "pregunta-abierta",
            temaId = "comunicacion",
            titulo = "Haz una pregunta abierta",
            descripcion = "Prueba iniciar una conversación con una pregunta que invite a explicar, como “¿Cómo lo viviste?”.",
            duracion = "2 minutos"
        ),
        RecursoPsicoeducativo(
            id = "pausa-personal",
            temaId = "autocuidado",
            titulo = "Agenda una pausa personal",
            descripcion = "Escoge una actividad cotidiana que disfrutes y reserva un momento realista para hacerla esta semana.",
            duracion = "3 minutos"
        ),
        RecursoPsicoeducativo(
            id = "registro-logros",
            temaId = "autocuidado",
            titulo = "Reconoce lo que sí hiciste",
            descripcion = "Anota una tarea pequeña que hayas completado hoy y qué te ayudó a realizarla.",
            duracion = "3 minutos"
        ),
        RecursoPsicoeducativo(
            id = "plan-pequeno",
            temaId = "autocuidado",
            titulo = "Elige un paso pequeño",
            descripcion = "Divide una tarea cotidiana en un paso breve y decide cuándo te resultaría realista hacerlo.",
            duracion = "3 minutos"
        )
    )

    override fun obtenerTemas() = temas

    override suspend fun recomendar(temaId: String): Result<List<RecursoPsicoeducativo>> = try {
        val tema = temas.firstOrNull { it.id == temaId } ?: error("Selecciona un tema válido.")
        val recursos = catalogo.filter { it.temaId == temaId }
        val catalogoPermitido = recursos.joinToString("\n") { "${it.id}: ${it.titulo} — ${it.descripcion}" }
        val respuesta = dataSource.seleccionarIds(tema.id, tema.titulo, catalogoPermitido)
        val idsValidos = respuesta
            .split(Regex("[,\\n;\\s]+"))
            .map { it.trim().lowercase().replace(Regex("[^a-z0-9-]"), "") }
            .filter { id -> recursos.any { it.id == id } }
            .distinct()
            .take(2)
        check(idsValidos.size == 2) { "No se pudo obtener una recomendación válida. Inténtalo de nuevo." }
        Result.success(idsValidos.mapNotNull { id -> recursos.firstOrNull { it.id == id } })
    } catch (exception: CancellationException) {
        throw exception
    } catch (exception: Exception) {
        Result.failure(exception)
    }
}
