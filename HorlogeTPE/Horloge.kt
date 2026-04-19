package com.example.horlogetpe

import android.os.Build
import androidx.annotation.RequiresApi
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.material3.TextFieldDefaults
import androidx.compose.material3.TopAppBar
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import kotlinx.coroutines.delay
import java.time.ZoneId
import java.time.ZonedDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale


// Sert de "carte d'identité" pour chaque ville (Nom + Fuseau)
data class CityClock(val name: String, val timeZone: ZoneId)

@RequiresApi(Build.VERSION_CODES.O)
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun WorldClockApp(modifier: Modifier = Modifier){
    // Variables qui changent à l'écran

    // Liste initiale des villes
    var selectedCities by remember { mutableStateOf(listOf(
        CityClock("Yaounde", ZoneId.of("Africa/Douala")),
        CityClock("Abidjan", ZoneId.of("Africa/Abidjan")),
        CityClock("Douala", ZoneId.of("Africa/Douala"))
    )) }

    var is24h by remember { mutableStateOf(true) } // Format de l'heure
    var showSearch by remember { mutableStateOf(false) } // Afficher/Masquer la recherche
    var filterText by remember { mutableStateOf("") } // Texte tapé pour chercher

    // Compteur pour mettre à jour l'heure chaque seconde
    var tick by remember { mutableStateOf(0L) }
    LaunchedEffect(Unit) {
        while(true) {
            delay(1000)
            tick++
        }
    }

    // STRUCTURE DE L'INTERFACE
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Horloge Mondiale", fontSize = 22.sp, fontWeight = FontWeight.Medium) },
                actions = {
                    // Bouton "+" pour basculer vers la recherche
                    IconButton(onClick = { showSearch = !showSearch }) {
                        Icon(if (showSearch) Icons.Default.Delete else Icons.Default.Add, contentDescription = null)
                    }
                }
            )
        },
        containerColor = Color(0xFFF7F7F7) // Fond gris très clair comme sur l'image
    ) { padding ->
        Column(modifier = Modifier.padding(padding).fillMaxSize()) {

            if (showSearch) {
                // 4. SECTION RECHERCHE ET AJOUT (Points 7 & 8)
                TextField(
                    value = filterText,
                    onValueChange = { filterText = it },
                    modifier = Modifier.fillMaxWidth().padding(16.dp),
                    placeholder = { Text("Rechercher une ville...") },
                    leadingIcon = { Icon(Icons.Default.Search, null) },
                    shape = RoundedCornerShape(12.dp),
                    colors = TextFieldDefaults.colors(focusedIndicatorColor = Color.Transparent, unfocusedIndicatorColor = Color.Transparent)
                )

                // On récupère toutes les zones mondiales et on filtre par le texte tapé
                val zones = ZoneId.getAvailableZoneIds().sorted()
                val filtered = zones.filter { it.contains(filterText, ignoreCase = true) }

                LazyColumn(modifier = Modifier.weight(1f)) {
                    items(filtered) { zoneId ->
                        Text(
                            text = zoneId,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable {
                                    // Nettoyer le nom de la zone et ajouter à la liste
                                    val cityName = zoneId.split("/").last().replace("_", " ")
                                    selectedCities = selectedCities + CityClock(cityName, ZoneId.of(zoneId))
                                    showSearch = false // Fermer la recherche après l'ajout
                                    filterText = ""
                                }
                                .padding(16.dp)
                        )
                    }
                }
            } else {
                // --- HORLOGE CENTRALE (Points 1, 2, 6)
                Column(
                    modifier = Modifier.fillMaxWidth().padding(vertical = 40.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    val now = ZonedDateTime.now()
                    // Affichage de l'heure
                    Text(
                        text = now.format(DateTimeFormatter.ofPattern(if(is24h) "HH:mm:ss" else "hh:mm:ss a")),
                        fontSize = 64.sp,
                        fontWeight = FontWeight.Light
                    )
                    // Affichage de la date
                    Text(
                        text = now.format(DateTimeFormatter.ofPattern("EEE. d MMM.", Locale.FRENCH)),
                        color = Color.Gray,
                        fontSize = 18.sp
                    )
                    Text(
                        text = "heure normale d'Afrique de l'Ouest",
                        color = Color.Gray,
                        fontSize = 14.sp
                    )
                }

                //LISTE DES CARTES (Villes sélectionnées)
                LazyColumn(
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(selectedCities) { city ->
                        ModernClockCard(city, is24h) {
                            // Supprimer la ville de la liste (Point 8)
                            selectedCities = selectedCities.filter { it != city }
                        }
                    }
                }
            }
        }
    }
}

// --- COMPOSANT POUR CHAQUE CARTE DE VILLE
@RequiresApi(Build.VERSION_CODES.O)
@Composable
fun ModernClockCard(city: CityClock, is24h: Boolean, onDelete: () -> Unit) {
    val cityTime = ZonedDateTime.now(city.timeZone)
    val localTime = ZonedDateTime.now()

    // Calcul de la différence d'heures (Point 6)
    val diffSeconds = cityTime.offset.totalSeconds - localTime.offset.totalSeconds
    val diffHours = diffSeconds / 3600
    val diffText = when {
        diffHours.toLong() == 0L -> "0 heure de moins"
        diffHours > 0 -> "$diffHours heure(s) de plus"
        else -> "${Math.abs(diffHours)} heure(s) de moins"
    }

    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(24.dp), // Coins arrondis professionnels
        colors = CardDefaults.cardColors(containerColor = Color.White),
        elevation = CardDefaults.cardElevation(0.dp)
    ) {
        Row(
            modifier = Modifier.padding(20.dp).fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(text = city.name, fontSize = 20.sp, fontWeight = FontWeight.SemiBold)
                // Date et décalage
                Text(
                    text = "${cityTime.format(DateTimeFormatter.ofPattern("d MMM."))}, $diffText",
                    color = Color.Gray,
                    fontSize = 13.sp
                )
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                // Heure de la ville distante
                Text(
                    text = cityTime.format(DateTimeFormatter.ofPattern(if(is24h) "HH:mm" else "hh:mm a")),
                    fontSize = 32.sp,
                    fontWeight = FontWeight.Normal
                )
                // Bouton de suppression
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = null, tint = Color.LightGray)
                }
            }
        }
    }
}
@Preview(showBackground = true, showSystemUi = true)
@Composable
fun WorldClockApp(){
    Surface(modifier = Modifier.fillMaxSize()){ WorldClockApp()}
}




