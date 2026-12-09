package sv.edu.utec.etps1.registroincidencias

import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import sv.edu.utec.etps1.registroincidencias.data.Incidencia
import sv.edu.utec.etps1.registroincidencias.data.IncidenciaRepository

class IncidenciaViewModel(private val repository: IncidenciaRepository) : ViewModel() {

    var titulo by mutableStateOf("")
        private set
    var descripcion by mutableStateOf("")
        private set
    var prioridad by mutableStateOf("Baja")
        private set

    val incidencias: StateFlow<List<Incidencia>> = repository.incidencias
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun actualizarTitulo(valor: String) {
        titulo = valor
    }

    fun actualizarDescripcion(valor: String) {
        descripcion = valor
    }

    fun actualizarPrioridad(valor: String) {
        prioridad = valor
    }

    fun guardarIncidencia() : Boolean {
        if (titulo.isBlank() || descripcion.isBlank()) return false
        viewModelScope.launch {
            repository.guardar(
                Incidencia(
                    titulo = titulo.trim(),
                    descripcion = descripcion.trim(),
                    prioridad = prioridad
                )
            )
            limpiarFormulario()
        }
        return true
    }

    fun eliminarIncidencia(incidencia: Incidencia) {
        viewModelScope.launch {
            repository.eliminar(incidencia)
        }
    }

    fun cargarIncidenciaParaEditar(incidencia: Incidencia) {
        titulo = incidencia.titulo
        descripcion = incidencia.descripcion
        prioridad = incidencia.prioridad
    }

    fun actualizarIncidencia(incidencia: Incidencia) : Boolean {
        if (titulo.isBlank() || descripcion.isBlank()) return false
        viewModelScope.launch {
            repository.actualizar(
                incidencia.copy(
                    titulo = titulo.trim(),
                    descripcion = descripcion.trim(),
                    prioridad = prioridad
                )
            )
            limpiarFormulario()
        }
        return true
    }

    fun limpiarFormulario() {
        titulo = ""
        descripcion = ""
        prioridad = "Baja"
    }
}