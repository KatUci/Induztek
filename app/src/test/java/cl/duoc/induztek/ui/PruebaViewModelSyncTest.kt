package cl.duoc.induztek.ui

import cl.duoc.induztek.data.PruebaRepository
import io.mockk.coEvery
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Rule
import org.junit.Test

// Pruebas de la sincronización en el ViewModel: el Repository es falso (MockK)
class PruebaViewModelSyncTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val repo = mockk<PruebaRepository>(relaxed = true).also {
        every { it.pruebas } returns flowOf(emptyList())
        every { it.pendientes } returns flowOf(emptyList())
    }

    @Test
    fun sincronizar_conServidor_muestraCuantasSeSubieron() {
        coEvery { repo.sincronizar() } returns 2
        coEvery { repo.pruebasDelServidor() } returns emptyList()
        val vm = PruebaViewModel(repo)

        vm.sincronizar()

        assertEquals("Se subieron 2 protocolos", vm.mensajeSync.value)
        assertEquals(0, vm.enServidor.value)
        assertFalse(vm.sincronizando.value)
    }

    @Test
    fun sincronizar_unaSola_usaElSingular() {
        coEvery { repo.sincronizar() } returns 1
        coEvery { repo.pruebasDelServidor() } returns emptyList()
        val vm = PruebaViewModel(repo)

        vm.sincronizar()

        assertEquals("Se subió 1 protocolo", vm.mensajeSync.value)
    }

    @Test
    fun sincronizar_sinServidor_muestraErrorYNoSeCae() {
        coEvery { repo.sincronizar() } throws RuntimeException("Sin conexión")
        val vm = PruebaViewModel(repo)

        vm.sincronizar()

        assertEquals("No se pudo conectar con el servidor", vm.mensajeSync.value)
        assertFalse(vm.sincronizando.value)
    }

    @Test
    fun consultarServidor_sinConexion_dejaElContadorEnNull() {
        coEvery { repo.pruebasDelServidor() } throws RuntimeException("Sin conexión")
        val vm = PruebaViewModel(repo)

        vm.consultarServidor()

        assertNull(vm.enServidor.value)
    }

    @Test
    fun limpiarMensajeSync_borraElMensaje() {
        coEvery { repo.sincronizar() } returns 0
        val vm = PruebaViewModel(repo)
        vm.sincronizar()

        vm.limpiarMensajeSync()

        assertNull(vm.mensajeSync.value)
    }
}
