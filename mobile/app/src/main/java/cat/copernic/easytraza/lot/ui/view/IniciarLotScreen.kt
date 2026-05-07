package cat.copernic.easytraza.lot.ui.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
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

private val ColorGreen700 = Color(0xFF15803D)
private val ColorGreen50  = Color(0xFFF0FDF4)

/** Pantalla per iniciar un lot (RF10). Flux: llista EN_ESTOC → confirmació → èxit. */
@Composable
fun IniciarLotScreen(
    settingsRepository: SettingsRepository,
    onNavigateBack: () -> Unit
) {
    val vm = viewModel<LotViewModel>(factory = ViewModelFactory { LotViewModel(settingsRepository) })
    val estat by vm.estat.collectAsState()

    LaunchedEffect(Unit) { vm.carregarLotsEstoc() }

    Scaffold(
        containerColor = ColorGreen50,
        topBar = {
            IniciarTopBar(onNavigateBack = onNavigateBack)
        }
    ) { padding ->
        Box(modifier = Modifier.fillMaxSize().padding(padding)) {
            when (val s = estat) {
                is LotUiState.Idle, LotUiState.Loading -> LoadingIndicator()
                is LotUiState.Llistat -> LlistatLotsContent(
                    lots = s.lots,
                    missatgeUit = "No hi ha lots en estoc disponibles.",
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
                    missatge = "Lot «${s.lot.idLot}» iniciat correctament.",
                    color = ColorGreen700,
                    onTornar = onNavigateBack
                )
                is LotUiState.Error -> ErrorContent(
                    missatge = s.missatge,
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
        title = { Text("Iniciar lot", color = Color.White) },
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
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Confirmar inici de lot", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        LotDetallCard(lot = lot, color = ColorGreen700)

        if (lotConflicte != null) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xFFFEF2F2)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(12.dp)) {
                    Text(
                        "⚠ Lot OBERT de la mateixa matèria primera",
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFFB91C1C)
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Lot «${lotConflicte.idLot}» serà tancat automàticament.", fontSize = 13.sp)
                }
            }
        }

        Spacer(modifier = Modifier.weight(1f))
        Button(
            onClick = onConfirmar,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = ColorGreen700)
        ) {
            Icon(Icons.Default.PlayArrow, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Iniciar lot")
        }
        OutlinedButton(onClick = onCancelar, modifier = Modifier.fillMaxWidth()) {
            Text("Cancel·lar")
        }
    }
}