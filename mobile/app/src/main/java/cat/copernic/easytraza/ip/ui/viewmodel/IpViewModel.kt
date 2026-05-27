package cat.copernic.easytraza.ip.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cat.copernic.easytraza.ip.data.repository.SettingsRepository
import cat.copernic.easytraza.core.network.NetworkConstants
import cat.copernic.easytraza.core.network.PingApiService
import cat.copernic.easytraza.core.network.RetrofitClient
import cat.copernic.easytraza.core.UiText
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel de la pantalla de configuració de la connexió.
 *
 * @param settingsRepository repositori per llegir i desar la IP.
 */
class ConfiguracioViewModel(
    private val settingsRepository: SettingsRepository
) : ViewModel() {

    private val _ipInput = MutableStateFlow(NetworkConstants.DEFAULT_IP)
    val ipInput: StateFlow<String> = _ipInput.asStateFlow()

    private val _saved = MutableStateFlow(false)
    val saved: StateFlow<Boolean> = _saved.asStateFlow()

    private val _connectionStatus = MutableStateFlow<UiText?>(null)
    val connectionStatus: StateFlow<UiText?> = _connectionStatus.asStateFlow()


    init {
        viewModelScope.launch {
            settingsRepository.serverIp.collect { ip ->
                _ipInput.value = ip
            }
        }
    }

    /** Actualitza el camp de text mentre l'usuari escriu. */
    fun onIpChanged(newIp: String) {
        _ipInput.value = newIp
        _saved.value = false
    }

    /** Valida i desa la IP al DataStore. */
    fun saveIp() {
        val ip = _ipInput.value.trim()
        if (ip.isNotEmpty()) {
            viewModelScope.launch {
                settingsRepository.saveServerIp(ip)
                _saved.value = true
            }
        }
    }

    fun testConnection() {
        viewModelScope.launch {
            _connectionStatus.value = UiText.StringResource(cat.copernic.easytraza.R.string.provant)
            try {
                val retrofit = RetrofitClient.getInstance(settingsRepository)
                val api = retrofit.create(PingApiService::class.java)
                val response = api.ping()
                _connectionStatus.value = if (response.isSuccessful) {
                    UiText.StringResource(cat.copernic.easytraza.R.string.connexio_ok, response.body()?.get("app") ?: "")
                } else {
                    UiText.StringResource(cat.copernic.easytraza.R.string.error_http, response.code())
                }
            } catch (e: Exception) {
                _connectionStatus.value = UiText.StringResource(cat.copernic.easytraza.R.string.no_sha_pogut_connectar, e.message ?: "")
            }
        }
    }


}