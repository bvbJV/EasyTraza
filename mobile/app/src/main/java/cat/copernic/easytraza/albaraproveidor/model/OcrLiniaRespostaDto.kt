package cat.copernic.easytraza.albaraproveidor.model

import com.google.gson.annotations.SerializedName

/**
 * DTO de dades que representa una línia de lot extreta per l'OCR del backend.
 *
 * Cada instància correspon a un lot identificat dins de la imatge de l'albarà
 * de proveïdor processada per Google Gemini.
 *
 * @property idLot Identificador del lot tal com apareix a l'embalatge.
 *   Pot ser `null` si l'OCR no l'ha pogut llegir.
 * @property nomMateriaPrimera Nom de la matèria primera extret per l'OCR.
 *   Pot ser `null` si no s'ha pogut identificar.
 * @property quantitat Quantitat recepcionada extreta per l'OCR.
 *   Pot ser `null` si no s'ha pogut llegir.
 * @property unitats Unitats de la quantitat (ex: "kg", "L", "u").
 *   Pot ser `null` si no s'ha pogut llegir.
 * @property materiaPrimeraId Identificador de la matèria primera resolta a la BD.
 *   `null` si [materiaPrimeraNova] és `true`.
 * @property materiaPrimeraNova `true` si la matèria primera no existeix a la BD i
 *   cal que l'administrador la creï abans de poder desar l'albarà.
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