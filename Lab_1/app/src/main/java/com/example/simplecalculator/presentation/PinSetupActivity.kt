package com.example.simplecalculator.presentation

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.simplecalculator.R
import com.example.simplecalculator.data.SecurePrefsManager

class PinSetupActivity : AppCompatActivity() {

    private lateinit var tvTitle: TextView
    private lateinit var tvPinDisplay: TextView
    private lateinit var securePrefs: SecurePrefsManager

    private var firstPin = ""
    private var currentPin = ""
    private var isConfirmMode = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_pin_setup)

        securePrefs = SecurePrefsManager(this)
        tvTitle = findViewById(R.id.tvPinTitle)
        tvPinDisplay = findViewById(R.id.tvPinDisplay)

        tvTitle.text = "Придумайте PIN-код"

        listOf("0","1","2","3","4","5","6","7","8","9").forEach { d ->
            val id = resources.getIdentifier("btnPin$d", "id", packageName)
            findViewById<Button>(id).setOnClickListener { addDigit(d) }
        }
        findViewById<Button>(R.id.btnPinDelete).setOnClickListener { deleteDigit() }
        findViewById<Button>(R.id.btnPinCancel).setOnClickListener { finish() }
    }

    private fun addDigit(digit: String) {
        if (currentPin.length >= 4) return
        currentPin += digit
        updateDisplay()

        if (currentPin.length == 4) {
            if (!isConfirmMode) {
                firstPin = currentPin
                currentPin = ""
                isConfirmMode = true
                tvTitle.text = "Подтвердите PIN-код"
                updateDisplay()
            } else {
                if (firstPin == currentPin) {
                    securePrefs.savePin(firstPin)
                    Toast.makeText(this, "PIN-код установлен", Toast.LENGTH_SHORT).show()
                    startActivity(Intent(this, MainActivity::class.java).apply {
                        flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                    })
                    finish()
                } else {
                    Toast.makeText(this, "PIN-коды не совпадают, попробуйте снова", Toast.LENGTH_SHORT).show()
                    firstPin = ""
                    currentPin = ""
                    isConfirmMode = false
                    tvTitle.text = "Придумайте PIN-код"
                    updateDisplay()
                }
            }
        }
    }

    private fun deleteDigit() {
        if (currentPin.isNotEmpty()) {
            currentPin = currentPin.dropLast(1)
            updateDisplay()
        }
    }

    private fun updateDisplay() {
        tvPinDisplay.text = "●".repeat(currentPin.length) + "○".repeat(4 - currentPin.length)
    }
}
