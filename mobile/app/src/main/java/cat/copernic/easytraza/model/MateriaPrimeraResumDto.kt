package cat.copernic.easytraza.model

/**
 * Resum d'una matèria primera per als desplegables de selecció.
 *
 * @property id  identificador únic a la BD.
 * @property nom nom de la matèria primera.
 */
data class MaterialPrimeraResumDto(
    val id: Long,
    val nom: String
)