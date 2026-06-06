package cat.copernic.easytraza.core.network

/**
 * Constants de xarxa del projecte.
 */
object NetworkConstants {
    const val DEFAULT_IP   = "10.0.2.2"
    const val DEFAULT_PORT = 8443
    const val BASE_PATH    = "/api/"

    /**
     * URL base per a les crides REST (inclou /api/).
     * Exemple: https://192.168.1.10:8443/api/
     */
    fun buildBaseUrl(ip: String): String = "https://$ip:$DEFAULT_PORT$BASE_PATH"

    /**
     * URL base per a recursos estàtics (avatars, imatges).
     * NO inclou /api/ perquè les imatges es serveixen des de /uploads/...
     * Exemple: https://192.168.1.10:8443
     */
    fun buildMediaBaseUrl(ip: String): String = "https://$ip:$DEFAULT_PORT"
}