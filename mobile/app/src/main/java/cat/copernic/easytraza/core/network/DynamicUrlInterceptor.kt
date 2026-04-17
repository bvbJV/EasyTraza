package cat.copernic.easytraza.core.network

import cat.copernic.easytraza.ip.data.repository.SettingsRepository
import cat.copernic.easytraza.core.network.NetworkConstants
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response

/**
 * Interceptor que substitueix dinàmicament la IP base de totes les peticions.
 * Llegeix la IP guardada al DataStore abans de cada crida a l'API.
 *
 * @param settingsRepository repositori on està guardada la IP persistent.
 */
class DynamicUrlInterceptor(
    private val settingsRepository: SettingsRepository
) : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        // Llegim la IP actual (bloquejant perquè estem en context síncron d'OkHttp)
        val currentIp = runBlocking { settingsRepository.serverIp.first() }
        android.util.Log.d("DynamicUrl", "IP usada: $currentIp")  // ← temporal


        val originalRequest = chain.request()
        val newUrl = originalRequest.url.newBuilder()
            .host(currentIp)
            .port(NetworkConstants.DEFAULT_PORT)
            .build()

        val newRequest = originalRequest.newBuilder()
            .url(newUrl)
            .build()

        return chain.proceed(newRequest)
    }
}