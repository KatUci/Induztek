package cl.duoc.induztek.ui.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import cl.duoc.induztek.data.github.GithubUsuario
import cl.duoc.induztek.ui.GithubViewModel
import coil.compose.AsyncImage

// Pantalla 11: equipo de desarrollo con sus perfiles de GitHub (API externa)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EquipoDesarrolloScreen(vm: GithubViewModel) {
    val perfiles by vm.perfiles.collectAsStateWithLifecycle()
    val cargando by vm.cargando.collectAsStateWithLifecycle()
    val error by vm.error.collectAsStateWithLifecycle()

    // Al abrir la pantalla pide los perfiles a GitHub
    LaunchedEffect(Unit) { vm.cargar() }

    Scaffold(
        topBar = { TopAppBar(title = { Text("Equipo de desarrollo") }) }
    ) { padding ->
        Box(Modifier.fillMaxSize().padding(padding)) {
            when {
                cargando -> CircularProgressIndicator(Modifier.align(Alignment.Center))
                error != null -> Column(
                    Modifier.align(Alignment.Center),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(error ?: "")
                    Spacer(Modifier.height(8.dp))
                    Button(onClick = { vm.cargar() }) { Text("Reintentar") }
                }
                else -> LazyColumn(
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    items(perfiles) { PerfilGithub(it) }
                    item {
                        Text(
                            "Datos obtenidos de la API pública de GitHub",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

// Tarjeta con la foto y los datos de un perfil
@Composable
fun PerfilGithub(u: GithubUsuario) {
    Card(Modifier.fillMaxWidth()) {
        Row(Modifier.padding(14.dp), verticalAlignment = Alignment.CenterVertically) {
            // Foto de perfil descargada desde internet con Coil
            AsyncImage(
                model = u.avatarUrl,
                contentDescription = "Foto de ${u.login}",
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(56.dp).clip(CircleShape)
            )
            Spacer(Modifier.width(12.dp))
            Column {
                Text(u.name ?: u.login, style = MaterialTheme.typography.titleMedium)
                Text("@${u.login}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text("${u.repositorios} repositorios · ${u.followers} seguidores", style = MaterialTheme.typography.bodySmall)
                u.bio?.let { Text(it, style = MaterialTheme.typography.bodySmall) }
            }
        }
    }
}
