package cat.copernic.easytraza.identificacio.data.api

import cat.copernic.easytraza.identificacio.model.OperariResumDto
import retrofit2.http.GET

/**
 * Interfície Retrofit per a l'endpoint d'identificació (RF29).
 */
interface IdentificacioApiService {

    /**
     * Obté la llista d'operaris del backend.
     *
     * @return llista d'[OperariResumDto]
     */
    @GET("usuaris")
    suspend fun obtenirOperaris(): List<OperariResumDto>
}