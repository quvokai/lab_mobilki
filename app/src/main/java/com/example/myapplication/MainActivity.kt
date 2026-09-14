package com.example.myapplication

import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

// Структура данных игрока
data class Player(
    val name: String,
    val gender: String,
    val course: String,
    val difficulty: Int,
    val birthdate: String,
    val zodiacSign: String
)

class MainActivity : AppCompatActivity() {

    private lateinit var etName: EditText
    private lateinit var rgGender: RadioGroup
    private lateinit var spinnerCourse: Spinner
    private lateinit var sbDifficulty: SeekBar
    private lateinit var cvBirthdate: CalendarView
    private lateinit var btnRegister: Button
    private lateinit var tvResult: TextView
    private lateinit var ivZodiac: ImageView

    private var selectedYear = 2000
    private var selectedMonth = 1
    private var selectedDay = 1

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        etName = findViewById(R.id.etName)
        rgGender = findViewById(R.id.rgGender)
        spinnerCourse = findViewById(R.id.spinnerCourse)
        sbDifficulty = findViewById(R.id.sbDifficulty)
        cvBirthdate = findViewById(R.id.cvBirthdate)
        btnRegister = findViewById(R.id.btnRegister)
        tvResult = findViewById(R.id.tvResult)
        ivZodiac = findViewById(R.id.ivZodiac)

        // Настраиваем Spinner
        val coursesArray = resources.getStringArray(R.array.courses_array)
        val adapter = ArrayAdapter(this, android.R.layout.simple_spinner_dropdown_item, coursesArray)
        spinnerCourse.adapter = adapter

        // Слушаем изменение даты
        cvBirthdate.setOnDateChangeListener { view, year, month, dayOfMonth ->
            selectedYear = year
            selectedMonth = month + 1
            selectedDay = dayOfMonth
        }

        // Кнопка регистрации
        btnRegister.setOnClickListener {
            registerPlayer()
        }
    }

    private fun registerPlayer() {
        val name = etName.text.toString().trim()
        if (name.isEmpty()) {
            etName.error = "Введите ФИО"
            return
        }

        val genderId = rgGender.checkedRadioButtonId
        val gender = if (genderId == R.id.rbMale) "Мужской" else if (genderId == R.id.rbFemale) "Женский" else "Не выбран"

        val course = spinnerCourse.selectedItem.toString()
        val difficulty = sbDifficulty.progress
        val birthdate = "$selectedDay.${if(selectedMonth < 10) "0$selectedMonth" else selectedMonth}.$selectedYear"

        val zodiac = getZodiacSign(selectedDay, selectedMonth)

        val player = Player(name, gender, course, difficulty, birthdate, zodiac)

        val resultText = """
            ФИО: ${player.name}
            Пол: ${player.gender}
            Курс: ${player.course}
            Сложность: ${player.difficulty}
            Дата рождения: ${player.birthdate}
            Знак зодиака: ${player.zodiacSign}
        """.trimIndent()

        tvResult.text = resultText

        // Показываем картинку
        val imageResource = resources.getIdentifier(player.zodiacSign.lowercase(), "drawable", packageName)
        if (imageResource != 0) {
            ivZodiac.setImageResource(imageResource)
        } else {
            ivZodiac.setImageResource(android.R.drawable.ic_menu_report_image)
            Toast.makeText(this, "Картинка не найдена!", Toast.LENGTH_LONG).show()
        }
    }

    private fun getZodiacSign(day: Int, month: Int): String {
        return when {
            (month == 3 && day >= 21) || (month == 4 && day <= 19) -> "aries"
            (month == 4 && day >= 20) || (month == 5 && day <= 20) -> "taurus"
            (month == 5 && day >= 21) || (month == 6 && day <= 20) -> "twins"
            (month == 6 && day >= 21) || (month == 7 && day <= 22) -> "rak"
            (month == 7 && day >= 23) || (month == 8 && day <= 22) -> "lev"
            (month == 8 && day >= 23) || (month == 9 && day <= 22) -> "deva"
            (month == 9 && day >= 23) || (month == 10 && day <= 22) -> "ribi"
            (month == 10 && day >= 23) || (month == 11 && day <= 21) -> "scorp"
            (month == 11 && day >= 22) || (month == 12 && day <= 21) -> "strelec"
            (month == 12 && day >= 22) || (month == 1 && day <= 19) -> "kozerog"
            (month == 1 && day >= 20) || (month == 2 && day <= 18) -> "vodolei"
            (month == 2 && day >= 19) || (month == 3 && day <= 20) -> "vesi"
            else -> "unknown"
        }
    }
}