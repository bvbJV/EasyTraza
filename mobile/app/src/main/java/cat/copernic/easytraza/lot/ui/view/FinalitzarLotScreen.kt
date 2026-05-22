package cat.copernic.easytraza.lot.ui.view

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import cat.copernic.easytraza.core.ViewModelFactory
import cat.copernic.easytraza.core.composables.LoadingIndicator
import cat.copernic.easytraza.ip.data.repository.SettingsRepository
import cat.copernic.easytraza.lot.model.LotDto
import cat.copernic.easytraza.lot.ui.viewmodel.LotUiState
import cat.copernic.easytraza.lot.ui.viewmodel.LotViewModel
import androidx.compose.foundation.BorderStroke
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults


private val ColorAmber800 = Color(0xFF78350F)
private val ColorAmber50  = Color(0xFFFFFBEB)

/** Pantalla per finalitzar un lot (RF11). Flux: llista OBERT → confirmació → èxit. */
@Composable
fun FinalitzarLotScreen(
    settingsRepository: SettingsRepository,
    onNavigateBack: () -> Unit,
    onIniciarLot: () -> Unit,
    onFinalitzarLot: () -> Unit
) {
    val vm = viewModel<LotViewModel>(factory = ViewModelFactory { LotViewModel(settingsRepository) })
    val estat by vm.estat.collectAsState()

    LaunchedEffect(Unit) { vm.carregarLotsObert() }

    Scaffold(
        containerColor = ColorAmber50,
        topBar = {
            FinalitzarTopBar(onNavigateBack = onNavigateBack)
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateBack,
                    icon = { Icon(Icons.Default.Layers, contentDescription = null) },
                    label = { Text("Inici") },
                    colors = NavigationBarItemDefaults.colors(indicatorColor = ColorAmber50)
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onIniciarLot,
                    icon = { Icon(Icons.Default.PlayArrow, contentDescription = null) },
                    label = { Text("Iniciar lot") },
                    colors = NavigationBarItemDefaults.colors(indicatorColor = ColorAmber50)
                )
                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = { Icon(Icons.Default.CheckBox, contentDescription = null) },
                    label = { Text("Finalitzar lot") },
                    colors = NavigationBarItemDefaults.colors(indicatorColor = ColorAmber50)
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (val s = estat) {
                is LotUiState.Idle, LotUiState.Loading -> LoadingIndicator()
                is LotUiState.Llistat -> LlistatLotsContent(
                    lots = s.lots,
                    missatgeUit = "No hi ha lots oberts per finalitzar.",
                    colorBoto = ColorAmber800,
                    onSeleccionar = { vm.seleccionarPerFinalitzar(it) }
                )
                is LotUiState.ConfirmacioFinalitzar -> ConfirmacioFinalitzarContent(
                    lot = s.lot,
                    onConfirmar = { vm.confirmarFinalitzar(s.lot.id) },
                    onCancelar = { vm.carregarLotsObert() }
                )
                is LotUiState.LotActualitzat -> ResultatContent(
                    missatge = "Lot «${s.lot.idLot}» finalitzat correctament.",
                    color = ColorAmber800,
                    onTornar = onNavigateBack
                )
                is LotUiState.Error -> ErrorContent(
                    missatge = s.missatge,
                    onReintentar = { vm.carregarLotsObert() }
                )
                else -> {}
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun FinalitzarTopBar(onNavigateBack: () -> Unit) {
    TopAppBar(
        title = { Text("Finalitzar lot", color = Color.White) },
        navigationIcon = {
            IconButton(onClick = onNavigateBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Tornar", tint = Color.White)
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = ColorAmber800)
    )
}

@Composable
private fun ConfirmacioFinalitzarContent(
    lot: LotDto,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit
) {
    var mostrarDialog by remember { mutableStateOf(false) }

    if (mostrarDialog) {
        AlertDialog(
            onDismissRequest = { mostrarDialog = false },
            title = { Text("Confirmar finalització") },
            text = { Text("Es finalitzarà el lot «${lot.idLot}». Aquesta acció no es pot desfer. Vols continuar?") },
            confirmButton = {
                Button(
                    onClick = {
                        mostrarDialog = false
                        onConfirmar()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ColorAmber800)
                ) { Text("Finalitzar") }
            },
            dismissButton = {
                OutlinedButton(onClick = { mostrarDialog = false }) { Text("Cancel·lar") }
            }
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Detall del lot", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        LotDetallCard(lot = lot, color = ColorAmber800)

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = { mostrarDialog = true },
            modifier = Modifier.fillMaxWidth().height(64.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ColorAmber800),
            shape = MaterialTheme.shapes.large
        ) {
            Icon(Icons.Default.CheckBox, contentDescription = null, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text("Finalitzar lot", fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        OutlinedButton(
            onClick = onCancelar,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = MaterialTheme.shapes.large,
            border = BorderStroke(2.dp, ColorAmber800)
        ) {
            Text("Cancel·lar", fontSize = 16.sp, color = ColorAmber800, fontWeight = FontWeight.Medium)
        }
    }
}