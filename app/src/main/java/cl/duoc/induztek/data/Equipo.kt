package cl.duoc.induztek.data

import androidx.room.Entity
import androidx.room.PrimaryKey

// Tabla "equipos" de la base de datos (Room)
@Entity(tableName = "equipos")
data class Equipo (
    // Llave primaria: Room la numera sola
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val codigo: String,
    val tipo: String,
    val cliente: String,
    val instalacion: String,
    // Campos opcionales (pueden quedar vacíos)
    val marcaModelo: String? = null,
    val numeroSerie: String? = null
)