package cl.duoc.induztek.data

import io.mockk.coVerify
import io.mockk.mockk
import kotlinx.coroutines.test.runTest
import org.junit.Test

// Prueba del Repository: el DAO es falso (MockK), así no se usa la base de datos real
class EquipoRepositoryTest {

    private val dao = mockk<EquipoDao>(relaxed = true)
    private val repo = EquipoRepository(dao)

    @Test
    fun agregar_limpiaLosDatosAntesDeGuardar() = runTest {
        // Hago: agrego un equipo con espacios, minúsculas y un campo opcional vacío
        repo.agregar(" tr-001 ", "Transformador", " Minera Sur ", "Subestación 1", "  ", null)

        // Reviso: el DAO recibió el código en mayúsculas, sin espacios y el opcional como null
        coVerify {
            dao.insert(
                Equipo(
                    codigo = "TR-001",
                    tipo = "Transformador",
                    cliente = "Minera Sur",
                    instalacion = "Subestación 1",
                    marcaModelo = null,
                    numeroSerie = null
                )
            )
        }
    }
}
