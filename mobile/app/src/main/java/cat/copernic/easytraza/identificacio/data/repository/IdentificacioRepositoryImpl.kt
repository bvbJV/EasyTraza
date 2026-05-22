package cat.copernic.easytraza.identificacio.data.repository

import cat.copernic.easytraza.identificacio.data.api.IdentificacioApiService
import cat.copernic.easytraza.identificacio.model.OperariResumDto

/**
 * Implementació del repositori d'identificació.
 *
 * @param apiService servei Retrofit per al backend.
 */
class IdentificacioRepositoryImpl(
    private val apiService: IdentificacioApiService
) : IdentificacioRepository {

    /**
     * {@inheritDoc}
     */
    override suspend fun obtenirOperaris(): Result<List<OperariResumDto>> =
        runCatching { apiService.obtenirOperaris() }
}