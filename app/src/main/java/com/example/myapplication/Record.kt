package com.example.myapplication

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "records")
data class Record(
    @PrimaryKey(autoGenerate = true) val id: Int = 0,
    val playerName: String,      // Имя пользователя
    val score: Int,              // Очки
    val difficulty: Int,         // Уровень сложности (0-10)
    val date: String             // Дата игры
)