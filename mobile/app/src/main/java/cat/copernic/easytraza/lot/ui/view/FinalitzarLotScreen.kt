package cat.copernic.easytraza.lot.ui.view

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckBox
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

private val ColorAmber800 = Color(0xFF78350F)
private val ColorAmber50  = Color(0xFFFFFBEB)

/** Pantalla per finalitzar un lot (RF11). Flux: llista OBERT → confirmació → èxit. */
@Composable
fun FinalitzarLotScreen(
    settingsRepository: SettingsRepository,
    onNavigateBack: () -> Unit
) {
    val vm = viewModel<LotViewModel>(factory = ViewModelFactory { LotViewModel(settingsRepository) })
    val estat by vm.estat.collectAsState()

    LaunchedEffect(Unit) { vm.carregarLotsObert() }

    Scaffold(
        containerColor = ColorAmber50,
        topBar = {
            FinalitzarTopBar(onNavigateBack = onNavigateBack)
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
    Column(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        Text("Confirmar finalització de lot", fontSize = 20.sp, fontWeight = FontWeight.Bold)
        LotDetallCard(lot = lot, color = ColorAmber800)
        Spacer(modifier = Modifier.weight(1f))
        Button(
            onClick = onConfirmar,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = ColorAmber800)
        ) {
            Icon(Icons.Default.CheckBox, contentDescription = null)
            Spacer(modifier = Modifier.width(8.dp))
            Text("Finalitzar lot")
        }
        OutlinedButton(onClick = onCancelar, modifier = Modifier.fillMaxWidth()) {
            Text("Cancel·lar")
        }
    }
}