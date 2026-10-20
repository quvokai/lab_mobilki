package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class ResultActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result)

        val score = intent.getIntExtra("score", 0)
        val hits = intent.getIntExtra("hits", 0)
        val misses = intent.getIntExtra("misses", 0)
        val playerName = intent.getStringExtra("PLAYER_NAME") ?: "Аноним"
        val difficulty = intent.getIntExtra("DIFFICULTY", 5)

        val total = hits + misses
        val accuracy = if (total > 0) (hits * 100 / total) else 0

        findViewById<TextView>(R.id.tvScore).text = "Очки: $score"
        findViewById<TextView>(R.id.tvHits).text = "Попадания: $hits"
        findViewById<TextView>(R.id.tvMisses).text = "Промахи: $misses"
        findViewById<TextView>(R.id.tvAccuracy).text = "Точность: $accuracy%"

        // ️ СОХРАНЕНИЕ В БАЗУ ДАННЫХ
        lifecycleScope.launch {
            val db = AppDatabase.getDatabase(this@ResultActivity)
            val currentDate = SimpleDateFormat("dd.MM.yyyy", Locale.getDefault()).format(Date())

            val newRecord = Record(
                playerName = playerName,
                score = score,
                difficulty = difficulty,
                date = currentDate
            )

            db.recordDao().insertRecord(newRecord)
            Toast.makeText(this@ResultActivity, "Рекорд сохранён!", Toast.LENGTH_SHORT).show()
        }

        // Кнопка "Играть снова"
        findViewById<Button>(R.id.btnPlayAgain).setOnClickListener {
            val intent = Intent(this, GameActivity::class.java).apply {
                putExtra("PLAYER_NAME", playerName)
                putExtra("DIFFICULTY", difficulty)
            }
            startActivity(intent)
            finish()
        }
    }
}