// ip/ui/view/IpScreen.kt
package cat.copernic.easytraza.ip.ui.view

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack   // ← NOMÉS aquest
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import cat.copernic.easytraza.ip.ui.viewmodel.ConfiguracioViewModel

/**
 * Pantalla de configuració de la connexió al servidor.
 * Accessible per qualsevol usuari sense autenticació (RF15).
 *
 * @param viewModel ViewModel de configuració.
 * @param onBack callback per tornar a la pantalla anterior.
 */
@OptIn(ExperimentalMaterial3Api::class)   // ← afegit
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
                title = { Text("Configuració del servidor") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.ArrowBack,  // ← canviat
                            contentDescription = "Tornar"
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
                text = "Adreça IP del servidor",
                style = MaterialTheme.typography.titleMedium
            )

            OutlinedTextField(
                value = ipInput,
                onValueChange = viewModel::onIpChanged,
                label = { Text("IP del servidor (ex: 192.168.1.100)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = viewModel::saveIp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Desar configuració")
            }

            // Dins el Column, després del Button "Desar configuració":

            Button(
                onClick = viewModel::testConnection,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Provar connexió")
            }

            val connectionStatus by viewModel.connectionStatus.collectAsState()
            connectionStatus?.let { status ->
                Text(
                    text = status,
                    color = if (status.startsWith("✓"))
                        MaterialTheme.colorScheme.primary
                    else
                        MaterialTheme.colorScheme.error
                )
            }

            if (saved) {
                Text(
                    text = "✓ IP desada correctament",
                    color = MaterialTheme.colorScheme.primary
                )
            }
        }
    }
}