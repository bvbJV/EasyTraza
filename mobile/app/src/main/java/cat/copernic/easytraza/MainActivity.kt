package cat.copernic.easytraza

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import cat.copernic.easytraza.core.datastore.dataStore
import cat.copernic.easytraza.ip.data.repository.SettingsRepositoryImpl
import cat.copernic.easytraza.ui.theme.EasyTrazaTheme
import androidx.navigation.compose.rememberNavController
import cat.copernic.easytraza.core.navigation.AppNavGraph

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        // Creem el repositori aquí fins que hi hagi DI (Hilt/Koin)
        val settingsRepository = SettingsRepositoryImpl(dataStore)

        setContent {
            EasyTrazaTheme {
                val navController = rememberNavController()
                AppNavGraph(
                    navController = navController,
                    settingsRepository = settingsRepository
                )
            }
        }
    }
}