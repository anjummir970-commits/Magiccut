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
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.TextFields
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.model.TextAnimStyle
import com.example.model.TextStickerOverlay
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioGold
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun TextAndStickersCard(
    overlays: List<TextStickerOverlay>,
    onAddOverlay: (text: String, isSticker: Boolean, emoji: String, colorHex: Long, animStyle: TextAnimStyle, scale: Float) -> Unit,
    onDeleteOverlay: (String) -> Unit
) {
    var captionText by remember { mutableStateOf("") }
    var animStyle by remember { mutableStateOf(TextAnimStyle.FADE_UP) }
    var colorHex by remember { mutableLongStateOf(0xFFF5B82EL) }
    var textScale by remember { mutableFloatStateOf(1.0f) }

    val stickers = listOf("🔥", "⚡", "🛡️", "🎬", "✨", "💥", "👑", "🚀")
    val colorPresets = listOf(
        "Gold" to 0xFFF5B82EL,
        "Cyan" to 0xFF00D4FFL,
        "White" to 0xFFFFFFFFL,
        "Violet" to 0xFF9D4EDDL,
        "Coral" to 0xFFFF5722L
    )

    StudioPanelCard(title = "Text Animation & Stickers", accent = RoyalPurple) {
        OutlinedTextField(
            value = captionText,
            onValueChange = { captionText = it },
            label = { Text("Enter animated title or caption") },
            singleLine = true,
            modifier = Modifier.fillMaxWidth().testTag("overlay_text_input")
        )
        Spacer(Modifier.height(6.dp))
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            TextAnimStyle.entries.forEach { style ->
                FilterChip(
                    selected = animStyle == style,
                    onClick = { animStyle = style },
                    label = { Text(style.label) }
                )
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            colorPresets.forEach { (label, hex) ->
                FilterChip(
                    selected = colorHex == hex,
                    onClick = { colorHex = hex },
                    label = { Text(label) }
                )
            }
        }
        StudioSliderRow("Overlay Size", textScale, 0.6f..2.2f, "%.2fx".format(textScale), RoyalPurple) {
            textScale = it
        }
        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            Button(
                onClick = {
                    val txt = captionText.trim().ifBlank { "MAGIC CUT" }
                    onAddOverlay(txt, false, "", colorHex, animStyle, textScale)
                    captionText = ""
                },
                colors = ButtonDefaults.buttonColors(containerColor = RoyalPurple, contentColor = TextPrimary),
                modifier = Modifier.weight(1f).testTag("add_text_overlay_btn")
            ) {
                Icon(Icons.Default.TextFields, contentDescription = null, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(5.dp))
                Text("Add Text")
            }
        }
        Spacer(Modifier.height(6.dp))
        Text("Tap a Sticker to Stamp on Timeline", style = MaterialTheme.typography.labelMedium, color = TextSecondary)
        Row(
            modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            stickers.forEach { emoji ->
                OutlinedButton(
                    onClick = { onAddOverlay(captionText.trim(), true, emoji, colorHex, animStyle, textScale) },
                    border = BorderStroke(1.dp, StudioGold.copy(alpha = 0.6f)),
                    modifier = Modifier.height(38.dp)
                ) {
                    Icon(Icons.Default.Add, contentDescription = null, tint = StudioGold, modifier = Modifier.size(13.dp))
                    Text(" $emoji")
                }
            }
        }

        if (overlays.isNotEmpty()) {
            Spacer(Modifier.height(6.dp))
            overlays.forEach { ov ->
                Surface(
                    color = StudioBlack.copy(alpha = 0.55f),
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, StudioBorder),
                    modifier = Modifier.fillMaxWidth().padding(vertical = 2.dp)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(
                            text = "${ov.stickerEmoji} ${ov.text} (${ov.animStyle.label})".trim(),
                            style = MaterialTheme.typography.bodySmall,
                            color = ElectricCyan,
                            modifier = Modifier.weight(1f)
                        )
                        IconButton(onClick = { onDeleteOverlay(ov.id) }, modifier = Modifier.size(30.dp)) {
                            Icon(Icons.Default.DeleteOutline, contentDescription = "Delete overlay", tint = ErrorCrimson, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }
}
