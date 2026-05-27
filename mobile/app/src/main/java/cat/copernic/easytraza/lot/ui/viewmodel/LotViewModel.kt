package cat.copernic.easytraza.lot.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cat.copernic.easytraza.core.network.RetrofitClient
import cat.copernic.easytraza.ip.data.repository.SettingsRepository
import cat.copernic.easytraza.lot.data.api.LotApiService
import cat.copernic.easytraza.lot.data.repository.LotRepository
import cat.copernic.easytraza.lot.data.repository.LotRepositoryImpl
import cat.copernic.easytraza.lot.model.FinalitzarLotUseCase
import cat.copernic.easytraza.lot.model.IniciarLotUseCase
import cat.copernic.easytraza.lot.model.LotDto
import cat.copernic.easytraza.lot.model.ObtenirLotsUseCase
import cat.copernic.easytraza.core.UiText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/** ViewModel compartit pels fluxos d'iniciar (RF10) i finalitzar (RF11) lot. */
class LotViewModel(settingsRepository: SettingsRepository) : ViewModel() {

    private val _estat = MutableStateFlow<LotUiState>(LotUiState.Idle)
    val estat: StateFlow<LotUiState> = _estat.asStateFlow()

    private val repositori: LotRepository by lazy {
        LotRepositoryImpl(
            RetrofitClient.getInstance(settingsRepository).create(LotApiService::class.java)
        )
    }

    private val obtenirLots get() = ObtenirLotsUseCase(repositori)
    private val iniciarLot  get() = IniciarLotUseCase(repositori)
    private val finalitzarLot get() = FinalitzarLotUseCase(repositori)

    /** Carrega els lots en estat EN_ESTOC per al flux d'iniciar. */
    fun carregarLotsEstoc() {
        viewModelScope.launch {
            _estat.value = LotUiState.Loading
            obtenirLots("EN_ESTOC").fold(
                onSuccess = { _estat.value = LotUiState.Llistat(it) },
                onFailure = {
                    _estat.value = LotUiState.Error(
                        it.message?.let { msg -> UiText.DynamicString(msg) }
                            ?: UiText.StringResource(cat.copernic.easytraza.R.string.error_desconegut)
                    )
                }
            )
        }
    }

    /** Carrega els lots en estat OBERT per al flux de finalitzar. */
    fun carregarLotsObert() {
        viewModelScope.launch {
            _estat.value = LotUiState.Loading
            obtenirLots("OBERT").fold(
                onSuccess = { _estat.value = LotUiState.Llistat(it) },
                onFailure = {
                    _estat.value = LotUiState.Error(
                        it.message?.let { msg -> UiText.DynamicString(msg) }
                            ?: UiText.StringResource(cat.copernic.easytraza.R.string.error_desconegut)
                    )
                }
            )
        }
    }

    /**
     * Prepara la confirmació d'inici d'un lot.
     * Comprova si hi ha un lot OBERT de la mateixa matèria primera.
     */
    fun seleccionarPerIniciar(lot: LotDto) {
        viewModelScope.launch {
            _estat.value = LotUiState.Loading
            val lotConflicte = obtenirLots("OBERT", lot.materiaPrimeraId)
                .getOrNull()?.firstOrNull()
            _estat.value = LotUiState.ConfirmacioIniciar(lot, lotConflicte)
        }
    }

    /** Prepara la confirmació de finalització d'un lot. */
    fun seleccionarPerFinalitzar(lot: LotDto) {
        _estat.value = LotUiState.ConfirmacioFinalitzar(lot)
    }

    /** Confirma i executa l'inici del lot seleccionat. */
    fun confirmarIniciar(id: Long) {
        viewModelScope.launch {
            _estat.value = LotUiState.Loading
            iniciarLot(id).fold(
                onSuccess = { _estat.value = LotUiState.LotActualitzat(it) },
                onFailure = {
                    _estat.value = LotUiState.Error(
                        it.message?.let { msg -> UiText.DynamicString(msg) }
                            ?: UiText.StringResource(cat.copernic.easytraza.R.string.error_iniciar_lot)
                    )
                }
            )
        }
    }

    /** Confirma i executa la finalització del lot seleccionat. */
    fun confirmarFinalitzar(id: Long) {
        viewModelScope.launch {
            _estat.value = LotUiState.Loading
            finalitzarLot(id).fold(
                onSuccess = { _estat.value = LotUiState.LotActualitzat(it) },
                onFailure = {
                    _estat.value = LotUiState.Error(
                        it.message?.let { msg -> UiText.DynamicString(msg) }
                            ?: UiText.StringResource(cat.copernic.easytraza.R.string.error_finalitzar_lot)
                    )
                }
            )
        }
    }

    /** Reinicia l'estat a Idle. */
    fun resetEstat() { _estat.value = LotUiState.Idle }
}