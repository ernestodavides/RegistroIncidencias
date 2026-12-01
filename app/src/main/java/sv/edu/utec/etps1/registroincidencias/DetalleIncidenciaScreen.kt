package sv.edu.utec.etps1.registroincidencias

import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import kotlinx.coroutines.launch
import sv.edu.utec.etps1.registroincidencias.data.Incidencia
import sv.edu.utec.etps1.registroincidencias.data.IncidenciaRepository

@Composable
fun DetalleIncidenciaScreen(
    id: Int,
    repository: IncidenciaRepository,
    onBack: () -> Unit
) {
    val viewModel: DetalleViewModel = viewModel(
        key = "detalle_$id",
        factory = object : ViewModelProvider.Factory {
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                @Suppress("UNCHECKED_CAST")
                return DetalleViewModel(repository, id) as T
            }
        }
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("Detalle de Incidencia", style = MaterialTheme.typography.headlineMedium)
        Spacer(modifier = Modifier.height(16.dp))

        val incidencia = viewModel.incidenciaState.value

        if (incidencia != null) {
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceVariant)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("ID: ${incidencia.id}", style = MaterialTheme.typography.bodySmall)
                    Text("Título: ${incidencia.titulo}", style = MaterialTheme.typography.bodyLarge)
                    Text(
                        "Descripción: ${incidencia.descripcion}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        "Prioridad: ${incidencia.prioridad}",
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }
        } else {
            Text("Buscando incidencia...")
        }

        Spacer(modifier = Modifier.height(24.dp))
        Button(onClick = onBack, modifier = Modifier.fillMaxWidth()) {
            Text("Volver a la lista")
        }
    }
}

class DetalleViewModel(repository: IncidenciaRepository, id: Int) : ViewModel() {
    var incidenciaState = mutableStateOf<Incidencia?>(null)

    init {
        viewModelScope.launch {
            incidenciaState.value = repository.obtenerPorId(id)
        }
    }
}