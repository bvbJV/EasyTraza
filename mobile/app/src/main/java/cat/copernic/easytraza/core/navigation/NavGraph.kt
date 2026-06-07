package cat.copernic.easytraza.core.navigation

import android.net.Uri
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

/** Rutes de navegació de l'aplicació. */
object Routes {
    const val HOME           = "home"
    // FIX: {esAdmin} en lloc de {rolUsuari} — evita el '/' de "Treballador/a" que
    //      Navigation descodifica com a separador de ruta i fa petar el matching.
    const val HOME_ROUTE     = "home/{userId}/{nomUsuari}/{esAdmin}/{avatarUrl}"
    const val CONFIGURACIO   = "configuracio"
    const val ALBARA_PROVEIDOR = "albara_proveidor"
    const val INICIAR_LOT    = "iniciar_lot"
    const val FINALITZAR_LOT = "finalitzar_lot"
    const val IDENTIFICACIO  = "identificacio"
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
                onIdentificat = { operari, mediaBaseUrl ->
                    // FIX 1: passem esAdmin com "1"/"0" — cap caràcter especial
                    val esAdminParam = if (operari.esAdmin) "1" else "0"

                    // FIX 2: usem "_" com a placeholder quan no hi ha avatar
                    //        Uri.encode("") → "" → barra final → ruta no trobada
                    val avatarEncodat = Uri.encode(
                        if (!operari.avatar.isNullOrBlank()) "$mediaBaseUrl${operari.avatar}"
                        else "_"
                    )

                    navController.navigate(
                        "${Routes.HOME}/${operari.id}" +
                                "/${Uri.encode(operari.nomComplet)}" +
                                "/$esAdminParam" +
                                "/$avatarEncodat"
                    ) {
                        popUpTo(Routes.IDENTIFICACIO) { inclusive = true }
                    }
                },
                onConfiguracio = { navController.navigate(Routes.CONFIGURACIO) }
            )
        }

        composable(Routes.HOME_ROUTE) { backStackEntry ->
            val nomUsuari = backStackEntry.arguments?.getString("nomUsuari") ?: ""

            // FIX: derivem el rol a partir del booleà — mai hi haurà '/' al path
            val esAdmin   = backStackEntry.arguments?.getString("esAdmin") == "1"
            val rolUsuari = if (esAdmin) "Responsable" else "Treballador/a"

            // FIX: "_" és el placeholder → tractarem com a null (sense avatar)
            val avatarUrl = backStackEntry.arguments?.getString("avatarUrl")
                ?.takeIf { it != "_" && it.isNotBlank() }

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
                onIniciarLot   = {},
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
                onIniciarLot   = {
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
                onBack    = { navController.popBackStack() }
            )
        }
    }
}