package com.example.myciclo.data.room

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface EventoCicloDao {

    @Query("SELECT * FROM eventos_ciclo WHERE usuarioId = :usuarioId AND borradoPendiente = 0 ORDER BY fecha ASC, id ASC")
    fun obtenerEventos(usuarioId: Long): Flow<List<EventoCicloEntity>>

    @Insert
    suspend fun insertar(evento: EventoCicloEntity)

    @Delete
    suspend fun eliminar(evento: EventoCicloEntity)

    /** Lo oculta del calendario; la sincronización lo borra del servidor y luego del teléfono. */
    @Query("UPDATE eventos_ciclo SET borradoPendiente = 1 WHERE id = :id")
    suspend fun marcarParaBorrar(id: Long)
}