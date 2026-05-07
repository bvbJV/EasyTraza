package cat.copernic.easytraza.albaraproveidor.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cat.copernic.easytraza.albaraproveidor.data.api.AlbaraProveidorApiService
import cat.copernic.easytraza.albaraproveidor.data.repository.AlbaraProveidorRepositoryImpl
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
 * Gestiona l'enviament d'imatges per a l'OCR, l'edició dels camps resultants
 * i exposa l'estat resultant via [uiState].
 *
 * @param settingsRepository repositori per obtenir la IP del servidor.
 */
class AlbaraProveidorViewModel(
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val processarOcrUseCase: ProcessarOcrUseCase by lazy {
        val apiService = RetrofitClient
            .getInstance(settingsRepository)
            .create(AlbaraProveidorApiService::class.java)
        ProcessarOcrUseCase(AlbaraProveidorRepositoryImpl(apiService))
    }

    private val _uiState = MutableStateFlow<AlbaraProveidorUiState>(AlbaraProveidorUiState.Idle)
    val uiState: StateFlow<AlbaraProveidorUiState> = _uiState.asStateFlow()

    /**
     * Envia la [imatge] al backend per processar-la amb OCR.
     * En cas d'èxit passa a [AlbaraProveidorUiState.Editing] amb les dades prefomplides.
     */
    fun processarOcr(imatge: MultipartBody.Part) {
        viewModelScope.launch {
            _uiState.value = AlbaraProveidorUiState.Loading
            processarOcrUseCase(imatge).fold(
                onSuccess = { dto ->
                    _uiState.value = AlbaraProveidorUiState.Editing(dto.aFormulari())
                },
                onFailure = {
                    _uiState.value = AlbaraProveidorUiState.Error(
                        it.message ?: "Error desconegut"
                    )
                }
            )
        }
    }

    /**
     * Actualitza el camp [dataRecepcio] del formulari.
     * Només actua si l'estat actual és [AlbaraProveidorUiState.Editing].
     */
    fun onDataRecepcioCanviada(valor: String) = editarFormulari { it.copy(dataRecepcio = valor) }

    /**
     * Actualitza el camp [nomProveidor] del formulari.
     */
    fun onNomProveidorCanviat(valor: String) = editarFormulari { it.copy(nomProveidor = valor) }

    /**
     * Actualitza el camp [cifProveidor] del formulari.
     */
    fun onCifProveidorCanviat(valor: String) = editarFormulari { it.copy(cifProveidor = valor) }

    /**
     * Actualitza un camp d'una línia concreta identificada per [index].
     * Usa [transformacio] per produir la nova [LiniaFormulariEstat].
     */
    fun onLiniaCanviada(index: Int, transformacio: (LiniaFormulariEstat) -> LiniaFormulariEstat) =
        editarFormulari { formulari ->
            formulari.copy(
                linies = formulari.linies.toMutableList().also { it[index] = transformacio(it[index]) }
            )
        }

    /** Torna l'estat a [AlbaraProveidorUiState.Idle]. */
    fun resetState() {
        _uiState.value = AlbaraProveidorUiState.Idle
    }

    // ── Helpers privats ───────────────────────────────────────────────────────

    /**
     * Aplica [transformacio] al formulari de l'estat [AlbaraProveidorUiState.Editing] actual.
     * Si l'estat no és Editing, no fa res.
     */
    private fun editarFormulari(transformacio: (AlbaraFormulariEstat) -> AlbaraFormulariEstat) {
        val estat = _uiState.value
        if (estat is AlbaraProveidorUiState.Editing) {
            _uiState.value = estat.copy(formulari = transformacio(estat.formulari))
        }
    }
}

// ── Extensió de mapatge DTO → formulari ──────────────────────────────────────

/**
 * Converteix el [OcrRespostaDto] retornat pel backend en un [AlbaraFormulariEstat]
 * editable per la UI.
 */
private fun OcrRespostaDto.aFormulari() = AlbaraFormulariEstat(
    dataRecepcio = dataRecepcio ?: "",
    nomProveidor = nomProveidor ?: "",
    cifProveidor = cifProveidor ?: "",
    proveidorId = proveidorId,
    proveidorNou = proveidorNou,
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