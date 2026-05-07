package cat.copernic.easytraza.albaraproveidor.data.api

import cat.copernic.easytraza.albaraproveidor.model.AlbaraCreatRespostaDto
import cat.copernic.easytraza.albaraproveidor.model.AlbaraDesarRequestDto
import cat.copernic.easytraza.albaraproveidor.model.OcrRespostaDto
import cat.copernic.easytraza.model.MaterialPrimeraResumDto
import cat.copernic.easytraza.model.ProviderResumDto
import okhttp3.MultipartBody
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.Multipart
import retrofit2.http.POST
import retrofit2.http.Part

/**
 * Interfície Retrofit que defineix els endpoints de l'API REST del backend
 * relacionats amb els albarans de proveïdor.
 *
 * La URL base és `http://<IP>:<PORT>/api/` (configurable via RF15).
 *
 * @see cat.copernic.easytraza.core.network.RetrofitClient
 * @see cat.copernic.easytraza.core.network.NetworkConstants
 */
interface AlbaraProveidorApiService {

    /**
     * Envia la fotografia d'un albarà de proveïdor al backend per al seu
     * processament amb OCR via Google Gemini.
     *
     * ### Codis de resposta HTTP esperats
     * - `200 OK` — extracció correcta.
     * - `400 Bad Request` — imatge buida o error de configuració.
     * - `500 Internal Server Error` — error inesperat.
     *
     * @param imatge Part multipart amb el fitxer d'imatge (camp "imatge").
     * @return [Response] amb el cos [OcrRespostaDto].
     */
    @Multipart
    @POST("albara-proveidor/ocr")
    suspend fun processarOcr(
        @Part imatge: MultipartBody.Part
    ): Response<OcrRespostaDto>

    /**
     * Envia les dades d'un albarà revisat per desar-lo al backend.
     *
     * ### Codis de resposta HTTP esperats
     * - `201 Created` — albarà creat correctament.
     * - `400 Bad Request` — proveïdor o matèria primera no existents.
     * - `500 Internal Server Error` — error inesperat.
     *
     * @param request DTO amb les dades de l'albarà.
     * @return [Response] amb l'[AlbaraCreatRespostaDto] creat.
     */
    @POST("albara-proveidor")
    suspend fun desarAlbara(
        @Body request: AlbaraDesarRequestDto
    ): Response<AlbaraCreatRespostaDto>

    /** Obté la llista de proveïdors per al desplegable. */
    @GET("albara-proveidor/proveidors")
    suspend fun obtenirProveidors(): Response<List<ProviderResumDto>>

    /** Obté la llista de matèries primeres per al desplegable. */
    @GET("albara-proveidor/materies-primeres")
    suspend fun obtenirMateriesPrimeres(): Response<List<MaterialPrimeraResumDto>>

}
