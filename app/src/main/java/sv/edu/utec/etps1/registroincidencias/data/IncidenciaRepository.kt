package sv.edu.utec.etps1.registroincidencias.data

import kotlinx.coroutines.flow.Flow

class IncidenciaRepository(private val dao: IncidenciaDao) {

    val incidencias: Flow<List<Incidencia>> = dao.listar()

    suspend fun guardar(incidencia: Incidencia) {
        dao.insertar(incidencia)
    }

    suspend fun actualizar(incidencia: Incidencia) {
        dao.actualizar(incidencia)
    }

    suspend fun eliminar(incidencia: Incidencia) {
        dao.eliminar(incidencia)
    }

    suspend fun obtenerPorId(id: Int): Incidencia? {
        return dao.obtenerPorId(id)
    }
}