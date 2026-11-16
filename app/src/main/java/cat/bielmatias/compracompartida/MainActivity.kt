package cat.bielmatias.compracompartida

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import cat.bielmatias.compracompartida.ui.AppViewModel
import cat.bielmatias.compracompartida.ui.CompraApp
import cat.bielmatias.compracompartida.ui.theme.CompraTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val container = (application as CompraApplication).container
        val factory = object : ViewModelProvider.Factory {
            @Suppress("UNCHECKED_CAST")
            override fun <T : ViewModel> create(modelClass: Class<T>): T {
                require(modelClass.isAssignableFrom(AppViewModel::class.java))
                return AppViewModel(container) as T
            }
        }
        setContent {
            CompraTheme {
                val appViewModel: AppViewModel = viewModel(factory = factory)
                CompraApp(appViewModel)
            }
        }
    }
}

