package cat.copernic.easytraza

import android.app.Application
import coil.ImageLoader
import coil.ImageLoaderFactory
import okhttp3.OkHttpClient
import java.security.SecureRandom
import java.security.cert.X509Certificate
import javax.net.ssl.SSLContext
import javax.net.ssl.TrustManager
import javax.net.ssl.X509TrustManager

/**
 * Classe Application personalitzada.
 *
 * Implementa [ImageLoaderFactory] per configurar Coil amb un client OkHttp
 * que accepta certificats TLS autosignats (RN66/RN68).
 * Sense aquesta configuració, Coil bloqueja totes les imatges carregades
 * des de https://IP:8443/uploads/... perquè el certificat no és de confiança.
 */
class EasyTrazaApp : Application(), ImageLoaderFactory {

    /**
     * Proporciona l'[ImageLoader] global de Coil configurat per acceptar
     * certificats autosignats. S'usa automàticament per tots els [AsyncImage]
     * de l'aplicació sense cap canvi addicional als composables.
     */
    override fun newImageLoader(): ImageLoader {
        val trustAllCerts = arrayOf<TrustManager>(
            object : X509TrustManager {
                override fun checkClientTrusted(chain: Array<X509Certificate>, authType: String) {}
                override fun checkServerTrusted(chain: Array<X509Certificate>, authType: String) {}
                override fun getAcceptedIssuers(): Array<X509Certificate> = arrayOf()
            }
        )

        val sslContext = SSLContext.getInstance("TLS")
        sslContext.init(null, trustAllCerts, SecureRandom())

        val okHttpClient = OkHttpClient.Builder()
            .sslSocketFactory(sslContext.socketFactory, trustAllCerts[0] as X509TrustManager)
            .hostnameVerifier { _, _ -> true }
            .build()

        return ImageLoader.Builder(this)
            .okHttpClient(okHttpClient)
            .crossfade(true)          // transició suau en carregar la imatge
            .build()
    }
}