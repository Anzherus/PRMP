package com.example.simplecalculator.presentation

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricManager.Authenticators.DEVICE_CREDENTIAL
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import com.example.simplecalculator.R
import com.example.simplecalculator.data.SecurePrefsManager

class LoginActivity : AppCompatActivity() {

    private lateinit var tvPinDisplay: TextView
    private lateinit var securePrefs: SecurePrefsManager
    private var currentPin = ""
    private var failedAttempts = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        securePrefs = SecurePrefsManager(this)
        tvPinDisplay = findViewById(R.id.tvPinDisplay)
        updateDisplay()

        listOf("0","1","2","3","4","5","6","7","8","9").forEach { d ->
            val id = resources.getIdentifier("btnPin$d", "id", packageName)
            findViewById<Button>(id).setOnClickListener { addDigit(d) }
        }
        findViewById<Button>(R.id.btnPinDelete).setOnClickListener { deleteDigit() }
        findViewById<Button>(R.id.btnForgotPin).setOnClickListener { showForgotPinDialog() }
        findViewById<Button>(R.id.btnBiometric).setOnClickListener { showBiometricPrompt() }

        // Автоматически предлагаем биометрию при открытии, если доступна
        if (isBiometricAvailable()) {
            showBiometricPrompt()
        } else {
            findViewById<Button>(R.id.btnBiometric).isEnabled = false
        }
    }

    private fun isBiometricAvailable(): Boolean {
        val biometricManager = BiometricManager.from(this)
        return biometricManager.canAuthenticate(BIOMETRIC_STRONG or DEVICE_CREDENTIAL) ==
                BiometricManager.BIOMETRIC_SUCCESS
    }

    private fun showBiometricPrompt() {
        val executor = ContextCompat.getMainExecutor(this)

        val callback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                goToMain()
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                // Пользователь отменил — просто остаёмся на PIN экране
                if (errorCode != BiometricPrompt.ERROR_USER_CANCELED &&
                    errorCode != BiometricPrompt.ERROR_NEGATIVE_BUTTON) {
                    Toast.makeText(this@LoginActivity, "Ошибка: $errString", Toast.LENGTH_SHORT).show()
                }
            }

            override fun onAuthenticationFailed() {
                Toast.makeText(this@LoginActivity, "Не распознано, попробуйте PIN", Toast.LENGTH_SHORT).show()
            }
        }

        val prompt = BiometricPrompt(this, executor, callback)
        val info = BiometricPrompt.PromptInfo.Builder()
            .setTitle("Вход в калькулятор")
            .setSubtitle("Используйте биометрию для входа")
            .setNegativeButtonText("Использовать PIN")
            .build()

        prompt.authenticate(info)
    }

    private fun addDigit(digit: String) {
        if (currentPin.length >= 4) return
        currentPin += digit
        updateDisplay()

        if (currentPin.length == 4) {
            if (securePrefs.checkPin(currentPin)) {
                goToMain()
            } else {
                failedAttempts++
                Toast.makeText(this, "Неверный PIN ($failedAttempts попытка)", Toast.LENGTH_SHORT).show()
                currentPin = ""
                updateDisplay()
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

    private fun goToMain() {
        startActivity(Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        })
        finish()
    }

    private fun showForgotPinDialog() {
        AlertDialog.Builder(this)
            .setTitle("Сброс PIN-кода")
            .setMessage("Сбросить PIN-код? Потребуется установить новый.")
            .setPositiveButton("Сбросить") { _, _ ->
                securePrefs.resetPin()
                startActivity(Intent(this, PinSetupActivity::class.java).apply {
                    flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                })
                finish()
            }
            .setNegativeButton("Отмена", null)
            .show()
    }
}
