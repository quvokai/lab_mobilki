package com.example.myapplication

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ResultActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_result)

        val score = intent.getIntExtra("score", 0)
        val hits = intent.getIntExtra("hits", 0)
        val misses = intent.getIntExtra("misses", 0)


        val total = hits + misses
        val accuracy = if (total > 0) (hits * 100 / total) else 0


        findViewById<TextView>(R.id.tvScore).text = "Очки: $score"
        findViewById<TextView>(R.id.tvHits).text = "Попадания: $hits"
        findViewById<TextView>(R.id.tvMisses).text = "Промахи: $misses"
        findViewById<TextView>(R.id.tvAccuracy).text = "Точность: $accuracy%"


        findViewById<Button>(R.id.btnPlayAgain).setOnClickListener {
            val intent = Intent(this, GameActivity::class.java)
            startActivity(intent)
            finish()
        }
    }
}