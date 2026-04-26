package com.example.simplecalculator.presentation

import android.content.Intent
import android.os.Bundle
import android.os.Handler
import android.os.Looper
import androidx.appcompat.app.AppCompatActivity

class SplashActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // После splash идём на LaunchActivity, которая проверяет PIN
        Handler(Looper.getMainLooper()).postDelayed({
            startActivity(Intent(this, LaunchActivity::class.java))
            finish()
        }, 1500)
    }
}
