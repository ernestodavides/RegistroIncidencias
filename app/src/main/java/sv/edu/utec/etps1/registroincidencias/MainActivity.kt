package sv.edu.utec.etps1.registroincidencias

import android.content.Context
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.os.Bundle
import android.util.Log
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SwipeToDismissBox
import androidx.compose.material3.SwipeToDismissBoxDefaults
import androidx.compose.material3.SwipeToDismissBoxValue
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberSwipeToDismissBoxState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import sv.edu.utec.etps1.registroincidencias.data.AppDatabase
import sv.edu.utec.etps1.registroincidencias.data.Incidencia
import sv.edu.utec.etps1.registroincidencias.data.IncidenciaRepository
import sv.edu.utec.etps1.registroincidencias.ui.theme.RegistroIncidenciasTheme

class MainActivity : ComponentActivity() {
    private val tag = "TPIS1_LIFECYCLE"
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        Log.d(tag, "onCreate")
        setContent {
            RegistroIncidenciasTheme {
                RegistroIncidenciasApp()
            }
        }
    }

    override fun onStart() {
        super.onStart(); Log.d(tag, "onStart")
    }

    override fun onResume() {
        super.onResume(); Log.d(tag, "onResume")
    }

    override fun onPause() {
        Log.d(tag, "onPause"); super.onPause()
    }

    override fun onStop() {
        Log.d(tag, "onStop"); super.onStop()
    }

    override fun onDestroy() {
        Log.d(tag, "onDestroy"); super.onDestroy()
    }
}

@Composable
fun RegistroIncidenciasApp() {
    val context = LocalContext.current
    val database = remember { AppDatabase.getDatabase(context) }
    val repository = remember { IncidenciaRepository(database.incidenciaDao()) }

    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = "lista") {
        composable("lista") {
            ListaScreen(repository = repository, onNavigateToDetail = { id ->
                navController.navigate("detalle/$id")
            })
        }
        composable("detalle/{id}") { backStackEntry ->
            val id = backStackEntry.arguments?.getString("id")?.toIntOrNull() ?: 0
            DetalleIncidenciaScreen(
                id = id,
                repository = repository,
                onBack = { navController.popBackStack() }
            )
        }
    }
}

@Composable
fun ListaScreen(repository: IncidenciaRepository, onNavigateToDetail: (Int) -> Unit) {
    val locale = LocalConfiguration.current.locales[0]
    val context = LocalContext.current

    val vm: IncidenciaViewModel = viewModel(
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return IncidenciaViewModel(repository) as T
            }
        }
    )

    var mensaje by rememberSaveable { mutableStateOf("") }
    var incidenciaEnEdicion by remember { mutableStateOf<Incidencia?>(null) }
    var incidenciaAEliminar by remember { mutableStateOf<Incidencia?>(null) }

    // Sensor
    val sensorManager = remember { context.getSystemService(Context.SENSOR_SERVICE) as? SensorManager }
    val accelerometer = remember { sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER) }
    var aceleracionX by remember { mutableFloatStateOf(0f) }
    var aceleracionY by remember { mutableFloatStateOf(0f) }
    var aceleracionZ by remember { mutableFloatStateOf(0f) }

    DisposableEffect(sensorManager, accelerometer) {
        val listener = object : SensorEventListener {
            override fun onSensorChanged(event: SensorEvent) {
                aceleracionX = event.values[0]
                aceleracionY = event.values[1]
                aceleracionZ = event.values[2]
            }
            override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}
        }
        if (sensorManager != null && accelerometer != null) {
            sensorManager.registerListener(listener, accelerometer, SensorManager.SENSOR_DELAY_NORMAL)
        }
        onDispose {
            if (sensorManager != null && accelerometer != null) {
                sensorManager.unregisterListener(listener)
            }
        }
    }

    val listaIncidencias by vm.incidencias.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Mesa de Ayuda TI", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        OutlinedTextField(
            value = vm.titulo,
            onValueChange = { vm.actualizarTitulo(it) },
            label = { Text("Título de la incidencia") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        Spacer(modifier = Modifier.height(8.dp))
        OutlinedTextField(
            value = vm.descripcion,
            onValueChange = { vm.actualizarDescripcion(it) },
            label = { Text("Descripción breve") },
            modifier = Modifier.fillMaxWidth(),
            minLines = 2
        )
        Spacer(modifier = Modifier.height(8.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            listOf("Baja", "Media", "Alta").forEach { nivel ->
                Card(
                    modifier = Modifier
                        .weight(1f)
                        .clickable { vm.actualizarPrioridad(nivel) },
                    colors = CardDefaults.cardColors(
                        containerColor = if (vm.prioridad == nivel) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant
                    )
                ) {
                    Text(text = nivel, modifier = Modifier.padding(12.dp), style = MaterialTheme.typography.bodySmall)
                }
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        Card(modifier = Modifier.fillMaxWidth()) {
            Column(modifier = Modifier.padding(16.dp)) {
                Text(text = "Acelerómetro: ${String.format(locale, "%.1f", aceleracionZ)} Z", style = MaterialTheme.typography.bodySmall)
            }
        }
        Spacer(modifier = Modifier.height(16.dp))

        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    if (incidenciaEnEdicion != null) {
                        if (!vm.actualizarIncidencia(incidenciaEnEdicion!!)) {
                            mensaje = "Los campos son requeridos"
                        } else {
                            mensaje = "Incidencia actualizada"
                            incidenciaEnEdicion = null
                        }
                    } else {
                        if (!vm.guardarIncidencia()) {
                            mensaje = "Los campos son requeridos"
                        } else {
                            mensaje = "Incidencia guardada"
                        }
                    }
                },
                modifier = Modifier.weight(1f)
            ) {
                Text(if (incidenciaEnEdicion != null) "Actualizar" else "Guardar")
            }

            if (incidenciaEnEdicion != null) {
                Button(
                    onClick = {
                        vm.limpiarFormulario()
                        incidenciaEnEdicion = null
                        mensaje = "Edición cancelada"
                    },
                    modifier = Modifier.weight(1f),
                    colors = ButtonDefaults.buttonColors(containerColor = MaterialTheme.colorScheme.error)
                ) {
                    Text("Cancelar")
                }
            }
        }

        if (mensaje.isNotBlank()) {
            Text(mensaje, color = MaterialTheme.colorScheme.primary, modifier = Modifier.padding(top = 8.dp))
        }

        Spacer(modifier = Modifier.height(16.dp))

        Text("Incidencias guardadas:", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.fillMaxWidth())

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            items(listaIncidencias, key = { it.id }) { incidencia ->
                val dismissState = rememberSwipeToDismissBoxState(
                    initialValue = SwipeToDismissBoxValue.Settled,
                    positionalThreshold = SwipeToDismissBoxDefaults.positionalThreshold
                )

                LaunchedEffect(dismissState.currentValue) {
                    when (dismissState.currentValue) {
                        SwipeToDismissBoxValue.StartToEnd -> {
                            incidenciaEnEdicion = incidencia
                            vm.cargarIncidenciaParaEditar(incidencia)
                            mensaje = "Editando incidencia..."
                            dismissState.snapTo(SwipeToDismissBoxValue.Settled)
                        }
                        SwipeToDismissBoxValue.EndToStart -> {
                            incidenciaAEliminar = incidencia
                            dismissState.snapTo(SwipeToDismissBoxValue.Settled)
                        }
                        SwipeToDismissBoxValue.Settled -> Unit
                    }
                }

                SwipeToDismissBox(
                    state = dismissState,
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.medium),
                    backgroundContent = {
                        val direction = dismissState.dismissDirection
                        val color = when (direction) {
                            SwipeToDismissBoxValue.StartToEnd -> MaterialTheme.colorScheme.primaryContainer
                            SwipeToDismissBoxValue.EndToStart -> MaterialTheme.colorScheme.errorContainer
                            else -> MaterialTheme.colorScheme.surfaceContainerLow
                        }
                        val icon = when (direction) {
                            SwipeToDismissBoxValue.StartToEnd -> Icons.Default.Edit
                            SwipeToDismissBoxValue.EndToStart -> Icons.Default.Delete
                            else -> null
                        }
                        val alignment = when (direction) {
                            SwipeToDismissBoxValue.StartToEnd -> Alignment.CenterStart
                            SwipeToDismissBoxValue.EndToStart -> Alignment.CenterEnd
                            else -> Alignment.Center
                        }

                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(color)
                                .padding(horizontal = 24.dp),
                            contentAlignment = alignment
                        ) {
                            if (icon != null) {
                                Icon(
                                    imageVector = icon,
                                    contentDescription = if (direction == SwipeToDismissBoxValue.StartToEnd) "Editar" else "Eliminar",
                                    tint = if (direction == SwipeToDismissBoxValue.StartToEnd)
                                        MaterialTheme.colorScheme.onPrimaryContainer
                                    else
                                        MaterialTheme.colorScheme.onErrorContainer
                                )
                            }
                        }
                    },
                    content = {
                        Card(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onNavigateToDetail(incidencia.id) },
                            shape = MaterialTheme.shapes.medium,
                            colors = CardDefaults.cardColors(
                                containerColor = MaterialTheme.colorScheme.surfaceContainerHigh
                            )
                        ) {
                            Column(modifier = Modifier.padding(16.dp)) {
                                Text(
                                    text = "${incidencia.titulo} [${incidencia.prioridad}]",
                                    style = MaterialTheme.typography.titleSmall
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                Text(
                                    text = incidencia.descripcion,
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                    }
                )
            }
        }
    }

    incidenciaAEliminar?.let { objetivo ->
        AlertDialog(
            onDismissRequest = {
                incidenciaAEliminar = null
                mensaje = "Eliminación cancelada"
            },
            title = { Text("Confirmar eliminación") },
            text = { Text("¿Seguro que deseas eliminar \"${objetivo.titulo}\"?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        vm.eliminarIncidencia(objetivo)
                        mensaje = "Incidencia eliminada"
                        incidenciaAEliminar = null
                    }
                ) {
                    Text("Eliminar", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        incidenciaAEliminar = null
                        mensaje = "Eliminación cancelada"
                    }
                ) {
                    Text("Cancelar")
                }
            }
        )
    }
}