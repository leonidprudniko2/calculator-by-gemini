package com.liquidcalc.app.presentation

sealed interface CalculatorAction {
    data class Number(val digit: String) : CalculatorAction
    data class Operator(val symbol: String) : CalculatorAction
    data object Decimal : CalculatorAction
    data object Clear : CalculatorAction
    data object Delete : CalculatorAction
    data object Percent : CalculatorAction
    data object ToggleSign : CalculatorAction
    data object Calculate : CalculatorAction
}
