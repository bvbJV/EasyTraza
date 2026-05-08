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
import cat.copernic.easytraza.lot.ui.view.FinalitzarLotScreen
import cat.copernic.easytraza.lot.ui.view.IniciarLotScreen

/** Rutes de navegació de l'aplicació. */
object Routes {
    const val HOME           = "home"
    const val CONFIGURACIO   = "configuracio"
    const val ALBARA_PROVEIDOR = "albara_proveidor"
    const val INICIAR_LOT    = "iniciar_lot"
    const val FINALITZAR_LOT = "finalitzar_lot"
}

/** Graf de navegació principal de l'app. */
@Composable
fun AppNavGraph(
    navController: NavHostController,
    settingsRepository: SettingsRepository
) {
    NavHost(navController = navController, startDestination = Routes.HOME) {

        composable(Routes.HOME) {
            HomeScreen(
                onNouAlbara    = { navController.navigate(Routes.ALBARA_PROVEIDOR) },
                onIniciarLot   = { navController.navigate(Routes.INICIAR_LOT) },
                onFinalitzarLot = { navController.navigate(Routes.FINALITZAR_LOT) },
                onConfiguracio = { navController.navigate(Routes.CONFIGURACIO) },
                onLogout       = { /* TODO: RF28 */ }
            )
        }

        composable(Routes.ALBARA_PROVEIDOR) {
            AlbaraProveidorScreen(
                settingsRepository = settingsRepository,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.INICIAR_LOT) {
            IniciarLotScreen(
                settingsRepository = settingsRepository,
                onNavigateBack = { navController.popBackStack() }
            )
        }

        composable(Routes.FINALITZAR_LOT) {
            FinalitzarLotScreen(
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