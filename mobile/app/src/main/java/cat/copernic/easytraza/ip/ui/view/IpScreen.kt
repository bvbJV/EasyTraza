// ip/ui/view/IpScreen.kt
package cat.copernic.easytraza.ip.ui.view

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import cat.copernic.easytraza.R
import cat.copernic.easytraza.ip.ui.viewmodel.ConfiguracioViewModel

/**
 * Pantalla de configuració de la connexió al servidor.
 * Accessible per qualsevol usuari sense autenticació (RF15).
 *
 * @param viewModel ViewModel de configuració.
 * @param onBack callback per tornar a la pantalla anterior.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfiguracioScreen(
    viewModel: ConfiguracioViewModel,
    onBack: () -> Unit
) {
    val ipInput by viewModel.ipInput.collectAsState()
    val saved by viewModel.saved.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(stringResource(R.string.configuracio_servidor)) },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                            contentDescription = stringResource(R.string.tornar)
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .padding(24.dp)
                .fillMaxWidth(),
            verticalArrangement = Arrangement.spacedBy(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = stringResource(R.string.adreca_ip_servidor),
                style = MaterialTheme.typography.titleMedium
            )

            OutlinedTextField(
                value = ipInput,
                onValueChange = viewModel::onIpChanged,
                label = { Text(stringResource(R.string.ip_servidor_label)) },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = viewModel::saveIp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.desar_configuracio))
            }

            Button(
                onClick = viewModel::testConnection,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(stringResource(R.string.provar_connexio))
            }

            val connectionStatus by viewModel.connectionStatus.collectAsState()
            connectionStatus?.let { status ->
                val statusStr = status.asString()
                Text(
                    text = statusStr,
                    color = if (statusStr.startsWith("✓"))
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.error
                )
            }

            if (saved) {
                Text(
                    text = stringResource(R.string.ip_desada_correctament),
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}