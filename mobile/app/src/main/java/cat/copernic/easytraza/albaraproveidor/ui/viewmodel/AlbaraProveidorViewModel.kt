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
import cat.copernic.easytraza.core.UiText
import cat.copernic.easytraza.ip.data.repository.SettingsRepository
import cat.copernic.easytraza.model.MaterialPrimeraResumDto
import cat.copernic.easytraza.model.ProviderResumDto
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import okhttp3.MultipartBody

/**
 * ViewModel de la pantalla d'albarà de proveïdor.
 * Gestiona la càrrega dels catàlegs (proveïdors i matèries primeres),
 * l'OCR, l'entrada manual, l'edició dels camps i el desament al backend.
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

    private val _uiState = MutableStateFlow<AlbaraProveidorUiState>(
        AlbaraProveidorUiState.Loading(UiText.StringResource(cat.copernic.easytraza.R.string.carregant_cataleg))
    )
    val uiState: StateFlow<AlbaraProveidorUiState> = _uiState.asStateFlow()

    /** Llista de proveïdors carregada del backend per als desplegables. */
    private val _proveidors = MutableStateFlow<List<ProviderResumDto>>(emptyList())
    val proveidors: StateFlow<List<ProviderResumDto>> = _proveidors.asStateFlow()

    /** Llista de matèries primeres carregada del backend per als desplegables. */
    private val _materiesPrimeres = MutableStateFlow<List<MaterialPrimeraResumDto>>(emptyList())
    val materiesPrimeres: StateFlow<List<MaterialPrimeraResumDto>> = _materiesPrimeres.asStateFlow()

    init {
        carregarCataleg()
    }

    // ── Catàleg ───────────────────────────────────────────────────────────────

    /**
     * Carrega en paral·lel els catàlegs de proveïdors i matèries primeres.
     * Un cop finalitzada la càrrega, passa a l'estat [AlbaraProveidorUiState.Idle].
     * En cas d'error mostra [AlbaraProveidorUiState.Error].
     */
    private fun carregarCataleg() {
        viewModelScope.launch {
            _uiState.value = AlbaraProveidorUiState.Loading(UiText.StringResource(cat.copernic.easytraza.R.string.carregant_cataleg))
            val resProveidors = repositori.obtenirProveidors()
            val resMp = repositori.obtenirMateriesPrimeres()

            if (resProveidors.isFailure || resMp.isFailure) {
                val msg = resProveidors.exceptionOrNull()?.message
                    ?: resMp.exceptionOrNull()?.message
                _uiState.value = AlbaraProveidorUiState.Error(
                    msg?.let { UiText.DynamicString(it) } ?: UiText.StringResource(cat.copernic.easytraza.R.string.error_carregant_cataleg)
                )
                return@launch
            }

            _proveidors.value = resProveidors.getOrDefault(emptyList())
            _materiesPrimeres.value = resMp.getOrDefault(emptyList())
            _uiState.value = AlbaraProveidorUiState.Idle
        }
    }

    // ── OCR ──────────────────────────────────────────────────────────────────

    /**
     * Envia la [imatge] al backend per processar-la amb OCR.
     * En cas d'èxit passa a [AlbaraProveidorUiState.Editing] preseleccionant
     * el proveïdor i les matèries primeres resoltes per l'OCR.
     */
    fun processarOcr(imatge: MultipartBody.Part) {
        viewModelScope.launch {
            _uiState.value = AlbaraProveidorUiState.Loading(UiText.StringResource(cat.copernic.easytraza.R.string.analitzant_foto))
            processarOcrUseCase(imatge).fold(
                onSuccess = { _uiState.value = AlbaraProveidorUiState.Editing(it.aFormulari()) },
                onFailure = {
                    _uiState.value = AlbaraProveidorUiState.Error(
                        it.message?.let { msg -> UiText.DynamicString(msg) }
                            ?: UiText.StringResource(cat.copernic.easytraza.R.string.error_desconegut)
                    )
                }
            )
        }
    }

    // ── Entrada manual ────────────────────────────────────────────────────────

    /**
     * Inicia l'entrada manual creant un formulari buit amb una línia per defecte.
     */
    fun iniciarEntradaManual() {
        _uiState.value = AlbaraProveidorUiState.Editing(
            AlbaraFormulariEstat(
                esManual = true,
                linies = listOf(LiniaFormulariEstat())
            )
        )
    }

    /** Afegeix una nova línia buida al formulari. */
    fun afegirLinia() = editarFormulari { formulari ->
        formulari.copy(linies = formulari.linies + LiniaFormulariEstat())
    }

    /**
     * Elimina la línia de l'índex [index]. No elimina si és l'única línia.
     */
    fun eliminarLinia(index: Int) = editarFormulari { formulari ->
        if (formulari.linies.size > 1) {
            formulari.copy(linies = formulari.linies.toMutableList().also { it.removeAt(index) })
        } else formulari
    }

    // ── Edició del formulari ──────────────────────────────────────────────────

    /** Actualitza el camp [dataRecepcio] del formulari. */
    fun onDataRecepcioCanviada(valor: String) = editarFormulari { it.copy(dataRecepcio = valor) }

    /**
     * Actualitza el proveïdor seleccionat al desplegable.
     * Elimina automàticament el flag [AlbaraFormulariEstat.proveidorNou].
     */
    fun onProveidorSeleccionat(cif: String) = editarFormulari {
        it.copy(proveidorId = cif, proveidorNou = false)
    }

    /**
     * Actualitza la matèria primera seleccionada al desplegable d'una línia.
     * Elimina automàticament el flag [LiniaFormulariEstat.materiaPrimeraNova].
     *
     * @param index índex de la línia a modificar.
     * @param id    ID de la matèria primera seleccionada.
     */
    fun onMpSeleccionada(index: Int, id: Long) = editarFormulari { formulari ->
        formulari.copy(
            linies = formulari.linies.toMutableList().also { llista ->
                llista[index] = llista[index].copy(materiaPrimeraId = id, materiaPrimeraNova = false)
            }
        )
    }

    /**
     * Actualitza un camp genèric d'una línia concreta.
     */
    fun onLiniaCanviada(index: Int, transformacio: (LiniaFormulariEstat) -> LiniaFormulariEstat) =
        editarFormulari { formulari ->
            formulari.copy(
                linies = formulari.linies.toMutableList().also { it[index] = transformacio(it[index]) }
            )
        }

    // ── Desament ─────────────────────────────────────────────────────────────

    /**
     * Desa l'albarà al backend. Comprova que el proveïdor i totes les MP
     * estiguin seleccionades abans d'enviar.
     */
    fun desarAlbara() {
        val estat = _uiState.value as? AlbaraProveidorUiState.Editing ?: return
        val formulari = estat.formulari

        val request = formulari.aRequest() ?: run {
            _uiState.value = AlbaraProveidorUiState.Error(
                UiText.StringResource(cat.copernic.easytraza.R.string.selecciona_proveidor_mp_desar)
            )
            return
        }

        viewModelScope.launch {
            _uiState.value = AlbaraProveidorUiState.Loading(UiText.StringResource(cat.copernic.easytraza.R.string.desant_albara))
            desarAlbaraUseCase(request).fold(
                onSuccess = { _uiState.value = AlbaraProveidorUiState.Desat(it.id) },
                onFailure = {
                    _uiState.value = AlbaraProveidorUiState.Error(
                        it.message?.let { msg -> UiText.DynamicString(msg) }
                            ?: UiText.StringResource(cat.copernic.easytraza.R.string.error_en_desar)
                    )
                }
            )
        }
    }

    // ── Reset ─────────────────────────────────────────────────────────────────

    /** Torna a l'estat [AlbaraProveidorUiState.Idle] (sense recarregar el catàleg). */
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
 * L'ID del proveïdor i de cada MP ja venen resolts pel backend (o null si no existeixen).
 */
private fun OcrRespostaDto.aFormulari() = AlbaraFormulariEstat(
    dataRecepcio = dataRecepcio ?: "",
    proveidorId = proveidorId,
    proveidorNou = proveidorNou,
    // Construïm el nom per al banner combinant CIF i nom si existeixen
    nomProveidorOcr = listOfNotNull(cifProveidor, nomProveidor)
        .joinToString(" — ")
        .ifBlank { "Proveïdor desconegut" },
    esManual = false,
    linies = linies.map { l ->
        LiniaFormulariEstat(
            idLot = l.idLot ?: "",
            materiaPrimeraId = l.materiaPrimeraId,
            quantitat = l.quantitat?.toString() ?: "",
            unitats = l.unitats ?: "",
            materiaPrimeraNova = l.materiaPrimeraNova,
            // Nom per al banner, només rellevant si materiaPrimeraNova = true
            nomMateriaPrimeraOcr = l.nomMateriaPrimera ?: ""
        )
    }
)

/**
 * Converteix l'[AlbaraFormulariEstat] en un [AlbaraDesarRequestDto].
 * Retorna null si falta el proveïdor o alguna MP.
 */
private fun AlbaraFormulariEstat.aRequest(): AlbaraDesarRequestDto? {
    if (proveidorId == null) return null
    if (linies.any { it.materiaPrimeraId == null }) return null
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