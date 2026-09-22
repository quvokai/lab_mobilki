package com.example.myapplication

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment

class SettingsFragment : Fragment() {

    private lateinit var sbSpeed: SeekBar
    private lateinit var sbMaxBugs: SeekBar
    private lateinit var sbBonusInterval: SeekBar
    private lateinit var sbRoundDuration: SeekBar
    private lateinit var tvSpeedValue: TextView
    private lateinit var tvMaxBugsValue: TextView
    private lateinit var tvBonusIntervalValue: TextView
    private lateinit var tvRoundDurationValue: TextView
    private lateinit var btnSave: Button
    private lateinit var tvResult: TextView

    override fun onCreateView(
        inflater: LayoutInflater, container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        return inflater.inflate(R.layout.fragment_settings, container, false)
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        sbSpeed = view.findViewById(R.id.sbSpeed)
        sbMaxBugs = view.findViewById(R.id.sbMaxBugs)
        sbBonusInterval = view.findViewById(R.id.sbBonusInterval)
        sbRoundDuration = view.findViewById(R.id.sbRoundDuration)
        tvSpeedValue = view.findViewById(R.id.tvSpeedValue)
        tvMaxBugsValue = view.findViewById(R.id.tvMaxBugsValue)
        tvBonusIntervalValue = view.findViewById(R.id.tvBonusIntervalValue)
        tvRoundDurationValue = view.findViewById(R.id.tvRoundDurationValue)
        btnSave = view.findViewById(R.id.btnSaveSettings)
        tvResult = view.findViewById(R.id.tvSettingsResult)

        // Обновляем значения при движении ползунков
        sbSpeed.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                tvSpeedValue.text = progress.toString()
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        sbMaxBugs.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                tvMaxBugsValue.text = progress.toString()
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        sbBonusInterval.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                tvBonusIntervalValue.text = progress.toString()
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        sbRoundDuration.setOnSeekBarChangeListener(object : SeekBar.OnSeekBarChangeListener {
            override fun onProgressChanged(seekBar: SeekBar?, progress: Int, fromUser: Boolean) {
                tvRoundDurationValue.text = progress.toString()
            }
            override fun onStartTrackingTouch(seekBar: SeekBar?) {}
            override fun onStopTrackingTouch(seekBar: SeekBar?) {}
        })

        // Кнопка сохранения
        btnSave.setOnClickListener {
            val resultText = """
                Скорость игры: ${sbSpeed.progress}
                Макс. тараканов: ${sbMaxBugs.progress}
                Интервал бонусов: ${sbBonusInterval.progress} сек
                Длительность раунда: ${sbRoundDuration.progress} сек
            """.trimIndent()
            tvResult.text = resultText
            Toast.makeText(requireContext(), "Настройки сохранены!", Toast.LENGTH_SHORT).show()
        }
    }
}