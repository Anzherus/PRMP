package com.example.simplecalculator.presentation

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Intent
import android.os.Build
import android.os.Bundle
import android.os.VibrationEffect
import android.os.Vibrator
import android.view.HapticFeedbackConstants
import android.widget.Button
import android.widget.ImageButton
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import com.example.simplecalculator.R
import com.example.simplecalculator.domain.Calculator
import com.example.simplecalculator.domain.Operation

class MainActivity : AppCompatActivity() {

    private lateinit var tvExpression: TextView
    private lateinit var tvResult: TextView
    private val calculator = Calculator()

    override fun onCreate(savedInstanceState: Bundle?) {
        val prefs = getSharedPreferences("calculator_prefs", MODE_PRIVATE)
        if (prefs.getString("theme", "light") == "dark") {
            setTheme(R.style.Theme_SimpleCalculator_Dark)
        }

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        tvExpression = findViewById(R.id.tvExpression)
        tvResult = findViewById(R.id.tvResult)

        setupClickListeners()
        setupCopyOnLongClick()

        findViewById<ImageButton?>(R.id.btnThemeToggle)?.setOnClickListener {
            val current = prefs.getString("theme", "light")
            val next = if (current == "light") "dark" else "light"
            prefs.edit { putString("theme", next) }
            recreate()
        }

        findViewById<ImageButton?>(R.id.btnHistory)?.setOnClickListener {
            startActivity(Intent(this, HistoryActivity::class.java))
        }
    }

    private fun setupClickListeners() {
        findViewById<Button>(R.id.btn0).setOnClickListener { onDigitClick("0") }
        findViewById<Button>(R.id.btn1).setOnClickListener { onDigitClick("1") }
        findViewById<Button>(R.id.btn2).setOnClickListener { onDigitClick("2") }
        findViewById<Button>(R.id.btn3).setOnClickListener { onDigitClick("3") }
        findViewById<Button>(R.id.btn4).setOnClickListener { onDigitClick("4") }
        findViewById<Button>(R.id.btn5).setOnClickListener { onDigitClick("5") }
        findViewById<Button>(R.id.btn6).setOnClickListener { onDigitClick("6") }
        findViewById<Button>(R.id.btn7).setOnClickListener { onDigitClick("7") }
        findViewById<Button>(R.id.btn8).setOnClickListener { onDigitClick("8") }
        findViewById<Button>(R.id.btn9).setOnClickListener { onDigitClick("9") }
        findViewById<Button>(R.id.btnDot).setOnClickListener { onDigitClick(".") }

        findViewById<Button>(R.id.btnPlus).setOnClickListener { onOperationClick(Operation.ADD) }
        findViewById<Button>(R.id.btnMinus).setOnClickListener { onOperationClick(Operation.SUBTRACT) }
        findViewById<Button>(R.id.btnMultiply).setOnClickListener { onOperationClick(Operation.MULTIPLY) }
        findViewById<Button>(R.id.btnDivide).setOnClickListener { onOperationClick(Operation.DIVIDE) }

        findViewById<Button>(R.id.btnEquals).setOnClickListener { onEqualsClick() }
        findViewById<Button>(R.id.btnClear).setOnClickListener { onClearClick() }
        findViewById<Button>(R.id.btnDelete).setOnClickListener { onDeleteClick() }
    }

    private fun setupCopyOnLongClick() {
        tvResult.setOnLongClickListener {
            val text = tvResult.text.toString()
            copyToClipboard("Calculator Result", text)
            Toast.makeText(this, "Скопировано: $text", Toast.LENGTH_SHORT).show()
            tvResult.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
            true
        }
        tvExpression.setOnLongClickListener {
            val text = tvExpression.text.toString()
            if (text.isNotEmpty()) {
                copyToClipboard("Calculator Expression", text)
                Toast.makeText(this, "Выражение скопировано", Toast.LENGTH_SHORT).show()
                tvExpression.performHapticFeedback(HapticFeedbackConstants.LONG_PRESS)
            }
            true
        }
    }

    private fun copyToClipboard(label: String, text: String) {
        val clipboard = getSystemService(CLIPBOARD_SERVICE) as ClipboardManager
        clipboard.setPrimaryClip(ClipData.newPlainText(label, text))
    }

    private fun vibrateStrong() {
        val vibrator = getSystemService(VIBRATOR_SERVICE) as Vibrator
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            vibrator.vibrate(VibrationEffect.createOneShot(50, VibrationEffect.DEFAULT_AMPLITUDE))
        } else {
            @Suppress("DEPRECATION")
            vibrator.vibrate(50)
        }
    }

    private fun onDigitClick(digit: String) {
        tvResult.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        tvResult.text = calculator.appendDigit(digit)
        updateExpression()
    }

    private fun onOperationClick(operation: Operation) {
        tvResult.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        tvResult.text = calculator.setOperation(operation)
        updateExpression()
    }

    private fun onEqualsClick() {
        tvResult.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        vibrateStrong()
        val fullExpression = calculator.getFullExpression()
        val result = calculator.calculate()
        tvResult.text = result
        updateExpression()
        if (fullExpression.isNotEmpty() && result != "Error") {
            HistoryActivity.saveToHistory(this, fullExpression, result)
        }
    }

    private fun onClearClick() {
        tvResult.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        tvResult.text = calculator.clear()
        tvExpression.text = ""
    }

    private fun onDeleteClick() {
        tvResult.performHapticFeedback(HapticFeedbackConstants.KEYBOARD_TAP)
        tvResult.text = calculator.delete()
        updateExpression()
    }

    private fun updateExpression() {
        tvExpression.text = calculator.getExpression()
    }

    override fun onSaveInstanceState(outState: Bundle) {
        super.onSaveInstanceState(outState)
        outState.putString("currentNumber", tvResult.text.toString())
        outState.putString("expression", tvExpression.text.toString())
    }

    override fun onRestoreInstanceState(savedInstanceState: Bundle) {
        super.onRestoreInstanceState(savedInstanceState)
        tvResult.text = savedInstanceState.getString("currentNumber", "0")
        tvExpression.text = savedInstanceState.getString("expression", "")
    }
}
