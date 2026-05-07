package cat.copernic.easytraza.albaraproveidor.data.repository

import cat.copernic.easytraza.albaraproveidor.model.AlbaraCreatRespostaDto
import cat.copernic.easytraza.albaraproveidor.model.AlbaraDesarRequestDto
import cat.copernic.easytraza.albaraproveidor.model.OcrRespostaDto
import cat.copernic.easytraza.model.MaterialPrimeraResumDto
import cat.copernic.easytraza.model.ProviderResumDto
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

    /**
     * Envia les dades de l'albarà al backend per desar-lo.
     *
     * @param request DTO amb les dades de l'albarà.
     * @return [Result] amb l'[AlbaraCreatRespostaDto] en cas d'èxit.
     */
    suspend fun desarAlbara(request: AlbaraDesarRequestDto): Result<AlbaraCreatRespostaDto>

    suspend fun obtenirProveidors(): Result<List<ProviderResumDto>>
    suspend fun obtenirMateriesPrimeres(): Result<List<MaterialPrimeraResumDto>>
}