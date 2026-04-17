package cat.copernic.easytraza.ip.data.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import cat.copernic.easytraza.core.network.NetworkConstants
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Implementació del repositori de configuració usant DataStore.
 *
 * @param dataStore instància del DataStore de preferències.
 */
class SettingsRepositoryImpl(
    private val dataStore: DataStore<Preferences>
) : SettingsRepository {

    companion object {
        private val SERVER_IP_KEY = stringPreferencesKey("server_ip")
    }

    override val serverIp: Flow<String> = dataStore.data.map { preferences ->
        preferences[SERVER_IP_KEY] ?: NetworkConstants.DEFAULT_IP
    }

    override suspend fun saveServerIp(ip: String) {
        dataStore.edit { preferences ->
            preferences[SERVER_IP_KEY] = ip
        }
    }
}