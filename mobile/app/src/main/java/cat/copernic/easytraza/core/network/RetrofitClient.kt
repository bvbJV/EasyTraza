package cat.copernic.easytraza.core.network

import cat.copernic.easytraza.ip.data.repository.SettingsRepository
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.security.cert.X509Certificate
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager
import java.util.concurrent.TimeUnit

/**
 * Objecte singleton que crea i proporciona la instància de Retrofit.
 * Accepta certificats autosignats (RN68) i usa IP dinàmica (RF15).
 */
object RetrofitClient {

    /**
     * Crea el client OkHttp amb el interceptor de URL dinàmic.
     * Accepta TLS autosignat tal com especifica RN68.
     *
     * @param settingsRepository repositori per obtenir la IP configurada.
     */
    private fun createOkHttpClient(settingsRepository: SettingsRepository): OkHttpClient {
        // TrustManager que accepta qualsevol certificat (autosignat - RN68)
        val trustAllCerts = arrayOf<TrustManager>(object : X509TrustManager {
            override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) {}
            override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) {}
            override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
        })

        val sslContext = SSLContext.getInstance("TLS")
        sslContext.init(null, trustAllCerts, java.security.SecureRandom())

        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BODY
        }

        return OkHttpClient.Builder()
            .addInterceptor(DynamicUrlInterceptor(settingsRepository))  // RF15
            .addInterceptor(logging)

            .connectTimeout(30, TimeUnit.SECONDS)
            .readTimeout(120, TimeUnit.SECONDS)
            .writeTimeout(120, TimeUnit.SECONDS)
            .callTimeout(120, TimeUnit.SECONDS)

            .sslSocketFactory(sslContext.socketFactory, trustAllCerts[0] as X509TrustManager)
            .hostnameVerifier { _, _ -> true }  // accepta qualsevol host
            .build()
    }

    /**
     * Retorna una instància de Retrofit configurada amb la IP dinàmica.
     *
     * @param settingsRepository repositori amb la IP persistent.
     */
    fun getInstance(settingsRepository: SettingsRepository): Retrofit {
        return Retrofit.Builder()
            .baseUrl(NetworkConstants.buildBaseUrl(NetworkConstants.DEFAULT_IP)) // placeholder
            .client(createOkHttpClient(settingsRepository))
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }
}