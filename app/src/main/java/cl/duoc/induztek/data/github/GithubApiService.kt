package cl.duoc.induztek.data.github

import retrofit2.http.GET
import retrofit2.http.Path

// Endpoint de la API externa de GitHub (no es nuestro microservicio)
interface GithubApiService {

    // READ: datos públicos de un usuario de GitHub
    @GET("users/{usuario}")
    suspend fun obtenerUsuario(@Path("usuario") usuario: String): GithubUsuario
}
