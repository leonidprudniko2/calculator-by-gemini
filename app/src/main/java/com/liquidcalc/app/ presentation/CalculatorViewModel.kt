package com.liquidcalc.app.presentation

import androidx.lifecycle.ViewModel
import com.liquidcalc.app.domain.MathEvaluator
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class CalculatorViewModel : ViewModel() {

    private val _state = MutableStateFlow(CalculatorState())
    val state: StateFlow<CalculatorState> = _state.asStateFlow()

    private val operators = setOf("+", "−", "×", "÷")

    fun onAction(action: CalculatorAction) {
        when (action) {
            is CalculatorAction.Number -> enterDigit(action.digit)
            is CalculatorAction.Operator -> enterOperator(action.symbol)
            CalculatorAction.Decimal -> enterDecimal()
            CalculatorAction.Clear -> clear()
            CalculatorAction.Delete -> delete()
            CalculatorAction.Percent -> enterPercent()
            CalculatorAction.ToggleSign -> toggleSign()
            CalculatorAction.Calculate -> evaluateFinal()
        }
    }

    private fun enterDigit(digit: String) {
        _state.update { current ->
            val base = if (current.isError || current.justEvaluated) "" else current.expression
            val currentNumber = extractLastNumberSegment(base)

            val updatedExpr = when {
                currentNumber == "0" && digit == "0" -> base
                currentNumber == "0" && digit != "0" -> base.dropLast(1) + digit
                currentNumber == "−0" && digit == "0" -> base
                currentNumber == "−0" && digit != "0" -> base.dropLast(1) + digit
                else -> base + digit
            }

            updateWithLivePreview(updatedExpr)
        }
    }

    private fun enterOperator(op: String) {
        _state.update { current ->
            if (current.isError) return@update current

            val expr = current.expression
            if (expr.isEmpty()) {
                return@update if (op == "−") {
                    current.copy(expression = "−", justEvaluated = false)
                } else {
                    current
                }
            }

            val updatedExpr = when {
                expr == "−" -> if (op == "−") "−" else ""
                expr.last().toString() in operators -> expr.dropLast(1) + op
                expr.endsWith(".") -> expr.dropLast(1) + op
                else -> expr + op
            }

            current.copy(
                expression = updatedExpr,
                justEvaluated = false
            )
        }
    }

    private fun enterDecimal() {
        _state.update { current ->
            val base = if (current.isError || current.justEvaluated) "" else current.expression
            val lastSegment = extractLastNumberSegment(base)

            if (lastSegment.contains(".")) return@update current

            val updatedExpr = when {
                lastSegment.isEmpty() || lastSegment == "−" -> "${base}0."
                base.endsWith("%") -> "${base}×0."
                else -> "$base."
            }

            updateWithLivePreview(updatedExpr)
        }
    }

    private fun enterPercent() {
        _state.update { current ->
            if (current.isError || current.expression.isEmpty()) return@update current
            val lastChar = current.expression.last()
            if (lastChar.isDigit()) {
                updateWithLivePreview(current.expression + "%")
            } else {
                current
            }
        }
    }

    private fun toggleSign() {
        _state.update { current ->
            if (current.isError) return@update CalculatorState()
            val expr = current.expression
            if (expr.isEmpty()) {
                return@update current.copy(expression = "−", justEvaluated = false)
            }

            var idx = expr.length - 1
            while (idx >= 0 && (expr[idx].isDigit() || expr[idx] == '.' || expr[idx] == '%')) {
                idx--
            }

            val prefix = expr.substring(0, idx + 1)
            val numberPart = expr.substring(idx + 1)

            if (numberPart.isEmpty()) return@update current

            val updatedExpr = when {
                prefix.endsWith("−") && (prefix.length == 1 || prefix[prefix.length - 2].toString() in operators) -> {
                    prefix.dropLast(1) + numberPart
                }
                prefix.endsWith("+") -> {
                    prefix.dropLast(1) + "−" + numberPart
                }
                else -> {
                    "$prefix−$numberPart"
                }
            }

            updateWithLivePreview(updatedExpr)
        }
    }

    private fun delete() {
        _state.update { current ->
            if (current.isError || current.expression.isEmpty()) {
                return@update CalculatorState()
            }
            val updatedExpr = current.expression.dropLast(1)
            if (updatedExpr.isEmpty()) {
                CalculatorState()
            } else {
                updateWithLivePreview(updatedExpr)
            }
        }
    }

    private fun clear() {
        _state.value = CalculatorState()
    }

    private fun evaluateFinal() {
        _state.update { current ->
            if (current.isError || current.expression.isBlank()) return@update current

            when (val res = MathEvaluator.evaluate(current.expression)) {
                is MathEvaluator.EvalResult.Success -> {
                    val cleanNumber = res.formatted.replace(",", "")
                    CalculatorState(
                        expression = cleanNumber,
                        previewResult = "",
                        isError = false,
                        justEvaluated = true
                    )
                }
                is MathEvaluator.EvalResult.Error -> {
                    CalculatorState(
                        expression = "Error",
                        previewResult = "",
                        isError = true,
                        justEvaluated = true
                    )
                }
            }
        }
    }

    private fun updateWithLivePreview(newExpression: String): CalculatorState {
        val hasOperator = newExpression.drop(1).any { it.toString() in operators || it == '%' }
        val preview = if (hasOperator) {
            when (val eval = MathEvaluator.evaluate(newExpression)) {
                is MathEvaluator.EvalResult.Success -> eval.formatted
                is MathEvaluator.EvalResult.Error -> ""
            }
        } else {
            ""
        }

        return CalculatorState(
            expression = newExpression,
            previewResult = preview,
            isError = false,
            justEvaluated = false
        )
    }

    private fun extractLastNumberSegment(expression: String): String {
        var i = expression.length - 1
        while (i >= 0 && (expression[i].isDigit() || expression[i] == '.')) {
            i--
        }
        return expression.substring(i + 1)
    }
}
