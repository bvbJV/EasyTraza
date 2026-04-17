package cat.copernic.easytraza.ip.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import cat.copernic.easytraza.ip.data.repository.SettingsRepository
import cat.copernic.easytraza.core.network.NetworkConstants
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
}