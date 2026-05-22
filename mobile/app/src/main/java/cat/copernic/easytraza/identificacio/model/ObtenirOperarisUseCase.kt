package cat.copernic.easytraza.identificacio.model

import cat.copernic.easytraza.identificacio.data.repository.IdentificacioRepository

/**
 * Cas d'ús per obtenir la llista d'operaris (RF29).
 *
 * @param repository repositori d'identificació.
 */
class ObtenirOperarisUseCase(
    private val repository: IdentificacioRepository
) {
    /**
     * Executa el cas d'ús.
     *
     * @return [Result] amb la llista d'operaris o error.
     */
    suspend operator fun invoke(): Result<List<OperariResumDto>> =
        repository.obtenirOperaris()
}