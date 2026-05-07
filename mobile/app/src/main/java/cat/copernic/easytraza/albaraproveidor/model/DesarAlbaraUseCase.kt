package cat.copernic.easytraza.albaraproveidor.model

import cat.copernic.easytraza.albaraproveidor.data.repository.AlbaraProveidorRepository

/**
 * Cas d'ús que encapsula la lògica de desar un albarà de proveïdor al backend.
 *
 * @param repository repositori d'albarà de proveïdor.
 */
class DesarAlbaraUseCase(
    private val repository: AlbaraProveidorRepository
) {

    /**
     * Executa el cas d'ús enviant les dades de l'albarà al repositori.
     *
     * @param request DTO amb les dades validades de l'albarà.
     * @return [Result] amb l'[AlbaraCreatRespostaDto] o l'excepció.
     */
    suspend operator fun invoke(request: AlbaraDesarRequestDto): Result<AlbaraCreatRespostaDto> =
        repository.desarAlbara(request)
}