package cat.copernic.easytraza.albaraproveidor.ui.view

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import android.Manifest
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.core.content.ContextCompat
import androidx.core.content.FileProvider
import cat.copernic.easytraza.albaraproveidor.ui.viewmodel.AlbaraFormulariEstat
import cat.copernic.easytraza.albaraproveidor.ui.viewmodel.AlbaraProveidorUiState
import cat.copernic.easytraza.albaraproveidor.ui.viewmodel.AlbaraProveidorViewModel
import cat.copernic.easytraza.albaraproveidor.ui.viewmodel.LiniaFormulariEstat
import cat.copernic.easytraza.core.ViewModelFactory
import cat.copernic.easytraza.core.composables.LoadingIndicator
import cat.copernic.easytraza.model.MaterialPrimeraResumDto
import cat.copernic.easytraza.model.ProviderResumDto
import cat.copernic.easytraza.core.network.toMultipartPart
import cat.copernic.easytraza.ip.data.repository.SettingsRepository
import java.io.File
import androidx.compose.foundation.clickable
import androidx.compose.material.icons.filled.DateRange
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.rememberDatePickerState



private val ColorAmber800 = Color(0xFF78350F)
private val ColorErrorFons = Color(0xFFFFEBEE)
private val ColorErrorText = Color(0xFFB71C1C)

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
    val proveidors by viewModel.proveidors.collectAsState()
    val materiesPrimeres by viewModel.materiesPrimeres.collectAsState()
    val context = LocalContext.current

    var fotoUri by remember { mutableStateOf<Uri?>(null) }

    fun crearUriFotoTemporal(): Uri {
        val fitxer = File(
            File(context.cacheDir, "images").also { it.mkdirs() },
            "foto_albara_${System.currentTimeMillis()}.jpg"
        )
        return FileProvider.getUriForFile(context, "cat.copernic.easytraza.fileprovider", fitxer)
    }

    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { fotaPresa ->
        if (fotaPresa) fotoUri?.let { viewModel.processarOcr(it.toMultipartPart(context)) }
    }

    val permisLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedit ->
        if (concedit) {
            fotoUri = crearUriFotoTemporal()
            cameraLauncher.launch(fotoUri!!)
        } else {
            Toast.makeText(context, "Cal permís de càmera per fer la foto de l'albarà", Toast.LENGTH_LONG).show()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(androidx.compose.ui.res.stringResource(cat.copernic.easytraza.R.string.nou_albara_proveidor)) },
                navigationIcon = {
                    IconButton(onClick = { viewModel.resetState(); onNavigateBack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Tornar", tint = Color.White)
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = ColorAmber800,
                    titleContentColor = Color.White
                )
            )
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding).fillMaxSize()) {
            when (val state = uiState) {
                is AlbaraProveidorUiState.Idle -> ContingutIdle(
                    onFerFoto = {
                        val permisOk = ContextCompat.checkSelfPermission(
                            context, Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED
                        if (permisOk) {
                            fotoUri = crearUriFotoTemporal()
                            cameraLauncher.launch(fotoUri!!)
                        } else {
                            permisLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                    onEntradaManual = viewModel::iniciarEntradaManual
                )
                is AlbaraProveidorUiState.Loading -> LoadingIndicator(missatge = state.missatge.asString())
                is AlbaraProveidorUiState.Editing -> ContingutEditing(
                    formulari = state.formulari,
                    proveidors = proveidors,
                    materiesPrimeres = materiesPrimeres,
                    onDataCanviada = viewModel::onDataRecepcioCanviada,
                    onProveidorSeleccionat = viewModel::onProveidorSeleccionat,
                    onMpSeleccionada = viewModel::onMpSeleccionada,
                    onLiniaCanviada = viewModel::onLiniaCanviada,
                    onAfegirLinia = viewModel::afegirLinia,
                    onEliminarLinia = viewModel::eliminarLinia,
                    onDesar = viewModel::desarAlbara,
                    onCancel = viewModel::resetState
                )
                is AlbaraProveidorUiState.Desat -> ContingutDesat(
                    albaraId = state.albaraId,
                    onTornar = { viewModel.resetState(); onNavigateBack() }
                )
                is AlbaraProveidorUiState.Error -> ContingutError(
                    missatge = state.missatge.asString(),
                    onRetry = viewModel::resetState
                )
            }
        }
    }
}

// ── Pantalla inicial ──────────────────────────────────────────────────────────

@Composable
private fun ContingutIdle(onFerFoto: () -> Unit, onEntradaManual: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Com vols introduir l'albarà?",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 32.dp)
        )
        BotoOpcioAlbara(
            text = "Fer foto", subtext = "Escanejar amb OCR",
            icon = Icons.Default.CameraAlt, color = Color(0xFF1D4ED8),
            subtextColor = Color(0xFF93C5FD), onClick = onFerFoto
        )
        Spacer(modifier = Modifier.height(16.dp))
        BotoOpcioAlbara(
            text = "Entrada manual", subtext = "Introduir les dades a mà",
            icon = Icons.Default.Edit, color = ColorAmber800,
            subtextColor = Color(0xFFFCD34D), onClick = onEntradaManual
        )
    }
}

@Composable
private fun BotoOpcioAlbara(
    text: String, subtext: String, icon: ImageVector,
    color: Color, subtextColor: Color, onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(100.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color),
        shape = MaterialTheme.shapes.large
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(imageVector = icon, contentDescription = null, modifier = Modifier.size(36.dp))
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(text = text, fontSize = 16.sp, fontWeight = FontWeight.Medium)
                Text(text = subtext, fontSize = 12.sp, color = subtextColor)
            }
        }
    }
}

// ── Formulari d'edició ────────────────────────────────────────────────────────

@Composable
private fun ContingutEditing(
    formulari: AlbaraFormulariEstat,
    proveidors: List<ProviderResumDto>,
    materiesPrimeres: List<MaterialPrimeraResumDto>,
    onDataCanviada: (String) -> Unit,
    onProveidorSeleccionat: (String) -> Unit,
    onMpSeleccionada: (Int, Long) -> Unit,
    onLiniaCanviada: (Int, (LiniaFormulariEstat) -> LiniaFormulariEstat) -> Unit,
    onAfegirLinia: () -> Unit,
    onEliminarLinia: (Int) -> Unit,
    onDesar: () -> Unit,
    onCancel: () -> Unit
) {
    val hiHaEntitatsNoves = formulari.proveidorNou || formulari.linies.any { it.materiaPrimeraNova }
    // Pot desar si tots els desplegables estan seleccionats
    val potDesar = formulari.proveidorId != null && formulari.linies.all { it.materiaPrimeraId != null }

    LazyColumn(
        modifier = Modifier.fillMaxSize().padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Avís OCR: entitats no trobades però s'hi pot seleccionar manualment
        if (hiHaEntitatsNoves) {
            item { BannerEntitatsNoTrobades(formulari = formulari) }
        }

        item {
            SelectorData(
                dataActual = formulari.dataRecepcio,
                onDataSeleccionada = onDataCanviada
            )
        }

        // Desplegable de proveïdor
        item {
            DropdownSeleccioString(
                label = "Proveïdor",
                opcions = proveidors,
                seleccionatId = formulari.proveidorId,
                etiqueta = { p -> "${p.cif} — ${p.nom}" },
                id = { p -> p.cif },
                hiHaError = formulari.proveidorId == null,
                missatgeError = "Selecciona un proveïdor",
                onSeleccio = onProveidorSeleccionat
            )
        }

        item {
            Text(
                text = "Lots",
                style = MaterialTheme.typography.titleMedium,
                modifier = Modifier.padding(top = 4.dp)
            )
        }

        itemsIndexed(formulari.linies) { index, linia ->
            TarjetaLiniaEditable(
                linia = linia,
                materiesPrimeres = materiesPrimeres,
                mostrarEliminar = formulari.linies.size > 1,
                onIdLotCanviat = { onLiniaCanviada(index) { l -> l.copy(idLot = it) } },
                onMpSeleccionada = { onMpSeleccionada(index, it) },
                onQuantitatCanviada = { onLiniaCanviada(index) { l -> l.copy(quantitat = it) } },
                onUnitsCanviades = { onLiniaCanviada(index) { l -> l.copy(unitats = it) } },
                onEliminar = { onEliminarLinia(index) }
            )
        }

        item {
            OutlinedButton(onClick = onAfegirLinia, modifier = Modifier.fillMaxWidth()) {
                Text(androidx.compose.ui.res.stringResource(cat.copernic.easytraza.R.string.afegir_linia))
            }
        }

        item {
            Button(
                onClick = onDesar,
                enabled = potDesar,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = ColorAmber800)
            ) {
                Text(androidx.compose.ui.res.stringResource(cat.copernic.easytraza.R.string.desar_albara))
            }
        }

        item {
            OutlinedButton(onClick = onCancel, modifier = Modifier.fillMaxWidth()) {
                Text(if (formulari.esManual) "Cancel·lar" else "Nou escaneig")
            }
        }
    }
}

// ── Targeta de línia ──────────────────────────────────────────────────────────

@Composable
private fun TarjetaLiniaEditable(
    linia: LiniaFormulariEstat,
    materiesPrimeres: List<MaterialPrimeraResumDto>,
    mostrarEliminar: Boolean,
    onIdLotCanviat: (String) -> Unit,
    onMpSeleccionada: (Long) -> Unit,
    onQuantitatCanviada: (String) -> Unit,
    onUnitsCanviades: (String) -> Unit,
    onEliminar: () -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = if (linia.materiaPrimeraNova) ColorErrorFons
            else MaterialTheme.colorScheme.surfaceVariant
        )
    ) {
        Column(modifier = Modifier.padding(12.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            if (mostrarEliminar) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    IconButton(onClick = onEliminar) {
                        Icon(Icons.Default.Delete, contentDescription = "Eliminar línia", tint = ColorErrorText)
                    }
                }
            }

            OutlinedTextField(
                value = linia.idLot,
                onValueChange = onIdLotCanviat,
                label = { Text(androidx.compose.ui.res.stringResource(cat.copernic.easytraza.R.string.id_lot_label)) },
                modifier = Modifier.fillMaxWidth(),
                singleLine = true
            )

            // Desplegable de matèria primera
            DropdownSeleccio(
                label = "Matèria primera",
                opcions = materiesPrimeres,
                seleccionatId = linia.materiaPrimeraId,
                etiqueta = { mp -> mp.nom },
                id = { mp -> mp.id },
                hiHaError = linia.materiaPrimeraId == null,
                missatgeError = "Selecciona una matèria primera",
                onSeleccio = onMpSeleccionada
            )

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = linia.quantitat,
                    onValueChange = onQuantitatCanviada,
                    label = { Text(androidx.compose.ui.res.stringResource(cat.copernic.easytraza.R.string.quantitat_label)) },
                    modifier = Modifier.weight(2f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
                OutlinedTextField(
                    value = linia.unitats,
                    onValueChange = onUnitsCanviades,
                    label = { Text(androidx.compose.ui.res.stringResource(cat.copernic.easytraza.R.string.unitats_label)) },
                    modifier = Modifier.weight(1f),
                    singleLine = true
                )
            }
        }
    }
}

// ── Component genèric de desplegable ─────────────────────────────────────────

/**
 * Desplegable reutilitzable per seleccionar un element d'una llista tipada.
 * Funciona tant per a proveïdors com per a matèries primeres (o qualsevol entitat futura).
 *
 * @param T        tipus de l'element del catàleg.
 * @param label    etiqueta del camp.
 * @param opcions  llista d'elements disponibles.
 * @param seleccionatId ID de l'element actualment seleccionat, o null si cap.
 * @param etiqueta funció que converteix un element en el text que es mostra.
 * @param id       funció que extreu l'ID de l'element.
 * @param hiHaError true si el camp és obligatori i no té selecció.
 * @param missatgeError text del missatge d'error.
 * @param onSeleccio callback quan l'usuari tria un element, rep el seu ID.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> DropdownSeleccio(
    label: String,
    opcions: List<T>,
    seleccionatId: Long?,
    etiqueta: (T) -> String,
    id: (T) -> Long,
    hiHaError: Boolean,
    missatgeError: String,
    onSeleccio: (Long) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val textSeleccionat = opcions.firstOrNull { id(it) == seleccionatId }
        ?.let { etiqueta(it) }
        ?: ""

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = textSeleccionat,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            isError = hiHaError,
            modifier = Modifier.menuAnchor().fillMaxWidth(),
            singleLine = true,
            supportingText = if (hiHaError) {
                { Text(missatgeError, color = ColorErrorText) }
            } else null
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            opcions.forEach { opcio ->
                DropdownMenuItem(
                    text = { Text(etiqueta(opcio)) },
                    onClick = {
                        onSeleccio(id(opcio))
                        expanded = false
                    }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun <T> DropdownSeleccioString(
    label: String,
    opcions: List<T>,
    seleccionatId: String?,
    etiqueta: (T) -> String,
    id: (T) -> String,
    hiHaError: Boolean,
    missatgeError: String,
    onSeleccio: (String) -> Unit
) {
    var expanded by remember { mutableStateOf(false) }
    val textSeleccionat = opcions.firstOrNull { id(it) == seleccionatId }
        ?.let { etiqueta(it) }
        ?: ""

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = !expanded },
        modifier = Modifier.fillMaxWidth()
    ) {
        OutlinedTextField(
            value = textSeleccionat,
            onValueChange = {},
            readOnly = true,
            label = { Text(label) },
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = expanded) },
            isError = hiHaError,
            modifier = Modifier.menuAnchor().fillMaxWidth(),
            singleLine = true,
            supportingText = if (hiHaError) {
                { Text(missatgeError, color = ColorErrorText) }
            } else null
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            opcions.forEach { opcio ->
                DropdownMenuItem(
                    text = { Text(etiqueta(opcio)) },
                    onClick = {
                        onSeleccio(id(opcio))
                        expanded = false
                    }
                )
            }
        }
    }
}


// ── Estats finals ─────────────────────────────────────────────────────────────

@Composable
private fun ContingutDesat(albaraId: Long, onTornar: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "✓ Albarà #$albaraId desat correctament",
            style = MaterialTheme.typography.titleMedium,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        Button(
            onClick = onTornar,
            modifier = Modifier.fillMaxWidth(),
            colors = ButtonDefaults.buttonColors(containerColor = ColorAmber800)
        ) { Text(androidx.compose.ui.res.stringResource(cat.copernic.easytraza.R.string.tornar_inici)) }
    }
}

@Composable
private fun ContingutError(missatge: String, onRetry: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = missatge,
            color = MaterialTheme.colorScheme.error,
            style = MaterialTheme.typography.bodyMedium,
            modifier = Modifier.padding(bottom = 24.dp)
        )
        Button(onClick = onRetry) { Text(androidx.compose.ui.res.stringResource(cat.copernic.easytraza.R.string.reintentar)) }
    }
}

/**
 * Banner d'avís que distingeix entre errors tècnics i entitats no trobades a la BD.
 * Quan les entitats no existeixen, llista els noms que va llegir l'OCR per facilitar
 * la tasca a l'administrador que les hagi de crear des del panell web.
 */
@Composable
private fun BannerEntitatsNoTrobades(formulari: AlbaraFormulariEstat) {
    val mpNoTrobades = formulari.linies
        .filter { it.materiaPrimeraNova && it.nomMateriaPrimeraOcr.isNotBlank() }
        .map { it.nomMateriaPrimeraOcr }
        .distinct()

    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color(0xFFFFF8E1))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Warning, contentDescription = null, tint = Color(0xFFF57F17))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Les entitats següents no existeixen al sistema",
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Medium,
                    color = Color(0xFF5D4037)
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = "Cal que un administrador les creï des del panell web abans de continuar.",
                style = MaterialTheme.typography.bodySmall,
                color = Color(0xFF5D4037)
            )
            if (formulari.proveidorNou && formulari.nomProveidorOcr.isNotBlank()) {
                Spacer(modifier = Modifier.height(6.dp))
                Text(
                    text = "• Proveïdor: ${formulari.nomProveidorOcr}",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF5D4037)
                )
            }
            mpNoTrobades.forEach { nom ->
                Text(
                    text = "• Matèria primera: $nom",
                    style = MaterialTheme.typography.bodySmall,
                    color = Color(0xFF5D4037)
                )
            }
        }
    }
}

/**
 * Camp de data amb DatePickerDialog integrat.
 * Mostra la data en format dd/MM/yyyy, que és el que accepta el backend.
 *
 * @param dataActual       data actual en format dd/MM/yyyy, o buit si no n'hi ha.
 * @param onDataSeleccionada callback amb la nova data en format dd/MM/yyyy.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun SelectorData(
    dataActual: String,
    onDataSeleccionada: (String) -> Unit
) {
    var mostrarPicker by remember { mutableStateOf(false) }

    // Converteix la data actual a milisegons per preseleccionar-la al picker
    val initialMillis = remember(dataActual) {
        runCatching {
            val format = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
            format.parse(dataActual)?.time
        }.getOrNull()
    }

    val pickerState = rememberDatePickerState(
        initialSelectedDateMillis = initialMillis ?: System.currentTimeMillis()
    )

    OutlinedTextField(
        value = dataActual,
        onValueChange = {},
        readOnly = true,
        label = { Text(androidx.compose.ui.res.stringResource(cat.copernic.easytraza.R.string.data_recepcio_label)) },
        trailingIcon = {
            IconButton(onClick = { mostrarPicker = true }) {
                Icon(
                    imageVector = Icons.Default.DateRange,
                    contentDescription = "Seleccionar data"
                )
            }
        },
        modifier = Modifier
            .fillMaxWidth()
            .clickable { mostrarPicker = true },
        singleLine = true
    )

    if (mostrarPicker) {
        DatePickerDialog(
            onDismissRequest = { mostrarPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        val format = java.text.SimpleDateFormat("dd/MM/yyyy", java.util.Locale.getDefault())
                        // Creem la data en UTC per evitar desfasaments de zona horària
                        val calendar = java.util.Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
                        calendar.timeInMillis = millis
                        onDataSeleccionada(format.format(calendar.time))
                    }
                    mostrarPicker = false
                }) { Text(androidx.compose.ui.res.stringResource(cat.copernic.easytraza.R.string.acceptar)) }
            },
            dismissButton = {
                TextButton(onClick = { mostrarPicker = false }) { Text(androidx.compose.ui.res.stringResource(cat.copernic.easytraza.R.string.cancelar)) }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}