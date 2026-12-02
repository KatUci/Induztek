package cl.duoc.induztek.data

import cl.duoc.induztek.data.remote.PruebaApiService
import cl.duoc.induztek.data.remote.PruebaDto
import io.mockk.coEvery
import io.mockk.coVerify
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import okhttp3.ResponseBody.Companion.toResponseBody
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import retrofit2.Response

// Pruebas del Repository de pruebas: el DAO, el DAO de equipos y la API son falsos (MockK),
// así no se usa la base de datos real ni el microservicio
class PruebaRepositoryTest {

    private val dao = mockk<PruebaDao>(relaxed = true)
    private val equipoDao = mockk<EquipoDao>(relaxed = true)
    private val api = mockk<PruebaApiService>(relaxed = true)
    private val repo = PruebaRepository(dao, equipoDao, api)

    private fun prueba(id: Long, fotoPath: String? = null) = Prueba(
        id = id, equipoId = 1, equipoCodigo = "TR-001", tipoPrueba = "Aislación", fecha = 1000L,
        atTierra = 1200.0, btTierra = 800.0, atBt = 950.0, resultado = "Aprobado",
        observaciones = null, fotoPath = fotoPath, tecnico = "Camila R."
    )

    private val dtoServidor = PruebaDto(
        id = 7, equipoCodigo = "TR-001", tipoPrueba = "Aislación", fecha = 1000L,
        atTierra = 1200.0, btTierra = 800.0, atBt = 950.0, resultado = "Aprobado",
        observaciones = null, tecnico = "Camila R."
    )

    // ---------- Sincronización con el microservicio (Retrofit) ----------

    @Test
    fun sincronizar_enviaCadaPendienteYLaMarcaComoSincronizada() = runTest {
        // Hago: hay 2 pruebas pendientes en Room
        every { dao.getPendientes() } returns flowOf(listOf(prueba(1), prueba(2)))

        val enviadas = repo.sincronizar()

        // Reviso: se enviaron las 2 al servidor (POST) y se marcaron en Room
        assertEquals(2, enviadas)
        coVerify(exactly = 2) { api.crear(any()) }
        coVerify { dao.update(prueba(1).copy(sincronizado = true)) }
        coVerify { dao.update(prueba(2).copy(sincronizado = true)) }
    }

    @Test
    fun sincronizar_sinPendientes_noLlamaAlServidor() = runTest {
        every { dao.getPendientes() } returns flowOf(emptyList())

        val enviadas = repo.sincronizar()

        assertEquals(0, enviadas)
        coVerify(exactly = 0) { api.crear(any()) }
    }

    @Test
    fun sincronizar_siElServidorFalla_noMarcaLaPrueba() = runTest {
        // Hago: el servidor no responde
        every { dao.getPendientes() } returns flowOf(listOf(prueba(1)))
        coEvery { api.crear(any()) } throws RuntimeException("Sin conexión")

        // Reviso: se lanza el error y la prueba sigue pendiente en Room
        val error = runCatching { repo.sincronizar() }.exceptionOrNull()
        assertTrue(error is RuntimeException)
        coVerify(exactly = 0) { dao.update(any()) }
    }

    @Test
    fun pruebasDelServidor_devuelveLoQueRespondeLaApi() = runTest {
        coEvery { api.listar() } returns listOf(dtoServidor)

        val lista = repo.pruebasDelServidor()

        assertEquals(listOf(dtoServidor), lista)
    }

    @Test
    fun actualizarEnServidor_cambiaResultadoYLimpiaObservaciones() = runTest {
        coEvery { api.actualizar(any(), any()) } answers { secondArg() }

        val cambiada = repo.actualizarEnServidor(dtoServidor, "Rechazado", "   ")

        // Reviso: se hizo PUT al id 7 con el resultado nuevo y observaciones vacías como null
        coVerify { api.actualizar(7, dtoServidor.copy(resultado = "Rechazado", observaciones = null)) }
        assertEquals("Rechazado", cambiada.resultado)
    }

    @Test(expected = IllegalArgumentException::class)
    fun actualizarEnServidor_sinId_lanzaError() = runTest {
        repo.actualizarEnServidor(dtoServidor.copy(id = null), "Aprobado", null)
    }

    @Test(expected = IllegalArgumentException::class)
    fun actualizarEnServidor_sinResultado_lanzaError() = runTest {
        repo.actualizarEnServidor(dtoServidor, " ", null)
    }

    @Test
    fun eliminarDelServidor_devuelveTrueSiElServidorLoBorra() = runTest {
        coEvery { api.eliminar(7) } returns Response.success(Unit)

        assertTrue(repo.eliminarDelServidor(7))
    }

    @Test
    fun eliminarDelServidor_devuelveFalseSiNoExiste() = runTest {
        coEvery { api.eliminar(99) } returns Response.error(404, "".toResponseBody())

        assertFalse(repo.eliminarDelServidor(99))
    }

    @Test
    fun aDto_copiaLosDatosSinLaFotoNiElId() {
        val dto = prueba(5, fotoPath = "/data/fotos/placa_1.jpg").aDto()

        assertNull(dto.id)
        assertEquals("TR-001", dto.equipoCodigo)
        assertEquals(1200.0, dto.atTierra, 0.0)
        assertEquals("Camila R.", dto.tecnico)
    }

    // ---------- Guardar una prueba en Room ----------

    @Test
    fun agregar_guardaConElCodigoDelEquipoYLimpiaObservaciones() = runTest {
        coEvery { equipoDao.findById(1) } returns Equipo(id = 1, codigo = "TR-001", tipo = "Transformador", cliente = "Minera", instalacion = "S/E 1")

        repo.agregar(1, "Aislación", 1200.0, 800.0, 950.0, "Aprobado", "  ", null, "Camila R.")

        coVerify { dao.insert(match { it.equipoCodigo == "TR-001" && it.observaciones == null && !it.sincronizado }) }
    }

    @Test(expected = IllegalArgumentException::class)
    fun agregar_conEquipoQueNoExiste_lanzaError() = runTest {
        coEvery { equipoDao.findById(99) } returns null

        repo.agregar(99, "Aislación", 1.0, 1.0, 1.0, "Aprobado", null, null, "Camila R.")
    }

    @Test(expected = IllegalArgumentException::class)
    fun agregar_conMedicionNegativa_lanzaError() = runTest {
        coEvery { equipoDao.findById(1) } returns Equipo(id = 1, codigo = "TR-001", tipo = "T", cliente = "C", instalacion = "I")

        repo.agregar(1, "Aislación", -5.0, 1.0, 1.0, "Aprobado", null, null, "Camila R.")
    }
}
