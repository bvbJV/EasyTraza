package cat.copernic.easytraza.lot.model

import cat.copernic.easytraza.lot.data.repository.LotRepository

/** Cas d'ús per finalitzar un lot (OBERT → ACABAT). */
class FinalitzarLotUseCase(private val repositori: LotRepository) {
    suspend operator fun invoke(id: Long) = repositori.finalitzarLot(id)
}