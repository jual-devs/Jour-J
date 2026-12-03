package com.example.anniversaires.data

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * Un anniversaire enregistré.
 *
 * La date est stockée sous forme de jour / mois / année séparés afin de pouvoir
 * gérer le cas où l'année de naissance est inconnue (year == null).
 */
@Entity(tableName = "birthdays")
data class Birthday(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val day: Int,
    val month: Int,
    val year: Int? = null
)
