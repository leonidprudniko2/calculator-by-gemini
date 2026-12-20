package com.liquidcalc.app.ui.components

import android.os.Build
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.BlurredEdgeTreatment
import androidx.compose.ui.draw.blur
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.liquidcalc.app.ui.theme.GlassActionFill
import com.liquidcalc.app.ui.theme.GlassBaseFill
import com.liquidcalc.app.ui.theme.GlassEqualsFill
import com.liquidcalc.app.ui.theme.GlassOperatorFill
import com.liquidcalc.app.ui.theme.PureBlack
import com.liquidcalc.app.ui.theme.PureWhite

enum class GlassButtonType {
    NUMBER,
    OPERATOR,
    ACTION,
    EQUALS
}

@Composable
fun GlassButton(
    label: String,
    type: GlassButtonType = GlassButtonType.NUMBER,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    val haptic = LocalHapticFeedback.current
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.93f else 1f,
        animationSpec = spring(
            dampingRatio = Spring.DampingRatioMediumBouncy,
            stiffness = Spring.StiffnessMediumLow
        ),
        label = "glass_button_scale"
    )

    val pressGlowAlpha by animateFloatAsState(
        targetValue = if (isPressed) 0.18f else 0f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "glass_button_glow"
    )

    val shape = RoundedCornerShape(26.dp)

    val baseFillColor = when (type) {
        GlassButtonType.NUMBER -> GlassBaseFill
        GlassButtonType.ACTION -> GlassActionFill
        GlassButtonType.OPERATOR -> GlassOperatorFill
        GlassButtonType.EQUALS -> GlassEqualsFill
    }

    val textColor = when (type) {
        GlassButtonType.EQUALS -> PureBlack
        else -> PureWhite
    }

    val borderBrush = Brush.verticalGradient(
        colors = if (type == GlassButtonType.EQUALS) {
            listOf(
                PureWhite,
                PureWhite.copy(alpha = 0.55f)
            )
        } else {
            listOf(
                PureWhite.copy(alpha = if (isPressed) 0.50f else 0.30f),
                PureWhite.copy(alpha = 0.06f),
                Color.Transparent
            )
        }
    )

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .clip(shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = {
                    haptic.performHapticFeedback(HapticFeedbackType.TextHandleMove)
                    onClick()
                }
            ),
        contentAlignment = Alignment.Center
    ) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .then(
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                        Modifier.blur(
                            radius = 18.dp,
                            edgeTreatment = BlurredEdgeTreatment(shape)
                        )
                    } else {
                        Modifier
                    }
                )
                .background(
                    brush = Brush.verticalGradient(
                        colors = listOf(
                            baseFillColor.copy(alpha = (baseFillColor.alpha + 0.04f).coerceAtMost(1f)),
                            baseFillColor
                        )
                    )
                )
        )

        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(
                    brush = Brush.radialGradient(
                        colors = listOf(
                            PureWhite.copy(alpha = pressGlowAlpha),
                            Color.Transparent
                        )
                    )
                )
                .border(
                    width = 1.dp,
                    brush = borderBrush,
                    shape = shape
                )
        )

        Text(
            text = label,
            style = MaterialTheme.typography.titleLarge.copy(
                fontSize = if (label.length > 1) 20.sp else 27.sp,
                fontWeight = when (type) {
                    GlassButtonType.EQUALS, GlassButtonType.OPERATOR -> FontWeight.Medium
                    GlassButtonType.ACTION -> FontWeight.Normal
                    GlassButtonType.NUMBER -> FontWeight.Light
                },
                letterSpacing = if (label.length > 1) 0.5.sp else 0.sp
            ),
            color = textColor,
            maxLines = 1
        )
    }
}
