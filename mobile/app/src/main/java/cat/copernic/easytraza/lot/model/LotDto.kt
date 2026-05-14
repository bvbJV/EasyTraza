package cat.copernic.easytraza.lot.model

import com.google.gson.annotations.SerializedName

/** DTO que representa un lot retornat pel backend. */
data class LotDto(
    @SerializedName("id") val id: Long,
    @SerializedName("idLot") val idLot: String,
    @SerializedName("estat") val estat: String,
    @SerializedName("materiaPrimeraId") val materiaPrimeraId: Long,
    @SerializedName("materiaPrimeraNom") val materiaPrimeraNom: String,
    @SerializedName("proveidorId") val proveidorId: String,
    @SerializedName("proveidorNom") val proveidorNom: String,
    @SerializedName("dataCaducitat") val dataCaducitat: String?,
    @SerializedName("dataObertura") val dataObertura: String?,
    @SerializedName("dataAcabament") val dataAcabament: String?
)