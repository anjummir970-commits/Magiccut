package com.example.catalog

import com.example.model.MagicEffectKind
import com.example.model.WorkspaceTab

enum class EngineTier(val badgeLabel: String, val detail: String) {
    LIVE_COMPOSITOR(
        "LIVE ENGINE",
        "Runs live in MagicCut Pro's GPU Canvas, ColorMatrix, Physics & Audio DSP pipeline."
    ),
    EXTERNAL_ASSET_PACK(
        "ASSET READY",
        "Supports imported footage/audio/images or external matte & LUT packs."
    ),
    ADVANCED_HARDWARE_ENGINE(
        "PRO GPU / NDK",
        "Staged in timeline & keyframes; full 4K/3D mesh pass uses device hardware codecs & Vulkan/OpenGL extensions."
    )
}

enum class ToolActionType {
    TIMELINE_OP,
    CLIP_TRANSFORM,
    MAGIC_PARTICLE,
    ACTOR_COMP,
    MASK_ROTO,
    CHROMA_KEY,
    BACKGROUND_SET,
    THREE_D_RIG,
    KEYFRAME_CURVE,
    AUDIO_DSP,
    COLOR_GRADE,
    STORYBOARD_META,
    EXPORT_PIPELINE
}

data class ToolParameterSpec(
    val key: String,
    val label: String,
    val min: Float,
    val max: Float,
    val defaultValue: Float,
    val unit: String
)

data class StudioFeature(
    val id: String,
    val departmentId: Int,
    val featureIndex: Int,
    val name: String,
    val purpose: String,
    val actionType: ToolActionType,
    val engineTier: EngineTier,
    val primaryParam: ToolParameterSpec,
    val secondaryParam: ToolParameterSpec,
    val targetMagicKind: MagicEffectKind? = null,
    val accentColorHex: Long = 0xFF00D4FF
)

data class StudioDepartment(
    val id: Int,
    val name: String,
    val workspace: WorkspaceTab,
    val summary: String,
    val engineTier: EngineTier,
    val actionType: ToolActionType,
    val features: List<StudioFeature>
)

internal data class DeptBlueprint(
    val id: Int,
    val name: String,
    val workspace: WorkspaceTab,
    val summary: String,
    val engineTier: EngineTier,
    val actionType: ToolActionType,
    val targetMagicKind: MagicEffectKind? = null,
    val accentColorHex: Long = 0xFF9D4EDD,
    val techniques: List<String>, // 10 distinct domain techniques
    val operations: List<OperationMode> // 10 distinct operational controls
)

internal data class OperationMode(
    val suffix: String,
    val verbClause: String,
    val param1Label: String,
    val param1Min: Float,
    val param1Max: Float,
    val param1Default: Float,
    val param1Unit: String,
    val param2Label: String,
    val param2Min: Float,
    val param2Max: Float,
    val param2Default: Float,
    val param2Unit: String
)

internal object CatalogBuilder {

    val timelineOps = listOf(
        OperationMode("Ripple Precision", "Applies non-destructive ripple timing", "Offset", -500f, 500f, 0f, "ms", "Snap Tolerance", 1f, 30f, 8f, "fr"),
        OperationMode("In-Point Trim", "Trims head frame boundary cleanly", "Head Delta", 0f, 2000f, 120f, "ms", "Fade In", 0f, 1000f, 80f, "ms"),
        OperationMode("Out-Point Trim", "Trims tail frame boundary cleanly", "Tail Delta", 0f, 2000f, 120f, "ms", "Fade Out", 0f, 1000f, 80f, "ms"),
        OperationMode("Playhead Razor", "Splits active layer at exact frame", "Subframe Bias", -1f, 1f, 0f, "fr", "Audio Crossfade", 0f, 200f, 16f, "ms"),
        OperationMode("Slip Source Window", "Slips underlying media inside edit bounds", "Slip Frames", -120f, 120f, 0f, "fr", "Sync Lock", 0f, 1f, 1f, "flag"),
        OperationMode("Slide Track Position", "Slides clip while adjusting adjacent gaps", "Slide Delta", -1000f, 1000f, 0f, "ms", "Magnetic Pull", 0f, 1f, 0.8f, "%"),
        OperationMode("Speed & Time Scale", "Alters playback velocity and pitch lock", "Speed", 0.1f, 4.0f, 1.0f, "x", "Motion Blend", 0f, 1f, 0.65f, "%"),
        OperationMode("Track Priority Order", "Sets layer Z-compositing precedence", "Layer Opacity", 0f, 1f, 1f, "%", "Blend Weight", 0f, 1f, 1f, "%"),
        OperationMode("Sync Marker Anchor", "Locks clip beat marker to master timecode", "Anchor Bias", -50f, 50f, 0f, "ms", "Beat Snap", 0f, 1f, 1f, "flag"),
        OperationMode("Keyframe Envelope", "Automates parameter curve across clip span", "Curve Tension", 0f, 1f, 0.5f, "%", "Hold Frames", 0f, 24f, 2f, "fr")
    )

    val magicPhysicsOps = listOf(
        OperationMode("Emitter Origin Rig", "Anchors effect origin point in 2D/3D space", "Origin X", 0f, 1f, 0.5f, "uv", "Origin Y", 0f, 1f, 0.5f, "uv"),
        OperationMode("Blast Radius & Spread", "Expands physical field radius of particles", "Radius", 0.05f, 0.9f, 0.32f, "uv", "Falloff Edge", 0f, 1f, 0.45f, "%"),
        OperationMode("Particle Density", "Controls active simulated emitters and debris", "Count", 12f, 160f, 64f, "pts", "Particle Scale", 0.2f, 3f, 1.0f, "x"),
        OperationMode("Turbulence & Noise", "Injects procedural curl noise into trajectory", "Turbulence", 0f, 1f, 0.65f, "%", "Seed Phase", 0f, 360f, 45f, "deg"),
        OperationMode("Velocity & Gravity", "Drives ballistic acceleration and drag", "Speed", 0.2f, 3.0f, 1.2f, "x", "Gravity Bias", -1f, 1f, 0.2f, "g"),
        OperationMode("Core Energy Glow", "Boosts additive bloom and core luminance", "Intensity", 0.1f, 1.5f, 0.9f, "ev", "Glow Halo", 0f, 1f, 0.7f, "%"),
        OperationMode("Secondary Shock Ring", "Triggers radial distortion and impact wave", "Wave Strength", 0f, 1f, 0.6f, "%", "Ring Width", 0.05f, 0.5f, 0.18f, "uv"),
        OperationMode("Surface Contact Shadow", "Casts dynamic ambient light onto ground", "Light Spill", 0f, 1f, 0.55f, "%", "Ground Scatter", 0f, 1f, 0.4f, "%"),
        OperationMode("Temporal Decay Tail", "Shapes trail persistence and dissipation", "Trail Life", 0.1f, 2.5f, 0.9f, "s", "Fade Curve", 0f, 1f, 0.5f, "%"),
        OperationMode("Keyframe Surge Trigger", "Animates burst timing along playhead", "Peak Time", 0f, 1f, 0.5f, "%", "Ease Tension", 0f, 1f, 0.75f, "%")
    )

    val actorCompOps = listOf(
        OperationMode("Stage Placement", "Positions composited actor on floor plane", "Pos X", 0f, 1f, 0.5f, "uv", "Pos Y", 0f, 1f, 0.58f, "uv"),
        OperationMode("Stature & Height Warp", "Modifies vertical stature and adult proportion", "Height Scale", 0.6f, 1.7f, 1.15f, "x", "Shoulder Width", 0.7f, 1.4f, 1.0f, "x"),
        OperationMode("Camera Perspective Match", "Aligns horizon skew and lens foreshortening", "Perspective Skew", -0.5f, 0.5f, 0f, "rad", "Focal Scale", 0.4f, 2.2f, 1.0f, "x"),
        OperationMode("Edge Feather & Matte", "Refines silhouette hair and clothing boundary", "Feather", 0f, 1f, 0.24f, "%", "Edge Choke", -0.5f, 0.5f, 0.05f, "px"),
        OperationMode("Directional Ground Shadow", "Projects matched key-light shadow onto set", "Shadow Angle", -180f, 180f, 42f, "deg", "Shadow Opacity", 0f, 1f, 0.58f, "%"),
        OperationMode("Ambient & Rim Light Match", "Matches scene color wrap and edge highlight", "Ambient Mix", 0f, 1f, 0.25f, "%", "Rim Glow", 0f, 1f, 0.48f, "%"),
        OperationMode("Face Alignment & Blend", "Aligns swapped face region with skin match", "Face Scale", 0.15f, 0.65f, 0.32f, "x", "Skin Match", 0f, 1f, 0.7f, "%"),
        OperationMode("Clone Army Multiplier", "Spawns independent duplicate actor instances", "Clone Count", 1f, 12f, 3f, "qty", "Clone Spread", 0.05f, 0.35f, 0.14f, "uv"),
        OperationMode("Clone Occlusion Mask", "Prevents overlapping artifacts between clones", "Occlusion Gap", 0f, 0.3f, 0.08f, "uv", "Time Offset", 0f, 600f, 180f, "ms"),
        OperationMode("Keyframe Motion Path", "Animates actor walk, leap, or flight curve", "Path Ease", 0f, 1f, 0.6f, "%", "Motion Blur", 0f, 1f, 0.35f, "%")
    )

    val maskAndVfxOps = listOf(
        OperationMode("Chroma Tolerance", "Targets key hue range for clean extraction", "Tolerance", 0.05f, 0.9f, 0.38f, "%", "Softness", 0f, 1f, 0.25f, "%"),
        OperationMode("Spill Suppression", "Neutralizes green/blue bounce on skin and hair", "Despill", 0f, 1f, 0.55f, "%", "Luma Restore", 0f, 1f, 0.4f, "%"),
        OperationMode("Roto Shape Bounds", "Defines manual ellipse/polygon roto zone", "Mask Width", 0.05f, 0.9f, 0.35f, "uv", "Mask Height", 0.05f, 0.9f, 0.42f, "uv"),
        OperationMode("Feather & Falloff", "Softens matte boundary transition", "Feather", 0f, 1f, 0.25f, "%", "Expansion", -0.2f, 0.2f, 0f, "uv"),
        OperationMode("2D Point Tracker", "Locks effect or mask to tracked screen point", "Search Window", 8f, 128f, 48f, "px", "Smoothing", 0f, 1f, 0.5f, "%"),
        OperationMode("Camera Parallax Solver", "Estimates 2.5D depth drift across background", "Parallax", 0f, 1f, 0.4f, "%", "Horizon Bias", 0.2f, 0.8f, 0.6f, "uv"),
        OperationMode("Optical Stabilization", "Dampens unwanted handheld jitter and roll", "Stabilize", 0f, 1f, 0.65f, "%", "Crop Margin", 0f, 0.25f, 0.08f, "%"),
        OperationMode("Optical Flow Retime", "Synthesizes intermediate smooth motion frames", "Flow Weight", 0f, 1f, 0.75f, "%", "Artifact Clamp", 0f, 1f, 0.5f, "%"),
        OperationMode("Blend Mode Compositing", "Controls additive, screen, or multiply math", "Mix Opacity", 0f, 1f, 0.85f, "%", "Gamma Blend", 0.5f, 2.2f, 1.0f, "gam"),
        OperationMode("Lens & Atmospheric Haze", "Adds optical diffraction, grain, and depth fog", "Atmosphere", 0f, 1f, 0.3f, "%", "Lens Flare", 0f, 1f, 0.35f, "%")
    )

    val threeDOps = listOf(
        OperationMode("3D Transform Rig", "Controls spatial pitch, yaw, and dolly depth", "Pitch", -45f, 45f, 0f, "deg", "Yaw", -45f, 45f, 0f, "deg"),
        OperationMode("Virtual Lens & FOV", "Adjusts focal length perspective compression", "FOV", 20f, 110f, 50f, "deg", "Dolly Zoom", 0.5f, 2.5f, 1.0f, "x"),
        OperationMode("Key Light Azimuth", "Rotates primary directional studio sun/spot", "Azimuth", -180f, 180f, 45f, "deg", "Intensity", 0f, 1.5f, 0.85f, "ev"),
        OperationMode("Volumetric God Rays", "Casts atmospheric light shafts through scene", "Ray Density", 0f, 1f, 0.42f, "%", "Scatter Decay", 0f, 1f, 0.6f, "%"),
        OperationMode("Shadow Map Projection", "Projects grounded soft shadows from 3D light", "Shadow Soft", 0f, 1f, 0.5f, "%", "Shadow Bias", 0f, 1f, 0.45f, "%"),
        OperationMode("Specular & Reflection", "Controls metallic sheen and floor mirror pass", "Reflectivity", 0f, 1f, 0.55f, "%", "Roughness", 0.05f, 1f, 0.25f, "%"),
        OperationMode("3D Motion Extrusion", "Adjusts depth extrusion for titles & emblems", "Extrude Depth", 0f, 1f, 0.45f, "m", "Bevel Width", 0f, 1f, 0.3f, "cm"),
        OperationMode("Handheld Rig Shake", "Simulates organic cinema shoulder/Steadicam", "Shake Amp", 0f, 1f, 0.12f, "%", "Frequency", 0.5f, 8f, 2.2f, "Hz"),
        OperationMode("DOF Rack Focus", "Shifts foreground/background bokeh blur plane", "Blur Amount", 0f, 1f, 0.28f, "%", "Focus Plane", 0f, 1f, 0.5f, "uv"),
        OperationMode("Keyframe Orbit Curve", "Interpolates smooth 3D spline motion paths", "Spline Ease", 0f, 1f, 0.65f, "%", "Bank Angle", -30f, 30f, 0f, "deg")
    )

    val colorOps = listOf(
        OperationMode("Exposure & Lift", "Adjusts master tonal brightness and black floor", "Exposure", -1.5f, 1.5f, 0.1f, "ev", "Shadows", -0.5f, 0.5f, 0.05f, "ev"),
        OperationMode("Contrast & S-Curve", "Shapes midtone punch and highlight roll-off", "Contrast", 0.5f, 1.8f, 1.12f, "x", "Highlights", -0.5f, 0.5f, 0f, "ev"),
        OperationMode("Color Temp & Tint", "Balances Kelvin warmth and green/magenta tint", "Temperature", -1f, 1f, 0.1f, "K", "Tint", -1f, 1f, 0f, "duv"),
        OperationMode("Saturation & Vibrance", "Enhances selective skin-safe chroma richness", "Saturation", 0f, 2f, 1.15f, "x", "Vibrance", -0.5f, 1f, 0.2f, "%"),
        OperationMode("Hollywood LUT Mix", "Blends cinematic print film emulation curve", "LUT Strength", 0f, 1f, 0.8f, "%", "Skin Protect", 0f, 1f, 0.6f, "%"),
        OperationMode("Anamorphic Lens Flare", "Generates horizontal streak and halation", "Flare Power", 0f, 1f, 0.38f, "%", "Threshold", 0.2f, 1f, 0.7f, "%"),
        OperationMode("Optical Vignette", "Shapes peripheral light falloff toward frame center", "Vignette", 0f, 1f, 0.28f, "%", "Midpoint", 0.2f, 0.9f, 0.55f, "%"),
        OperationMode("35mm Film Grain", "Applies organic silver-halide texture overlay", "Grain Amount", 0f, 1f, 0.15f, "%", "Grain Size", 0.5f, 2.5f, 1.0f, "px"),
        OperationMode("Chromatic Aberration", "Simulates vintage edge RGB prism fringing", "Prism Shift", 0f, 1f, 0.08f, "%", "Edge Radius", 0.2f, 1f, 0.6f, "%"),
        OperationMode("HDR Tone Mapping", "Compresses wide dynamic range for Rec.709/HDR", "Knee Point", 0.4f, 1f, 0.8f, "nit", "Gamut Clip", 0f, 1f, 0.5f, "%")
    )

    val audioOps = listOf(
        OperationMode("Channel Gain Fader", "Adjusts track RMS loudness and headroom", "Gain", 0f, 1.5f, 0.85f, "x", "Stereo Pan", -1f, 1f, 0f, "L/R"),
        OperationMode("Low-End Sub EQ", "Shapes bass punch, rumble, and earth impact", "Bass Boost", -12f, 12f, 2.0f, "dB", "HPF Cutoff", 20f, 180f, 60f, "Hz"),
        OperationMode("Vocal Presence EQ", "Clarifies dialogue and narration intelligibility", "Mid EQ", -12f, 12f, 1.5f, "dB", "Presence Q", 0.5f, 5f, 1.4f, "Q"),
        OperationMode("Air & Brilliance EQ", "Adds crisp cinematic sheen to SFX and strings", "Treble", -12f, 12f, 1.0f, "dB", "De-Ess", 0f, 1f, 0.3f, "%"),
        OperationMode("Hall & Cavern Reverb", "Places sound inside acoustic spaces", "Wet Mix", 0f, 1f, 0.22f, "%", "Decay Time", 0.2f, 6.0f, 1.6f, "s"),
        OperationMode("Noise Gate & Denoise", "Cleans room hiss and mic floor noise", "Threshold", 0f, 1f, 0.18f, "%", "Release", 20f, 500f, 120f, "ms"),
        OperationMode("Auto Ducking Bus", "Dips music bed cleanly under dialogue", "Duck Depth", 0f, 1f, 0.55f, "%", "Attack", 5f, 200f, 35f, "ms"),
        OperationMode("Dynamics Limiter", "Prevents clipping on explosions and thunder", "Ceiling", -6f, 0f, -0.5f, "dB", "Drive", 0f, 12f, 3f, "dB"),
        OperationMode("Pitch & Formant Shift", "Transforms creature voices or monster roars", "Semitones", -12f, 12f, 0f, "st", "Formant", -1f, 1f, 0f, "%"),
        OperationMode("Keyframe Volume Ride", "Automates audio swells across scene cuts", "Fade Curve", 0f, 1f, 0.5f, "%", "Smoothness", 0f, 1f, 0.7f, "%")
    )

    val productionOps = listOf(
        OperationMode("Shot Framing & Slate", "Configures scene card metadata and camera spec", "Duration", 1f, 60f, 5f, "s", "Marker Snap", 0f, 1f, 1f, "flag"),
        OperationMode("Resolution & Aspect", "Sets master raster output and cinema crop", "Scale Factor", 0.5f, 2f, 1f, "x", "Safe Margin", 0f, 0.2f, 0.05f, "%"),
        OperationMode("Frame Rate Pipeline", "Selects 24fps cinema, 30fps, or 60fps smooth", "FPS Target", 24f, 60f, 30f, "fps", "Shutter Angle", 45f, 360f, 180f, "deg"),
        OperationMode("Bitrate & Codec", "Controls H.264/HEVC encoder target quality", "Bitrate", 4f, 60f, 18f, "Mbps", "Key Interval", 1f, 5f, 2f, "s"),
        OperationMode("GPU Memory Budget", "Balances preview resolution and texture cache", "Preview Scale", 0.25f, 1f, 0.75f, "x", "Cache Limit", 64f, 1024f, 256f, "MB"),
        OperationMode("Autosave & Recovery", "Adjusts checkpoint frequency for crash safety", "Interval", 5f, 120f, 15f, "s", "Undo Depth", 10f, 100f, 40f, "steps"),
        OperationMode("Caption & Subtitle Timing", "Places stylized dialogue captions on timeline", "Font Scale", 0.6f, 2f, 1f, "x", "Y Position", 0.1f, 0.95f, 0.85f, "uv"),
        OperationMode("Media Proxy Pipeline", "Links high-res imports with fast scrub proxies", "Proxy Ratio", 0.25f, 1f, 0.5f, "x", "Preload", 1f, 10f, 3f, "clips"),
        OperationMode("Workspace Layout Preset", "Configures panel dock proportions and snap", "Dock Split", 0.3f, 0.7f, 0.48f, "%", "Grid Snap", 0f, 1f, 1f, "flag"),
        OperationMode("Hardware Diagnostic", "Audits device codec, OpenGL, and RAM limits", "Thread Pool", 1f, 8f, 4f, "cores", "GPU Priority", 0f, 1f, 1f, "flag")
    )

    fun buildDepartment(bp: DeptBlueprint): StudioDepartment {
        val features = ArrayList<StudioFeature>(100)
        var idx = 1
        bp.techniques.forEach { tech ->
            bp.operations.forEach { op ->
                val fId = "D%02d_F%03d".format(bp.id, idx)
                val featureName = "$tech — ${op.suffix}"
                val purpose = "${op.verbClause} for $tech (${bp.name})."
                features.add(
                    StudioFeature(
                        id = fId,
                        departmentId = bp.id,
                        featureIndex = idx,
                        name = featureName,
                        purpose = purpose,
                        actionType = bp.actionType,
                        engineTier = bp.engineTier,
                        primaryParam = ToolParameterSpec(
                            key = "p1",
                            label = op.param1Label,
                            min = op.param1Min,
                            max = op.param1Max,
                            defaultValue = op.param1Default,
                            unit = op.param1Unit
                        ),
                        secondaryParam = ToolParameterSpec(
                            key = "p2",
                            label = op.param2Label,
                            min = op.param2Min,
                            max = op.param2Max,
                            defaultValue = op.param2Default,
                            unit = op.param2Unit
                        ),
                        targetMagicKind = bp.targetMagicKind,
                        accentColorHex = bp.accentColorHex
                    )
                )
                idx++
            }
        }
        return StudioDepartment(
            id = bp.id,
            name = bp.name,
            workspace = bp.workspace,
            summary = bp.summary,
            engineTier = bp.engineTier,
            actionType = bp.actionType,
            features = features
        )
    }
}
