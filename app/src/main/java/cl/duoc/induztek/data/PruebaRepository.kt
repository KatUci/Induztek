package cl.duoc.induztek.data
import cl.duoc.induztek.data.remote.PruebaApiService
import cl.duoc.induztek.data.remote.PruebaDto
import cl.duoc.induztek.data.remote.RetrofitClient
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first

// Intermediario entre el ViewModel, los DAO (Room) y el microservicio (Retrofit)
class PruebaRepository(
    private val dao: PruebaDao,
    private val equipoDao: EquipoDao,
    private val api: PruebaApiService = RetrofitClient.api
) {

    // READ: todas las pruebas
    val pruebas: Flow<List<Prueba>> = dao.getAll()

    // Protocolos guardados en el teléfono que todavía no se suben al servidor
    val pendientes: Flow<List<Prueba>> = dao.getPendientes()

    // READ: historial de un equipo
    fun pruebasDeEquipo(equipoId: Long): Flow<List<Prueba>> = dao.getByEquipo(equipoId)

    // CREATE: revisa que el equipo exista, valida y guarda la prueba
    suspend fun agregar(
        equipoId: Long,
        tipoPrueba: String,
        atTierra: Double,
        btTierra: Double,
        atBt: Double,
        resultado: String,
        observaciones: String?,
        fotoPath: String?,
        tecnico: String
    ): Long {
        val equipo = equipoDao.findById(equipoId) ?: throw IllegalArgumentException("El equipo no existe")
        require(tipoPrueba.isNotBlank()) { "Selecciona el tipo de prueba" }
        require(atTierra >= 0) { "AT–tierra no puede ser negativo" }
        require(btTierra >= 0) { "BT–tierra no puede ser negativo" }
        require(atBt >= 0) { "AT–BT no puede ser negativo" }
        require(resultado.isNotBlank()) { "Selecciona el resultado de la prueba" }
        return dao.insert(
            Prueba(
                equipoId = equipoId,
                equipoCodigo = equipo.codigo,
                tipoPrueba = tipoPrueba,
                fecha = System.currentTimeMillis(),
                atTierra = atTierra,
                btTierra = btTierra,
                atBt = atBt,
                resultado = resultado,
                observaciones = observaciones?.trim()?.ifBlank { null },
                fotoPath = fotoPath,
                tecnico = tecnico
            )
        )
    }

    // READ: prueba anterior para comparar mediciones
    suspend fun anterior(equipoId: Long, tipoPrueba: String, antesDe: Long = System.currentTimeMillis()) =
        dao.findAnterior(equipoId, tipoPrueba, antesDe)

    // DELETE y READ por id
    suspend fun eliminar(prueba: Prueba) = dao.delete(prueba)
    suspend fun obtener(id: Long) = dao.findById(id)
    suspend fun obtenerEquipo(id: Long) = equipoDao.findById(id)

    // ENVÍO: sube al servidor las pruebas pendientes y las marca como sincronizadas
    suspend fun sincronizar(): Int {
        val lista = dao.getPendientes().first()
        for (p in lista) {
            api.crear(p.aDto())                         // POST al microservicio
            dao.update(p.copy(sincronizado = true))     // actualiza Room
        }
        return lista.size
    }

    // RECEPCIÓN: pruebas que ya están guardadas en el servidor
    suspend fun pruebasDelServidor(): List<PruebaDto> = api.listar()   // GET al microservicio

    // ACTUALIZACIÓN: cambia el resultado y las observaciones de una prueba en el servidor
    suspend fun actualizarEnServidor(prueba: PruebaDto, resultado: String, observaciones: String?): PruebaDto {
        val id = prueba.id ?: throw IllegalArgumentException("La prueba no tiene id en el servidor")
        require(resultado.isNotBlank()) { "Selecciona el resultado de la prueba" }
        val cambiada = prueba.copy(
            resultado = resultado,
            observaciones = observaciones?.trim()?.ifBlank { null }
        )
        return api.actualizar(id, cambiada)                 // PUT al microservicio
    }

    // ELIMINACIÓN: borra una prueba del servidor. Devuelve true si se borró
    suspend fun eliminarDelServidor(id: Long): Boolean =
        api.eliminar(id).isSuccessful                       // DELETE al microservicio
}

// Convierte la prueba de Room en el JSON que espera el microservicio
fun Prueba.aDto() = PruebaDto(
    equipoCodigo = equipoCodigo,
    tipoPrueba = tipoPrueba,
    fecha = fecha,
    atTierra = atTierra,
    btTierra = btTierra,
    atBt = atBt,
    resultado = resultado,
    observaciones = observaciones,
    tecnico = tecnico
)
