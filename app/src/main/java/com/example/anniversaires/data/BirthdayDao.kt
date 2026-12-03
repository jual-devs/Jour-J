package com.example.anniversaires.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BirthdayDao {

    /** Flux mis à jour automatiquement à chaque modification de la table. */
    @Query("SELECT * FROM birthdays ORDER BY name COLLATE NOCASE")
    fun observeAll(): Flow<List<Birthday>>

    /** Lecture ponctuelle (utilisée par le widget et la tâche de notification). */
    @Query("SELECT * FROM birthdays")
    suspend fun getAll(): List<Birthday>

    @Insert
    suspend fun insert(birthday: Birthday): Long

    @Update
    suspend fun update(birthday: Birthday)

    @Delete
    suspend fun delete(birthday: Birthday)
}
