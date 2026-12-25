package com.aihealthy.app.core.design.dimensions

import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Shapes
import androidx.compose.ui.unit.dp

object AiHealthySpacing {
    val Xs = 4.dp
    val Sm = 8.dp
    val Md = 12.dp
    val Lg = 16.dp
    val ScreenHorizontal = 20.dp
    val Xl = 24.dp
    val Xxl = 32.dp

    val SectionGap = 20.dp
    val CardPadding = 18.dp
    val ButtonHeight = 54.dp
    val InputHeight = 54.dp
    val MinTouchTarget = 48.dp
    val CardRadius = 20.dp
    val CardRadiusLarge = 24.dp
}

val AiHealthyShapes = Shapes(
    small = RoundedCornerShape(10.dp),
    medium = RoundedCornerShape(14.dp),
    large = RoundedCornerShape(20.dp),
    extraLarge = RoundedCornerShape(24.dp)
)
