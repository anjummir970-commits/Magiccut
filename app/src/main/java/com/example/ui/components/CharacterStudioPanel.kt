package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.catalog.CharacterCatalogRepository
import com.example.catalog.CharacterCategory
import com.example.catalog.CharacterPreset
import com.example.model.ActorLayerConfig
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioGold
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun CharacterCatalogLibraryCard(
    selectedActor: ActorLayerConfig?,
    onSpawnCharacterPreset: (CharacterPreset) -> Unit,
    onApplyPresetToSelected: (CharacterPreset) -> Unit,
    onUpdateSelectedActor: (ActorLayerConfig) -> Unit
) {
    var query by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf<CharacterCategory?>(null) }
    val filtered = remember(query, selectedCategory) {
        CharacterCatalogRepository.searchCharacters(query, selectedCategory, limit = 60)
    }

    val clothingSwatches = listOf(
        0xFF1E293BL, 0xFF4C1D95L, 0xFF0F766EL,
        0xFF991B1BL, 0xFF92400EL, 0xFF1D4ED8L
    )

    StudioPanelCard(
        title = "AI Character Studio (${CharacterCatalogRepository.totalCharacters}+ Actors)",
        accent = RoyalPurple
    ) {
        Text(
            text = "Browse ${CharacterCatalogRepository.totalCharacters} character presets, place multiple actors in one scene, customize outfits, and adjust green-screen & timeline timing.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )
        Spacer(Modifier.height(6.dp))

        OutlinedTextField(
            value = query,
            onValueChange = { query = it },
            placeholder = { Text("Search 1,200+ heroes, actors, outfits…") },
            leadingIcon = { Icon(Icons.Default.Search, contentDescription = null, tint = ElectricCyan) },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("character_search_input")
        )

        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            FilterChip(
                selected = selectedCategory == null,
                onClick = { selectedCategory = null },
                label = { Text("All (${CharacterCatalogRepository.totalCharacters})") }
            )
            CharacterCategory.entries.forEach { cat ->
                FilterChip(
                    selected = selectedCategory == cat,
                    onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                    label = { Text(cat.label) }
                )
            }
        }

        if (selectedActor != null) {
            Spacer(Modifier.height(6.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
                Text("Outfit Color:", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
                clothingSwatches.forEach { hex ->
                    Box(
                        modifier = Modifier
                            .size(26.dp)
                            .clip(CircleShape)
                            .background(Color(hex))
                            .border(
                                width = if (selectedActor.clothingColorHex == hex) 2.5.dp else 1.dp,
                                color = if (selectedActor.clothingColorHex == hex) StudioGold else StudioBorder,
                                shape = CircleShape
                            )
                            .clickable { onUpdateSelectedActor(selectedActor.copy(clothingColorHex = hex)) }
                    )
                }
            }
            StudioSliderRow(
                label = "Timeline Start",
                value = selectedActor.startMs / 1000f,
                valueRange = 0f..14f,
                formattedValue = "%.1fs".format(selectedActor.startMs / 1000f),
                accent = ElectricCyan
            ) { onUpdateSelectedActor(selectedActor.copy(startMs = (it * 1000L).toLong())) }
            StudioSliderRow(
                label = "Scene Duration",
                value = selectedActor.durationMs / 1000f,
                valueRange = 1f..20f,
                formattedValue = "%.1fs".format(selectedActor.durationMs / 1000f),
                accent = StudioGold
            ) { onUpdateSelectedActor(selectedActor.copy(durationMs = (it * 1000L).toLong())) }
        }

        Spacer(Modifier.height(6.dp))
        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(max = 260.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            items(filtered, key = { it.id }) { preset ->
                Surface(
                    color = StudioBlack.copy(alpha = 0.6f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, StudioBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            Box(
                                modifier = Modifier
                                    .size(32.dp)
                                    .clip(RoundedCornerShape(8.dp))
                                    .background(Color(preset.clothingColorHex))
                                    .border(1.5.dp, Color(preset.rimLightHex), RoundedCornerShape(8.dp)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(Icons.Default.Groups, contentDescription = null, tint = Color(preset.rimLightHex), modifier = Modifier.size(16.dp))
                            }
                            Spacer(Modifier.width(8.dp))
                            Column {
                                Text(
                                    preset.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    "${preset.category.label} • ${preset.clothingStyle} • ${"%.2fx".format(preset.heightMultiplier)}H",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Spacer(Modifier.width(6.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                            if (selectedActor != null) {
                                OutlinedButton(
                                    onClick = { onApplyPresetToSelected(preset) },
                                    modifier = Modifier.height(34.dp)
                                ) {
                                    Text("Equip", style = MaterialTheme.typography.labelSmall, color = ElectricCyan)
                                }
                            }
                            Button(
                                onClick = { onSpawnCharacterPreset(preset) },
                                colors = ButtonDefaults.buttonColors(containerColor = SuccessEmerald, contentColor = StudioBlack),
                                modifier = Modifier.height(34.dp)
                            ) {
                                Icon(Icons.Default.Add, contentDescription = null, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(2.dp))
                                Text("Add", style = MaterialTheme.typography.labelSmall)
                            }
                        }
                    }
                }
            }
        }
    }
}
