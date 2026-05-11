package cat.copernic.easytraza.albaraproveidor.ui.viewmodel

/**
 * Estat editable d'una línia de lot dins el formulari d'albarà.
 *
 * @property idLot                identificador del lot (editable).
 * @property materiaPrimeraId     ID de la matèria primera seleccionada, o null.
 * @property quantitat            quantitat en text per poder-la editar lliurement.
 * @property unitats              unitats (editable).
 * @property materiaPrimeraNova   true si l'OCR va detectar una MP que no existeix a la BD.
 * @property nomMateriaPrimeraOcr nom llegit per l'OCR, per mostrar-lo al banner d'avís.
 *                                Buit en mode manual o si la MP s'ha resolt correctament.
 */
data class LiniaFormulariEstat(
    val idLot: String = "",
    val materiaPrimeraId: Long? = null,
    val quantitat: String = "",
    val unitats: String = "",
    val materiaPrimeraNova: Boolean = false,
    val nomMateriaPrimeraOcr: String = ""
)

/**
 * Estat editable de la capçalera i les línies del formulari d'albarà de proveïdor.
 *
 * @property dataRecepcio   data de recepció (editable).
 * @property proveidorId    ID del proveïdor seleccionat, o null.
 * @property proveidorNou   true si l'OCR va detectar un proveïdor que no existeix a la BD.
 * @property nomProveidorOcr nom (i CIF si existeix) llegit per l'OCR, per al banner d'avís.
 *                          Buit en mode manual o si el proveïdor s'ha resolt correctament.
 * @property linies         llista de línies editables.
 * @property esManual       true si el formulari s'ha creat per entrada manual (sense OCR).
 */
data class AlbaraFormulariEstat(
    val dataRecepcio: String = "",
    val proveidorId: String? = null,
    val proveidorNou: Boolean = false,
    val nomProveidorOcr: String = "",
    val linies: List<LiniaFormulariEstat> = emptyList(),
    val esManual: Boolean = false
)