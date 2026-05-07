package cat.copernic.easytraza.albaraproveidor.ui.view

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import androidx.core.content.FileProvider
import java.io.File
// Afegeix aquests imports si no els tens ja:
import androidx.compose.material.icons.filled.CameraAlt
import androidx.compose.material.icons.filled.Edit
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
// ── Afegeix aquest import ──────────────────────────────────────────────────────
import android.content.pm.PackageManager
import android.widget.Toast
import androidx.core.content.ContextCompat
import android.Manifest

private val ColorAmber800 = Color(0xFF78350F)
private val ColorErrorFons = Color(0xFFFFEBEE)
private val ColorErrorText = Color(0xFFB71C1C)

/**
 * Pantalla per recepcionar un albarà de proveïdor.
 * Ofereix dues vies d'entrada: OCR (selecció d'imatge) i entrada manual.
 * En ambdós casos mostra un formulari editable i permet desar l'albarà al backend.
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

    // URI temporal on la càmera guardarà la foto.
    // remember manté el mateix URI mentre la composable viu (no es recrearà en cada recomposició).
    var fotoUri by remember { mutableStateOf<Uri?>(null) }

    /**
     * Crea un fitxer temporal al directori de cache i en retorna l'URI segur
     * via FileProvider, que la càmera del sistema pot escriure.
     */
    fun crearUriFotoTemporal(): Uri {
        val fitxer = File(
            File(context.cacheDir, "images").also { it.mkdirs() },
            "foto_albara_${System.currentTimeMillis()}.jpg"
        )
        return FileProvider.getUriForFile(
            context,
            "cat.copernic.easytraza.fileprovider",
            fitxer
        )
    }

    // TakePicture retorna true si la foto s'ha fet correctament.
    val cameraLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.TakePicture()
    ) { fotaPresa ->
        if (fotaPresa) {
            fotoUri?.let { viewModel.processarOcr(it.toMultipartPart(context)) }
        }
    }

    val permisLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { concedit ->
        if (concedit) {
            fotoUri = crearUriFotoTemporal()
            cameraLauncher.launch(fotoUri!!)
        } else {
            Toast.makeText(
                context,
                "Cal permís de càmera per fer la foto de l'albarà",
                Toast.LENGTH_LONG
            ).show()
        }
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
                    onFerFoto = {
                        // Comprova si el permís ja estava concedit
                        val permisOk = ContextCompat.checkSelfPermission(
                            context, Manifest.permission.CAMERA
                        ) == PackageManager.PERMISSION_GRANTED

                        if (permisOk) {
                            // Ja concedit: llança la càmera directament
                            fotoUri = crearUriFotoTemporal()
                            cameraLauncher.launch(fotoUri!!)
                        } else {
                            // No concedit: demana el permís (el launcher farà la resta)
                            permisLauncher.launch(Manifest.permission.CAMERA)
                        }
                    },
                    onEntradaManual = viewModel::iniciarEntradaManual
                )
                is AlbaraProveidorUiState.Loading -> LoadingIndicator()
                is AlbaraProveidorUiState.Editing -> ContingutEditing(
                    formulari = state.formulari,
                    onDataCanviada = viewModel::onDataRecepcioCanviada,
                    onNomProveidorCanviat = viewModel::onNomProveidorCanviat,
                    onCifProveidorCanviat = viewModel::onCifProveidorCanviat,
                    onProveidorIdCanviat = viewModel::onProveidorIdManualCanviat,
                    onLiniaCanviada = viewModel::onLiniaCanviada,
                    onLiniaIdMpCanviada = viewModel::onLiniaIdMpManualCanviada,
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
                    missatge = state.missatge,
                    onRetry = viewModel::resetState
                )
            }
        }
    }
}

// ── Continguts per estat ──────────────────────────────────────────────────────

/**
 * Pantalla inicial que ofereix les dues opcions d'entrada: càmera (OCR) i manual.
 * Els botons segueixen l'estil de la pantalla principal però amb mida reduïda.
 *
 * @param onFerFoto callback per obrir la càmera i fer la foto de l'albarà.
 * @param onEntradaManual callback per iniciar l'entrada manual sense imatge.
 */
@Composable
private fun ContingutIdle(
    onFerFoto: () -> Unit,
    onEntradaManual: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = "Com vols introduir l'albarà?",
            style = MaterialTheme.typography.titleMedium,
            modifier = Modifier.padding(bottom = 32.dp)
        )
        BotoOpcioAlbara(
            text = "Fer foto",
            subtext = "Escanejar amb OCR",
            icon = Icons.Default.CameraAlt,
            color = Color(0xFF1D4ED8),
            subtextColor = Color(0xFF93C5FD),
            onClick = onFerFoto
        )
        Spacer(modifier = Modifier.height(16.dp))
        BotoOpcioAlbara(
            text = "Entrada manual",
            subtext = "Introduir les dades a mà",
            icon = Icons.Default.Edit,
            color = ColorAmber800,
            subtextColor = Color(0xFFFCD34D),
            onClick = onEntradaManual
        )
    }
}

/**
 * Botó d'acció compacte per a la pantalla d'albarà.
 * Segueix l'estil de [BotoAccioPrincipal] de HomeScreen però amb icona
 * i alçada reduïdes per adaptar-se a una pantalla amb múltiples elements.
 *
 * @param text text principal del botó.
 * @param subtext text secundari descriptiu.
 * @param icon icona que representa l'acció.
 * @param color color de fons del botó.
 * @param subtextColor color del text secundari.
 * @param onClick callback quan es prem el botó.
 */
@Composable
private fun BotoOpcioAlbara(
    text: String,
    subtext: String,
    icon: ImageVector,
    color: Color,
    subtextColor: Color,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = Modifier
            .fillMaxWidth()
            .height(100.dp),
        colors = ButtonDefaults.buttonColors(containerColor = color),
        shape = MaterialTheme.shapes.large
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Start,
            modifier = Modifier.fillMaxWidth()
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(36.dp)
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column {
                Text(
                    text = text,
                    fontSize = 16.sp,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = subtext,
                    fontSize = 12.sp,
                    color = subtextColor
                )
            }
        }
    }
}

/**
 * Formulari editable per revisar les dades OCR o introduir-les manualment.
 * En mode manual ([AlbaraFormulariEstat.esManual]) apareixen camps addicionals
 * per als IDs de proveïdor i matèria primera, i botons per afegir/eliminar línies.
 *
 * @param formulari estat actual del formulari.
 * @param onDataCanviada callback quan canvia la data de recepció.
 * @param onNomProveidorCanviat callback quan canvia el nom del proveïdor.
 * @param onCifProveidorCanviat callback quan canvia el CIF del proveïdor.
 * @param onProveidorIdCanviat callback quan canvia l'ID manual del proveïdor.
 * @param onLiniaCanviada callback per modificar un camp d'una línia.
 * @param onLiniaIdMpCanviada callback per modificar l'ID manual de la MP d'una línia.
 * @param onAfegirLinia callback per afegir una nova línia buida.
 * @param onEliminarLinia callback per eliminar la línia de l'índex indicat.
 * @param onDesar callback per desar l'albarà al backend.
 * @param onCancel callback per descartar el formulari i tornar a l'estat Idle.
 */
@Composable
private fun ContingutEditing(
    formulari: AlbaraFormulariEstat,
    onDataCanviada: (String) -> Unit,
    onNomProveidorCanviat: (String) -> Unit,
    onCifProveidorCanviat: (String) -> Unit,
    onProveidorIdCanviat: (String) -> Unit,
    onLiniaCanviada: (Int, (LiniaFormulariEstat) -> LiniaFormulariEstat) -> Unit,
    onLiniaIdMpCanviada: (Int, String) -> Unit,
    onAfegirLinia: () -> Unit,
    onEliminarLinia: (Int) -> Unit,
    onDesar: () -> Unit,
    onCancel: () -> Unit
) {
    val hiHaEntitatsNoves = formulari.proveidorNou || formulari.linies.any { it.materiaPrimeraNova }
    val potDesar = !hiHaEntitatsNoves && formulari.proveidorId != null &&
            formulari.linies.all { it.materiaPrimeraId != null }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Banner d'avís per a entitats no trobades (OCR)
        if (hiHaEntitatsNoves) {
            item { BannerAvis(missatge = construirMissatgeAvis(formulari)) }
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

        // Camp d'ID de proveïdor: només visible en mode manual
        if (formulari.esManual) {
            item {
                OutlinedTextField(
                    value = formulari.proveidorId?.toString() ?: "",
                    onValueChange = onProveidorIdCanviat,
                    label = { Text("ID del proveïdor (BD)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = formulari.proveidorId == null,
                    supportingText = if (formulari.proveidorId == null) {
                        { Text("Introdueix l'ID del proveïdor", color = ColorErrorText) }
                    } else null
                )
            }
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
                esManual = formulari.esManual,
                mostrarEliminar = formulari.linies.size > 1,
                onIdLotCanviat = { onLiniaCanviada(index) { l -> l.copy(idLot = it) } },
                onNomMpCanviat = { onLiniaCanviada(index) { l -> l.copy(nomMateriaPrimera = it) } },
                onQuantitatCanviada = { onLiniaCanviada(index) { l -> l.copy(quantitat = it) } },
                onUnitsCanviades = { onLiniaCanviada(index) { l -> l.copy(unitats = it) } },
                onIdMpCanviada = { onLiniaIdMpCanviada(index, it) },
                onEliminar = { onEliminarLinia(index) }
            )
        }

        // Botó afegir línia: només en mode manual
        if (formulari.esManual) {
            item {
                OutlinedButton(
                    onClick = onAfegirLinia,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("+ Afegir línia")
                }
            }
        }

        item {
            Spacer(modifier = Modifier.height(8.dp))
            Button(
                onClick = onDesar,
                enabled = potDesar,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.buttonColors(containerColor = ColorAmber800)
            ) {
                Text("Desar albarà")
            }
        }

        item {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(if (formulari.esManual) "Cancel·lar" else "Nou escaneig")
            }
        }
    }
}

@Composable
private fun ContingutDesat(albaraId: Long, onTornar: () -> Unit) {
    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(24.dp),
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
        ) {
            Text("Tornar a l'inici")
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
            Text(text = missatge, color = ColorErrorText, style = MaterialTheme.typography.bodySmall)
        }
    }
}

/**
 * Targeta amb els camps editables d'una línia de lot.
 * En mode manual ([esManual]) mostra a més el camp de l'ID de matèria primera
 * i un botó per eliminar la línia (si n'hi ha més d'una).
 *
 * @param linia estat actual de la línia.
 * @param esManual true si el formulari és d'entrada manual.
 * @param mostrarEliminar true si s'ha de mostrar el botó d'eliminar.
 * @param onIdLotCanviat callback quan canvia l'ID de lot.
 * @param onNomMpCanviat callback quan canvia el nom de la matèria primera.
 * @param onQuantitatCanviada callback quan canvia la quantitat.
 * @param onUnitsCanviades callback quan canvien les unitats.
 * @param onIdMpCanviada callback quan canvia l'ID manual de la matèria primera.
 * @param onEliminar callback per eliminar aquesta línia.
 */
@Composable
private fun TarjetaLiniaEditable(
    linia: LiniaFormulariEstat,
    esManual: Boolean,
    mostrarEliminar: Boolean,
    onIdLotCanviat: (String) -> Unit,
    onNomMpCanviat: (String) -> Unit,
    onQuantitatCanviada: (String) -> Unit,
    onUnitsCanviades: (String) -> Unit,
    onIdMpCanviada: (String) -> Unit,
    onEliminar: () -> Unit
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
            // Capçalera de la targeta amb botó d'eliminar (mode manual)
            if (esManual && mostrarEliminar) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    IconButton(onClick = onEliminar) {
                        Icon(
                            Icons.Default.Delete,
                            contentDescription = "Eliminar línia",
                            tint = ColorErrorText
                        )
                    }
                }
            }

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

            // Camp ID matèria primera: només en mode manual
            if (esManual) {
                OutlinedTextField(
                    value = linia.materiaPrimeraId?.toString() ?: "",
                    onValueChange = onIdMpCanviada,
                    label = { Text("ID Matèria primera (BD)") },
                    modifier = Modifier.fillMaxWidth(),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    isError = linia.materiaPrimeraId == null,
                    supportingText = if (linia.materiaPrimeraId == null) {
                        { Text("Introdueix l'ID de la matèria primera", color = ColorErrorText) }
                    } else null
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedTextField(
                    value = linia.quantitat,
                    onValueChange = onQuantitatCanviada,
                    label = { Text("Quantitat") },
                    modifier = Modifier.weight(2f),
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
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