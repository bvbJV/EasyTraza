package cat.copernic.easytraza.lot.ui.view

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import cat.copernic.easytraza.lot.model.LotDto
import androidx.compose.material.icons.filled.Clear
import androidx.compose.material.icons.filled.Search
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.res.stringResource

/** Llista de lots clicables. Mostra un missatge si la llista és buida. */
@Composable
fun LlistatLotsContent(
    lots: List<LotDto>,
    missatgeUit: String,
    colorBoto: Color,
    onSeleccionar: (LotDto) -> Unit
) {
    var filtre by remember { mutableStateOf("") }

    val lotsFiltrats = remember(filtre, lots) {
        if (filtre.isBlank()) lots
        else lots.filter {
            it.idLot.contains(filtre, ignoreCase = true) ||
                    it.materiaPrimeraNom.contains(filtre, ignoreCase = true)
        }
    }

    Column(modifier = Modifier.fillMaxSize()) {
        OutlinedTextField(
            value = filtre,
            onValueChange = { filtre = it },
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            placeholder = { Text(stringResource(cat.copernic.easytraza.R.string.cercar_placeholder)) },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
            trailingIcon = {
                if (filtre.isNotEmpty()) {
                    IconButton(onClick = { filtre = "" }) {
                        Icon(Icons.Default.Clear, contentDescription = "Esborrar")
                    }
                }
            },
            singleLine = true,
            shape = MaterialTheme.shapes.large
        )

        if (lotsFiltrats.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                Text(
                    if (filtre.isBlank()) missatgeUit else stringResource(cat.copernic.easytraza.R.string.cap_lot_coincideix, filtre),
                    color = Color.Gray
                )
            }
        } else {
            LazyColumn(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(lotsFiltrats) { lot ->
                    LotCard(lot = lot, color = colorBoto, onClick = { onSeleccionar(lot) })
                }
            }
        }
    }
}

/** Targeta resum d'un lot per al llistat. */
@Composable
private fun LotCard(lot: LotDto, color: Color, onClick: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth().clickable(onClick = onClick),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(lot.materiaPrimeraNom, fontWeight = FontWeight.Bold, fontSize = 16.sp)
                Text(lot.idLot, fontSize = 13.sp, color = Color.Gray)
                Text(lot.proveidorNom, fontSize = 12.sp, color = Color.Gray)
            }
            Text(
                text = lot.dataCaducitat ?: "-",
                fontSize = 12.sp,
                color = color
            )
        }
    }
}

/** Targeta amb el detall complet d'un lot per a les pantalles de confirmació. */
@Composable
fun LotDetallCard(lot: LotDto, color: Color) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            FilaDetall("Matèria primera", lot.materiaPrimeraNom)
            FilaDetall("Codi lot", lot.idLot, color)
            FilaDetall("Proveïdor", lot.proveidorNom)
            FilaDetall("Data Caducitat", lot.dataCaducitat ?: "—")
        }
    }
}

@Composable
private fun FilaDetall(label: String, valor: String, color: Color = Color.DarkGray) {
    Row {
        Text("$label: ", fontWeight = FontWeight.Medium, fontSize = 14.sp)
        Text(valor, fontSize = 14.sp, color = color)
    }
}

/** Pantalla d'èxit mostrada després d'una operació completada. */
@Composable
fun ResultatContent(missatge: String, color: Color, onTornar: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text("✓", fontSize = 64.sp, color = color)
        Spacer(modifier = Modifier.height(16.dp))
        Text(missatge, fontSize = 16.sp, fontWeight = FontWeight.Medium)
        Spacer(modifier = Modifier.height(32.dp))
        Button(
            onClick = onTornar,
            colors = ButtonDefaults.buttonColors(containerColor = color)
        ) { Text(stringResource(cat.copernic.easytraza.R.string.tornar)) }
    }
}

/** Pantalla d'error amb opció de reintent. */
@Composable
fun ErrorContent(missatge: String, onReintentar: () -> Unit) {
    Column(
        modifier = Modifier.fillMaxSize().padding(24.dp),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(stringResource(cat.copernic.easytraza.R.string.error), fontSize = 20.sp, fontWeight = FontWeight.Bold, color = Color.Red)
        Spacer(modifier = Modifier.height(8.dp))
        Text(missatge, fontSize = 14.sp, color = Color.Gray)
        Spacer(modifier = Modifier.height(24.dp))
        OutlinedButton(onClick = onReintentar) { Text(stringResource(cat.copernic.easytraza.R.string.reintentar)) }
    }
}

