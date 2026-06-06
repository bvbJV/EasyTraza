package cat.copernic.easytraza.core.navigation

import androidx.compose.runtime.Composable
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import cat.copernic.easytraza.albaraproveidor.ui.view.AlbaraProveidorScreen
import cat.copernic.easytraza.core.ViewModelFactory
import cat.copernic.easytraza.identificacio.ui.view.IdentificacioScreen
import cat.copernic.easytraza.ip.data.repository.SettingsRepository
import cat.copernic.easytraza.ip.ui.view.ConfiguracioScreen
import cat.copernic.easytraza.ip.ui.viewmodel.ConfiguracioViewModel
import cat.copernic.easytraza.lot.ui.view.FinalitzarLotScreen
import cat.copernic.easytraza.lot.ui.view.IniciarLotScreen
import android.net.Uri


/** Rutes de navegació de l'aplicació. */
object Routes {
    const val HOME = "home"
    const val HOME_ROUTE = "home/{userId}/{nomUsuari}/{rolUsuari}/{avatarUrl}"
    const val CONFIGURACIO   = "configuracio"
    const val ALBARA_PROVEIDOR = "albara_proveidor"
    const val INICIAR_LOT    = "iniciar_lot"
    const val FINALITZAR_LOT = "finalitzar_lot"
    const val IDENTIFICACIO = "identificacio"
}

/** Graf de navegació principal de l'app. */
@Composable
fun AppNavGraph(
    navController: NavHostController,
    settingsRepository: SettingsRepository
) {
    NavHost(navController = navController, startDestination = Routes.IDENTIFICACIO) {

        composable(Routes.IDENTIFICACIO) {
            IdentificacioScreen(
                settingsRepository = settingsRepository,
                onIdentificat = { operari, baseUrl ->
                    // baseUrl ja ve construïda des de IdentificacioScreen
                    val avatarEncodat = Uri.encode(
                        if (!operari.avatar.isNullOrBlank()) baseUrl + operari.avatar else ""
                    )
                    navController.navigate(
                        "${Routes.HOME}/${operari.id}" +
                                "/${Uri.encode(operari.nomComplet)}" +
                                "/${Uri.encode(operari.rol)}" +
                                "/$avatarEncodat"
                    ) {
                        popUpTo(Routes.IDENTIFICACIO) { inclusive = true }
                    }
                },
                onConfiguracio = { navController.navigate(Routes.CONFIGURACIO) }
            )
        }

        composable(Routes.HOME_ROUTE) { backStackEntry ->
            val nomUsuari  = backStackEntry.arguments?.getString("nomUsuari") ?: ""
            val rolUsuari  = backStackEntry.arguments?.getString("rolUsuari") ?: ""
            val avatarUrl  = backStackEntry.arguments?.getString("avatarUrl")
                ?.takeIf { it.isNotBlank() }

            HomeScreen(
                nomUsuari       = nomUsuari,
                rolUsuari       = rolUsuari,
                avatarUrl       = avatarUrl,
                onNouAlbara     = { navController.navigate(Routes.ALBARA_PROVEIDOR) },
                onIniciarLot    = { navController.navigate(Routes.INICIAR_LOT) },
                onFinalitzarLot = { navController.navigate(Routes.FINALITZAR_LOT) },
                onConfiguracio  = { navController.navigate(Routes.CONFIGURACIO) },
                onLogout        = {
                    navController.navigate(Routes.IDENTIFICACIO) {
                        popUpTo(0) { inclusive = true }
                    }
                }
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
                onNavigateBack = { navController.popBackStack() },
                onIniciarLot = {},
                onFinalitzarLot = {
                    navController.navigate(Routes.FINALITZAR_LOT) {
                        popUpTo(Routes.INICIAR_LOT) { inclusive = true }
                    }
                }
            )
        }

        composable(Routes.FINALITZAR_LOT) {
            FinalitzarLotScreen(
                settingsRepository = settingsRepository,
                onNavigateBack = { navController.popBackStack() },
                onIniciarLot = {
                    navController.navigate(Routes.INICIAR_LOT) {
                        popUpTo(Routes.FINALITZAR_LOT) { inclusive = true }
                    }
                },
                onFinalitzarLot = {}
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