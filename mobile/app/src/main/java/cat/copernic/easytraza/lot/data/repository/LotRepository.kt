package cat.copernic.easytraza.lot.data.repository

import cat.copernic.easytraza.lot.model.LotDto

/** Interfície del repositori de lots. */
interface LotRepository {
    suspend fun obtenirLots(estat: String?, materiaPrimeraId: Long?): Result<List<LotDto>>
    suspend fun iniciarLot(id: Long): Result<LotDto>
    suspend fun finalitzarLot(id: Long): Result<LotDto>
}