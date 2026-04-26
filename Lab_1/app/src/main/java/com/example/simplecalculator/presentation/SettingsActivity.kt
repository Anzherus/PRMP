package com.example.simplecalculator.presentation

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.RadioGroup
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import com.example.simplecalculator.R
import com.example.simplecalculator.data.SecurePrefsManager

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        val prefs = getSharedPreferences("calculator_prefs", MODE_PRIVATE)
        if (prefs.getString("theme", "light") == "dark") {
            setTheme(R.style.Theme_SimpleCalculator_Dark)
        }

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_settings)

        val securePrefs = SecurePrefsManager(this)
        val radioGroup = findViewById<RadioGroup>(R.id.radioGroupTheme)
        val btnSave = findViewById<Button>(R.id.btnSaveTheme)
        val btnChangePin = findViewById<Button>(R.id.btnChangePin)
        val tvUserId = findViewById<TextView>(R.id.tvUserId)

        if (prefs.getString("theme", "light") == "dark") {
            radioGroup.check(R.id.radioDark)
        } else {
            radioGroup.check(R.id.radioLight)
        }

        tvUserId.text = "ID: ${securePrefs.getUserId().take(8)}..."

        btnSave.setOnClickListener {
            val theme = if (radioGroup.checkedRadioButtonId == R.id.radioDark) "dark" else "light"
            prefs.edit { putString("theme", theme) }
            Toast.makeText(this, "Тема сохранена", Toast.LENGTH_SHORT).show()
            finish()
        }

        btnChangePin.setOnClickListener {
            securePrefs.resetPin()
            startActivity(Intent(this, PinSetupActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            })
            finish()
        }
    }
}
