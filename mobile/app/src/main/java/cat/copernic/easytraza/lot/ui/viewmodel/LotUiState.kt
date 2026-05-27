package cat.copernic.easytraza.lot.ui.viewmodel

import cat.copernic.easytraza.core.UiText
import cat.copernic.easytraza.lot.model.LotDto

/** Estats possibles de la pantalla de gestió de lots. */
sealed class LotUiState {
    object Idle : LotUiState()
    object Loading : LotUiState()
    /** Llista de lots disponibles (EN_ESTOC o OBERT segons el flux). */
    data class Llistat(val lots: List<LotDto>) : LotUiState()
    /** Confirmació d'inici: inclou el lot conflictiu OBERT si n'hi ha un. */
    data class ConfirmacioIniciar(val lot: LotDto, val lotConflicte: LotDto?) : LotUiState()
    data class ConfirmacioFinalitzar(val lot: LotDto) : LotUiState()
    data class LotActualitzat(val lot: LotDto) : LotUiState()
    data class Error(val missatge: UiText) : LotUiState()
}