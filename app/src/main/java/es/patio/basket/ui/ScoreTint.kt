package es.patio.basket.ui

import androidx.compose.ui.graphics.Color

fun scoreColor(score: Int): Color = when {
    score >= 100 -> Color(0xFFFFC44D)
    score >= 70 -> Color(0xFF3DDB7A)
    score >= 40 -> Color(0xFFFFC857)
    else -> Color(0xFFE23B2F)
}
