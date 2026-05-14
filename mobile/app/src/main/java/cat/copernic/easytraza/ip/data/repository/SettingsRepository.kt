package cat.copernic.easytraza.ip.data.repository

import kotlinx.coroutines.flow.Flow

/**
 * Interfície del repositori de configuració.
 */
interface SettingsRepository {

    /** Retorna la IP guardada com a Flow. */
    val serverIp: Flow<String>

    /** Desa la IP del servidor al dispositiu. */
    suspend fun saveServerIp(ip: String)
}
