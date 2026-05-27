package cat.copernic.easytraza.lot.ui.view

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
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
import androidx.compose.material.icons.filled.CheckBox
import androidx.compose.material.icons.filled.Layers
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.ui.res.stringResource

private val ColorGreen700 = Color(0xFF15803D)
private val ColorGreen50  = Color(0xFFF0FDF4)

/** Pantalla per iniciar un lot (RF10). Flux: llista EN_ESTOC → confirmació → èxit. */
@Composable
fun IniciarLotScreen(
    settingsRepository: SettingsRepository,
    onNavigateBack: () -> Unit,
    onIniciarLot: () -> Unit,
    onFinalitzarLot: () -> Unit
) {
    val vm = viewModel<LotViewModel>(factory = ViewModelFactory { LotViewModel(settingsRepository) })
    val estat by vm.estat.collectAsState()

    LaunchedEffect(Unit) { vm.carregarLotsEstoc() }

    Scaffold(
        containerColor = ColorGreen50,
        topBar = {
            IniciarTopBar(onNavigateBack = onNavigateBack)
        },
        bottomBar = {
            NavigationBar(containerColor = Color.White) {
                NavigationBarItem(
                    selected = false,
                    onClick = onNavigateBack,
                    icon = { Icon(Icons.Default.Layers, contentDescription = null) },
                    label = { Text(stringResource(cat.copernic.easytraza.R.string.inici)) },
                    colors = NavigationBarItemDefaults.colors(indicatorColor = ColorGreen50)
                )
                NavigationBarItem(
                    selected = true,
                    onClick = {},
                    icon = { Icon(Icons.Default.PlayArrow, contentDescription = null) },
                    label = { Text(stringResource(cat.copernic.easytraza.R.string.iniciar_lot)) },
                    colors = NavigationBarItemDefaults.colors(indicatorColor = ColorGreen50)
                )
                NavigationBarItem(
                    selected = false,
                    onClick = onFinalitzarLot,
                    icon = { Icon(Icons.Default.CheckBox, contentDescription = null) },
                    label = { Text(stringResource(cat.copernic.easytraza.R.string.finalitzar_lot)) },
                    colors = NavigationBarItemDefaults.colors(indicatorColor = ColorGreen50)
                )
            }
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (val s = estat) {
                is LotUiState.Idle, LotUiState.Loading -> LoadingIndicator()
                is LotUiState.Llistat -> LlistatLotsContent(
                    lots = s.lots,
                    missatgeUit = stringResource(cat.copernic.easytraza.R.string.no_lots_estoc),
                    colorBoto = ColorGreen700,
                    onSeleccionar = { vm.seleccionarPerIniciar(it) }
                )
                is LotUiState.ConfirmacioIniciar -> ConfirmacioIniciarContent(
                    lot = s.lot,
                    lotConflicte = s.lotConflicte,
                    onConfirmar = { vm.confirmarIniciar(s.lot.id) },
                    onCancelar = { vm.carregarLotsEstoc() }
                )
                is LotUiState.LotActualitzat -> ResultatContent(
                    missatge = stringResource(cat.copernic.easytraza.R.string.lot_iniciat_correctament, s.lot.idLot),
                    color = ColorGreen700,
                    onTornar = onNavigateBack
                )
                is LotUiState.Error -> ErrorContent(
                    missatge = s.missatge.asString(),
                    onReintentar = { vm.carregarLotsEstoc() }
                )
                else -> {}
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun IniciarTopBar(onNavigateBack: () -> Unit) {
    TopAppBar(
        title = { Text(stringResource(cat.copernic.easytraza.R.string.iniciar_lot), color = Color.White) },
        navigationIcon = {
            IconButton(onClick = onNavigateBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Tornar", tint = Color.White)
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = ColorGreen700)
    )
}

@Composable
private fun ConfirmacioIniciarContent(
    lot: LotDto,
    lotConflicte: LotDto?,
    onConfirmar: () -> Unit,
    onCancelar: () -> Unit
) {
    var mostrarDialog by remember { mutableStateOf(false) }

    if (mostrarDialog) {
        AlertDialog(
            onDismissRequest = { mostrarDialog = false },
            title = { Text(stringResource(cat.copernic.easytraza.R.string.confirmar_inici)) },
            text = {
                val text = if (lotConflicte != null)
                    stringResource(cat.copernic.easytraza.R.string.confirmar_iniciar_text_conflicte, lot.idLot, lotConflicte.idLot)
                else
                    stringResource(cat.copernic.easytraza.R.string.confirmar_iniciar_text_simple, lot.idLot)
                Text(text)
            },
            confirmButton = {
                Button(
                    onClick = {
                        mostrarDialog = false
                        onConfirmar()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = ColorGreen700)
                ) { Text(stringResource(cat.copernic.easytraza.R.string.iniciar)) }
            },
            dismissButton = {
                OutlinedButton(onClick = { mostrarDialog = false }) { Text(stringResource(cat.copernic.easytraza.R.string.cancelar)) }
            }
        )
    }

    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text(stringResource(cat.copernic.easytraza.R.string.detall_lot), fontSize = 20.sp, fontWeight = FontWeight.Bold)
        LotDetallCard(lot = lot, color = ColorGreen700)

        if (lotConflicte != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        stringResource(cat.copernic.easytraza.R.string.advertencia_lot_obert),
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFB91C1C)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(stringResource(cat.copernic.easytraza.R.string.lot_conflicte_tancat_auto, lotConflicte.idLot), fontSize = 13.sp)
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))

        Button(
            onClick = { mostrarDialog = true },
            modifier = Modifier.fillMaxWidth().height(64.dp),
            colors = ButtonDefaults.buttonColors(containerColor = ColorGreen700),
            shape = MaterialTheme.shapes.large
        ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null, modifier = Modifier.size(28.dp))
            Spacer(modifier = Modifier.width(10.dp))
            Text(stringResource(cat.copernic.easytraza.R.string.iniciar_lot), fontSize = 18.sp, fontWeight = FontWeight.Bold)
        }

        OutlinedButton(
            onClick = onCancelar,
            modifier = Modifier.fillMaxWidth().height(56.dp),
            shape = MaterialTheme.shapes.large,
            border = BorderStroke(2.dp, ColorGreen700)
        ) {
            Text(stringResource(cat.copernic.easytraza.R.string.cancelar), fontSize = 16.sp, color = ColorGreen700, fontWeight = FontWeight.Medium)
        }
    }
}