package cl.duoc.induztek.data

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey

// Tabla "pruebas"; cada prueba pertenece a un equipo
@Entity(
    tableName = "pruebas",
    // Llave foránea: si se borra el equipo, se borran sus pruebas
    foreignKeys = [ForeignKey(
        entity = Equipo::class,
        parentColumns = ["id"],
        childColumns = ["equipoId"],
        onDelete = ForeignKey.CASCADE
    )],
    indices = [Index("equipoId")]
)
data class Prueba (
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val equipoId: Long,
    val equipoCodigo: String,
    val tipoPrueba: String,
    val fecha: Long,
    // Mediciones de la prueba
    val atTierra: Double,
    val btTierra: Double,
    val atBt: Double,
    val resultado: String,
    val observaciones: String? = null,
    // Ruta de la foto de la placa (no la imagen)
    val fotoPath: String? = null,
    val tecnico: String,
    // Se usará al enviar a la API (próxima evaluación)
    val sincronizado: Boolean = false
)
