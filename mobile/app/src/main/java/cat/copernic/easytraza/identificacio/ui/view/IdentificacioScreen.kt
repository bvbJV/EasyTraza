package cat.copernic.easytraza.identificacio.ui.view

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.viewmodel.compose.viewModel
import cat.copernic.easytraza.R
import cat.copernic.easytraza.core.ViewModelFactory
import cat.copernic.easytraza.core.composables.LoadingIndicator
import cat.copernic.easytraza.identificacio.model.OperariResumDto
import cat.copernic.easytraza.identificacio.ui.viewmodel.IdentificacioUiState
import cat.copernic.easytraza.identificacio.ui.viewmodel.IdentificacioViewModel
import cat.copernic.easytraza.ip.data.repository.SettingsRepository
import androidx.compose.foundation.Image
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource

private val ColorAmber800 = Color(0xFF78350F)
private val ColorAmber50  = Color(0xFFFFFBEB)
private val ColorAmber200 = Color(0xFFFDE68A)

/**
 * Pantalla d'identificació d'operari internacionalitzada.
 */
@Composable
fun IdentificacioScreen(
    settingsRepository: SettingsRepository,
    onIdentificat: (OperariResumDto) -> Unit,
    onConfiguracio: () -> Unit
) {
    val vm = viewModel<IdentificacioViewModel>(
        factory = ViewModelFactory { IdentificacioViewModel(settingsRepository) }
    )
    val uiState by vm.uiState.collectAsState()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ColorAmber800)
    ) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(top = 48.dp, bottom = 24.dp)
        ) {
            IconButton(
                onClick = onConfiguracio,
                modifier = Modifier
                    .align(Alignment.TopEnd)
                    .padding(end = 8.dp)
            ) {
                Icon(
                    Icons.Default.Settings,
                    contentDescription = stringResource(R.string.configuracio),
                    tint = Color.White
                )
            }

            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Box(
                    modifier = Modifier
                        .size(80.dp)
                        .clip(CircleShape)
                        .border(2.dp, Color(0xFFE5E7EB), CircleShape)  // ← afegit
                        .background(Color.White),
                    contentAlignment = Alignment.Center
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo_easytraza),
                        contentDescription = stringResource(R.string.app_name),
                        modifier = Modifier
                            .fillMaxSize(),          // ← tret el padding(10.dp)
                        contentScale = ContentScale.Crop  // ← Fit → Crop
                    )
                }
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.app_name),
                    color = Color.White,
                    fontSize = 24.sp,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = stringResource(R.string.qui_ets),
                    color = ColorAmber200,
                    fontSize = 14.sp
                )
            }
        }

        Box(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f)
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(ColorAmber50)
                .padding(16.dp)
        ) {
            when (val estat = uiState) {
                is IdentificacioUiState.Loading -> {
                    LoadingIndicator(modifier = Modifier.align(Alignment.Center))
                }

                is IdentificacioUiState.Error -> {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = estat.missatge.asString(),
                            color = Color(0xFF991B1B),
                            textAlign = TextAlign.Center,
                            fontSize = 14.sp
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = { vm.carregarOperaris() },
                            colors = ButtonDefaults.buttonColors(containerColor = ColorAmber800)
                        ) {
                            Text(stringResource(R.string.reintentar))
                        }
                    }
                }

                is IdentificacioUiState.Carregat -> {
                    Column(modifier = Modifier.fillMaxSize()) {
                        LazyVerticalGrid(
                            columns = GridCells.Fixed(2),
                            modifier = Modifier.weight(1f),
                            horizontalArrangement = Arrangement.spacedBy(12.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            items(estat.operaris) { operari ->
                                TarjetaOperari(
                                    operari = operari,
                                    seleccionat = estat.seleccionat?.id == operari.id,
                                    onClick = { onIdentificat(operari) }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}

/**
 * Targeta individual d'un operari a la graella.
 */
@Composable
private fun TarjetaOperari(
    operari: OperariResumDto,
    seleccionat: Boolean,
    onClick: () -> Unit
) {
    val avatarColors = listOf(
        Color(0xFFB45309), Color(0xFFD97706), Color(0xFF92400E),
        Color(0xFFF59E0B), Color(0xFF78350F)
    )
    val avatarColor = avatarColors[operari.id.toInt() % avatarColors.size]

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .then(
                if (seleccionat) Modifier.border(2.dp, ColorAmber800, RoundedCornerShape(14.dp))
                else Modifier
            ),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (seleccionat) Color(0xFFFEF3C7) else Color.White
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (seleccionat) 4.dp else 1.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(avatarColor),
                contentAlignment = Alignment.Center
            ) {
                if (operari.avatar != null) {
                    Icon(
                        Icons.Default.Person,
                        contentDescription = null,
                        tint = Color.White,
                        modifier = Modifier.size(28.dp)
                    )
                } else {
                    Text(
                        text = operari.inicials,
                        color = Color.White,
                        fontWeight = FontWeight.Bold,
                        fontSize = 16.sp
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = operari.nomComplet,
                color = Color(0xFF111827),
                fontSize = 13.sp,
                fontWeight = FontWeight.SemiBold,
                textAlign = TextAlign.Center,
                maxLines = 2
            )
            Text(
                text = operari.rol,
                color = ColorAmber800,
                fontSize = 11.sp,
                textAlign = TextAlign.Center
            )
        }
    }
}
