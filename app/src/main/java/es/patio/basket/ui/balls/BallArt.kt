package es.patio.basket.ui.balls

import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import es.patio.basket.R
import es.patio.basket.ui.pixel.SmoothAsset

@DrawableRes
fun ballDrawable(id: String): Int = when (id) {
    "parche" -> R.drawable.balon_parche
    "cinta" -> R.drawable.balon_cinta
    "remiendos" -> R.drawable.balon_remiendos
    "calle" -> R.drawable.balon_calle
    "descascarillado" -> R.drawable.balon_descascarillado
    "barro" -> R.drawable.balon_barro
    "viejo" -> R.drawable.balon_viejo
    "goma" -> R.drawable.balon_goma
    "composite" -> R.drawable.balon_composite
    "cuero" -> R.drawable.balon_cuero
    "retro" -> R.drawable.balon_retro
    "tricolor" -> R.drawable.balon_tricolor
    "tropical" -> R.drawable.balon_tropical
    "grafiti" -> R.drawable.balon_grafiti
    "neon" -> R.drawable.balon_neon
    "arcoiris" -> R.drawable.balon_arcoiris
    "madera" -> R.drawable.balon_madera
    "cesped" -> R.drawable.balon_cesped
    "hielo" -> R.drawable.balon_hielo
    "lava" -> R.drawable.balon_lava
    "galaxia" -> R.drawable.balon_galaxia
    "dragon" -> R.drawable.balon_dragon
    "patio" -> R.drawable.balon_patio
    "autonomica" -> R.drawable.balon_autonomica
    "nacional" -> R.drawable.balon_nacional
    "plata" -> R.drawable.balon_plata
    "oro" -> R.drawable.balon_oro
    "magna" -> R.drawable.balon_magna
    else -> R.drawable.balon_parche
}

@Composable
fun BallImage(id: String, modifier: Modifier = Modifier, contentDescription: String? = null) {
    SmoothAsset(ballDrawable(id), modifier, contentDescription)
}
