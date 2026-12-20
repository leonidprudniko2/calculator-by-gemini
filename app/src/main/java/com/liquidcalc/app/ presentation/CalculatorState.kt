package com.liquidcalc.app.presentation

data class CalculatorState(
    val expression: String = "",
    val previewResult: String = "",
    val isError: Boolean = false,
    val justEvaluated: Boolean = false
)
