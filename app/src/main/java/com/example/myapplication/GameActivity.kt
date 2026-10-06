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


        gameView.onGameEnd = { score, hits, misses ->
            val intent = Intent(this, ResultActivity::class.java).apply {
                putExtra("score", score)
                putExtra("hits", hits)
                putExtra("misses", misses)
            }
            startActivity(intent)
            finish()
        }


        gameView.startGame()
    }

    override fun onDestroy() {
        super.onDestroy()

        gameView.onGameEnd = null
    }
}