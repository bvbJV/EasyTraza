package cat.copernic.easytraza.identificacio.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cat.copernic.easytraza.R
import cat.copernic.easytraza.core.UiText
import cat.copernic.easytraza.core.network.NetworkConstants
import cat.copernic.easytraza.core.network.RetrofitClient
import cat.copernic.easytraza.identificacio.data.api.IdentificacioApiService
import cat.copernic.easytraza.identificacio.data.repository.IdentificacioRepositoryImpl
import cat.copernic.easytraza.identificacio.model.ObtenirOperarisUseCase
import cat.copernic.easytraza.identificacio.model.OperariResumDto
import cat.copernic.easytraza.ip.data.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

/**
 * ViewModel de la pantalla d'identificació (RF29).
 * Carrega la llista d'operaris i gestiona la selecció.
 *
 * @param settingsRepository repositori per obtenir la IP del servidor.
 */
class IdentificacioViewModel(
    private val settingsRepository: SettingsRepository   // CANVI: ara és `private val` per accedir-hi fora del bloc lazy
) : ViewModel() {

    private val obtenirOperarisUseCase by lazy {
        val apiService = RetrofitClient
            .getInstance(settingsRepository)
            .create(IdentificacioApiService::class.java)
        ObtenirOperarisUseCase(IdentificacioRepositoryImpl(apiService))
    }

    private val _uiState = MutableStateFlow<IdentificacioUiState>(IdentificacioUiState.Loading)
    val uiState: StateFlow<IdentificacioUiState> = _uiState.asStateFlow()

    /**
     * URL base per a recursos estàtics (avatars, imatges).
     * Exemple: https://192.168.1.10:8443
     *
     * S'actualitza automàticament si l'usuari canvia la IP a Configuració.
     * NO inclou /api/ — les imatges es serveixen des de /uploads/avatars/...
     *
     * ──────────────────────────────────────────────────────────────────────
     * ESCULL UNA OPCIÓ segons l'API del teu SettingsRepository:
     *
     * OPCIÓ A — si SettingsRepository exposa `ipFlow: Flow<String>` (DataStore)
     * OPCIÓ B — si SettingsRepository només té `getIp(): String` (SharedPreferences)
     * ──────────────────────────────────────────────────────────────────────
     */

    // OPCIÓ A: DataStore / Flow (recomanat — reactiu a canvis d'IP en temps real)
    val mediaBaseUrl: StateFlow<String> = settingsRepository.serverIp
        .map { ip -> NetworkConstants.buildMediaBaseUrl(ip) }
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.Eagerly,
            initialValue = NetworkConstants.buildMediaBaseUrl(NetworkConstants.DEFAULT_IP)
        )

    // OPCIÓ B: SharedPreferences / síncron — descomenta si ipFlow no existeix
    // val mediaBaseUrl: StateFlow<String> = MutableStateFlow(
    //     NetworkConstants.buildMediaBaseUrl(settingsRepository.getIp())
    // )

    init {
        carregarOperaris()
    }

    /**
     * Carrega la llista d'operaris des del backend.
     */
    fun carregarOperaris() {
        viewModelScope.launch {
            _uiState.value = IdentificacioUiState.Loading
            obtenirOperarisUseCase().fold(
                onSuccess = { _uiState.value = IdentificacioUiState.Carregat(it) },
                onFailure = {
                    _uiState.value = IdentificacioUiState.Error(
                        it.message?.let { msg -> UiText.DynamicString(msg) }
                            ?: UiText.StringResource(R.string.error_carregant_treballadors)
                    )
                }
            )
        }
    }

    /**
     * Selecciona o deselecciona un operari.
     *
     * @param operari l'operari seleccionat.
     */
    fun seleccionar(operari: OperariResumDto) {
        val estat = _uiState.value as? IdentificacioUiState.Carregat ?: return
        _uiState.value = estat.copy(
            seleccionat = if (estat.seleccionat?.id == operari.id) null else operari
        )
    }
}