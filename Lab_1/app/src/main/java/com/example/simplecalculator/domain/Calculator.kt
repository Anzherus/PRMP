package com.example.simplecalculator.domain

// Класс для представления операции
enum class Operation {
    ADD, SUBTRACT, MULTIPLY, DIVIDE, NONE
}

// Класс для логики калькулятора
class Calculator {

    private var operand1: Double = 0.0
    private var operand2: Double = 0.0
    private var currentOperation: Operation = Operation.NONE
    private var isNewOperation: Boolean = true
    private var currentNumber: String = ""

    // Добавить цифру
    fun appendDigit(digit: String): String {
        if (isNewOperation) {
            currentNumber = ""
            isNewOperation = false
        }

        // Проверяем, чтобы не было нескольких точек
        if (digit == "." && currentNumber.contains(".")) {
            return currentNumber.ifEmpty { "0" }
        }

        // Ограничиваем длину числа
        if (currentNumber.length < 15) {
            currentNumber += digit
        }

        return currentNumber.ifEmpty { "0" }
    }

    // Установить операцию
    fun setOperation(operation: Operation): String {
        return if (currentOperation != Operation.NONE) {
            // Если операция уже установлена, вычисляем промежуточный результат
            calculate()
        } else {
            // Иначе сохраняем первое число
            if (currentNumber.isNotEmpty()) {
                operand1 = currentNumber.toDoubleOrNull() ?: 0.0
            }
            currentOperation = operation
            isNewOperation = true
            formatNumber(operand1)
        }
    }

    // Вычислить результат
    fun calculate(): String {
        if (currentOperation == Operation.NONE) {
            return currentNumber.ifEmpty { "0" }
        }

        // Получаем второе число
        if (currentNumber.isNotEmpty()) {
            operand2 = currentNumber.toDoubleOrNull() ?: 0.0
        }

        // Вычисляем результат
        val result = when (currentOperation) {
            Operation.ADD -> operand1 + operand2
            Operation.SUBTRACT -> operand1 - operand2
            Operation.MULTIPLY -> operand1 * operand2
            Operation.DIVIDE -> {
                if (operand2 == 0.0) {
                    return "Error"
                } else {
                    operand1 / operand2
                }
            }
            Operation.NONE -> operand2
        }

        // Проверяем на бесконечность
        if (result.isInfinite() || result.isNaN()) {
            return "Error"
        }

        // Сохраняем результат для следующих операций
        operand1 = result
        currentOperation = Operation.NONE
        currentNumber = formatNumber(result)
        isNewOperation = true

        return currentNumber
    }

    // Очистить всё
    fun clear(): String {
        operand1 = 0.0
        operand2 = 0.0
        currentOperation = Operation.NONE
        currentNumber = ""
        isNewOperation = true
        return "0"
    }

    // Удалить последний символ
    fun delete(): String {
        if (currentNumber.isNotEmpty() && !isNewOperation) {
            currentNumber = currentNumber.dropLast(1)
        }
        return currentNumber.ifEmpty { "0" }
    }

    // Форматирование числа для отображения
    private fun formatNumber(number: Double): String {
        return if (number % 1 == 0.0) {
            number.toInt().toString()
        } else {
            // Ограничиваем количество знаков после запятой
            String.format(java.util.Locale.US, "%.8f", number).trimEnd('0').trimEnd('.')
        }
    }

    // Получить текущее выражение для отображения
    fun getExpression(): String {
        return when {
            currentOperation != Operation.NONE -> {
                val op = when (currentOperation) {
                    Operation.ADD -> "+"
                    Operation.SUBTRACT -> "-"
                    Operation.MULTIPLY -> "×"
                    Operation.DIVIDE -> "÷"
                    else -> ""
                }
                "${formatNumber(operand1)} $op"
            }
            else -> ""
        }
    }

    // Получить полное выражение с обоими числами для истории
    fun getFullExpression(): String {
        if (currentOperation == Operation.NONE) return ""
        val op = when (currentOperation) {
            Operation.ADD -> "+"
            Operation.SUBTRACT -> "-"
            Operation.MULTIPLY -> "×"
            Operation.DIVIDE -> "÷"
            else -> ""
        }
        val second = if (currentNumber.isNotEmpty()) currentNumber else formatNumber(operand2)
        return "${formatNumber(operand1)} $op $second"
    }
}