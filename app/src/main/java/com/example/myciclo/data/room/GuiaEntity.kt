package com.example.myciclo.data.room

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Guía educativa descargada del servidor y guardada para usarla sin internet. */
@Entity(tableName = "guias")
data class GuiaEntity(
    @PrimaryKey val id: Int,
    val titulo: String,
    val resumen: String,
    val contenido: String,
    val categoria: String
)
