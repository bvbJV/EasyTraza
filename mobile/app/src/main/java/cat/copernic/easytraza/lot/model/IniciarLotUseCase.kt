package cat.copernic.easytraza.lot.model

import cat.copernic.easytraza.lot.data.repository.LotRepository

/** Cas d'ús per iniciar un lot (EN_ESTOC → OBERT). */
class IniciarLotUseCase(private val repositori: LotRepository) {
    suspend operator fun invoke(id: Long) = repositori.iniciarLot(id)
}