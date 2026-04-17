package cat.copernic.easytraza

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.ViewModelProvider
import cat.copernic.easytraza.core.datastore.dataStore
import cat.copernic.easytraza.ip.data.repository.SettingsRepositoryImpl
import cat.copernic.easytraza.ip.ui.view.ConfiguracioScreen
import cat.copernic.easytraza.ip.ui.viewmodel.ConfiguracioViewModel
import cat.copernic.easytraza.ui.theme.EasyTrazaTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Creem el repositori aquí fins que hi hagi DI (Hilt/Koin)
        val settingsRepository = SettingsRepositoryImpl(dataStore)

        setContent {
            EasyTrazaTheme {
                val viewModel = viewModel<ConfiguracioViewModel>(
                    factory = object : ViewModelProvider.Factory {
                        override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                            @Suppress("UNCHECKED_CAST")
                            return ConfiguracioViewModel(settingsRepository) as T
                        }
                    }
                )
                ConfiguracioScreen(
                    viewModel = viewModel,
                    onBack = { /* sense navegació enrere per ara */ }
                )
            }
        }
    }
}