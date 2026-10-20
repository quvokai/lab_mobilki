package com.example.myapplication

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface RecordDao {

    // Добавить новую запись в базу
    @Insert
    suspend fun insertRecord(record: Record)

    // Получить все записи, отсортированные по очкам (от больших к меньшим)
    @Query("SELECT * FROM records ORDER BY score DESC")
    suspend fun getAllRecords(): List<Record>

    // (Опционально) Получить записи конкретного игрока
    @Query("SELECT * FROM records WHERE playerName = :name ORDER BY score DESC")
    suspend fun getRecordsByPlayer(name: String): List<Record>
}