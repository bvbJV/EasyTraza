package cat.copernic.easytraza.albaraproveidor.ui.view

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import cat.copernic.easytraza.albaraproveidor.ui.viewmodel.AlbaraFormulariEstat
import cat.copernic.easytraza.albaraproveidor.ui.viewmodel.AlbaraProveidorUiState
import cat.copernic.easytraza.albaraproveidor.ui.viewmodel.AlbaraProveidorViewModel
import cat.copernic.easytraza.albaraproveidor.ui.viewmodel.LiniaFormulariEstat
import cat.copernic.easytraza.core.ViewModelFactory
import cat.copernic.easytraza.core.composables.LoadingIndicator
import cat.copernic.easytraza.core.network.toMultipartPart
import cat.copernic.easytraza.ip.data.repository.SettingsRepository

private val ColorAmber800 = Color(0xFF78350F)
private val ColorErrorFons = Color(0xFFFFEBEE)
private val ColorErrorText = Color(0xFFB71C1C)

/**
 * Pantalla per recepcionar un albarà de proveïdor via OCR.
 * Permet seleccionar una imatge, envia-la al backend, i mostra un formulari
 * editable amb les dades extretes. Avisa en vermell si el proveïdor o
 * alguna matèria primera no existeixen a la BD.
 *
 * @param settingsRepository repositori per obtenir la IP del servidor.
 * @param onNavigateBack callback per tornar a la pantalla anterior.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlbaraProveidorScreen(
    settingsRepository: SettingsRepository,
    onNavigateBack: () -> Unit
) {
    val viewModel: AlbaraProveidorViewModel = viewModel(
        factory = ViewModelFactory { AlbaraProveidorViewModel(settingsRepository) }
    )
    val uiState by viewModel.uiState.collectAsState()
    val context = LocalContext.current

    val galleryLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri ->
        uri?.let { viewModel.processarOcr(it.toMultipartPart(context)) }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Nou albarà de proveïdor") },
                navigationIcon = {
                    IconButton(onClick = { viewModel.resetState(); onNavigateBack() }) {
                        Icon(
                            Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = "Tornar",
                            tint = Color.White
                        )
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ColorAmber800,
                    titleContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Box(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            when (val state = uiState) {
                is AlbaraProveidorUiState.Idle -> ContingutIdle(
                    onPickImage = { galleryLauncher.launch("image/*") }
                )
                is AlbaraProveidorUiState.Loading -> LoadingIndicator()
                is AlbaraProveidorUiState.Editing -> ContingutEditing(
                    formulari = state.formulari,
                    onDataCanviada = viewModel::onDataRecepcioCanviada,
                    onNomProveidorCanviat = viewModel::onNomProveidorCanviat,
                    onCifProveidorCanviat = viewModel::onCifProveidorCanviat,
                    onLiniaCanviada = viewModel::onLiniaCanviada,
                    onNouEscaneig = viewModel::resetState
                )
                is AlbaraProveidorUiState.Error -> ContingutError(
                    missatge = state.missatge,
                    onRetry = viewModel::resetState
                )
            }
        }
    }
}

// ── Continguts per estat ──────────────────────────────────────────────────────

@Composable
private fun ContingutIdle(onPickImage: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Selecciona la imatge de l'albarà per iniciar l'escaneig OCR",
            style = MaterialTheme.typography.bodyLarge,
            modifier = Modifier.padding(bottom = 32.dp)
        )
        Button(
            onClick = onPickImage,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = ColorAmber800)
        ) {
            Text("Seleccionar imatge")
        }
    }
}

@Composable
private fun ContingutEditing(
    formulari: AlbaraFormulariEstat,
    onDataCanviada: (String) -> Unit,
    onNomProveidorCanviat: (String) -> Unit,
    onCifProveidorCanviat: (String) -> Unit,
    onLiniaCanviada: (Int, (LiniaFormulariEstat) -> LiniaFormulariEstat) -> Unit,
    onNouEscaneig: () -> Unit
) {
    val hiHaEntitatsNoves = formulari.proveidorNou || formulari.linies.any { it.materiaPrimeraNova }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        if (hiHaEntitatsNoves) {
            item {
                BannerAvis(missatge = construirMissatgeAvis(formulari))
            }
        }

        item {
            OutlinedTextField(
                value = formulari.dataRecepcio,
                onValueChange = onDataCanviada,
                label = { Text("Data de recepció") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
        }

        item {
            OutlinedTextField(
                value = formulari.nomProveidor,
                onValueChange = onNomProveidorCanviat,
                label = { Text("Nom del proveïdor") },
                modifier = Modifier.fillMaxWidth(),
                isError = formulari.proveidorNou,
                singleLine = true,
                supportingText = if (formulari.proveidorNou) {
                    { Text("No existeix a la BD", color = ColorErrorText) }
                } else null
            )
        }

        item {
            OutlinedTextField(
                value = formulari.cifProveidor,
                onValueChange = onCifProveidorCanviat,
                label = { Text("CIF del proveïdor") },
                modifier = Modifier.fillMaxWidth(),
                isError = formulari.proveidorNou,
                singleLine = true
            )
        }

        item {
            Text(
                text = "Lots identificats",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        itemsIndexed(formulari.linies) { index, linia ->
            TarjetaLiniaEditable(
                linia = linia,
                onIdLotCanviat = { onLiniaCanviada(index) { l -> l.copy(idLot = it) } },
                onNomMpCanviat = { onLiniaCanviada(index) { l -> l.copy(nomMateriaPrimera = it) } },
                onQuantitatCanviada = { onLiniaCanviada(index) { l -> l.copy(quantitat = it) } },
                onUnitsCanviades = { onLiniaCanviada(index) { l -> l.copy(unitats = it) } }
            )
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            OutlinedButton(
                onClick = onNouEscaneig,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Nou escaneig")
            }
        }
    }
}

@Composable
private fun ContingutError(missatge: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = missatge,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        Button(onClick = onRetry) {
            Text("Tornar a intentar")
        }
    }
}

// ── Components interns ────────────────────────────────────────────────────────

@Composable
private fun BannerAvis(missatge: String) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = ColorErrorFons)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(Icons.Default.Warning, contentDescription = null, tint = ColorErrorText)
            Spacer(modifier = Modifier.width(8.dp))
            Text(
                text = missatge,
                color = ColorErrorText,
                style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun TarjetaLiniaEditable(
    linia: LiniaFormulariEstat,
    onIdLotCanviat: (String) -> Unit,
    onNomMpCanviat: (String) -> Unit,
    onQuantitatCanviada: (String) -> Unit,
    onUnitsCanviades: (String) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (linia.materiaPrimeraNova) ColorErrorFons
            else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(
            modifier = Modifier.padding(12.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            OutlinedTextField(
                value = linia.idLot,
                onValueChange = onIdLotCanviat,
                label = { Text("ID Lot") },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )
            OutlinedTextField(
                value = linia.nomMateriaPrimera,
                onValueChange = onNomMpCanviat,
                label = { Text("Matèria primera") },
                modifier = Modifier.fillMaxWidth(),
                isError = linia.materiaPrimeraNova,
                singleLine = true,
                supportingText = if (linia.materiaPrimeraNova) {
                    { Text("No existeix a la BD", color = ColorErrorText) }
                } else null
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = linia.quantitat,
                    onValueChange = onQuantitatCanviada,
                    label = { Text("Quantitat") },
                    modifier = Modifier.weight(2f),
                    singleLine = true
                )
                OutlinedTextField(
                    value = linia.unitats,
                    onValueChange = onUnitsCanviades,
                    label = { Text("Unitats") },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }
        }
    }
}

// ── Helpers ───────────────────────────────────────────────────────────────────

private fun construirMissatgeAvis(formulari: AlbaraFormulariEstat): String {
    val proveidorNou = formulari.proveidorNou
    val mpNova = formulari.linies.any { it.materiaPrimeraNova }
    return when {
        proveidorNou && mpNova ->
            "El proveïdor i alguna matèria primera no existeixen a la BD. Contacta amb l'administrador."
        proveidorNou ->
            "El proveïdor no existeix a la BD. Contacta amb l'administrador."
        else ->
            "Alguna matèria primera no existeix a la BD. Contacta amb l'administrador."
    }
}