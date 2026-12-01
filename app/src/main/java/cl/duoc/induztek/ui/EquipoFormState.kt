package cl.duoc.induztek.ui


// Estado del formulario de equipo (lo que el usuario escribe)
data class EquipoFormState(
    val id: Long? = null,
    val codigo: String = "",
    val tipo: String = "",
    val cliente: String = "",
    val instalacion: String = "",
    val marcaModelo: String = "",
    val numeroSerie: String = "",
    // Error de cada campo (null = sin error)
    val errorCodigo: String? = null,
    val errorTipo: String? = null,
    val errorCliente: String? = null,
    val errorInstalacion: String? = null,
    // Error general al guardar
    val error: String? = null
) {
    // true si algún campo obligatorio tiene error
    val tieneErrores: Boolean
        get() = errorCodigo != null || errorTipo != null || errorCliente != null || errorInstalacion != null
}

// Opciones de la lista "Tipo de equipo" (pantalla 3)
val TIPOS_EQUIPO = listOf(
    "Transformador",
    "Relé de protección",
    "Celda MT",
    "Cable MT",
    "Interruptor",
    "Otro"
)
