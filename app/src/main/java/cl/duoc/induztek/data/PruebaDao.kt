package cl.duoc.induztek.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// Consultas a la tabla pruebas
@Dao
interface PruebaDao {

    // READ: todas las pruebas (reactivo con Flow)
    @Query("SELECT * FROM pruebas ORDER BY fecha DESC")
    fun getAll(): Flow<List<Prueba>>

    // READ: pruebas que todavía no se suben al servidor
    @Query("SELECT * FROM pruebas WHERE sincronizado = 0 ORDER BY fecha DESC")
    fun getPendientes(): Flow<List<Prueba>>

    // READ: historial de un equipo
    @Query("SELECT * FROM pruebas WHERE equipoId = :equipoId ORDER BY fecha DESC")
    fun getByEquipo(equipoId: Long): Flow<List<Prueba>>

    // READ: prueba anterior del mismo tipo (para comparar)
    @Query("SELECT * FROM pruebas WHERE equipoId = :equipoId AND tipoPrueba = :tipo AND fecha < :antesDe ORDER BY fecha DESC LIMIT 1")
    suspend fun findAnterior(equipoId: Long, tipo: String, antesDe: Long): Prueba?

    // CREATE
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(prueba: Prueba): Long

    // UPDATE
    @Update
    suspend fun update(prueba: Prueba)

    // DELETE
    @Delete
    suspend fun delete(prueba: Prueba)

    // READ: una prueba por su id
    @Query("SELECT * FROM pruebas WHERE id = :id LIMIT 1")
    suspend fun findById(id: Long): Prueba?
}
