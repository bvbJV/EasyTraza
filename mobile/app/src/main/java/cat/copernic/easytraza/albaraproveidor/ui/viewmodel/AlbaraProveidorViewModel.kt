package cat.copernic.easytraza.albaraproveidor.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cat.copernic.easytraza.albaraproveidor.data.api.AlbaraProveidorApiService
import cat.copernic.easytraza.albaraproveidor.data.repository.AlbaraProveidorRepositoryImpl
import cat.copernic.easytraza.albaraproveidor.model.AlbaraDesarRequestDto
import cat.copernic.easytraza.albaraproveidor.model.DesarAlbaraUseCase
import cat.copernic.easytraza.albaraproveidor.model.LiniaDesarRequestDto
import cat.copernic.easytraza.albaraproveidor.model.OcrRespostaDto
import cat.copernic.easytraza.albaraproveidor.model.ProcessarOcrUseCase
import cat.copernic.easytraza.core.network.RetrofitClient
import cat.copernic.easytraza.ip.data.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.MultipartBody

/**
 * ViewModel de la pantalla d'albarà de proveïdor.
 * Gestiona l'OCR, l'entrada manual, l'edició dels camps i el desament al backend.
 *
 * @param settingsRepository repositori per obtenir la IP del servidor.
 */
class AlbaraProveidorViewModel(
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val repositori by lazy {
        val apiService = RetrofitClient
            .getInstance(settingsRepository)
            .create(AlbaraProveidorApiService::class.java)
        AlbaraProveidorRepositoryImpl(apiService)
    }

    private val processarOcrUseCase by lazy { ProcessarOcrUseCase(repositori) }
    private val desarAlbaraUseCase by lazy { DesarAlbaraUseCase(repositori) }

    private val _uiState = MutableStateFlow<AlbaraProveidorUiState>(AlbaraProveidorUiState.Idle)
    val uiState: StateFlow<AlbaraProveidorUiState> = _uiState.asStateFlow()

    // ── OCR ──────────────────────────────────────────────────────────────────

    /**
     * Envia la [imatge] al backend per processar-la amb OCR.
     * En cas d'èxit passa a [AlbaraProveidorUiState.Editing] amb les dades prefomplides.
     */
    fun processarOcr(imatge: MultipartBody.Part) {
        viewModelScope.launch {
            _uiState.value = AlbaraProveidorUiState.Loading
            processarOcrUseCase(imatge).fold(
                onSuccess = { _uiState.value = AlbaraProveidorUiState.Editing(it.aFormulari()) },
                onFailure = { _uiState.value = AlbaraProveidorUiState.Error(it.message ?: "Error desconegut") }
            )
        }
    }

    // ── Entrada manual ────────────────────────────────────────────────────────

    /**
     * Inicia l'entrada manual creant un formulari buit amb una línia per defecte.
     * Passa directament a [AlbaraProveidorUiState.Editing] sense passar per OCR.
     */
    fun iniciarEntradaManual() {
        _uiState.value = AlbaraProveidorUiState.Editing(
            AlbaraFormulariEstat(
                esManual = true,
                linies = listOf(LiniaFormulariEstat())
            )
        )
    }

    /**
     * Afegeix una nova línia buida al formulari.
     * Només actua si l'estat actual és [AlbaraProveidorUiState.Editing].
     */
    fun afegirLinia() = editarFormulari { formulari ->
        formulari.copy(linies = formulari.linies + LiniaFormulariEstat())
    }

    /**
     * Elimina la línia de l'índex [index] del formulari.
     * No elimina si només queda una línia (mínim d'una línia obligatòria).
     *
     * @param index índex de la línia a eliminar.
     */
    fun eliminarLinia(index: Int) = editarFormulari { formulari ->
        if (formulari.linies.size > 1) {
            formulari.copy(linies = formulari.linies.toMutableList().also { it.removeAt(index) })
        } else {
            formulari
        }
    }

    // ── Edició del formulari ──────────────────────────────────────────────────

    /** Actualitza el camp [dataRecepcio] del formulari. */
    fun onDataRecepcioCanviada(valor: String) = editarFormulari { it.copy(dataRecepcio = valor) }

    /** Actualitza el camp [nomProveidor] del formulari. */
    fun onNomProveidorCanviat(valor: String) = editarFormulari { it.copy(nomProveidor = valor) }

    /** Actualitza el camp [cifProveidor] del formulari. */
    fun onCifProveidorCanviat(valor: String) = editarFormulari { it.copy(cifProveidor = valor) }

    /**
     * Actualitza l'ID del proveïdor introduït manualment.
     * Parseja el text a [Long] i actualitza [AlbaraFormulariEstat.proveidorId].
     * Si el text no és un número vàlid, estableix `proveidorId` a null.
     *
     * @param valor text introduït per l'usuari.
     */
    fun onProveidorIdManualCanviat(valor: String) = editarFormulari {
        it.copy(proveidorId = valor.toLongOrNull())
    }

    /**
     * Actualitza un camp d'una línia concreta identificada per [index].
     *
     * @param index índex de la línia a modificar.
     * @param transformacio funció que produeix la nova [LiniaFormulariEstat].
     */
    fun onLiniaCanviada(index: Int, transformacio: (LiniaFormulariEstat) -> LiniaFormulariEstat) =
        editarFormulari { formulari ->
            formulari.copy(
                linies = formulari.linies.toMutableList().also { it[index] = transformacio(it[index]) }
            )
        }

    /**
     * Actualitza l'ID de la matèria primera d'una línia concreta (entrada manual).
     * Parseja el text a [Long] i actualitza [LiniaFormulariEstat.materiaPrimeraId].
     *
     * @param index índex de la línia a modificar.
     * @param valor text introduït per l'usuari.
     */
    fun onLiniaIdMpManualCanviada(index: Int, valor: String) =
        onLiniaCanviada(index) { l -> l.copy(materiaPrimeraId = valor.toLongOrNull()) }

    // ── Desament ─────────────────────────────────────────────────────────────

    /**
     * Desa l'albarà al backend amb les dades actuals del formulari.
     * Només actua si l'estat és [AlbaraProveidorUiState.Editing] i no hi ha
     * entitats noves (proveïdor o matèries primeres inexistents).
     * En cas d'èxit passa a [AlbaraProveidorUiState.Desat].
     */
    fun desarAlbara() {
        val estat = _uiState.value as? AlbaraProveidorUiState.Editing ?: return
        val formulari = estat.formulari

        val request = formulari.aRequest() ?: run {
            _uiState.value = AlbaraProveidorUiState.Error(
                "No es pot desar: el proveïdor o alguna matèria primera no existeix a la BD."
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = AlbaraProveidorUiState.Loading
            desarAlbaraUseCase(request).fold(
                onSuccess = { _uiState.value = AlbaraProveidorUiState.Desat(it.id) },
                onFailure = { _uiState.value = AlbaraProveidorUiState.Error(it.message ?: "Error en desar") }
            )
        }
    }

    // ── Reset ─────────────────────────────────────────────────────────────────

    /** Torna l'estat a [AlbaraProveidorUiState.Idle]. */
    fun resetState() {
        _uiState.value = AlbaraProveidorUiState.Idle
    }

    // ── Helpers privats ───────────────────────────────────────────────────────

    private fun editarFormulari(transformacio: (AlbaraFormulariEstat) -> AlbaraFormulariEstat) {
        val estat = _uiState.value
        if (estat is AlbaraProveidorUiState.Editing) {
            _uiState.value = estat.copy(formulari = transformacio(estat.formulari))
        }
    }
}

// ── Extensions de mapatge ─────────────────────────────────────────────────────

/**
 * Converteix el [OcrRespostaDto] en un [AlbaraFormulariEstat] editable.
 * El formulari resultant té [AlbaraFormulariEstat.esManual] a false.
 */
private fun OcrRespostaDto.aFormulari() = AlbaraFormulariEstat(
    dataRecepcio = dataRecepcio ?: "",
    nomProveidor = nomProveidor ?: "",
    cifProveidor = cifProveidor ?: "",
    proveidorId = proveidorId,
    proveidorNou = proveidorNou,
    esManual = false,
    linies = linies.map { l ->
        LiniaFormulariEstat(
            idLot = l.idLot ?: "",
            nomMateriaPrimera = l.nomMateriaPrimera ?: "",
            quantitat = l.quantitat?.toString() ?: "",
            unitats = l.unitats ?: "",
            materiaPrimeraId = l.materiaPrimeraId,
            materiaPrimeraNova = l.materiaPrimeraNova
        )
    }
)

/**
 * Converteix l'[AlbaraFormulariEstat] en un [AlbaraDesarRequestDto] per enviar
 * al backend. Retorna `null` si el proveïdor o alguna línia té entitats noves
 * (és a dir, no existeixen a la BD i no tenen ID vàlid).
 * Funciona tant per a formularis OCR com per a entrada manual.
 */
private fun AlbaraFormulariEstat.aRequest(): AlbaraDesarRequestDto? {
    if (proveidorNou || proveidorId == null) return null
    if (linies.any { it.materiaPrimeraNova || it.materiaPrimeraId == null }) return null
    return AlbaraDesarRequestDto(
        dataRecepcio = dataRecepcio,
        proveidorId = proveidorId,
        lots = linies.map { l ->
            LiniaDesarRequestDto(
                idLot = l.idLot,
                materiaPrimeraId = l.materiaPrimeraId!!,
                quantitat = l.quantitat.toDoubleOrNull() ?: 0.0,
                unitats = l.unitats
            )
        }
    )
}