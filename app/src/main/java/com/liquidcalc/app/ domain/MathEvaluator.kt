package com.liquidcalc.app.domain

import java.math.BigDecimal
import java.math.MathContext
import java.math.RoundingMode
import java.text.DecimalFormat
import java.text.DecimalFormatSymbols
import java.util.Locale

object MathEvaluator {

    private val mathContext = MathContext(15, RoundingMode.HALF_UP)

    sealed class EvalResult {
        data class Success(val formatted: String, val raw: BigDecimal) : EvalResult()
        data object Error : EvalResult()
    }

    fun evaluate(expression: String): EvalResult {
        if (expression.isBlank()) return EvalResult.Success("0", BigDecimal.ZERO)

        return try {
            val cleaned = sanitizeTrailingOperators(expression)
            if (cleaned.isBlank()) return EvalResult.Success("0", BigDecimal.ZERO)

            val tokens = tokenize(cleaned)
            if (tokens.isEmpty()) return EvalResult.Success("0", BigDecimal.ZERO)

            val rpn = shuntingYard(tokens)
            val result = evaluateRpn(rpn)

            EvalResult.Success(formatBigDecimal(result), result)
        } catch (_: ArithmeticException) {
            EvalResult.Error
        } catch (_: Exception) {
            EvalResult.Error
        }
    }

    private fun sanitizeTrailingOperators(expr: String): String {
        var s = expr.trim()
        while (s.isNotEmpty() && (s.last() in listOf('+', '−', '-', '×', '*', '÷', '/', '.'))) {
            s = s.dropLast(1)
        }
        return s
    }

    private sealed class Token {
        data class Number(val value: BigDecimal) : Token()
        data class Operator(val symbol: Char, val precedence: Int, val rightAssociative: Boolean = false) : Token()
        data object Percent : Token()
    }

    private fun tokenize(expr: String): List<Token> {
        val tokens = mutableListOf<Token>()
        var i = 0
        while (i < expr.length) {
            val c = expr[i]
            when {
                c.isWhitespace() -> i++
                c.isDigit() || c == '.' -> {
                    val sb = StringBuilder()
                    while (i < expr.length && (expr[i].isDigit() || expr[i] == '.')) {
                        sb.append(expr[i])
                        i++
                    }
                    val numStr = if (sb.toString() == ".") "0" else sb.toString()
                    tokens.add(Token.Number(BigDecimal(numStr)))
                }
                c == '%' -> {
                    tokens.add(Token.Percent)
                    i++
                }
                c == '+' -> {
                    tokens.add(Token.Operator('+', 1))
                    i++
                }
                c == '−' || c == '-' -> {
                    val prev = tokens.lastOrNull()
                    if (prev == null || prev is Token.Operator) {
                        tokens.add(Token.Number(BigDecimal.ZERO))
                        tokens.add(Token.Operator('-', 2))
                    } else {
                        tokens.add(Token.Operator('-', 1))
                    }
                    i++
                }
                c == '×' || c == '*' -> {
                    tokens.add(Token.Operator('*', 2))
                    i++
                }
                c == '÷' || c == '/' -> {
                    tokens.add(Token.Operator('/', 2))
                    i++
                }
                else -> i++
            }
        }
        return tokens
    }

    private fun shuntingYard(tokens: List<Token>): List<Token> {
        val output = mutableListOf<Token>()
        val stack = ArrayDeque<Token>()

        for (token in tokens) {
            when (token) {
                is Token.Number -> output.add(token)
                is Token.Percent -> output.add(token)
                is Token.Operator -> {
                    while (stack.isNotEmpty()) {
                        val top = stack.last()
                        if (top is Token.Operator &&
                            ((!token.rightAssociative && token.precedence <= top.precedence) ||
                                    (token.rightAssociative && token.precedence < top.precedence))
                        ) {
                            output.add(stack.removeLast())
                        } else {
                            break
                        }
                    }
                    stack.addLast(token)
                }
            }
        }
        while (stack.isNotEmpty()) {
            output.add(stack.removeLast())
        }
        return output
    }

    private fun evaluateRpn(rpn: List<Token>): BigDecimal {
        val stack = ArrayDeque<BigDecimal>()

        for (token in rpn) {
            when (token) {
                is Token.Number -> stack.addLast(token.value)
                is Token.Percent -> {
                    if (stack.isEmpty()) throw IllegalStateException("Invalid percent")
                    val current = stack.removeLast()
                    val scaled = if (stack.isNotEmpty()) {
                        stack.last().multiply(current.divide(BigDecimal(100), mathContext), mathContext)
                    } else {
                        current.divide(BigDecimal(100), mathContext)
                    }
                    stack.addLast(scaled)
                }
                is Token.Operator -> {
                    if (stack.size < 2) throw IllegalStateException("Insufficient operands")
                    val b = stack.removeLast()
                    val a = stack.removeLast()
                    val res = when (token.symbol) {
                        '+' -> a.add(b, mathContext)
                        '-' -> a.subtract(b, mathContext)
                        '*' -> a.multiply(b, mathContext)
                        '/' -> {
                            if (b.compareTo(BigDecimal.ZERO) == 0) {
                                throw ArithmeticException("Division by zero")
                            }
                            a.divide(b, mathContext)
                        }
                        else -> throw IllegalArgumentException("Unknown operator")
                    }
                    stack.addLast(res)
                }
            }
        }

        if (stack.size != 1) throw IllegalStateException("Malformed expression")
        return stack.last().stripTrailingZeros()
    }

    fun formatBigDecimal(value: BigDecimal): String {
        val normalized = if (value.compareTo(BigDecimal.ZERO) == 0) BigDecimal.ZERO else value.stripTrailingZeros()
        val absVal = normalized.abs()

        if (absVal > BigDecimal.ZERO && (absVal >= BigDecimal("1E12") || absVal < BigDecimal("1E-8"))) {
            val sciFormat = DecimalFormat("0.######E0", DecimalFormatSymbols(Locale.US))
            return sciFormat.format(normalized)
        }

        val plainFormat = DecimalFormat("#,##0.##########", DecimalFormatSymbols(Locale.US))
        return plainFormat.format(normalized)
    }
}
