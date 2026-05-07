package cat.copernic.easytraza.albaraproveidor.ui.viewmodel

/**
 * Estats possibles de la pantalla d'albarà de proveïdor.
 */
sealed class AlbaraProveidorUiState {

    /** Estat inicial, sense cap operació en curs. */
    data object Idle : AlbaraProveidorUiState()

    /** S'està processant la imatge amb OCR o desant l'albarà. */
    data object Loading : AlbaraProveidorUiState()

    /**
     * OCR completat. [formulari] conté les dades prefomplides i editables.
     * Comprova [AlbaraFormulariEstat.proveidorNou] i
     * [LiniaFormulariEstat.materiaPrimeraNova] per mostrar avisos vermells.
     */
    data class Editing(val formulari: AlbaraFormulariEstat) : AlbaraProveidorUiState()

    /**
     * Albarà desat correctament. [albaraId] és l'identificador assignat pel backend.
     */
    data class Desat(val albaraId: Long) : AlbaraProveidorUiState()

    /** Error durant l'OCR, el desament o la comunicació amb el backend. */
    data class Error(val missatge: String) : AlbaraProveidorUiState()
}