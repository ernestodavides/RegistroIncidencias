package sv.edu.utec.etps1.registroincidencias.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface IncidenciaDao {
    @Insert
    suspend fun insertar(incidencia: Incidencia)

    @Update
    suspend fun actualizar(incidencia: Incidencia)

    @Delete
    suspend fun eliminar(incidencia: Incidencia)

    @Query("SELECT * FROM Incidencia ORDER BY id DESC")
    fun listar(): Flow<List<Incidencia>>

    @Query("SELECT * FROM Incidencia WHERE id = :id")
    suspend fun obtenerPorId(id: Int): Incidencia?
}