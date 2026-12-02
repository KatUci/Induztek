package cl.duoc.induztek.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cl.duoc.induztek.data.github.GithubApiService
import cl.duoc.induztek.data.github.GithubClient
import cl.duoc.induztek.data.github.GithubUsuario
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

// Perfiles de GitHub del equipo de desarrollo (API externa)
class GithubViewModel(private val api: GithubApiService = GithubClient.api) : ViewModel() {

    // Usuarios de GitHub de las integrantes del equipo
    private val usuarios = listOf("Kataamq", "Ucielita")

    private val _perfiles = MutableStateFlow<List<GithubUsuario>>(emptyList())
    val perfiles: StateFlow<List<GithubUsuario>> = _perfiles.asStateFlow()

    private val _cargando = MutableStateFlow(false)
    val cargando: StateFlow<Boolean> = _cargando.asStateFlow()

    private val _error = MutableStateFlow<String?>(null)
    val error: StateFlow<String?> = _error.asStateFlow()

    // Pide a GitHub los datos de cada usuario, en segundo plano
    fun cargar() = viewModelScope.launch {
        _cargando.value = true
        _error.value = null
        try {
            _perfiles.value = usuarios.map { api.obtenerUsuario(it) }
        } catch (e: Exception) {
            _error.value = "No se pudo conectar con GitHub"
        } finally {
            _cargando.value = false
        }
    }
}
