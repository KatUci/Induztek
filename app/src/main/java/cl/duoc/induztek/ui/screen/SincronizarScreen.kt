package cl.duoc.induztek.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.outlined.CloudUpload
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.duoc.induztek.data.remote.PruebaDto
import cl.duoc.induztek.ui.PruebaViewModel
import cl.duoc.induztek.ui.RESULTADOS
import cl.duoc.induztek.ui.codigoProtocolo
import cl.duoc.induztek.ui.formatoFecha
import cl.duoc.induztek.ui.nombreCorto

// Pantalla 10: sube al microservicio (Retrofit) los protocolos guardados en el teléfono
// y permite editar o borrar los que ya están en el servidor (CRUD completo)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SincronizarScreen(
    vm: PruebaViewModel
) {
    val pendientes by vm.pendientes.collectAsStateWithLifecycle()
    val sincronizando by vm.sincronizando.collectAsStateWithLifecycle()
    val mensaje by vm.mensajeSync.collectAsStateWithLifecycle()
    val enServidor by vm.enServidor.collectAsStateWithLifecycle()
    val listaServidor by vm.listaServidor.collectAsStateWithLifecycle()

    // Protocolo que se está editando o borrando (null = ninguno)
    var aEditar by remember { mutableStateOf<PruebaDto?>(null) }
    var aBorrar by remember { mutableStateOf<PruebaDto?>(null) }

    // Al abrir la pantalla consulta cuántos protocolos hay en el servidor
    LaunchedEffect(Unit) { vm.consultarServidor() }

    // Resultado de la sincronización
    if (mensaje != null) {
        AlertDialog(
            onDismissRequest = { vm.limpiarMensajeSync() },
            confirmButton = { TextButton(onClick = { vm.limpiarMensajeSync() }) { Text("OK") } },
            title = { Text("Sincronización") },
            text = { Text(mensaje ?: "") }
        )
    }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Sincronizar") }) }
    ) { padding ->
        LazyColumn(
            Modifier.fillMaxSize().padding(padding),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 4.dp)
        ) {
            item {
                Card(Modifier.fillMaxWidth()) {
                    Column(
                        Modifier.fillMaxWidth().padding(vertical = 24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Icon(
                            Icons.Outlined.CloudUpload,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(36.dp)
                        )
                        Spacer(Modifier.height(8.dp))
                        Text(
                            when (pendientes.size) {
                                0 -> "Todo está al día"
                                1 -> "1 protocolo por subir"
                                else -> "${pendientes.size} protocolos por subir"
                            },
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            if (enServidor != null) "En el servidor: $enServidor protocolos" else "Sin conexión con el servidor",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                Spacer(Modifier.height(10.dp))
            }
            item {
                if (pendientes.isNotEmpty()) {
                    Card(Modifier.fillMaxWidth()) {
                        pendientes.forEachIndexed { i, p ->
                            if (i > 0) HorizontalDivider()
                            Row(
                                Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 12.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(codigoProtocolo(p))
                                Surface(color = MaterialTheme.colorScheme.surfaceVariant, shape = MaterialTheme.shapes.extraLarge) {
                                    Text(
                                        "En cola",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 3.dp)
                                    )
                                }
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                }
            }
            item {
                Button(
                    onClick = { vm.sincronizar() },
                    enabled = pendientes.isNotEmpty() && !sincronizando,
                    modifier = Modifier.fillMaxWidth().height(52.dp)
                ) {
                    if (sincronizando) {
                        CircularProgressIndicator(Modifier.size(20.dp), strokeWidth = 2.dp)
                        Spacer(Modifier.width(8.dp))
                        Text("Sincronizando…")
                    } else {
                        Icon(Icons.Filled.Sync, contentDescription = null)
                        Spacer(Modifier.width(6.dp))
                        Text("Sincronizar ahora")
                    }
                }
            }

            // Protocolos guardados en el microservicio: se pueden editar (PUT) o borrar (DELETE)
            if (listaServidor.isNotEmpty()) {
                item {
                    Spacer(Modifier.height(20.dp))
                    Text("En el servidor", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.height(8.dp))
                }
                items(listaServidor, key = { it.id ?: 0L }) { p ->
                    TarjetaServidor(
                        prueba = p,
                        onEditar = { aEditar = p },
                        onBorrar = { aBorrar = p }
                    )
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }

    // Diálogo para editar resultado y observaciones (PUT)
    aEditar?.let { p ->
        DialogoEditarServidor(
            prueba = p,
            onCancelar = { aEditar = null },
            onGuardar = { resultado, observaciones ->
                vm.editarEnServidor(p, resultado, observaciones)
                aEditar = null
            }
        )
    }

    // Confirmación antes de borrar (DELETE)
    aBorrar?.let { p ->
        AlertDialog(
            onDismissRequest = { aBorrar = null },
            title = { Text("Eliminar del servidor") },
            text = { Text("¿Eliminar el protocolo de ${p.equipoCodigo} del servidor? Se mantiene guardado en el teléfono.") },
            confirmButton = {
                TextButton(onClick = {
                    vm.eliminarDelServidor(p)
                    aBorrar = null
                }) { Text("Eliminar") }
            },
            dismissButton = { TextButton(onClick = { aBorrar = null }) { Text("Cancelar") } }
        )
    }
}

// Tarjeta de un protocolo guardado en el servidor
@Composable
private fun TarjetaServidor(
    prueba: PruebaDto,
    onEditar: () -> Unit,
    onBorrar: () -> Unit
) {
    Card(Modifier.fillMaxWidth()) {
        Column(Modifier.padding(start = 14.dp, top = 12.dp, end = 4.dp, bottom = 4.dp)) {
            Text(
                "${prueba.equipoCodigo} · ${nombreCorto(prueba.tipoPrueba)}",
                style = MaterialTheme.typography.titleSmall
            )
            Text(
                "${formatoFecha(prueba.fecha)} · ${prueba.tecnico}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Text("Resultado: ${prueba.resultado}", style = MaterialTheme.typography.bodyMedium)
            prueba.observaciones?.let {
                Text(
                    it,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                TextButton(onClick = onEditar) {
                    Icon(Icons.Outlined.Edit, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Editar")
                }
                TextButton(onClick = onBorrar) {
                    Icon(Icons.Outlined.Delete, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Borrar")
                }
            }
        }
    }
}

// Formulario corto para cambiar el resultado y las observaciones de un protocolo del servidor
@Composable
private fun DialogoEditarServidor(
    prueba: PruebaDto,
    onCancelar: () -> Unit,
    onGuardar: (String, String) -> Unit
) {
    var resultado by remember { mutableStateOf(prueba.resultado) }
    var observaciones by remember { mutableStateOf(prueba.observaciones ?: "") }

    AlertDialog(
        onDismissRequest = onCancelar,
        title = { Text("Editar ${prueba.equipoCodigo}") },
        text = {
            Column {
                CampoSeleccion(
                    etiqueta = "Resultado",
                    valor = resultado,
                    opciones = RESULTADOS,
                    onSeleccion = { resultado = it },
                    modifier = Modifier.fillMaxWidth()
                )
                Spacer(Modifier.height(8.dp))
                OutlinedTextField(
                    value = observaciones,
                    onValueChange = { observaciones = it },
                    label = { Text("Observaciones") },
                    modifier = Modifier.fillMaxWidth()
                )
            }
        },
        confirmButton = { TextButton(onClick = { onGuardar(resultado, observaciones) }) { Text("Guardar") } },
        dismissButton = { TextButton(onClick = onCancelar) { Text("Cancelar") } }
    )
}
