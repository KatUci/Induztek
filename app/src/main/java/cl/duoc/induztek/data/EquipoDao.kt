package cl.duoc.induztek.data

import androidx.room.*
import kotlinx.coroutines.flow.Flow

// Consultas a la tabla equipos
@Dao
interface EquipoDao {

    // READ: todos los equipos (reactivo con Flow)
    @Query("SELECT * FROM equipos ORDER BY id DESC")
    fun getAll(): Flow<List<Equipo>>

    // READ: busca por código o cliente
    @Query("SELECT * FROM equipos WHERE codigo LIKE '%' || :texto || '%' OR cliente LIKE '%' || :texto || '%' ORDER BY id DESC")
    fun buscar(texto: String): Flow<List<Equipo>>

    // CREATE
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(equipo: Equipo): Long

    // UPDATE
    @Update
    suspend fun update(equipo: Equipo)

    // DELETE
    @Delete
    suspend fun delete(equipo: Equipo)

    // READ: un equipo por su id
    @Query("SELECT * FROM equipos WHERE id = :id LIMIT 1")
    suspend fun findById(id: Long): Equipo?
}