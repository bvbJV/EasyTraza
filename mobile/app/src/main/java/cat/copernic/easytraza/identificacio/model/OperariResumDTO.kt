package cat.copernic.easytraza.identificacio.model

/**
 * DTO que representa un operari per a la pantalla d'identificació (RF29).
 *
 * @param id identificador únic de l'usuari.
 * @param nom nom de l'operari.
 * @param cognoms cognoms de l'operari.
 * @param esAdmin true si té rol d'administrador.
 * @param avatar URL de l'avatar o null.
 */
data class OperariResumDto(
    val id: Long,
    val nom: String,
    val cognoms: String,
    val esAdmin: Boolean,
    val avatar: String?
) {
    /** Nom complet formatat. */
    val nomComplet: String get() = "$nom $cognoms"

    /** Rol llegible per a la UI. */
    val rol: String get() = if (esAdmin) "Responsable" else "Treballador/a"

    /** Inicials per a l'avatar generat. */
    val inicials: String get() = "${nom.firstOrNull() ?: ""}${cognoms.firstOrNull() ?: ""}"
        .uppercase()
}