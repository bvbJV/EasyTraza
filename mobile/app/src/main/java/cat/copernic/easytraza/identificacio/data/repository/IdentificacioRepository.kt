package cat.copernic.easytraza.identificacio.data.repository

import cat.copernic.easytraza.identificacio.model.OperariResumDto

/**
 * Interfície del repositori d'identificació (RF29).
 */
interface IdentificacioRepository {

    /**
     * Obté la llista d'operaris disponibles per a la identificació.
     *
     * @return [Result] amb la llista d'operaris o error.
     */
    suspend fun obtenirOperaris(): Result<List<OperariResumDto>>
}