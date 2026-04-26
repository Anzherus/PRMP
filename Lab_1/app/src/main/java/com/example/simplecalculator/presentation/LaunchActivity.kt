package com.example.simplecalculator.presentation

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.simplecalculator.data.SecurePrefsManager

class LaunchActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        val securePrefs = SecurePrefsManager(this)

        // Пробуем восстановить PIN из Firebase, потом решаем куда идти
        securePrefs.loadPinFromFirebase { restored ->
            if (restored) {
                Toast.makeText(this, "PIN восстановлен из облака", Toast.LENGTH_SHORT).show()
            }
            Handler(Looper.getMainLooper()).postDelayed({
                val intent = if (securePrefs.isPinSet()) {
                    Intent(this, LoginActivity::class.java)
                } else {
                    Intent(this, PinSetupActivity::class.java)
                }
                intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
                startActivity(intent)
                finish()
            }, 600)
        }
    }
}
