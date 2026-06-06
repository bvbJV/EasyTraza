package cat.copernic.easytraza.core.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cat.copernic.easytraza.R
import coil.compose.AsyncImage


private val ColorAmber800 = Color(0xFF78350F)
private val ColorAmber50 = Color(0xFFFFFBEB)

/**
 * Pantalla principal de l'aplicació internacionalitzada.
 *
 * @param onNouAlbara callback quan es prem "Nou albarà".
 * @param onIniciarLot callback quan es prem "Iniciar lot".
 * @param onFinalitzarLot callback quan es prem "Finalitzar lot".
 * @param onConfiguracio callback quan es prem el botó de configuració.
 * @param onLogout callback quan es prem el botó de logout.
 */
@Composable
fun HomeScreen(
    nomUsuari: String,
    rolUsuari: String,
    avatarUrl: String?,
    onNouAlbara: () -> Unit,
    onIniciarLot: () -> Unit,
    onFinalitzarLot: () -> Unit,
    onConfiguracio: () -> Unit,
    onLogout: () -> Unit
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    Scaffold(
        containerColor = ColorAmber50,
        topBar = {
            HomeTopBar(
                nomUsuari = nomUsuari,
                rolUsuari = rolUsuari,
                avatarUrl = avatarUrl,
                onConfiguracio = onConfiguracio,
                onLogout = onLogout
            )
        },
        bottomBar = {
            HomeBottomBar(
                selectedTab = selectedTab,
                onTabSelected = { selectedTab = it },
                onIniciarLot = onIniciarLot,
                onFinalitzarLot = onFinalitzarLot
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(horizontal = 16.dp, vertical = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            BotoAccioPrincipal(
                text = stringResource(R.string.nou_albara),
                subtext = stringResource(R.string.fotografiar_ocr),
                icon = Icons.Default.CameraAlt,
                color = Color(0xFF1D4ED8),
                subtextColor = Color(0xFF93C5FD),
                modifier = Modifier.weight(1f),
                onClick = onNouAlbara
            )
            BotoAccioPrincipal(
                text = stringResource(R.string.iniciar_lot),
                subtext = stringResource(R.string.marcar_en_us),
                icon = Icons.Default.PlayArrow,
                color = Color(0xFF16A34A),
                subtextColor = Color(0xFF86EFAC),
                modifier = Modifier.weight(1f),
                onClick = onIniciarLot
            )
            BotoAccioPrincipal(
                text = stringResource(R.string.finalitzar_lot),
                subtext = stringResource(R.string.marcar_finalitzat),
                icon = Icons.Default.CheckBox,
                color = ColorAmber800,
                subtextColor = Color(0xFFFCD34D),
                modifier = Modifier.weight(1f),
                onClick = onFinalitzarLot
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun HomeTopBar(
    nomUsuari: String,
    rolUsuari: String,
    avatarUrl: String?,
    onConfiguracio: () -> Unit,
    onLogout: () -> Unit
) {
    TopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(
                    modifier = Modifier
                        .size(36.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.25f)),
                    contentAlignment = Alignment.Center
                ) {
                    if (!avatarUrl.isNullOrBlank()) {
                        AsyncImage(
                            model = avatarUrl,   // URL absoluta passada des de NavGraph
                            contentDescription = nomUsuari,
                            modifier = Modifier
                                .size(36.dp)
                                .clip(CircleShape),
                            contentScale = androidx.compose.ui.layout.ContentScale.Crop
                        )
                    } else {
                        Text(
                            text = nomUsuari.split(" ").take(2)
                                .joinToString("") { it.first().toString() },
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 13.sp
                        )
                    }
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column {
                    Text(nomUsuari, color = Color.White, fontSize = 14.sp)
                    Text(rolUsuari, color = Color(0xFFFDE68A), fontSize = 11.sp)
                }
            }
        },
        actions = {
            IconButton(onClick = onConfiguracio) {
                Icon(Icons.Default.Settings, contentDescription = stringResource(R.string.configuracio), tint = Color.White)
            }
            IconButton(onClick = onLogout) {
                Icon(Icons.AutoMirrored.Filled.Logout, contentDescription = stringResource(R.string.tancar_sessio), tint = Color.White)
            }
        },
        colors = TopAppBarDefaults.topAppBarColors(containerColor = ColorAmber800)
    )
}

@Composable
private fun HomeBottomBar(
    selectedTab: Int,
    onTabSelected: (Int) -> Unit,
    onIniciarLot: () -> Unit,
    onFinalitzarLot: () -> Unit
) {
    NavigationBar(containerColor = Color.White) {
        NavigationBarItem(
            selected = selectedTab == 0,
            onClick = { onTabSelected(0) },
            icon = { Icon(Icons.Default.Layers, contentDescription = null) },
            label = { Text(stringResource(R.string.inici)) },
            colors = NavigationBarItemDefaults.colors(indicatorColor = ColorAmber50)
        )
        NavigationBarItem(
            selected = selectedTab == 1,
            onClick = {
                onTabSelected(1)
                onIniciarLot()
            },
            icon = { Icon(Icons.Default.PlayArrow, contentDescription = null) },
            label = { Text(stringResource(R.string.iniciar_lot)) },
            colors = NavigationBarItemDefaults.colors(indicatorColor = ColorAmber50)
        )
        NavigationBarItem(
            selected = selectedTab == 2,
            onClick = {
                onTabSelected(2)
                onFinalitzarLot()
            },
            icon = { Icon(Icons.Default.CheckBox, contentDescription = null) },
            label = { Text(stringResource(R.string.finalitzar_lot)) },
            colors = NavigationBarItemDefaults.colors(indicatorColor = ColorAmber50)
        )
    }
}

@Composable
private fun BotoAccioPrincipal(
    text: String,
    subtext: String,
    icon: ImageVector,
    color: Color,
    subtextColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Button(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        colors = ButtonDefaults.buttonColors(containerColor = color),
        shape = MaterialTheme.shapes.large
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(icon, contentDescription = null, modifier = Modifier.size(48.dp))
            Spacer(modifier = Modifier.height(8.dp))
            Text(text, fontSize = 18.sp, fontWeight = FontWeight.Medium)
            Text(subtext, fontSize = 12.sp, color = subtextColor)
        }
    }
}
