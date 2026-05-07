package cat.copernic.easytraza.lot.data.repository

import cat.copernic.easytraza.lot.data.api.LotApiService
import cat.copernic.easytraza.lot.model.LotDto

/** Implementació del repositori de lots que delega a l'API REST. */
class LotRepositoryImpl(private val api: LotApiService) : LotRepository {

    override suspend fun obtenirLots(estat: String?, materiaPrimeraId: Long?): Result<List<LotDto>> =
        runCatching {
            val r = api.obtenirLots(estat, materiaPrimeraId)
            if (r.isSuccessful) r.body()!! else error("Error ${r.code()}")
        }

    override suspend fun iniciarLot(id: Long): Result<LotDto> =
        runCatching {
            val r = api.iniciarLot(id)
            if (r.isSuccessful) r.body()!! else error(r.errorBody()?.string() ?: "Error ${r.code()}")
        }

    override suspend fun finalitzarLot(id: Long): Result<LotDto> =
        runCatching {
            val r = api.finalitzarLot(id)
            if (r.isSuccessful) r.body()!! else error(r.errorBody()?.string() ?: "Error ${r.code()}")
        }
}