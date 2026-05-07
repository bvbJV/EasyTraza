package cat.copernic.easytraza.albaraproveidor.data.api

import cat.copernic.easytraza.albaraproveidor.model.OcrRespostaDto
import okhttp3.MultipartBody
import retrofit2.Response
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
}
