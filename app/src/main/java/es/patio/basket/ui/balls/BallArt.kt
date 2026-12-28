package es.patio.basket.ui.balls

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import es.patio.basket.R
import es.patio.basket.ui.pixel.SmoothAsset

@DrawableRes
fun ballDrawable(id: String): Int = when (id) {
    "calle" -> R.drawable.balon_calle
    "goma" -> R.drawable.balon_goma
    "composite" -> R.drawable.balon_composite
    "cuero" -> R.drawable.balon_cuero
    "patio" -> R.drawable.balon_patio
    "autonomica" -> R.drawable.balon_autonomica
    "nacional" -> R.drawable.balon_nacional
    "plata" -> R.drawable.balon_plata
    "oro" -> R.drawable.balon_oro
    "magna" -> R.drawable.balon_magna
    else -> R.drawable.balon_calle
}

@Composable
fun BallImage(id: String, modifier: Modifier = Modifier, contentDescription: String? = null) {
    SmoothAsset(ballDrawable(id), modifier, contentDescription)
}
