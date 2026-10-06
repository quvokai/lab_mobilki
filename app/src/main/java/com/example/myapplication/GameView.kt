package com.example.myapplication

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.random.Random

class GameView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr) {

    // === ИГРОВЫЕ ПЕРЕМЕННЫЕ ===
    private var bugs = mutableListOf<Bug>()
    private var score = 0
    private var hits = 0
    private var misses = 0
    private var timeLeft = 30f
    private var isGameRunning = false

    private var nextBugId = 0                      // Счётчик ID жуков
    private var spawnTimer = 0f                    // Таймер появления новых жуков
    private val SPAWN_INTERVAL = 0.8f              // Новый жук каждые 0.8 сек


    private val roundDuration = 30f                // Длительность раунда
    private val maxBugs = 10
    private val gameSpeed = 1.0f


    private val bugPaint = Paint(Paint.ANTI_ALIAS_FLAG)
    private val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 60f
        textAlign = Paint.Align.CENTER
    }
    private val scorePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.WHITE
        textSize = 50f
        typeface = Typeface.DEFAULT_BOLD
    }
    private val timerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
        color = Color.YELLOW
        textSize = 70f
        typeface = Typeface.DEFAULT_BOLD
        textAlign = Paint.Align.CENTER
    }


    var onGameEnd: ((Int, Int, Int) -> Unit)? = null  // (score, hits, misses)


    fun startGame() {
        bugs.clear()
        score = 0
        hits = 0
        misses = 0
        timeLeft = roundDuration
        nextBugId = 0
        spawnTimer = 0f
        isGameRunning = true
        invalidate()  // Перерисовать
        gameLoop()    // Запустить цикл
    }


    private fun gameLoop() {
        if (!isGameRunning) return


        updateBugs()


        spawnTimer += 1f / 60f  // Примерно 60 FPS
        if (spawnTimer >= SPAWN_INTERVAL && bugs.size < maxBugs) {
            spawnBug()
            spawnTimer = 0f
        }


        timeLeft -= 1f / 60f
        if (timeLeft <= 0f) {
            endGame()
            return
        }

        invalidate()
        postDelayed({ gameLoop() }, 16)  // ~60 FPS (1000/60 ≈ 16 мс)
    }

    private fun updateBugs() {
        for (bug in bugs) {
            bug.x += bug.speedX * gameSpeed
            bug.y += bug.speedY * gameSpeed


            if (bug.x <= 0 || bug.x >= 1 - bug.size) bug.speedX *= -1
            if (bug.y <= 0 || bug.y >= 1 - bug.size) bug.speedY *= -1


            bug.x = bug.x.coerceIn(0f, 1f - bug.size)
            bug.y = bug.y.coerceIn(0f, 1f - bug.size)
        }
    }


    private fun spawnBug() {

        val type = when {
            Random.nextFloat() < 0.1f -> BugType.RARE
            Random.nextFloat() < 0.4f -> BugType.FAST
            else -> BugType.NORMAL
        }
        bugs.add(Bug.create(nextBugId++, type))
    }


    override fun onTouchEvent(event: MotionEvent): Boolean {
        if (!isGameRunning) return false

        if (event.action == MotionEvent.ACTION_DOWN) {
            val touchX = event.x / width
            val touchY = event.y / height

            var hit = false

            for (i in bugs.indices.reversed()) {
                val bug = bugs[i]
                if (isHit(bug, touchX, touchY)) {
                    score += bug.points
                    hits++
                    bugs.removeAt(i)
                    hit = true
                    break
                }
            }

            if (!hit) {
                misses++
                score = (score - 5).coerceAtLeast(0)  // Штраф 5 очков, но не ниже 0
            }
        }
        return true
    }

    //ПРОВЕРКА ПОПАДАНИЯ
    private fun isHit(bug: Bug, touchX: Float, touchY: Float): Boolean {
        val bugCenterX = bug.x + bug.size / 2
        val bugCenterY = bug.y + bug.size / 2
        val distance = Math.sqrt(
            Math.pow((touchX - bugCenterX).toDouble(), 2.0) +
                    Math.pow((touchY - bugCenterY).toDouble(), 2.0)
        )
        return distance < bug.size / 2
    }


    private fun endGame() {
        isGameRunning = false
        onGameEnd?.invoke(score, hits, misses)
    }


    override fun onDraw(canvas: Canvas) {
        super.onDraw(canvas)


        canvas.drawColor(Color.parseColor("#2E7D32"))  // Тёмно-зелёный (трава)

        if (!isGameRunning && bugs.isEmpty()) {

            textPaint.textAlign = Paint.Align.CENTER
            textPaint.textSize = 80f
            canvas.drawText("Жми 'Начать игру'", width / 2f, height / 2f, textPaint)
            return
        }

        for (bug in bugs) {
            drawBug(canvas, bug)
        }


        scorePaint.textAlign = Paint.Align.LEFT
        canvas.drawText("Очки: $score", 20f, 80f, scorePaint)


        canvas.drawText("⏱ ${"%.1f".format(timeLeft)}", width / 2f, 80f, timerPaint)
    }


    private fun drawBug(canvas: Canvas, bug: Bug) {

        val pixelX = bug.x * width
        val pixelY = bug.y * height
        val pixelSize = bug.size * width


        val emoji = when (bug.type) {
            BugType.NORMAL -> "🪲"
            BugType.FAST -> "🐜"
            BugType.RARE -> "🦋"
        }

        textPaint.textSize = pixelSize * 1.5f
        textPaint.textAlign = Paint.Align.LEFT
        canvas.drawText(emoji, pixelX, pixelY + pixelSize, textPaint)

        // Рисуем очки над жуком
        scorePaint.textSize = pixelSize * 0.4f
        scorePaint.textAlign = Paint.Align.CENTER
        canvas.drawText(
            "+${bug.points}",
            pixelX + pixelSize / 2,
            pixelY,
            scorePaint
        )
    }
}