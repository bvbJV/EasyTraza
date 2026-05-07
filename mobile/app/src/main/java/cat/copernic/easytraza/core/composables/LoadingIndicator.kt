package cat.copernic.easytraza.core.composables

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp

/**
 * Indicador de càrrega centrat que ocupa tot l'espai disponible.
 * Si s'especifica [missatge], el mostra sota el spinner.
 *
 * @param modifier modificador opcional.
 * @param missatge text descriptiu de l'operació en curs, o null per mostrar només el spinner.
 */
@Composable
fun LoadingIndicator(
    modifier: Modifier = Modifier,
    missatge: String? = null
) {
    Column(
        modifier = modifier.fillMaxSize(),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        CircularProgressIndicator()
        if (missatge != null) {
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = missatge,
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}