package com.example.data

import java.text.DecimalFormat
import kotlin.math.abs

/**
 * Lightweight, safe recursive-descent arithmetic evaluator for Universal Search.
 * Supports +, -, *, /, ×, ÷, parentheses, decimals, and unary minus.
 */
object MathEvaluator {
    private val allowedChars = Regex("^[0-9+\\-*/×÷().\\s]+$")
    private val hasOperator = Regex("[+\\-*/×÷]")
    private val formatter = DecimalFormat("#,##0.######")

    fun evaluateOrNull(rawQuery: String): String? {
        val trimmed = rawQuery.trim()
        if (trimmed.length < 3) return null
        if (!allowedChars.matches(trimmed)) return null
        if (!hasOperator.containsMatchIn(trimmed)) return null

        val normalized = trimmed
            .replace('×', '*')
            .replace('÷', '/')
            .replace(" ", "")

        return try {
            val parser = Parser(normalized)
            val result = parser.parseExpression()
            if (parser.pos != normalized.length || result.isNaN() || result.isInfinite()) {
                null
            } else {
                val clean = if (abs(result) < 1e-12) 0.0 else result
                formatter.format(clean)
            }
        } catch (_: Exception) {
            null
        }
    }

    private class Parser(private val input: String) {
        var pos = 0

        fun parseExpression(): Double {
            var value = parseTerm()
            while (pos < input.length) {
                when (input[pos]) {
                    '+' -> {
                        pos++
                        value += parseTerm()
                    }
                    '-' -> {
                        pos++
                        value -= parseTerm()
                    }
                    else -> break
                }
            }
            return value
        }

        private fun parseTerm(): Double {
            var value = parseFactor()
            while (pos < input.length) {
                when (input[pos]) {
                    '*' -> {
                        pos++
                        value *= parseFactor()
                    }
                    '/' -> {
                        pos++
                        val divisor = parseFactor()
                        if (divisor == 0.0) throw ArithmeticException("Division by zero")
                        value /= divisor
                    }
                    else -> break
                }
            }
            return value
        }

        private fun parseFactor(): Double {
            if (pos >= input.length) throw IllegalArgumentException("Unexpected end")
            return when (input[pos]) {
                '+' -> {
                    pos++
                    parseFactor()
                }
                '-' -> {
                    pos++
                    -parseFactor()
                }
                '(' -> {
                    pos++
                    val value = parseExpression()
                    if (pos >= input.length || input[pos] != ')') {
                        throw IllegalArgumentException("Missing closing parenthesis")
                    }
                    pos++
                    value
                }
                else -> parseNumber()
            }
        }

        private fun parseNumber(): Double {
            val start = pos
            var hasDot = false
            while (pos < input.length) {
                val c = input[pos]
                if (c.isDigit()) {
                    pos++
                } else if (c == '.' && !hasDot) {
                    hasDot = true
                    pos++
                } else {
                    break
                }
            }
            if (start == pos) throw IllegalArgumentException("Expected number")
            return input.substring(start, pos).toDouble()
        }
    }
}
