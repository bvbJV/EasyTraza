package cat.copernic.easytraza.identificacio.ui.viewmodel

import cat.copernic.easytraza.core.UiText
import cat.copernic.easytraza.identificacio.model.OperariResumDto

/**
 * Estats de la UI de la pantalla d'identificació (RF29).
 */
sealed class IdentificacioUiState {
    /** Carregant la llista d'operaris. */
    data object Loading : IdentificacioUiState()

    /**
     * Llista carregada correctament.
     *
     * @param operaris llista d'operaris disponibles.
     * @param seleccionat operari seleccionat o null si cap.
     */
    data class Carregat(
        val operaris: List<OperariResumDto>,
        val seleccionat: OperariResumDto? = null
    ) : IdentificacioUiState()

    /**
     * Error en carregar la llista.
     *
     * @param missatge descripció de l'error.
     */
    data class Error(val missatge: UiText) : IdentificacioUiState()
}