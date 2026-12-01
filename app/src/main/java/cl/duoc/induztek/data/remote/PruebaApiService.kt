package cl.duoc.induztek.data.remote

import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.DELETE
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.PUT
import retrofit2.http.Path

// Endpoints del microservicio de pruebas
interface PruebaApiService {

    // READ: todas las pruebas del servidor
    @GET("api/v1/pruebas")
    suspend fun listar(): List<PruebaDto>

    // CREATE: envía una prueba nueva
    @POST("api/v1/pruebas")
    suspend fun crear(@Body prueba: PruebaDto): PruebaDto

    // UPDATE: modifica una prueba existente
    @PUT("api/v1/pruebas/{id}")
    suspend fun actualizar(@Path("id") id: Long, @Body prueba: PruebaDto): PruebaDto

    // DELETE: borra una prueba
    @DELETE("api/v1/pruebas/{id}")
    suspend fun eliminar(@Path("id") id: Long): Response<Unit>
}
