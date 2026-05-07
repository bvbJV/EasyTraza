package cat.copernic.easytraza.core.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import cat.copernic.easytraza.albaraproveidor.ui.view.AlbaraProveidorScreen
import cat.copernic.easytraza.core.ViewModelFactory
import cat.copernic.easytraza.ip.data.repository.SettingsRepository
import cat.copernic.easytraza.ip.ui.view.ConfiguracioScreen
import cat.copernic.easytraza.ip.ui.viewmodel.ConfiguracioViewModel

/**
 * Rutes de navegació de l'aplicació.
 */
object Routes {
    const val HOME = "home"
    const val CONFIGURACIO = "configuracio"
    const val ALBARA_PROVEIDOR = "albara_proveidor"
    // Futures rutes: INICIAR_LOT, FINALITZAR_LOT, LOTS, CERCA
}

/**
 * Graf de navegació principal de l'app.
 *
 * @param navController controlador de navegació.
 * @param settingsRepository repositori de configuració (IP del servidor).
 */
@Composable
fun AppNavGraph(
    navController: NavHostController,
    settingsRepository: SettingsRepository
) {
    NavHost(navController = navController, startDestination = Routes.HOME) {

        composable(Routes.HOME) {
            HomeScreen(
                onNouAlbara = { navController.navigate(Routes.ALBARA_PROVEIDOR) },
                onIniciarLot = { /* TODO: RF10 */ },
                onFinalitzarLot = { /* TODO: RF11 */ },
                onConfiguracio = { navController.navigate(Routes.CONFIGURACIO) },
                onLogout = { /* TODO: logout */ }
            )
        }

        composable(Routes.ALBARA_PROVEIDOR) {
            AlbaraProveidorScreen(
                settingsRepository = settingsRepository,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.CONFIGURACIO) {
            val vm = viewModel<ConfiguracioViewModel>(
                factory = ViewModelFactory { ConfiguracioViewModel(settingsRepository) }
            )
            ConfiguracioScreen(
                viewModel = vm,
                onBack = { navController.popBackStack() }
            )
        }
    }
}