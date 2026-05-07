package cat.copernic.easytraza.core

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider

/**
 * Factory genèrica per crear ViewModels amb constructor parametritzat.
 * Ús: `viewModel(factory = ViewModelFactory { MeuViewModel(dep1, dep2) })`
 *
 * @param creator lambda que retorna una nova instància del ViewModel.
 */
class ViewModelFactory<T : ViewModel>(
    private val creator: () -> T
) : ViewModelProvider.Factory {

    @Suppress("UNCHECKED_CAST")
    override fun <T : ViewModel> create(modelClass: Class<T>): T = creator() as T
}