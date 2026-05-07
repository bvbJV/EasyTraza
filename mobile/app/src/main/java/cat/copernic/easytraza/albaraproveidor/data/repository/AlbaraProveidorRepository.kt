package cat.copernic.easytraza.albaraproveidor.data.repository

import cat.copernic.easytraza.albaraproveidor.model.OcrRespostaDto
import okhttp3.MultipartBody

/**
 * Contracte del repositori per a les operacions d'albarà de proveïdor.
 */
interface AlbaraProveidorRepository {

    /**
     * Envia una imatge al backend i retorna les dades extretes per OCR.
     *
     * @param imatge part multipart amb la imatge de l'albarà.
     * @return [Result] amb l'[OcrRespostaDto] en cas d'èxit, o l'excepció en cas d'error.
     */
    suspend fun processarOcr(imatge: MultipartBody.Part): Result<OcrRespostaDto>
}