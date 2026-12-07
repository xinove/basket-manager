package es.patio.basket

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import es.patio.basket.data.GameRepository
import es.patio.basket.ui.GameViewModel
import es.patio.basket.ui.PatioApp
import es.patio.basket.ui.theme.PatioTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(
            statusBarStyle = SystemBarStyle.dark(0xFF0E1A33.toInt()),
            navigationBarStyle = SystemBarStyle.dark(0xFF0E1A33.toInt()),
        )
        val repository = GameRepository.from(applicationContext)
        setContent {
            val viewModel: GameViewModel = viewModel(factory = GameViewModel.factory(repository))
            PatioTheme {
                PatioApp(viewModel)
            }
        }
    }
}
