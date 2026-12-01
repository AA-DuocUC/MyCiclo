package com.example.myciclo.data.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

/** Consultas que usa la sincronización con el servidor (diario y calendario). */
@Dao
interface SincronizacionDao {

    // ----- Diario -----

    @Query("SELECT * FROM registros_diarios WHERE usuarioId = :usuarioId AND remoteId IS NULL")
    suspend fun registrosSinSubir(usuarioId: Long): List<RegistroDiarioEntity>

    @Query(
        "SELECT * FROM registros_diarios WHERE usuarioId = :usuarioId AND remoteId IS NOT NULL " +
            "AND fotoPath IS NOT NULL AND fotoSincronizada = 0"
    )
    suspend fun fotosSinSubir(usuarioId: Long): List<RegistroDiarioEntity>

    @Query("SELECT remoteId FROM registros_diarios WHERE usuarioId = :usuarioId AND remoteId IS NOT NULL")
    suspend fun remoteIdsRegistros(usuarioId: Long): List<Long>

    @Query("UPDATE registros_diarios SET remoteId = :remoteId WHERE id = :id")
    suspend fun marcarRegistroSubido(id: Long, remoteId: Long)

    @Query("UPDATE registros_diarios SET fotoSincronizada = 1 WHERE id = :id")
    suspend fun marcarFotoSubida(id: Long)

    @Insert
    suspend fun insertarRegistro(registro: RegistroDiarioEntity): Long

    // ----- Calendario -----

    @Query("SELECT * FROM eventos_ciclo WHERE usuarioId = :usuarioId AND remoteId IS NULL AND borradoPendiente = 0")
    suspend fun eventosSinSubir(usuarioId: Long): List<EventoCicloEntity>

    @Query("SELECT * FROM eventos_ciclo WHERE usuarioId = :usuarioId AND borradoPendiente = 1")
    suspend fun eventosPorBorrar(usuarioId: Long): List<EventoCicloEntity>

    @Query("SELECT remoteId FROM eventos_ciclo WHERE usuarioId = :usuarioId AND remoteId IS NOT NULL")
    suspend fun remoteIdsEventos(usuarioId: Long): List<Long>

    @Query("UPDATE eventos_ciclo SET remoteId = :remoteId WHERE id = :id")
    suspend fun marcarEventoSubido(id: Long, remoteId: Long)

    @Query("DELETE FROM eventos_ciclo WHERE id = :id")
    suspend fun borrarEvento(id: Long)

    @Insert
    suspend fun insertarEvento(evento: EventoCicloEntity): Long
}
