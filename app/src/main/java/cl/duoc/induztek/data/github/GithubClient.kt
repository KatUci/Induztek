package cl.duoc.induztek.data.github

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Retrofit propio para la API externa de GitHub (separado del microservicio)
object GithubClient {

    // Dirección de la API pública de GitHub (https, no necesita cleartext)
    private const val BASE_URL = "https://api.github.com/"

    val api: GithubApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(GithubApiService::class.java)
    }
}
