package cat.copernic.easytraza.albaraproveidor.ui.viewmodel

import cat.copernic.easytraza.core.UiText

sealed class AlbaraProveidorUiState {

    data object Idle : AlbaraProveidorUiState()

    /**
     * Operació en curs. [missatge] descriu què s'està fent per mostrar-ho a l'usuari.
     */
    data class Loading(val missatge: UiText = UiText.StringResource(cat.copernic.easytraza.R.string.carregant)) : AlbaraProveidorUiState()

    data class Editing(val formulari: AlbaraFormulariEstat) : AlbaraProveidorUiState()

    data class Desat(val albaraId: Long) : AlbaraProveidorUiState()

    data class Error(val missatge: UiText) : AlbaraProveidorUiState()
}