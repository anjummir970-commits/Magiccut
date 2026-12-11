package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccessibilityNew
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Groups
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ai.AiWorkflowSampleResponse
import com.example.model.ActorLayerConfig
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun HeightChangerWorkspacePanel(
    actors: List<ActorLayerConfig>,
    selectedActor: ActorLayerConfig?,
    aiPersonSample: AiWorkflowSampleResponse?,
    onDetectPeopleAiSample: () -> Unit,
    onSetupThreePersonScene: () -> Unit,
    onSelectActor: (String) -> Unit,
    onUpdateActor: (ActorLayerConfig) -> Unit,
    onKeyframeHeightForSelected: () -> Unit
) {
    var preserveProportions by remember { mutableStateOf(true) }

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        StudioPanelCard(title = "AI Individual Height Changer", accent = StudioGold) {
            Text(
                text = "Select any individual person in a multi-person scene and scale their apparent height up or down without stretching other people or the background.",
                style = MaterialTheme.typography.bodySmall,
                color = TextSecondary
            )

            Spacer(Modifier.height(8.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onDetectPeopleAiSample,
                    colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple, contentColor = TextPrimary),
                    modifier = Modifier.weight(1f).testTag("height_detect_people_btn")
                ) {
                    Icon(Icons.Default.AutoFixHigh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("Detect People (AI)")
                }
                OutlinedButton(
                    onClick = onSetupThreePersonScene,
                    modifier = Modifier.weight(1f).testTag("height_3_person_btn")
                ) {
                    Icon(Icons.Default.Groups, contentDescription = null, tint = ElectricCyan, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(5.dp))
                    Text("3-Person Scene", color = ElectricCyan)
                }
            }

            aiPersonSample?.let { sample ->
                Spacer(Modifier.height(8.dp))
                Surface(
                    color = StudioGold.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, StudioGold),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Default.Info, contentDescription = null, tint = StudioGold, modifier = Modifier.size(16.dp))
                            Spacer(Modifier.width(6.dp))
                            Text(sample.firebaseNotice, style = MaterialTheme.typography.labelSmall, color = StudioGold)
                        }
                        Text(sample.sampleOutput, style = MaterialTheme.typography.bodySmall, color = TextPrimary)
                    }
                }
            }

            Spacer(Modifier.height(8.dp))
            Text("Select Individual Person (${actors.size} in scene)", style = MaterialTheme.typography.labelMedium, color = ElectricCyan)
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                actors.forEachIndexed { idx, act ->
                    val tag = act.personSlotLabel.ifBlank { "Person ${idx + 1}" }
                    FilterChip(
                        selected = act.id == selectedActor?.id,
                        onClick = { onSelectActor(act.id) },
                        leadingIcon = { Icon(Icons.Default.AccessibilityNew, contentDescription = null, modifier = Modifier.size(15.dp)) },
                        label = { Text("$tag (${"%.2fx".format(act.heightMultiplier)})") },
                        modifier = Modifier.testTag("height_person_chip_$idx")
                    )
                }
            }
        }

        if (selectedActor != null) {
            StudioPanelCard(
                title = "Adjust ${selectedActor.personSlotLabel}: ${selectedActor.name}",
                accent = ElectricCyan
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Preserve Body Proportions", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                    Switch(
                        checked = preserveProportions,
                        onCheckedChange = { preserveProportions = it },
                        colors = SwitchDefaults.colors(checkedThumbColor = StudioBlack, checkedTrackColor = SuccessEmerald)
                    )
                }

                StudioSliderRow(
                    label = "Apparent Height",
                    value = selectedActor.heightMultiplier,
                    valueRange = 0.60f..1.75f,
                    formattedValue = "%.2fx (%d cm est.)".format(selectedActor.heightMultiplier, (170 * selectedActor.heightMultiplier).toInt()),
                    accent = StudioGold
                ) { newHeight ->
                    val proportionalWidth = if (preserveProportions) {
                        (0.85f + (newHeight - 1f) * 0.28f).coerceIn(0.75f, 1.35f)
                    } else {
                        selectedActor.widthMultiplier
                    }
                    // Anchor feet level cleanly while changing apparent height
                    val heightDelta = newHeight - selectedActor.heightMultiplier
                    val adjustedY = (selectedActor.posY - heightDelta * 0.14f).coerceIn(0.25f, 0.85f)
                    onUpdateActor(
                        selectedActor.copy(
                            heightMultiplier = newHeight,
                            widthMultiplier = proportionalWidth,
                            posY = adjustedY
                        )
                    )
                }

                StudioSliderRow(
                    label = "Shoulder / Width Balance",
                    value = selectedActor.widthMultiplier,
                    valueRange = 0.70f..1.45f,
                    formattedValue = "%.2fx".format(selectedActor.widthMultiplier),
                    accent = ElectricCyan
                ) { onUpdateActor(selectedActor.copy(widthMultiplier = it)) }

                StudioSliderRow(
                    label = "Ground Contact Shadow Opacity",
                    value = selectedActor.shadowOpacity,
                    valueRange = 0f..0.95f,
                    formattedValue = "${(selectedActor.shadowOpacity * 100).toInt()}%",
                    accent = RoyalPurple
                ) { onUpdateActor(selectedActor.copy(shadowOpacity = it)) }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(
                        onClick = { onUpdateActor(selectedActor.copy(heightMultiplier = 1.0f, widthMultiplier = 1.0f)) },
                        border = BorderStroke(1.dp, StudioBorder),
                        modifier = Modifier.weight(1f)
                    ) {
                        Text("Reset 1.0x", color = TextSecondary)
                    }
                    Button(
                        onClick = onKeyframeHeightForSelected,
                        colors = ButtonDefaults.buttonColors(containerColor = StudioGold, contentColor = StudioBlack),
                        modifier = Modifier.weight(1f).testTag("height_track_keyframe_btn")
                    ) {
                        Icon(Icons.Default.Diamond, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Track Frame")
                    }
                }
            }
        }
    }
}
