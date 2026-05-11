package cat.copernic.easytraza.albaraproveidor.model

/**
 * DTO de petició per desar un albarà de proveïdor via l'API REST.
 * Mapeja directament als camps de l'[AlbaraProveidorDTO] del backend.
 *
 * @property dataRecepcio data en format ISO 8601 (YYYY-MM-DD).
 * @property proveidorId  ID del proveïdor existent a la BD.
 * @property lots         llista de línies de lot.
 */
data class AlbaraDesarRequestDto(
    val dataRecepcio: String,
    val proveidorId: String,
    val lots: List<LiniaDesarRequestDto>
)

/**
 * DTO d'una línia de lot dins la petició de desar albarà.
 *
 * @property idLot            identificador del lot (de l'embalatge).
 * @property materiaPrimeraId ID de la matèria primera existent a la BD.
 * @property quantitat        quantitat recepcionada.
 * @property unitats          unitats de la quantitat.
 */
data class LiniaDesarRequestDto(
    val idLot: String,
    val materiaPrimeraId: Long,
    val quantitat: Double,
    val unitats: String
)

/**
 * DTO de resposta mínim del backend en crear un albarà.
 * Captura únicament l'[id] de l'albarà creat; la resta de camps del
 * [AlbaraProveidorDTO] del backend s'ignoren.
 *
 * @property id identificador assignat pel backend.
 */
data class AlbaraCreatRespostaDto(
    val id: Long
)