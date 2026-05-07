package cat.copernic.easytraza.albaraproveidor.ui.viewmodel

/**
 * Estat editable d'una línia de lot dins el formulari d'albarà.
 *
 * @property idLot identificador del lot (editable).
 * @property nomMateriaPrimera nom de la matèria primera (editable).
 * @property quantitat quantitat en text per poder-la editar lliurement.
 * @property unitats unitats (editable).
 * @property materiaPrimeraId ID resolt a la BD, o null si no existeix.
 * @property materiaPrimeraNova true si la matèria primera no existeix a la BD.
 */
data class LiniaFormulariEstat(
    val idLot: String = "",
    val nomMateriaPrimera: String = "",
    val quantitat: String = "",
    val unitats: String = "",
    val materiaPrimeraId: Long? = null,
    val materiaPrimeraNova: Boolean = false
)

/**
 * Estat editable de la capçalera i les línies del formulari d'albarà de proveïdor.
 * S'omple a partir del resultat OCR i l'usuari el pot modificar abans de desar.
 *
 * @property dataRecepcio data de recepció (editable).
 * @property nomProveidor nom del proveïdor (editable).
 * @property cifProveidor CIF del proveïdor (editable).
 * @property proveidorId ID resolt a la BD, o null si no existeix.
 * @property proveidorNou true si el proveïdor no existeix a la BD.
 * @property linies llista de línies editables.
 */
data class AlbaraFormulariEstat(
    val dataRecepcio: String = "",
    val nomProveidor: String = "",
    val cifProveidor: String = "",
    val proveidorId: Long? = null,
    val proveidorNou: Boolean = false,
    val linies: List<LiniaFormulariEstat> = emptyList()
)