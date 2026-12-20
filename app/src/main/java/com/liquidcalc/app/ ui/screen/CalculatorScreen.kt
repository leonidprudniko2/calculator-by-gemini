package com.liquidcalc.app.ui.screen

import android.os.Build
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.liquidcalc.app.presentation.CalculatorAction
import com.liquidcalc.app.presentation.CalculatorState
import com.liquidcalc.app.presentation.CalculatorViewModel
import com.liquidcalc.app.ui.components.GlassButton
import com.liquidcalc.app.ui.components.GlassButtonType
import com.liquidcalc.app.ui.components.LiquidBackdrop
import com.liquidcalc.app.ui.theme.PureWhite

private data class KeypadItem(
    val label: String,
    val type: GlassButtonType,
    val action: CalculatorAction
)

@Composable
fun CalculatorScreen(
    viewModel: CalculatorViewModel = viewModel()
) {
    val state by viewModel.state.collectAsState()

    val keypadRows = listOf(
        listOf(
            KeypadItem("AC", GlassButtonType.ACTION, CalculatorAction.Clear),
            KeypadItem("DEL", GlassButtonType.ACTION, CalculatorAction.Delete),
            KeypadItem("%", GlassButtonType.ACTION, CalculatorAction.Percent),
            KeypadItem("÷", GlassButtonType.OPERATOR, CalculatorAction.Operator("÷"))
        ),
        listOf(
            KeypadItem("7", GlassButtonType.NUMBER, CalculatorAction.Number("7")),
            KeypadItem("8", GlassButtonType.NUMBER, CalculatorAction.Number("8")),
            KeypadItem("9", GlassButtonType.NUMBER, CalculatorAction.Number("9")),
            KeypadItem("×", GlassButtonType.OPERATOR, CalculatorAction.Operator("×"))
        ),
        listOf(
            KeypadItem("4", GlassButtonType.NUMBER, CalculatorAction.Number("4")),
            KeypadItem("5", GlassButtonType.NUMBER, CalculatorAction.Number("5")),
            KeypadItem("6", GlassButtonType.NUMBER, CalculatorAction.Number("6")),
            KeypadItem("−", GlassButtonType.OPERATOR, CalculatorAction.Operator("−"))
        ),
        listOf(
            KeypadItem("1", GlassButtonType.NUMBER, CalculatorAction.Number("1")),
            KeypadItem("2", GlassButtonType.NUMBER, CalculatorAction.Number("2")),
            KeypadItem("3", GlassButtonType.NUMBER, CalculatorAction.Number("3")),
            KeypadItem("+", GlassButtonType.OPERATOR, CalculatorAction.Operator("+"))
        ),
        listOf(
            KeypadItem("+/−", GlassButtonType.NUMBER, CalculatorAction.ToggleSign),
            KeypadItem("0", GlassButtonType.NUMBER, CalculatorAction.Number("0")),
            KeypadItem(".", GlassButtonType.NUMBER, CalculatorAction.Decimal),
            KeypadItem("=", GlassButtonType.EQUALS, CalculatorAction.Calculate)
        )
    )

    Box(modifier = Modifier.fillMaxSize()) {
        LiquidBackdrop()

        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            GlassDisplayPanel(
                state = state,
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.36f)
            )

            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(0.64f),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                keypadRows.forEach { rowItems ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .weight(1f),
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        rowItems.forEach { item ->
                            GlassButton(
                                label = item.label,
                                type = item.type,
                                modifier = Modifier
                                    .weight(1f)
                                    .fillMaxSize(),
                                onClick = { viewModel.onAction(item.action) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun GlassDisplayPanel(
    state: CalculatorState,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(32.dp)
    val scrollState = rememberScrollState()

    val displayExpression = state.expression.ifEmpty { "0" }

    LaunchedEffect(displayExpression) {
        scrollState.scrollTo(scrollState.maxValue)
    }

    Box(
        modifier = modifier.clip(shape)
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        Modifier.blur(
                            radius = 22.dp,
                            edgeTreatment = BlurredEdgeTreatment(shape)
                        )
                    } else {
                        Modifier
                    }
                )
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            PureWhite.copy(alpha = 0.09f),
                            PureWhite.copy(alpha = 0.04f)
                        )
                    )
                )
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            PureWhite.copy(alpha = 0.30f),
                            PureWhite.copy(alpha = 0.06f),
                            Color.Transparent
                        )
                    ),
                    shape = shape
                )
                .padding(horizontal = 24.dp, vertical = 22.dp),
            horizontalAlignment = Alignment.End,
            verticalArrangement = Arrangement.Bottom
        ) {
            BoxWithConstraints(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.CenterEnd
            ) {
                val dynamicFontSize = when {
                    displayExpression.length <= 7 -> 64.sp
                    displayExpression.length <= 10 -> 50.sp
                    displayExpression.length <= 14 -> 38.sp
                    else -> 30.sp
                }

                Row(
                    modifier = Modifier.horizontalScroll(scrollState),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = displayExpression,
                        style = MaterialTheme.typography.displayLarge.copy(
                            fontSize = dynamicFontSize,
                            lineHeight = dynamicFontSize * 1.12f,
                            fontWeight = FontWeight.Light
                        ),
                        color = if (state.isError) PureWhite.copy(alpha = 0.7f) else PureWhite,
                        maxLines = 1,
                        softWrap = false,
                        textAlign = TextAlign.End
                    )
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(36.dp),
                contentAlignment = Alignment.CenterEnd
            ) {
                if (state.previewResult.isNotEmpty()) {
                    Text(
                        text = "= ${state.previewResult}",
                        style = MaterialTheme.typography.headlineMedium.copy(
                            fontWeight = FontWeight.Normal
                        ),
                        color = PureWhite.copy(alpha = 0.52f),
                        maxLines = 1,
                        softWrap = false,
                        textAlign = TextAlign.End
                    )
                }
            }
        }
    }
}
