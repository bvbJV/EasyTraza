package cat.copernic.easytraza.albaraproveidor.model

import cat.copernic.easytraza.albaraproveidor.data.repository.AlbaraProveidorRepository
import okhttp3.MultipartBody

/**
 * Cas d'ús que encapsula la lògica d'enviar una imatge per a l'OCR.
 *
 * @param repository repositori d'albarà de proveïdor.
 */
class ProcessarOcrUseCase(
    private val repository: AlbaraProveidorRepository
) {

    /**
     * Executa el cas d'ús enviant la [imatge] al repositori.
     *
     * @param imatge part multipart amb la imatge de l'albarà.
     * @return [Result] amb l'[OcrRespostaDto] o l'excepció.
     */
    suspend operator fun invoke(imatge: MultipartBody.Part): Result<OcrRespostaDto> =
        repository.processarOcr(imatge)
}