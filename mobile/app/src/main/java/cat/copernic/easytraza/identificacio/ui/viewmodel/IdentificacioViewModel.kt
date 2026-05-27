package cat.copernic.easytraza.identificacio.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cat.copernic.easytraza.identificacio.data.api.IdentificacioApiService
import cat.copernic.easytraza.identificacio.data.repository.IdentificacioRepositoryImpl
import cat.copernic.easytraza.identificacio.model.ObtenirOperarisUseCase
import cat.copernic.easytraza.identificacio.model.OperariResumDto
import cat.copernic.easytraza.core.network.RetrofitClient
import cat.copernic.easytraza.core.UiText
import cat.copernic.easytraza.ip.data.repository.SettingsRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel de la pantalla d'identificació (RF29).
 * Carrega la llista d'operaris i gestiona la selecció.
 *
 * @param settingsRepository repositori per obtenir la IP del servidor.
 */
class IdentificacioViewModel(
    settingsRepository: SettingsRepository
) : ViewModel() {

    private val obtenirOperarisUseCase by lazy {
        val apiService = RetrofitClient
            .getInstance(settingsRepository)
            .create(IdentificacioApiService::class.java)
        ObtenirOperarisUseCase(IdentificacioRepositoryImpl(apiService))
    }

    private val _uiState = MutableStateFlow<IdentificacioUiState>(IdentificacioUiState.Loading)
    val uiState: StateFlow<IdentificacioUiState> = _uiState.asStateFlow()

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
                onFailure = { _uiState.value = IdentificacioUiState.Error(
                    it.message?.let { msg -> UiText.DynamicString(msg) }
                        ?: UiText.StringResource(cat.copernic.easytraza.R.string.error_carregant_treballadors)
                )}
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