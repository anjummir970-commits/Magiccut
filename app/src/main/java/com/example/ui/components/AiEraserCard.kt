package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.filled.AutoFixHigh
import androidx.compose.material.icons.filled.CleaningServices
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.ai.AiEraserMode
import com.example.ai.AiEraserUiState
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioSurfaceElevated
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun AiEraserCard(
    aiEraserState: AiEraserUiState,
    onRunAiEraser: (AiEraserMode, String) -> Unit
) {
    var selectedMode by remember { mutableStateOf(AiEraserMode.ERASE_OBJECT) }
    var targetObjectText by remember { mutableStateOf("") }

    val quickTargets = listOf(
        "Extra Person / Man",
        "Background Behind Man",
        "Unwanted Text / Date",
        "Owned Watermark",
        "Mic / Tripod"
    )

    StudioPanelCard(title = "AI Object, Text & Background Eraser", accent = RoyalPurple) {
        Text(
            text = "Choose AI Object, Person, Background, Text, or Owned Watermark removal (requires Firebase AI Logic for live cloud AI), or use the Manual Brush Eraser below offline.",
            style = MaterialTheme.typography.bodySmall,
            color = TextSecondary
        )

        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            AiEraserMode.entries.forEach { mode ->
                FilterChip(
                    selected = selectedMode == mode,
                    onClick = { selectedMode = mode },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Default.CleaningServices,
                            contentDescription = null,
                            modifier = Modifier.size(15.dp)
                        )
                    },
                    label = { Text(mode.label) },
                    colors = FilterChipDefaults.filterChipColors(
                        selectedContainerColor = RoyalPurple.copy(alpha = 0.30f),
                        selectedLabelColor = TextPrimary
                    ),
                    modifier = Modifier.testTag("ai_eraser_mode_${mode.name.lowercase()}")
                )
            }
        }

        Spacer(Modifier.height(6.dp))
        OutlinedTextField(
            value = targetObjectText,
            onValueChange = { targetObjectText = it },
            label = { Text(selectedMode.hint) },
            singleLine = true,
            modifier = Modifier
                .fillMaxWidth()
                .testTag("ai_eraser_target_input")
        )

        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            quickTargets.forEach { preset ->
                FilterChip(
                    selected = targetObjectText.equals(preset, ignoreCase = true),
                    onClick = {
                        targetObjectText = preset
                        selectedMode = when {
                            preset.contains("Background", ignoreCase = true) -> AiEraserMode.ERASE_MAN_BACKGROUND
                            preset.contains("Text", ignoreCase = true) -> AiEraserMode.ERASE_TEXT
                            preset.contains("Watermark", ignoreCase = true) -> AiEraserMode.ERASE_OWNED_WATERMARK
                            preset.contains("Person", ignoreCase = true) -> AiEraserMode.ERASE_PERSON
                            else -> AiEraserMode.ERASE_OBJECT
                        }
                    },
                    label = { Text(preset) }
                )
            }
        }

        Spacer(Modifier.height(8.dp))
        Button(
            onClick = { onRunAiEraser(selectedMode, targetObjectText) },
            enabled = aiEraserState !is AiEraserUiState.Loading,
            colors = ButtonDefaults.buttonColors(
                containerColor = RoyalPurple,
                contentColor = TextPrimary
            ),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp)
                .testTag("ai_eraser_run_btn")
        ) {
            if (aiEraserState is AiEraserUiState.Loading) {
                CircularProgressIndicator(
                    color = TextPrimary,
                    strokeWidth = 2.dp,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("Previewing AI Eraser…")
            } else {
                Icon(
                    imageVector = Icons.Default.AutoFixHigh,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(Modifier.width(8.dp))
                Text("Preview ${selectedMode.label}")
            }
        }

        when (aiEraserState) {
            is AiEraserUiState.Idle -> Unit
            is AiEraserUiState.Loading -> Unit
            is AiEraserUiState.PlaceholderSample -> {
                Spacer(Modifier.height(8.dp))
                Surface(
                    color = StudioGold.copy(alpha = 0.14f),
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, StudioGold),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("ai_eraser_firebase_notice")
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Info,
                            contentDescription = null,
                            tint = StudioGold,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = aiEraserState.firebaseNotice,
                            style = MaterialTheme.typography.bodySmall,
                            color = StudioGold
                        )
                    }
                }
                Spacer(Modifier.height(6.dp))
                aiEraserState.previewBitmap?.let { bmp ->
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(170.dp)
                            .clip(RoundedCornerShape(10.dp))
                            .background(StudioBlack)
                    ) {
                        Image(
                            bitmap = bmp.asImageBitmap(),
                            contentDescription = "Sample AI Eraser preview",
                            contentScale = ContentScale.Fit,
                            modifier = Modifier.matchParentSize()
                        )
                    }
                    Spacer(Modifier.height(6.dp))
                }
                Surface(
                    color = StudioSurfaceElevated,
                    shape = RoundedCornerShape(10.dp),
                    border = BorderStroke(1.dp, StudioBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = aiEraserState.sampleSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = ElectricCyan,
                        modifier = Modifier.padding(10.dp)
                    )
                }
            }
            is AiEraserUiState.Success -> {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = aiEraserState.summary,
                    style = MaterialTheme.typography.bodySmall,
                    color = ElectricCyan
                )
            }
            is AiEraserUiState.Error -> {
                Spacer(Modifier.height(8.dp))
                Text(
                    text = aiEraserState.message,
                    style = MaterialTheme.typography.bodySmall,
                    color = ErrorCrimson
                )
            }
        }
    }
}
