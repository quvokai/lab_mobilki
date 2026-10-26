package com.example.myapplication

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.Query

@Dao
interface RecordDao {

    // 1. Добавить новую запись в базу
    @Insert
    suspend fun insertRecord(record: Record)

    @Query("""
        SELECT * FROM records 
        WHERE (playerName, score) IN (
            SELECT playerName, MAX(score) 
            FROM records 
            GROUP BY playerName
        )
        ORDER BY score DESC
    """)
    suspend fun getAllRecords(): List<Record>

    // 3. (Опционально) Получить все записи конкретного игрока
    @Query("SELECT * FROM records WHERE playerName = :name ORDER BY score DESC")
    suspend fun getRecordsByPlayer(name: String): List<Record>
}