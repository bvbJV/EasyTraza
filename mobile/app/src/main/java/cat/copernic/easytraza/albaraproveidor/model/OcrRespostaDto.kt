package cat.copernic.easytraza.albaraproveidor.model

import com.google.gson.annotations.SerializedName

/**
 * DTO de dades que representa la resposta completa del endpoint
 * `POST /api/albara-proveidor/ocr`.
 */
data class OcrRespostaDto(
    @SerializedName("dataRecepcio")
    val dataRecepcio: String?,

    @SerializedName("nomProveidor")
    val nomProveidor: String?,

    @SerializedName("cifProveidor")
    val cifProveidor: String?,

    @SerializedName("proveidorId")
    val proveidorId: String?,

    @SerializedName("proveidorNou")
    val proveidorNou: Boolean,

    @SerializedName("linies")
    val linies: List<OcrLiniaRespostaDto>
)