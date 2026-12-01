package com.example.myciclo.data.room

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
abstract class EducacionDao {

    @Query("SELECT * FROM guias ORDER BY id ASC")
    abstract fun obtenerGuias(): Flow<List<GuiaEntity>>

    @Query("SELECT * FROM faqs ORDER BY id ASC")
    abstract fun obtenerFaqs(): Flow<List<FaqEntity>>

    @Query("SELECT COUNT(*) FROM guias")
    abstract suspend fun contarGuias(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertarGuias(guias: List<GuiaEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertarFaqs(faqs: List<FaqEntity>)

    @Query("DELETE FROM guias")
    abstract suspend fun borrarGuias()

    @Query("DELETE FROM faqs")
    abstract suspend fun borrarFaqs()

    /** Reemplaza todo el contenido en una sola transacción (o se guarda todo, o nada). */
    @Transaction
    open suspend fun reemplazarContenido(guias: List<GuiaEntity>, faqs: List<FaqEntity>) {
        borrarGuias()
        borrarFaqs()
        insertarGuias(guias)
        insertarFaqs(faqs)
    }
}
