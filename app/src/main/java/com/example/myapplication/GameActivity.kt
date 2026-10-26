package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.FrameLayout
import androidx.appcompat.app.AppCompatActivity

class GameActivity : AppCompatActivity() {

    private lateinit var gameView: GameView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_game)

        gameView = findViewById(R.id.gameView)

        // Когда игра закончится — передаем ВСЕ данные в ResultActivity
        gameView.onGameEnd = { score, hits, misses ->

            // 1. Получаем имя и сложность из Intent, который пришел в GameActivity
            val playerName = intent.getStringExtra("PLAYER_NAME") ?: "Аноним"
            val difficulty = intent.getIntExtra("DIFFICULTY", 5)

            // 2. Создаем новый Intent и передаем всё дальше
            val resultIntent = Intent(this, ResultActivity::class.java).apply {
                putExtra("score", score)
                putExtra("hits", hits)
                putExtra("misses", misses)
                putExtra("PLAYER_NAME", playerName)
                putExtra("DIFFICULTY", difficulty)
            }

            startActivity(resultIntent)
            finish()  // Закрываем GameActivity
        }

        // Запускаем игру сразу при открытии экрана
        gameView.startGame()
    }

    override fun onDestroy() {
        super.onDestroy()
        gameView.onGameEnd = null
    }
}