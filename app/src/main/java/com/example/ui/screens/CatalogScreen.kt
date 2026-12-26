package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AgeGroup
import com.example.data.DifficultyLevel
import com.example.data.GameCatalog
import com.example.data.GameModuleDescriptor
import com.example.data.local.GameProgressEntity
import com.example.ui.CatalogUiState
import com.example.ui.components.tvFocusableAction
import com.example.ui.theme.AmberSecondary
import com.example.ui.theme.CoralWarn
import com.example.ui.theme.EmeraldOk
import com.example.ui.theme.VioletAccent

@Composable
fun CatalogScreen(
    state: CatalogUiState,
    progressMap: Map<Int, GameProgressEntity>,
    activeResidentCount: Int,
    onQueryChange: (String) -> Unit,
    onSelectWorld: (String?) -> Unit,
    onSelectAgeGroup: (AgeGroup) -> Unit,
    onSelectDifficulty: (Int) -> Unit,
    onLoadMore: () -> Unit,
    onPlayGame: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    Column(modifier = modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Column {
                Text("14 Kategoride 1.000 Oyun", style = MaterialTheme.typography.headlineSmall)
                Text(
                    text = "Bellekte ${state.loadedCount} / ${GameCatalog.TOTAL_GAMES} başlık • $activeResidentCount aktif varlık",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.primary,
                )
            }

            OutlinedTextField(
                value = state.query,
                onValueChange = onQueryChange,
                placeholder = { Text(stringResource(R.string.catalog_search_hint)) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                trailingIcon = {
                    if (state.query.isNotEmpty()) {
                        IconButton(onClick = { onQueryChange("") }) {
                            Icon(Icons.Rounded.Close, contentDescription = "Temizle")
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = MaterialTheme.colorScheme.primary,
                    unfocusedBorderColor = MaterialTheme.colorScheme.outline,
                    focusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                    unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainer,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("catalog_search_input"),
            )

            // Age group + Difficulty filters
            LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                items(AgeGroup.entries, key = { it.key }) { ag ->
                    FilterChip(
                        selected = state.selectedAgeGroup == ag,
                        onClick = { onSelectAgeGroup(ag) },
                        label = { Text(ag.label) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.secondary,
                        ),
                    )
                }
                items(DifficultyLevel.entries, key = { "d_${it.level}" }) { dl ->
                    FilterChip(
                        selected = state.selectedDifficulty == dl.level,
                        onClick = { onSelectDifficulty(if (state.selectedDifficulty == dl.level) 0 else dl.level) },
                        label = { Text(dl.label) },
                    )
                }
            }

            // 14 Category Chips
            LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                item {
                    FilterChip(
                        selected = state.selectedWorldId == null,
                        onClick = { onSelectWorld(null) },
                        label = { Text("Tümü (1000)") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary,
                        ),
                        modifier = Modifier.testTag("filter_world_all"),
                    )
                }
                items(GameCatalog.worlds, key = { it.id }) { world ->
                    FilterChip(
                        selected = state.selectedWorldId == world.id,
                        onClick = { onSelectWorld(world.id) },
                        label = { Text("${world.title} (${world.count})") },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                            selectedLabelColor = MaterialTheme.colorScheme.primary,
                        ),
                        modifier = Modifier.testTag("filter_world_${world.id}"),
                    )
                }
            }
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            if (state.items.isEmpty()) {
                item {
                    Surface(
                        color = MaterialTheme.colorScheme.surfaceContainer,
                        shape = RoundedCornerShape(16.dp),
                        modifier = Modifier.fillMaxWidth(),
                    ) {
                        Column(
                            modifier = Modifier.padding(24.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Icon(Icons.Rounded.Search, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.size(32.dp))
                            Spacer(Modifier.height(8.dp))
                            Text("Seçili filtrelere uygun oyun bulunamadı.", style = MaterialTheme.typography.bodyMedium)
                        }
                    }
                }
            } else {
                items(state.items, key = { it.id }) { item ->
                    GameModuleRowCard(descriptor = item, progress = progressMap[item.id], onPlay = { onPlayGame(item.id) })
                }
                if (state.hasMore) {
                    item {
                        OutlinedButton(
                            onClick = onLoadMore,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(50.dp)
                                .testTag("catalog_load_more_button"),
                        ) {
                            Icon(Icons.Rounded.CloudDownload, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Sonraki 20 Modülü Yükle")
                        }
                    }
                }
            }
            item { Spacer(Modifier.height(12.dp)) }
        }
    }
}

@Composable
private fun GameModuleRowCard(
    descriptor: GameModuleDescriptor,
    progress: GameProgressEntity?,
    onPlay: () -> Unit,
) {
    val world = GameCatalog.worldById(descriptor.worldId)
    val diffLabel = DifficultyLevel.fromInt(descriptor.difficulty).label
    val diffColor = when (descriptor.difficulty) {
        1 -> EmeraldOk
        2 -> AmberSecondary
        3 -> CoralWarn
        else -> VioletAccent
    }

    Surface(
        color = MaterialTheme.colorScheme.surfaceContainer,
        shape = RoundedCornerShape(16.dp),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.6f)),
        modifier = Modifier
            .fillMaxWidth()
            .tvFocusableAction(shape = RoundedCornerShape(16.dp)) { onPlay() }
            .testTag("game_item_${descriptor.id}"),
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Surface(
                color = MaterialTheme.colorScheme.primaryContainer,
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(52.dp),
            ) {
                Column(verticalArrangement = Arrangement.Center, horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(Icons.Rounded.AutoAwesome, contentDescription = null, tint = diffColor, modifier = Modifier.size(16.dp))
                    Text("#${descriptor.id}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                }
            }
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(descriptor.title, style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Spacer(Modifier.height(3.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalAlignment = Alignment.CenterVertically) {
                    Text(world.title, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant, maxLines = 1)
                    Text("• ${descriptor.ageGroup.label}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                    Text("• $diffLabel", style = MaterialTheme.typography.labelSmall, color = diffColor)
                }
            }
            if (progress != null && progress.stars > 0) {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(end = 6.dp)) {
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = AmberSecondary, modifier = Modifier.size(16.dp))
                    Text("${progress.stars}", style = MaterialTheme.typography.labelMedium, color = AmberSecondary)
                }
            }
            Surface(
                color = MaterialTheme.colorScheme.primary.copy(alpha = 0.16f),
                shape = RoundedCornerShape(12.dp),
                modifier = Modifier.size(48.dp),
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.PlayArrow, contentDescription = "Oyna", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
                }
            }
        }
    }
}
