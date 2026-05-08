package cat.copernic.easytraza.lot.model

import cat.copernic.easytraza.lot.data.repository.LotRepository

/** Cas d'ús per obtenir lots filtrats per estat i/o matèria primera. */
class ObtenirLotsUseCase(private val repositori: LotRepository) {
    suspend operator fun invoke(estat: String? = null, materiaPrimeraId: Long? = null) =
        repositori.obtenirLots(estat, materiaPrimeraId)
}