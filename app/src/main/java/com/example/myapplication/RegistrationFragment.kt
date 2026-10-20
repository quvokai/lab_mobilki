package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import java.util.Calendar
import android.content.Intent

class RegistrationFragment : Fragment() {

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

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_registration, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        etName = view.findViewById(R.id.etName)
        rgGender = view.findViewById(R.id.rgGender)
        spinnerCourse = view.findViewById(R.id.spinnerCourse)
        sbDifficulty = view.findViewById(R.id.sbDifficulty)
        cvBirthdate = view.findViewById(R.id.cvBirthdate)
        btnRegister = view.findViewById(R.id.btnRegister)
        tvResult = view.findViewById(R.id.tvResult)
        ivZodiac = view.findViewById(R.id.ivZodiac)

        // Текущая дата по умолчанию
        val calendar = Calendar.getInstance()
        selectedYear = calendar.get(Calendar.YEAR)
        selectedMonth = calendar.get(Calendar.MONTH) + 1
        selectedDay = calendar.get(Calendar.DAY_OF_MONTH)

        // Spinner
        val coursesArray = resources.getStringArray(R.array.courses_array)
        val adapter = ArrayAdapter(requireContext(), android.R.layout.simple_spinner_dropdown_item, coursesArray)
        spinnerCourse.adapter = adapter

        // Календарь
        cvBirthdate.setOnDateChangeListener { _, year, month, dayOfMonth ->
            selectedYear = year
            selectedMonth = month + 1
            selectedDay = dayOfMonth
        }

        // Кнопка
        btnRegister.setOnClickListener {
            registerPlayer()
        }
        // Кнопка "Начать игру"
        val btnStartGame = view.findViewById<Button>(R.id.btnStartGame)
        btnStartGame.setOnClickListener {
            val name = etName.text.toString().trim().ifEmpty { "Аноним" } // Берём имя из формы
            val difficulty = sbDifficulty.progress // Берём сложность из ползунка

            val intent = Intent(requireContext(), GameActivity::class.java).apply {
                putExtra("PLAYER_NAME", name)
                putExtra("DIFFICULTY", difficulty)
            }
            startActivity(intent)
        }
    }

    private fun registerPlayer() {
        val name = etName.text.toString().trim()
        if (name.isEmpty()) {
            etName.error = "Введите ФИО"
            return
        }

        val genderId = rgGender.checkedRadioButtonId
        val gender = if (genderId == R.id.rbMale) "Мужской"
        else if (genderId == R.id.rbFemale) "Женский"
        else "Не выбран"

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

        val imageResource = resources.getIdentifier(player.zodiacSign.lowercase(), "drawable", requireContext().packageName)
        if (imageResource != 0) {
            ivZodiac.setImageResource(imageResource)
        } else {
            ivZodiac.setImageResource(android.R.drawable.ic_menu_report_image)
            Toast.makeText(requireContext(), "Картинка не найдена!", Toast.LENGTH_LONG).show()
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