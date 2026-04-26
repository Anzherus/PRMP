package com.example.simplecalculator.presentation

import android.content.Context
import android.graphics.Color
import android.os.Bundle
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.Button
import android.widget.ImageButton
import android.widget.ListView
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.edit
import com.example.simplecalculator.R

class HistoryActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        val prefs = getSharedPreferences("calculator_prefs", MODE_PRIVATE)
        if (prefs.getString("theme", "light") == "dark") {
            setTheme(R.style.Theme_SimpleCalculator_Dark)
        }

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_history)

        val isDark = prefs.getString("theme", "light") == "dark"
        val textColor = if (isDark) Color.WHITE else Color.BLACK

        val listView = findViewById<ListView>(R.id.listHistory)
        val tvEmpty = findViewById<TextView>(R.id.tvEmpty)
        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        val btnClear = findViewById<Button>(R.id.btnClearHistory)

        fun loadHistory() {
            val history = loadHistoryList(this)
            if (history.isEmpty()) {
                listView.visibility = View.GONE
                tvEmpty.visibility = View.VISIBLE
            } else {
                listView.visibility = View.VISIBLE
                tvEmpty.visibility = View.GONE
                val adapter = object : ArrayAdapter<String>(
                    this, android.R.layout.simple_list_item_1, history.reversed()
                ) {
                    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                        val view = super.getView(position, convertView, parent)
                        (view as TextView).setTextColor(textColor)
                        view.textSize = 16f
                        view.setPadding(16, 20, 16, 20)
                        return view
                    }
                }
                listView.adapter = adapter
            }
        }

        loadHistory()
        btnBack.setOnClickListener { finish() }
        btnClear.setOnClickListener {
            prefs.edit { remove("history_list") }
            loadHistory()
        }
    }

    companion object {
        private const val SEPARATOR = "|||"

        private fun loadHistoryList(context: Context): List<String> {
            val prefs = context.getSharedPreferences("calculator_prefs", Context.MODE_PRIVATE)
            val raw = prefs.getString("history_list", "") ?: ""
            return if (raw.isEmpty()) emptyList() else raw.split(SEPARATOR)
        }

        fun saveToHistory(context: Context, expression: String, result: String) {
            val prefs = context.getSharedPreferences("calculator_prefs", Context.MODE_PRIVATE)
            val history = loadHistoryList(context).toMutableList()
            history.add("$expression = $result")
            val trimmed = if (history.size > 50) history.takeLast(50) else history
            prefs.edit { putString("history_list", trimmed.joinToString(SEPARATOR)) }
        }
    }
}
