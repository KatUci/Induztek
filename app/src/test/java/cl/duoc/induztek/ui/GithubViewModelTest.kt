package cl.duoc.induztek.ui

import cl.duoc.induztek.data.github.GithubApiService
import cl.duoc.induztek.data.github.GithubUsuario
import io.mockk.coEvery
import io.mockk.mockk
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

// Pruebas del ViewModel de la API externa: la API de GitHub es falsa (MockK), no se usa internet
class GithubViewModelTest {

    @get:Rule
    val mainRule = MainDispatcherRule()

    private val api = mockk<GithubApiService>()

    private fun usuario(login: String) = GithubUsuario(
        login = login, name = null, avatarUrl = "https://avatars/$login", repositorios = 3, followers = 1
    )

    @Test
    fun cargar_conRespuesta_guardaLosPerfilesDelEquipo() {
        // Hago: GitHub responde con cualquier usuario que se pida
        coEvery { api.obtenerUsuario(any()) } answers { usuario(firstArg()) }
        val vm = GithubViewModel(api)

        vm.cargar()

        // Reviso: hay 2 perfiles, no está cargando y no hay error
        assertEquals(2, vm.perfiles.value.size)
        assertFalse(vm.cargando.value)
        assertNull(vm.error.value)
    }

    @Test
    fun cargar_sinConexion_muestraErrorYNoSeCae() {
        coEvery { api.obtenerUsuario(any()) } throws RuntimeException("Sin internet")
        val vm = GithubViewModel(api)

        vm.cargar()

        assertEquals("No se pudo conectar con GitHub", vm.error.value)
        assertTrue(vm.perfiles.value.isEmpty())
        assertFalse(vm.cargando.value)
    }
}
