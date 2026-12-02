package cl.duoc.induztek.data

import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

// Pruebas de las validaciones del Repository de equipos (DAO falso con MockK)
class EquipoRepositoryValidacionTest {

    private val dao = mockk<EquipoDao>(relaxed = true)
    private val repo = EquipoRepository(dao)

    @Test(expected = IllegalArgumentException::class)
    fun agregar_sinCodigo_lanzaError() = runTest {
        repo.agregar(" ", "Transformador", "Minera", "S/E 1", null, null)
    }

    @Test(expected = IllegalArgumentException::class)
    fun actualizar_conIdInvalido_lanzaError() = runTest {
        repo.actualizar(0, "TR-001", "Transformador", "Minera", "S/E 1", null, null)
    }

    @Test
    fun actualizar_limpiaLosDatosYLlamaAlDao() = runTest {
        repo.actualizar(3, " tr-002 ", " Transformador ", "Minera", "S/E 2", " ABB ", "")

        coVerify {
            dao.update(Equipo(id = 3, codigo = "TR-002", tipo = "Transformador", cliente = "Minera",
                instalacion = "S/E 2", marcaModelo = "ABB", numeroSerie = null))
        }
    }

    @Test
    fun eliminar_llamaAlDao() = runTest {
        val equipo = Equipo(id = 3, codigo = "TR-002", tipo = "T", cliente = "C", instalacion = "I")

        repo.eliminar(equipo)

        coVerify { dao.delete(equipo) }
    }
}
