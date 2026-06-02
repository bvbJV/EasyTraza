package cat.copernic.easytraza.core.network

/**
 * Constants de xarxa del projecte.
 */
object NetworkConstants {
    const val DEFAULT_IP = "10.0.2.2"   // IP per defecte per a l'emulador
    const val DEFAULT_PORT = 8443
    const val BASE_PATH = "/api/"

    fun buildBaseUrl(ip: String): String = "https://$ip:$DEFAULT_PORT$BASE_PATH"
}