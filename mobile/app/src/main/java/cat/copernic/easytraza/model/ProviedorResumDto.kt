package cat.copernic.easytraza.model

/**
 * Resum d'un proveïdor per als desplegables de selecció.
 *
 * @property id  identificador únic del proveïdor a la BD.
 * @property cif CIF del proveïdor (mostrat al desplegable).
 * @property nom nom comercial del proveïdor.
 */
data class ProviderResumDto(
    val id: Long,
    val cif: String,
    val nom: String
)