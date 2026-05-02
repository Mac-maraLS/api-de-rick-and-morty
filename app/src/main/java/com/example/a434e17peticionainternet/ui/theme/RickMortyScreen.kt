package com.example.a434e17peticionainternet.ui.theme

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.KeyboardArrowDown
import androidx.compose.material.icons.filled.KeyboardArrowUp
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import coil.compose.rememberAsyncImagePainter
import com.example.a434e17peticionainternet.data.CharacterDto
import com.example.a434e17peticionainternet.data.EpisodeDto
import com.example.a434e17peticionainternet.viewmodel.RickMortyViewModel

@Composable
fun RickMortyScreen(
    viewModel: RickMortyViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    var nombre by remember { mutableStateOf("") }
    var estado by remember { mutableStateOf("") }
    var genero by remember { mutableStateOf("") }
    var especie by remember { mutableStateOf("") }

    // Estados para controlar qué sección está expandida
    var expNombre by remember { mutableStateOf(false) }
    var expEstado by remember { mutableStateOf(false) }
    var expGenero by remember { mutableStateOf(false) }
    var expEspecie by remember { mutableStateOf(false) }

    uiState.selectedCharacter?.let { character ->
        DetallesDialog(
            character = character,
            episodes = uiState.episodes,
            isLoadingEpisodes = uiState.isLoadingEpisodes,
            onDismiss = { viewModel.cerrarDetalles() }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surfaceVariant)
            .padding(16.dp)
    ) {
        Text(
            text = "Rick and Morty Explorer",
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.primary
        )

        Spacer(modifier = Modifier.height(12.dp))

        // PANEL DE FILTROS COLAPSABLES
        ElevatedCard(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            colors = CardDefaults.elevatedCardColors(containerColor = MaterialTheme.colorScheme.surface)
        ) {
            Column(modifier = Modifier.padding(8.dp)) {
                // 1. FILTRO NOMBRE
                FiltroExpandible(
                    titulo = "Nombre: ${nombre.ifBlank { "Todos" }}",
                    expandido = expNombre,
                    onToggle = { expNombre = !expNombre }
                ) {
                    OutlinedTextField(
                        value = nombre,
                        onValueChange = { 
                            nombre = it
                            viewModel.buscarPersonajes(nombre, estado, genero, especie)
                        },
                        label = { Text("Buscar por nombre...") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }

                // 2. FILTRO ESTADO
                FiltroExpandible(
                    titulo = "Estado: ${estado.ifBlank { "Todos" }}",
                    expandido = expEstado,
                    onToggle = { expEstado = !expEstado }
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        listOf("Alive", "Dead", "Unknown").forEach { valEstado ->
                            FiltroChip(valEstado, valEstado.lowercase(), estado) {
                                estado = if (estado == valEstado.lowercase()) "" else valEstado.lowercase()
                                viewModel.buscarPersonajes(nombre, estado, genero, especie)
                            }
                        }
                    }
                }

                // 3. FILTRO GÉNERO
                FiltroExpandible(
                    titulo = "Género: ${genero.ifBlank { "Todos" }}",
                    expandido = expGenero,
                    onToggle = { expGenero = !expGenero }
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Male", "Female").forEach { valGen ->
                                FiltroChip(valGen, valGen.lowercase(), genero) {
                                    genero = if (genero == valGen.lowercase()) "" else valGen.lowercase()
                                    viewModel.buscarPersonajes(nombre, estado, genero, especie)
                                }
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            listOf("Genderless", "Unknown").forEach { valGen ->
                                FiltroChip(valGen, valGen.lowercase(), genero) {
                                    genero = if (genero == valGen.lowercase()) "" else valGen.lowercase()
                                    viewModel.buscarPersonajes(nombre, estado, genero, especie)
                                }
                            }
                        }
                    }
                }

                // 4. FILTRO ESPECIE
                FiltroExpandible(
                    titulo = "Especie: ${especie.ifBlank { "Todas" }}",
                    expandido = expEspecie,
                    onToggle = { expEspecie = !expEspecie }
                ) {
                    OutlinedTextField(
                        value = especie,
                        onValueChange = { 
                            especie = it
                            viewModel.buscarPersonajes(nombre, estado, genero, especie)
                        },
                        label = { Text("Ej: Human, Alien, Robot...") },
                        modifier = Modifier.fillMaxWidth(),
                        singleLine = true
                    )
                }
                
                // BOTÓN LIMPIAR
                TextButton(
                    onClick = {
                        nombre = ""; estado = ""; genero = ""; especie = ""
                        viewModel.cargarTodos()
                    },
                    modifier = Modifier.align(Alignment.End)
                ) {
                    Text("Limpiar filtros")
                }
            }
        }

        Spacer(modifier = Modifier.height(16.dp))

        // RESULTADOS
        Text(
            text = "Resultados (${uiState.characters.size})",
            style = MaterialTheme.typography.titleMedium,
            fontWeight = FontWeight.Bold
        )

        Spacer(modifier = Modifier.height(8.dp))

        Box(modifier = Modifier.weight(1f)) {
            when {
                uiState.isLoading -> {
                    CircularProgressIndicator(modifier = Modifier.align(Alignment.Center))
                }
                uiState.errorMessage != null -> {
                    Text(
                        text = uiState.errorMessage ?: "",
                        modifier = Modifier.align(Alignment.Center),
                        color = MaterialTheme.colorScheme.error,
                        fontWeight = FontWeight.Bold
                    )
                }
                else -> {
                    LazyColumn(
                        modifier = Modifier.fillMaxSize(),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        items(uiState.characters) { character ->
                            CharacterCard(
                                character = character,
                                onVerDetalles = { viewModel.verDetalles(character) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun FiltroExpandible(
    titulo: String,
    expandido: Boolean,
    onToggle: () -> Unit,
    content: @Composable () -> Unit
) {
    Column(modifier = Modifier.fillMaxWidth()) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .clickable { onToggle() },
            color = Color.Transparent
        ) {
            Row(
                modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = titulo,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                Icon(
                    imageVector = if (expandido) Icons.Default.KeyboardArrowUp else Icons.Default.KeyboardArrowDown,
                    contentDescription = null
                )
            }
        }
        AnimatedVisibility(visible = expandido) {
            Box(modifier = Modifier.padding(horizontal = 8.dp, vertical = 8.dp)) {
                content()
            }
        }
        HorizontalDivider(thickness = 0.5.dp, color = MaterialTheme.colorScheme.outlineVariant)
    }
}

@Composable
fun FiltroChip(
    texto: String,
    valor: String,
    seleccionado: String,
    onClick: () -> Unit
) {
    FilterChip(
        selected = seleccionado == valor,
        onClick = onClick,
        label = { Text(texto) }
    )
}

@Composable
fun CharacterCard(
    character: CharacterDto,
    onVerDetalles: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(20.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = rememberAsyncImagePainter(character.image),
                contentDescription = character.name,
                modifier = Modifier
                    .size(90.dp)
                    .clip(RoundedCornerShape(12.dp))
            )

            Column(
                modifier = Modifier.padding(start = 16.dp)
            ) {
                Text(
                    text = character.name,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )

                EstadoChip(character.status)

                Text(
                    text = "${character.species} • ${character.gender}",
                    style = MaterialTheme.typography.bodySmall
                )

                Button(
                    onClick = onVerDetalles,
                    modifier = Modifier.padding(top = 8.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp)
                ) {
                    Text("Ver detalles", style = MaterialTheme.typography.labelMedium)
                }
            }
        }
    }
}

@Composable
fun DetallesDialog(
    character: CharacterDto,
    episodes: List<EpisodeDto>,
    isLoadingEpisodes: Boolean,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text("Cerrar")
            }
        },
        title = {
            Text(character.name)
        },
        text = {
            Column {
                Image(
                    painter = rememberAsyncImagePainter(character.image),
                    contentDescription = character.name,
                    modifier = Modifier
                        .size(120.dp)
                        .clip(RoundedCornerShape(16.dp))
                        .align(Alignment.CenterHorizontally)
                )

                Spacer(modifier = Modifier.height(12.dp))

                Text("Estado: ${character.status}")
                Text("Especie: ${character.species}")
                Text("Género: ${character.gender}")
                Text("Origen: ${character.origin.name}")
                Text("Ubicación: ${character.location.name}")

                Spacer(modifier = Modifier.height(12.dp))

                Text(
                    text = "Primeros episodios:",
                    fontWeight = FontWeight.Bold
                )

                Spacer(modifier = Modifier.height(6.dp))

                if (isLoadingEpisodes) {
                    CircularProgressIndicator(modifier = Modifier.size(24.dp))
                } else {
                    episodes.forEach { episode ->
                        Text("• ${episode.episode}: ${episode.name}")
                    }
                }
            }
        }
    )
}

@Composable
fun EstadoChip(status: String) {
    val color = when (status.lowercase()) {
        "alive" -> Color(0xFF4CAF50)
        "dead" -> Color(0xFFE53935)
        else -> Color(0xFF757575)
    }

    AssistChip(
        onClick = {},
        label = { Text(status, style = MaterialTheme.typography.labelSmall) },
        leadingIcon = {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(color)
            )
        },
        modifier = Modifier.height(24.dp)
    )
}
