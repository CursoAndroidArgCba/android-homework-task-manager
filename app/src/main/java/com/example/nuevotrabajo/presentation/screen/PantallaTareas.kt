package com.example.nuevotrabajo.presentation.screen

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.nuevotrabajo.domain.model.Tarea

/**
- CAPA: Presentation: se construye un puente entre los datos y lo que vera el usuario
- mediante la viewmodel y el jetpack compose
 *
- ¿Qué representa?: Representa la capa visual y de interacción con el usuario, es lo que el usuario
- ve o toca en la pantalla.
 *
- 2. ¿Por qué se utiliza esta estructura?: La UI solo se encarga de observar el StateFlow del ViewModel
- y emitir eventos cuando el usuario interactúa.
 *
- 3. Principio SOLID aplicado: Principio de Responsabilidad Única (SRP). ya que la única misión
- de esta pantalla es encargarse del diseño visual y de la interfaz de usuario.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PantallaTareas(
    tareas: List<Tarea>,
    onAgregarTarea: (String, String?) -> Unit,
    onCambiarEstado: (String) -> Unit,
    onEliminarTarea: (String) -> Unit,
    onCompletarTarea: (String) -> Unit = {},
    onEditarTarea: (String, String, String?) -> Unit = { _, _, _ -> }
) {
    var textoTitulo by remember { mutableStateOf("") }
    var textoDescripcion by remember { mutableStateOf("") }
    var tareaEnEdicion by remember { mutableStateOf<Tarea?>(null) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Gestor de Tareas") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer,
                    titleContentColor = MaterialTheme.colorScheme.onPrimaryContainer
                )
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Formulario de Nueva Tarea
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.5f)
                )
            ) {
                Column(
                    modifier = Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Nueva Tarea",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.primary
                    )
                    OutlinedTextField(
                        value = textoTitulo,
                        onValueChange = { textoTitulo = it },
                        label = { Text("Título de la tarea") },
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                    OutlinedTextField(
                        value = textoDescripcion,
                        onValueChange = { textoDescripcion = it },
                        label = { Text("Descripción (opcional)") },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Button(
                        onClick = {
                            if (textoTitulo.isNotBlank()) {
                                onAgregarTarea(textoTitulo, textoDescripcion.ifBlank { null })
                                textoTitulo = ""
                                textoDescripcion = ""
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Eliminar Tareas",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }

            // Seccion: Lista de Tareas
            Text(
                text = "Lista de Tareas",
                style = MaterialTheme.typography.titleLarge
            )

            if (tareas.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No hay tareas registradas. ¡Crea una nueva!",
                        style = MaterialTheme.typography.bodyLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(tareas, key = { it.id }) { tarea ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
                        ) {
                            Column(
                                modifier = Modifier
                                    .padding(16.dp)
                                    .fillMaxWidth()
                            ) {
                                Text(
                                    text = tarea.titulo,
                                    style = MaterialTheme.typography.titleMedium
                                )
                                tarea.descripcion?.let {
                                    Spacer(modifier = Modifier.height(4.dp))
                                    Text(
                                        text = it,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = if (tarea.estaCompletada) "Estado: Completada" else "Estado: Pendiente",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = if (tarea.estaCompletada) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.error
                                )

                                Spacer(modifier = Modifier.height(8.dp))

                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.End,
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Checkbox(
                                        checked = tarea.estaCompletada,
                                        onCheckedChange = { onCambiarEstado(tarea.id) }
                                    )
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Button(
                                        onClick = { tareaEnEdicion = tarea }
                                    ) {
                                        Text(text = "Editar")
                                    }
                                    Spacer(modifier = Modifier.width(8.dp))
                                    Button(
                                        onClick = { onEliminarTarea(tarea.id) },
                                        colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                                    ) {
                                        Text(text = "Eliminar", color = MaterialTheme.colorScheme.onError)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    tareaEnEdicion?.let { tarea ->
        var titulo by remember(tarea.id) { mutableStateOf(tarea.titulo) }
        var descripcion by remember(tarea.id) { mutableStateOf(tarea.descripcion ?: "") }

        AlertDialog(
            onDismissRequest = { tareaEnEdicion = null },
            title = { Text("Editar descripción") },
            text = {
                Column {
                    OutlinedTextField(
                        value = titulo,
                        onValueChange = { },
                        label = { Text("Título de la tarea") },
                        enabled = false,
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    OutlinedTextField(
                        value = descripcion,
                        onValueChange = { descripcion = it },
                        label = { Text("Descripción") },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            },
            confirmButton = {
                Button(
                    onClick = {
                        onEditarTarea(tarea.id, tarea.titulo, descripcion)
                        tareaEnEdicion = null
                    }
                ) {
                    Text("Guardar")
                }
            },
            dismissButton = {
                TextButton(onClick = { tareaEnEdicion = null }) {
                    Text("Cancelar")
                }
            }
        )
    }
}
