package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.QuranCatalog
import com.example.data.model.AppPreferences
import com.example.data.model.AudioPlaybackState
import com.example.data.model.Reciter
import com.example.data.model.Surah
import com.example.ui.components.ReciterAvatar
import com.example.ui.components.SakinahSearchBar
import com.example.ui.theme.GoldPrimary
import com.example.ui.theme.GoldText
import com.example.ui.theme.LocalSakinahColors
import com.example.ui.theme.SapphireBottom
import com.example.ui.theme.SapphireTop

@Composable
fun RecitersScreen(
    preferences: AppPreferences,
    audioState: AudioPlaybackState,
    favoriteReciterIds: Set<String>,
    onPlayWithReciter: (Surah, Reciter) -> Unit,
    onToggleFavorite: (String) -> Unit,
    contentPadding: PaddingValues
) {
    val extras = LocalSakinahColors.current
    var searchQuery by remember { mutableStateOf("") }
    var selectedCountry by remember { mutableStateOf("All") }
    var showOnlyFavorites by remember { mutableStateOf(false) }

    val lastSurah = audioState.currentSurah ?: QuranCatalog.surahByNumber(preferences.lastSurahNumber)
    val lastReciter = audioState.currentReciter ?: QuranCatalog.reciterById(preferences.lastReciterId)
    val featuredReciter = QuranCatalog.reciters.firstOrNull { it.isFeatured } ?: QuranCatalog.reciters.first()

    val filtered by remember(searchQuery, selectedCountry, showOnlyFavorites, favoriteReciterIds) {
        derivedStateOf {
            QuranCatalog.reciters.filter { r ->
                val matchesFav = !showOnlyFavorites || favoriteReciterIds.contains(r.id)
                val matchesCountry = selectedCountry == "All" || r.country == selectedCountry
                val matchesQuery = searchQuery.isBlank() ||
                    r.name.lowercase().contains(searchQuery.lowercase()) ||
                    r.country.lowercase().contains(searchQuery.lowercase()) ||
                    r.style.lowercase().contains(searchQuery.lowercase())
                matchesFav && matchesCountry && matchesQuery
            }
        }
    }

    val groupedByCountry = remember(filtered) {
        filtered.groupBy { it.country }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = contentPadding.calculateTopPadding() + 10.dp,
            bottom = contentPadding.calculateBottomPadding() + 18.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Reciters",
                style = MaterialTheme.typography.headlineLarge,
                color = MaterialTheme.colorScheme.onBackground
            )
        }

        item {
            SakinahSearchBar(
                query = searchQuery,
                onQueryChange = { searchQuery = it },
                placeholder = "Search reciters by name or country...",
                modifier = Modifier.testTag("reciters_search_bar")
            )
        }

        // Country Filter Chips
        item {
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                items(QuranCatalog.reciterCountries, key = { it }) { country ->
                    val active = selectedCountry == country && !showOnlyFavorites
                    Surface(
                        onClick = {
                            selectedCountry = country
                            showOnlyFavorites = false
                        },
                        shape = RoundedCornerShape(50),
                        color = if (active) extras.goldSoft else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (active) extras.gold else extras.cardBorder),
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        val flag = when (country) {
                            "Saudi Arabia" -> "🇸🇦 "
                            "Egypt" -> "🇪🇬 "
                            "Kuwait" -> "🇰🇼 "
                            "UAE" -> "🇦🇪 "
                            "Iraq" -> "🇮🇶 "
                            "Sudan" -> "🇸🇩 "
                            "Yemen" -> "🇾🇪 "
                            else -> ""
                        }
                        Text(
                            text = "$flag$country",
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) extras.gold else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 9.dp)
                        )
                    }
                }
            }
        }

        // Reciter of the Day Sapphire Card
        if (searchQuery.isBlank() && selectedCountry == "All" && !showOnlyFavorites) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("reciter_of_day_card"),
                    shape = RoundedCornerShape(22.dp),
                    color = SapphireBottom,
                    border = BorderStroke(1.dp, Color(0xFF2B3F72).copy(alpha = 0.7f))
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.horizontalGradient(
                                    listOf(SapphireBottom, SapphireTop)
                                )
                            )
                            .padding(18.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "● RECITER OF THE DAY",
                                style = MaterialTheme.typography.labelSmall,
                                color = GoldText,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = featuredReciter.name,
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White
                            )
                            Text(
                                text = "${featuredReciter.country} · ${featuredReciter.style}",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.78f)
                            )
                            Spacer(modifier = Modifier.height(14.dp))
                            Button(
                                onClick = { onPlayWithReciter(lastSurah, featuredReciter) },
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = Color.White.copy(alpha = 0.16f),
                                    contentColor = Color.White
                                ),
                                shape = RoundedCornerShape(50),
                                modifier = Modifier.height(48.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PlayArrow,
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp)
                                )
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Listen")
                            }
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        ReciterAvatar(
                            reciter = featuredReciter,
                            size = 86.dp,
                            isCircular = true
                        )
                    }
                }
            }

            // Continue card
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onPlayWithReciter(lastSurah, lastReciter) },
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extras.cardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        ReciterAvatar(reciter = lastReciter, size = 42.dp)
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "● CONTINUE",
                                style = MaterialTheme.typography.labelSmall,
                                color = extras.gold
                            )
                            Text(
                                text = lastSurah.englishName,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = lastReciter.name,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = "Play",
                            tint = extras.gold,
                            modifier = Modifier.size(28.dp)
                        )
                    }
                }
            }

            // Most Popular Horizontal Row
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Most popular",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                        items(QuranCatalog.reciters.filter { it.isPopular }, key = { "pop_${it.id}" }) { r ->
                            Column(
                                modifier = Modifier
                                    .width(96.dp)
                                    .clickable { onPlayWithReciter(lastSurah, r) },
                                horizontalAlignment = Alignment.CenterHorizontally
                            ) {
                                ReciterAvatar(reciter = r, size = 84.dp, isCircular = true)
                                Spacer(modifier = Modifier.height(8.dp))
                                Text(
                                    text = r.name,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onBackground,
                                    textAlign = TextAlign.Center,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            // Playlists Row (Favourites + Special Sets)
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = "Playlists",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        item {
                            Surface(
                                onClick = { showOnlyFavorites = true },
                                shape = RoundedCornerShape(18.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, extras.gold.copy(alpha = 0.4f)),
                                modifier = Modifier
                                    .width(126.dp)
                                    .height(132.dp)
                                    .testTag("favorites_playlist_card")
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(12.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally,
                                    verticalArrangement = Arrangement.Center
                                ) {
                                    Box(
                                        modifier = Modifier
                                            .size(54.dp)
                                            .clip(CircleShape)
                                            .background(extras.goldSoft),
                                        contentAlignment = Alignment.Center
                                    ) {
                                        Icon(
                                            imageVector = Icons.Rounded.Star,
                                            contentDescription = null,
                                            tint = GoldPrimary,
                                            modifier = Modifier.size(32.dp)
                                        )
                                    }
                                    Spacer(modifier = Modifier.height(10.dp))
                                    Text(
                                        text = "Favourites",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                    Text(
                                        text = "${favoriteReciterIds.size} reciters",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        items(
                            listOf(
                                Triple("dosari", "Yasser Al-Dosari", "Special set"),
                                Triple("kurdi", "Raad Al-Kurdi", "Calm set"),
                                Triple("balushi", "Hazza Al-Balushi", "Night set")
                            ),
                            key = { it.first }
                        ) { (id, name, tag) ->
                            val r = QuranCatalog.reciterById(id)
                            Surface(
                                onClick = { onPlayWithReciter(QuranCatalog.surahByNumber(67), r) },
                                shape = RoundedCornerShape(18.dp),
                                color = r.accentColor.copy(alpha = 0.25f),
                                border = BorderStroke(1.dp, r.accentColor.copy(alpha = 0.5f)),
                                modifier = Modifier
                                    .width(136.dp)
                                    .height(132.dp)
                            ) {
                                Column(
                                    modifier = Modifier
                                        .fillMaxSize()
                                        .padding(12.dp),
                                    verticalArrangement = Arrangement.SpaceBetween
                                ) {
                                    ReciterAvatar(reciter = r, size = 44.dp)
                                    Column {
                                        Text(
                                            text = tag,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GoldText
                                        )
                                        Text(
                                            text = name,
                                            style = MaterialTheme.typography.titleSmall,
                                            color = MaterialTheme.colorScheme.onSurface,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }

        if (showOnlyFavorites) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Favourite reciters",
                        style = MaterialTheme.typography.titleLarge,
                        color = extras.gold
                    )
                    Text(
                        text = "Show all",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .clickable { showOnlyFavorites = false }
                            .padding(8.dp)
                    )
                }
            }
        }

        // Grouped Sections by Country
        if (groupedByCountry.isEmpty()) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, extras.cardBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = if (showOnlyFavorites) "No favourites yet" else "No reciters found",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (showOnlyFavorites) "Tap the star icon on any reciter to save them here." else "Try another name or clear your filters.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            groupedByCountry.forEach { (country, list) ->
                item(key = "header_$country") {
                    Text(
                        text = "From $country",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onBackground,
                        modifier = Modifier.padding(top = 4.dp)
                    )
                }
                item(key = "row_$country") {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        items(list, key = { "${country}_${it.id}" }) { r ->
                            val isFav = favoriteReciterIds.contains(r.id)
                            Surface(
                                modifier = Modifier
                                    .width(126.dp)
                                    .clickable { onPlayWithReciter(lastSurah, r) },
                                shape = RoundedCornerShape(16.dp),
                                color = MaterialTheme.colorScheme.surface,
                                border = BorderStroke(1.dp, extras.cardBorder)
                            ) {
                                Column(
                                    modifier = Modifier.padding(10.dp),
                                    horizontalAlignment = Alignment.CenterHorizontally
                                ) {
                                    Box(modifier = Modifier.fillMaxWidth()) {
                                        ReciterAvatar(
                                            reciter = r,
                                            size = 76.dp,
                                            isCircular = true,
                                            modifier = Modifier.align(Alignment.Center)
                                        )
                                        IconButton(
                                            onClick = { onToggleFavorite(r.id) },
                                            modifier = Modifier.align(Alignment.TopEnd)
                                        ) {
                                            Icon(
                                                imageVector = if (isFav) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                                                contentDescription = "Favorite reciter",
                                                tint = if (isFav) GoldPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                                modifier = Modifier.size(18.dp)
                                            )
                                        }
                                    }
                                    Spacer(modifier = Modifier.height(6.dp))
                                    Text(
                                        text = r.name,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        textAlign = TextAlign.Center,
                                        maxLines = 2,
                                        minLines = 2,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = r.style,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
