package cl.duoc.induztek.data.remote

import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

// Crea Retrofit una sola vez con la dirección del microservicio
object RetrofitClient {

    // 10.0.2.2 es el localhost del computador visto desde el emulador
    private const val BASE_URL = "http://10.0.2.2:8080/"

    val api: PruebaApiService by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PruebaApiService::class.java)
    }
}
