package com.example.myapplication

import kotlin.random.Random

// Типы жуков
enum class BugType {
    NORMAL,   // Обычный
    FAST,     // Быстрый
    RARE,      // Редкий
    BONUS
}

// Игровая сущность "Жук"
data class Bug(
    val id: Int,                          // Уникальный ID
    var x: Float,                         // Позиция X (в логических координатах 0.0 - 1.0)
    var y: Float,                         // Позиция Y (в логических координатах 0.0 - 1.0)
    var speedX: Float,                    // Скорость по X
    var speedY: Float,                    // Скорость по Y
    var size: Float,                      // Размер (в логических единицах 0.0 - 1.0)
    val type: BugType,                    // Тип жука
    val points: Int                       // Стоимость в очках
) {
    companion object {
        // Фабрика для создания жуков разных типов
        fun create(id: Int, type: BugType): Bug {
            val x = Random.nextFloat()
            val y = Random.nextFloat()

            return when (type) {
                BugType.NORMAL -> Bug(
                    id = id,
                    x = x, y = y,
                    speedX = (Random.nextFloat() * 0.002f - 0.001f),
                    speedY = (Random.nextFloat() * 0.002f - 0.001f),
                    size = 0.08f,
                    type = type,
                    points = 10
                )
                BugType.FAST -> Bug(
                    id = id,
                    x = x, y = y,
                    speedX = (Random.nextFloat() * 0.004f - 0.002f),
                    speedY = (Random.nextFloat() * 0.004f - 0.002f),
                    size = 0.06f,
                    type = type,
                    points = 25
                )
                BugType.RARE -> Bug(
                    id = id,
                    x = x, y = y,
                    speedX = (Random.nextFloat() * 0.0015f - 0.00075f),
                    speedY = (Random.nextFloat() * 0.0015f - 0.00075f),
                    size = 0.12f,
                    type = type,
                    points = 50
                )
                BugType.BONUS -> Bug(
                    id = id,
                    x = 0.5f, y = 0.5f, // Появляется в центре
                    speedX = 0f, speedY = 0f, // Бонус не двигается сам
                    size = 0.15f, // Крупный
                    type = type,
                    points = 0 // Очки не даем, он дает эффект
                )
            }
        }
    }
}