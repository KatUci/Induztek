package cl.duoc.induztek.data.remote

// Datos de una prueba tal como viajan en JSON hacia y desde el microservicio
data class PruebaDto(
    val id: Long? = null,
    val equipoCodigo: String,
    val tipoPrueba: String,
    val fecha: Long,
    val atTierra: Double,
    val btTierra: Double,
    val atBt: Double,
    val resultado: String,
    val observaciones: String? = null,
    val tecnico: String
)
