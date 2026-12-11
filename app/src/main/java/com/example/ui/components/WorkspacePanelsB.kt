package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.material.icons.filled.AudioFile
import androidx.compose.material.icons.filled.Diamond
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.engine.KeyframeEvaluator
import com.example.model.AudioTrackConfig
import com.example.model.ColorGradingState
import com.example.model.InterpolationCurve
import com.example.model.KeyframePoint
import com.example.model.KeyframeProperty
import com.example.model.ThreeDSceneState
import com.example.ui.theme.ElectricCyan
import com.example.ui.theme.ErrorCrimson
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.RoyalPurple
import com.example.ui.theme.StudioBlack
import com.example.ui.theme.StudioBorder
import com.example.ui.theme.StudioGold
import com.example.ui.theme.StudioSurfaceHigh
import com.example.ui.theme.SuccessEmerald
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary

@Composable
fun ThreeDWorkspacePanel(
    scene: ThreeDSceneState,
    onUpdateScene: (ThreeDSceneState) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        StudioPanelCard(title = "3D Virtual Camera Rig & Perspective", accent = ElectricCyan) {
            StudioSliderRow("Dolly Zoom", scene.dollyZoom, 0.6f..2.2f, "%.2fx".format(scene.dollyZoom)) {
                onUpdateScene(scene.copy(dollyZoom = it))
            }
            StudioSliderRow("Camera Roll (Dutch Tilt)", scene.cameraRollDeg, -35f..35f, "${scene.cameraRollDeg.toInt()}°") {
                onUpdateScene(scene.copy(cameraRollDeg = it))
            }
            StudioSliderRow("Focal Field of View", scene.fovDeg, 24f..100f, "${scene.fovDeg.toInt()}°") {
                onUpdateScene(scene.copy(fovDeg = it))
            }
            StudioSliderRow("Handheld Action Shake", scene.handheldShake, 0f..1f, "${(scene.handheldShake * 100).toInt()}%") {
                onUpdateScene(scene.copy(handheldShake = it))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Show 3D Perspective Floor Grid", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                Switch(
                    checked = scene.show3DGridAndGizmos,
                    onCheckedChange = { onUpdateScene(scene.copy(show3DGridAndGizmos = it)) },
                    colors = SwitchDefaults.colors(checkedThumbColor = StudioBlack, checkedTrackColor = ElectricCyan)
                )
            }
        }

        StudioPanelCard(title = "3D Key Lighting, God Rays & Shadows", accent = StudioGold) {
            StudioSliderRow("Key Light Azimuth", scene.keyLightAzimuthDeg, -180f..180f, "${scene.keyLightAzimuthDeg.toInt()}°", StudioGold) {
                onUpdateScene(scene.copy(keyLightAzimuthDeg = it))
            }
            StudioSliderRow("Volumetric God Rays", scene.volumetricGodRays, 0f..1f, "${(scene.volumetricGodRays * 100).toInt()}%", StudioGold) {
                onUpdateScene(scene.copy(volumetricGodRays = it))
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Cast Directional Ground Shadows", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                Switch(
                    checked = scene.castGroundShadows,
                    onCheckedChange = { onUpdateScene(scene.copy(castGroundShadows = it)) },
                    colors = SwitchDefaults.colors(checkedThumbColor = StudioBlack, checkedTrackColor = StudioGold)
                )
            }
        }

        StudioPanelCard(title = "3D Extruded Motion Graphics Title", accent = RoyalPurple) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Enable 3D Title Overlay", style = MaterialTheme.typography.bodyMedium, color = TextPrimary)
                Switch(
                    checked = scene.titleEnabled,
                    onCheckedChange = { onUpdateScene(scene.copy(titleEnabled = it)) },
                    colors = SwitchDefaults.colors(checkedThumbColor = StudioBlack, checkedTrackColor = RoyalPurple)
                )
            }
            OutlinedTextField(
                value = scene.motionTitleText,
                onValueChange = { onUpdateScene(scene.copy(motionTitleText = it)) },
                label = { Text("Film Title / Subtitle Text") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )
            StudioSliderRow("3D Extrusion Depth", scene.title3DDepth, 0f..1.5f, "%.2f".format(scene.title3DDepth), RoyalPurple) {
                onUpdateScene(scene.copy(title3DDepth = it))
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun AnimationWorkspacePanel(
    playheadMs: Long,
    keyframes: List<KeyframePoint>,
    selectedProperty: KeyframeProperty,
    selectedCurve: InterpolationCurve,
    onSelectProperty: (KeyframeProperty) -> Unit,
    onSelectCurve: (InterpolationCurve) -> Unit,
    onAddKeyframe: (KeyframeProperty, Float, InterpolationCurve) -> Unit,
    onClearPropertyKeyframes: (KeyframeProperty) -> Unit
) {
    val currentVal = KeyframeEvaluator.evaluate(keyframes, selectedProperty, playheadMs, selectedProperty.defaultVal)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        StudioPanelCard(title = "Keyframe Animation & Curve Rigging", accent = StudioGold) {
            Text("Select animated property & interpolation curve, then stamp keyframes along the playhead.", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            Spacer(Modifier.height(6.dp))
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                KeyframeProperty.entries.forEach { prop ->
                    FilterChip(
                        selected = prop == selectedProperty,
                        onClick = { onSelectProperty(prop) },
                        label = { Text(prop.label) }
                    )
                }
            }

            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                InterpolationCurve.entries.forEach { curve ->
                    FilterChip(
                        selected = curve == selectedCurve,
                        onClick = { onSelectCurve(curve) },
                        label = { Text(curve.label) }
                    )
                }
            }

            // Live Curve Graph Canvas
            Canvas(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(84.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(StudioBlack)
                    .border(1.dp, StudioBorder, RoundedCornerShape(10.dp))
                    .padding(10.dp)
            ) {
                val path = Path()
                val steps = 40
                for (i in 0..steps) {
                    val t = i.toFloat() / steps
                    val yNorm = KeyframeEvaluator.applyCurve(t, selectedCurve)
                    val x = t * size.width
                    val y = size.height - yNorm.coerceIn(0f, 1.15f) * (size.height * 0.85f)
                    if (i == 0) path.moveTo(x, y) else path.lineTo(x, y)
                }
                drawPath(path, color = ElectricCyan, style = Stroke(width = 3f))
                drawCircle(StudioGold, radius = 5f, center = Offset(0f, size.height))
                drawCircle(StudioGold, radius = 5f, center = Offset(size.width, size.height * 0.15f))
            }

            val propRange = when (selectedProperty) {
                KeyframeProperty.ROTATION -> -180f..180f
                KeyframeProperty.SCALE, KeyframeProperty.CAMERA_ZOOM -> 0.3f..2.4f
                else -> 0f..1f
            }

            StudioSliderRow("${selectedProperty.label} Value", currentVal, propRange, "%.2f".format(currentVal), StudioGold) {
                onAddKeyframe(selectedProperty, it, selectedCurve)
            }

            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = { onAddKeyframe(selectedProperty, currentVal, selectedCurve) },
                    colors = ButtonDefaults.buttonColors(containerColor = StudioGold, contentColor = StudioBlack),
                    modifier = Modifier.weight(1f)
                ) {
                    Icon(Icons.Default.Diamond, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(4.dp))
                    Text("Stamp Keyframe")
                }
                OutlinedButton(
                    onClick = { onClearPropertyKeyframes(selectedProperty) },
                    modifier = Modifier.weight(1f)
                ) {
                    Text("Clear Keys (${keyframes.count { it.property == selectedProperty }})", color = ErrorCrimson)
                }
            }
        }
    }
}

@Composable
fun AudioWorkspacePanel(
    audioTracks: List<AudioTrackConfig>,
    isRecording: Boolean,
    liveLevels: List<Float>,
    onToggleVoiceRecord: () -> Unit,
    onImportAudioFile: () -> Unit,
    onPlayTrackPreview: (AudioTrackConfig) -> Unit,
    onUpdateTrack: (AudioTrackConfig) -> Unit
) {
    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        StudioPanelCard(title = "Voiceover Recorder & Audio Import", accent = SuccessEmerald) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(
                    onClick = onToggleVoiceRecord,
                    colors = ButtonDefaults.buttonColors(
                        containerColor = if (isRecording) ErrorCrimson else SuccessEmerald,
                        contentColor = StudioBlack
                    ),
                    modifier = Modifier.weight(1f).testTag("voice_record_btn")
                ) {
                    Icon(if (isRecording) Icons.Default.Stop else Icons.Default.Mic, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(if (isRecording) "Stop Recording" else "Record Voice")
                }
                OutlinedButton(
                    onClick = onImportAudioFile,
                    modifier = Modifier.weight(1f).testTag("import_audio_btn")
                ) {
                    Icon(Icons.Default.AudioFile, contentDescription = null, modifier = Modifier.size(17.dp), tint = ElectricCyan)
                    Spacer(Modifier.width(4.dp))
                    Text("Import Audio", color = ElectricCyan)
                }
            }
            if (isRecording || liveLevels.isNotEmpty()) {
                Spacer(Modifier.height(6.dp))
                WaveformStrip(samples = liveLevels.ifEmpty { listOf(0.2f, 0.4f, 0.3f) }, accent = if (isRecording) ErrorCrimson else SuccessEmerald)
            }
        }

        audioTracks.forEach { track ->
            StudioPanelCard(title = "${track.name} (${track.role.label})", accent = if (track.muted) Color.Gray else SuccessEmerald) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    WaveformStrip(samples = track.waveformSamples, accent = SuccessEmerald, modifier = Modifier.weight(1f))
                    Spacer(Modifier.width(8.dp))
                    if (track.filePath != null) {
                        IconButton(onClick = { onPlayTrackPreview(track) }) {
                            Icon(Icons.Default.PlayArrow, contentDescription = "Preview Audio", tint = ElectricCyan)
                        }
                    }
                    FilterChip(
                        selected = track.muted,
                        onClick = { onUpdateTrack(track.copy(muted = !track.muted)) },
                        label = { Text(if (track.muted) "Muted" else "Active") }
                    )
                }
                StudioSliderRow("Channel Gain", track.volume, 0f..1.5f, "${(track.volume * 100).toInt()}%", SuccessEmerald) {
                    onUpdateTrack(track.copy(volume = it))
                }
                StudioSliderRow("Bass EQ", track.bassDb, -12f..12f, "${track.bassDb.toInt()} dB", ElectricCyan) {
                    onUpdateTrack(track.copy(bassDb = it))
                }
                StudioSliderRow("Reverb Mix", track.reverb, 0f..1f, "${(track.reverb * 100).toInt()}%", RoyalPurple) {
                    onUpdateTrack(track.copy(reverb = it))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Auto-Duck Under Dialogue", style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    Switch(
                        checked = track.duckingEnabled,
                        onCheckedChange = { onUpdateTrack(track.copy(duckingEnabled = it)) },
                        colors = SwitchDefaults.colors(checkedThumbColor = StudioBlack, checkedTrackColor = SuccessEmerald)
                    )
                }
            }
        }
    }
}

@Composable
private fun WaveformStrip(samples: List<Float>, accent: Color, modifier: Modifier = Modifier) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(28.dp)
            .clip(RoundedCornerShape(6.dp))
            .background(StudioBlack)
            .padding(horizontal = 6.dp, vertical = 4.dp)
    ) {
        val count = samples.size.coerceAtLeast(1)
        val barW = (size.width / count) * 0.62f
        val step = size.width / count
        samples.forEachIndexed { idx, v ->
            val h = (size.height * v.coerceIn(0.08f, 1f))
            val x = idx * step + step * 0.2f
            val y = (size.height - h) / 2f
            drawRect(accent, topLeft = Offset(x, y), size = androidx.compose.ui.geometry.Size(barW, h))
        }
    }
}

@Composable
fun ColourWorkspacePanel(
    grade: ColorGradingState,
    onUpdateGrade: (ColorGradingState) -> Unit
) {
    val lutPresets = listOf(
        "Hollywood Teal & Gold" to ColorGradingState("Hollywood Teal & Gold", 0.05f, 1.12f, 0f, 0.06f, 1.18f, 0.2f, 0.14f, 0f, 0.28f, 0.12f, 0.06f, 0.35f),
        "Arcane Sorcerer Violet" to ColorGradingState("Arcane Sorcerer Violet", 0.0f, 1.18f, 0.08f, -0.05f, 1.25f, 0.25f, -0.22f, 0.15f, 0.34f, 0.15f, 0.1f, 0.45f),
        "Cyberpunk Neon 2099" to ColorGradingState("Cyberpunk Neon 2099", -0.05f, 1.26f, 0.1f, -0.08f, 1.38f, 0.3f, -0.35f, 0.1f, 0.38f, 0.2f, 0.15f, 0.6f),
        "Noir Silver Monochrome" to ColorGradingState("Noir Silver Monochrome", 0.02f, 1.35f, 0.12f, -0.1f, 0.0f, 0f, 0f, 0f, 0.48f, 0.35f, 0f, 0.15f),
        "Golden Fantasy Epic" to ColorGradingState("Golden Fantasy Epic", 0.1f, 1.08f, 0.05f, 0.1f, 1.2f, 0.25f, 0.42f, 0f, 0.22f, 0.1f, 0.04f, 0.5f),
        "Nordic Ice Steel" to ColorGradingState("Nordic Ice Steel", 0.0f, 1.15f, 0f, 0f, 0.85f, 0.1f, -0.45f, -0.05f, 0.3f, 0.18f, 0.05f, 0.25f)
    )

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        StudioPanelCard(title = "Hollywood LUT Library", accent = StudioGold) {
            Row(
                modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                lutPresets.forEach { (name, preset) ->
                    FilterChip(
                        selected = grade.lutName == name,
                        onClick = { onUpdateGrade(preset) },
                        label = { Text(name) }
                    )
                }
            }
        }

        StudioPanelCard(title = "Primary Grade, Lens Flares & Film Grain", accent = ElectricCyan) {
            StudioSliderRow("Exposure", grade.exposure, -1.0f..1.0f, "%+.2f EV".format(grade.exposure), StudioGold) {
                onUpdateGrade(grade.copy(exposure = it))
            }
            StudioSliderRow("Contrast", grade.contrast, 0.6f..1.7f, "%.2fx".format(grade.contrast)) {
                onUpdateGrade(grade.copy(contrast = it))
            }
            StudioSliderRow("Saturation", grade.saturation, 0f..1.8f, "%.2fx".format(grade.saturation), RoyalPurple) {
                onUpdateGrade(grade.copy(saturation = it))
            }
            StudioSliderRow("Color Temperature", grade.temperature, -1f..1f, "%+.2f".format(grade.temperature), StudioGold) {
                onUpdateGrade(grade.copy(temperature = it))
            }
            StudioSliderRow("Anamorphic Lens Flare", grade.lensFlareIntensity, 0f..1f, "${(grade.lensFlareIntensity * 100).toInt()}%") {
                onUpdateGrade(grade.copy(lensFlareIntensity = it))
            }
            StudioSliderRow("Optical Vignette", grade.vignette, 0f..0.9f, "${(grade.vignette * 100).toInt()}%") {
                onUpdateGrade(grade.copy(vignette = it))
            }
            StudioSliderRow("35mm Film Grain", grade.filmGrain, 0f..0.8f, "${(grade.filmGrain * 100).toInt()}%") {
                onUpdateGrade(grade.copy(filmGrain = it))
            }
        }
    }
}
