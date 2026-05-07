package cat.copernic.easytraza.albaraproveidor.model

import com.google.gson.annotations.SerializedName

/**
 * DTO de dades que representa una línia de lot extreta per l'OCR del backend.
 *
 */
data class OcrLiniaRespostaDto(
    @SerializedName("idLot")
    val idLot: String?,

    @SerializedName("nomMateriaPrimera")
    val nomMateriaPrimera: String?,

    @SerializedName("quantitat")
    val quantitat: Double?,

    @SerializedName("unitats")
    val unitats: String?,

    @SerializedName("materiaPrimeraId")
    val materiaPrimeraId: Long?,

    @SerializedName("materiaPrimeraNova")
    val materiaPrimeraNova: Boolean
)