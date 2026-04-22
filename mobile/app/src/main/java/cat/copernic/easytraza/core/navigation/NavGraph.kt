package cat.copernic.easytraza.core.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import cat.copernic.easytraza.ip.data.repository.SettingsRepository
import cat.copernic.easytraza.ip.ui.view.ConfiguracioScreen
import cat.copernic.easytraza.ip.ui.viewmodel.ConfiguracioViewModel

object Routes {
    const val HOME = "home"
    const val CONFIGURACIO = "configuracio"
}

@Composable
fun AppNavGraph(
    navController: NavHostController,
    settingsRepository: SettingsRepository
) {
    NavHost(navController = navController, startDestination = Routes.HOME) {

        composable(Routes.HOME) {
            // TODO: aquí irà la pantalla principal (login, home, etc.)
            // De momento navega directamente a configuració para probar
            HomeScreen(onConfiguracio = { navController.navigate(Routes.CONFIGURACIO) })
        }

        composable(Routes.CONFIGURACIO) {
            val vm = viewModel<ConfiguracioViewModel>(
                factory = object : ViewModelProvider.Factory {
                    override fun <T : androidx.lifecycle.ViewModel> create(modelClass: Class<T>): T {
                        @Suppress("UNCHECKED_CAST")
                        return ConfiguracioViewModel(settingsRepository) as T
                    }
                }
            )
            ConfiguracioScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() }
            )
        }
    }
}