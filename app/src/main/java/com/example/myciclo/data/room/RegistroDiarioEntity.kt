package com.example.myciclo.data.room

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "registros_diarios")
data class RegistroDiarioEntity(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val usuarioId: Long,
    val fecha: String,
    val diaDelCiclo: Int,
    val estadoCristalizacion: String,
    val fotoPath: String? = null,
    val notas: String = "",
    // Id del registro en el servidor de AWS (null = todavía no se sube).
    val remoteId: Long? = null,
    // true cuando la foto ya está en el servidor (o el registro no tiene foto que subir).
    @ColumnInfo(defaultValue = "0")
    val fotoSincronizada: Boolean = false
)