package com.example.myciclo.data.room

import androidx.room.Entity
import androidx.room.PrimaryKey

/** Pregunta frecuente descargada del servidor y guardada para usarla sin internet. */
@Entity(tableName = "faqs")
data class FaqEntity(
    @PrimaryKey val id: Int,
    val pregunta: String,
    val respuesta: String
)
