package cat.copernic.easytraza.albaraproveidor.model

import com.google.gson.annotations.SerializedName

/**
 * DTO de dades que representa la resposta completa del endpoint
 * `POST /api/albara-proveidor/ocr`.
 *
 * Conté les dades extretes per Google Gemini de la imatge d'un albarà de
 * proveïdor, enriquides amb la resolució de proveïdor i matèries primeres
 * contra la base de dades del backend.
 *
 * ### Gestió d'entitats no trobades
 * Si [proveidorNou] és `true`, el proveïdor no existeix a la BD i l'usuari
 * no podrà desar l'albarà fins que l'administrador el creï al web.
 * El mateix s'aplica a les línies amb [OcrLiniaRespostaDto.materiaPrimeraNova].
 *
 * @property dataRecepcio Data de recepció en format ISO 8601 (`YYYY-MM-DD`).
 *   Pot ser `null` si l'OCR no l'ha pogut identificar.
 * @property nomProveidor Nom del proveïdor extret per l'OCR. Pot ser `null`.
 * @property cifProveidor CIF del proveïdor extret per l'OCR (format `A12345678`).
 *   Pot ser `null`.
 * @property proveidorId Identificador del proveïdor resolt a la BD.
 *   `null` si [proveidorNou] és `true`.
 * @property proveidorNou `true` si el proveïdor extret per l'OCR no existeix a la BD.
 *   La UI ha de mostrar un avís vermell i bloquejar el desament.
 * @property linies Llista de línies de lot extretes i enriquides.
 *   Pot estar buida si l'OCR no ha identificat cap lot.
 */
data class OcrRespostaDto(
    @SerializedName("dataRecepcio")
    val dataRecepcio: String?,

    @SerializedName("nomProveidor")
    val nomProveidor: String?,

    @SerializedName("cifProveidor")
    val cifProveidor: String?,

    @SerializedName("proveidorId")
    val proveidorId: Long?,

    @SerializedName("proveidorNou")
    val proveidorNou: Boolean,

    @SerializedName("linies")
    val linies: List<OcrLiniaRespostaDto>
)