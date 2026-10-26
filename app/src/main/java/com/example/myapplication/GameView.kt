package com.example.myapplication

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.Typeface
import android.hardware.Sensor
import android.hardware.SensorEvent
import android.hardware.SensorEventListener
import android.hardware.SensorManager
import android.media.AudioAttributes
import android.media.SoundPool
import android.util.AttributeSet
import android.view.MotionEvent
import android.view.View
import kotlin.random.Random

class GameView @JvmOverloads constructor(
    context: Context,
    attrs: AttributeSet? = null,
    defStyleAttr: Int = 0
) : View(context, attrs, defStyleAttr), SensorEventListener {

    private var bugs = mutableListOf<Bug>()
    private var score = 0
    private var hits = 0
    private var misses = 0
    private var timeLeft = 30f
    private var isGameRunning = false

    private var nextBugId = 0
    private var spawnTimer = 0f
    private val SPAWN_INTERVAL = 0.8f

    // --- НОВОЕ: Бонус и Наклон ---
    private var bonusTimer = 0f
    private var tiltModeActive = false
    private var gravityX = 0f
    private var gravityY = 0f

    private val roundDuration = 30f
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

    // --- НОВОЕ: Звук и Датчики ---
    private var sensorManager: SensorManager? = null
    private var accelerometer: Sensor? = null
    private var soundPool: SoundPool? = null
    private var screamSoundId: Int = 0

    var onGameEnd: ((Int, Int, Int) -> Unit)? = null

    // Инициализация звука и датчиков при создании View
    init {
        sensorManager = context.getSystemService(Context.SENSOR_SERVICE) as SensorManager
        accelerometer = sensorManager?.getDefaultSensor(Sensor.TYPE_ACCELEROMETER)

        val audioAttributes = AudioAttributes.Builder()
            .setUsage(AudioAttributes.USAGE_GAME)
            .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
            .build()

        soundPool = SoundPool.Builder()
            .setMaxStreams(3)
            .setAudioAttributes(audioAttributes)
            .build()

        // Загружаем звук из папки res/raw (имя файла без расширения)
        screamSoundId = soundPool?.load(context, R.raw.bug_scream, 1) ?: 0
    }

    // Регистрация слушателя датчика, когда View появляется на экране
    override fun onAttachedToWindow() {
        super.onAttachedToWindow()
        sensorManager?.registerListener(this, accelerometer, SensorManager.SENSOR_DELAY_GAME)
    }

    // Отписка, когда View исчезает (экономим батарею)
    override fun onDetachedFromWindow() {
        super.onDetachedFromWindow()
        sensorManager?.unregisterListener(this)
        soundPool?.release()
    }

    // --- Обработка данных с акселерометра ---
    override fun onSensorChanged(event: SensorEvent?) {
        if (event != null && event.sensor.type == Sensor.TYPE_ACCELEROMETER) {
            // event.values[0] - наклон влево/вправо (X)
            // event.values[1] - наклон вверх/вниз (Y)
            gravityX = event.values[0]
            gravityY = event.values[1]
        }
    }

    override fun onAccuracyChanged(sensor: Sensor?, accuracy: Int) {}

    fun startGame() {
        bugs.clear()
        score = 0
        hits = 0
        misses = 0
        timeLeft = roundDuration
        nextBugId = 0
        spawnTimer = 0f
        bonusTimer = 0f
        tiltModeActive = false
        isGameRunning = true
        invalidate()
        gameLoop()
    }

    private fun gameLoop() {
        if (!isGameRunning) return

        updateBugs()

        spawnTimer += 1f / 60f
        if (spawnTimer >= SPAWN_INTERVAL && bugs.count { it.type != BugType.BONUS } < maxBugs) {
            spawnBug()
            spawnTimer = 0f
        }

        // --- НОВОЕ: Таймер бонуса ---
        if (!tiltModeActive) {
            bonusTimer += 1f / 60f
            if (bonusTimer >= 15f && bugs.none { it.type == BugType.BONUS }) {
                spawnBonus()
                bonusTimer = 0f
            }
        }

        timeLeft -= 1f / 60f
        if (timeLeft <= 0f) {
            endGame()
            return
        }

        invalidate()
        postDelayed({ gameLoop() }, 16)
    }

    private fun spawnBonus() {
        bugs.add(Bug.create(nextBugId++, BugType.BONUS))
    }

    private fun updateBugs() {
        for (bug in bugs) {
            if (bug.type == BugType.BONUS) continue // Бонус не двигается сам по себе

            // Применяем гравитацию только в режиме наклона
            if (tiltModeActive) {
                bug.speedX += gravityX * 0.0008f
                bug.speedY += gravityY * 0.0008f
            } else {
                // В обычном режиме жуки просто летят по инерции
                bug.x += bug.speedX * gameSpeed
                bug.y += bug.speedY * gameSpeed
            }

            // === ОБРАБОТКА СТОЛКНОВЕНИЙ СО СТЕНАМИ ===
            if (tiltModeActive) {
                // В режиме наклона: гасим скорость при ударе о стену (трение/прилипание)
                if (bug.x <= 0 || bug.x >= 1 - bug.size) {
                    bug.speedX = 0f
                }
                if (bug.y <= 0 || bug.y >= 1 - bug.size) {
                    bug.speedY = 0f
                }
            } else {
                // В обычном режиме: классический отскок
                if (bug.x <= 0 || bug.x >= 1 - bug.size) bug.speedX *= -1
                if (bug.y <= 0 || bug.y >= 1 - bug.size) bug.speedY *= -1
            }

            // Жесткое ограничение координат, чтобы не улетели за экран при резком встряхивании
            bug.x = bug.x.coerceIn(0f, 1f - bug.size)
            bug.y = bug.y.coerceIn(0f, 1f - bug.size)

            // Ограничение максимальной скорости (защита от читерства тряской)
            bug.speedX = bug.speedX.coerceIn(-0.02f, 0.02f)
            bug.speedY = bug.speedY.coerceIn(-0.02f, 0.02f)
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
                    if (bug.type == BugType.BONUS) {
                        // --- НОВОЕ: Активация режима наклона ---
                        tiltModeActive = true
                        bugs.removeAt(i)
                        // Воспроизводим звук (громкость 100%, скорость 1.0)
                        soundPool?.play(screamSoundId, 1f, 1f, 1, 0, 1f)
                    } else {
                        score += bug.points
                        hits++
                        bugs.removeAt(i)
                    }
                    hit = true
                    break
                }
            }

            if (!hit) {
                misses++
                score = (score - 5).coerceAtLeast(0)
            }
        }
        return true
    }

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
        canvas.drawColor(Color.parseColor("#2E7D32"))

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

        // --- НОВОЕ: Индикатор режима наклона ---
        if (tiltModeActive) {
            textPaint.textSize = 40f
            textPaint.color = Color.RED
            canvas.drawText("📱 РЕЖИМ НАКЛОНА!", width / 2f, 140f, textPaint)
            textPaint.color = Color.WHITE // Возвращаем цвет
        } else {
            canvas.drawText("⏱ ${"%.1f".format(timeLeft)}", width / 2f, 80f, timerPaint)
        }
    }

    private fun drawBug(canvas: Canvas, bug: Bug) {
        val pixelX = bug.x * width
        val pixelY = bug.y * height
        val pixelSize = bug.size * width

        val emoji = when (bug.type) {
            BugType.NORMAL -> "🪲"
            BugType.FAST -> "🐜"
            BugType.RARE -> "🦋"
            BugType.BONUS -> "🎁" // Иконка бонуса
        }

        textPaint.textSize = pixelSize * 1.5f
        textPaint.textAlign = Paint.Align.LEFT
        canvas.drawText(emoji, pixelX, pixelY + pixelSize, textPaint)

        if (bug.type != BugType.BONUS) {
            scorePaint.textSize = pixelSize * 0.4f
            scorePaint.textAlign = Paint.Align.CENTER
            canvas.drawText("+${bug.points}", pixelX + pixelSize / 2, pixelY, scorePaint)
        }
    }
}