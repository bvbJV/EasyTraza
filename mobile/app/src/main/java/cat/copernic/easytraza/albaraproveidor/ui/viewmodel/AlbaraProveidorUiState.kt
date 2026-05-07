package cat.copernic.easytraza.albaraproveidor.ui.viewmodel

sealed class AlbaraProveidorUiState {

    data object Idle : AlbaraProveidorUiState()

    /**
     * Operació en curs. [missatge] descriu què s'està fent per mostrar-ho a l'usuari.
     */
    data class Loading(val missatge: String = "Carregant...") : AlbaraProveidorUiState()

    data class Editing(val formulari: AlbaraFormulariEstat) : AlbaraProveidorUiState()

    data class Desat(val albaraId: Long) : AlbaraProveidorUiState()

    data class Error(val missatge: String) : AlbaraProveidorUiState()
}