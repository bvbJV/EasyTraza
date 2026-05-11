package cat.copernic.easytraza.model

/**
 * Resum d'un proveïdor per als desplegables de selecció.
 *
 * @property cif CIF del proveïdor (mostrat al desplegable).
 * @property nom nom comercial del proveïdor.
 */
data class ProviderResumDto(
    val cif: String,
    val nom: String
)