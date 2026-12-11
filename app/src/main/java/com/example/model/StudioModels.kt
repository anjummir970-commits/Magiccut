package com.example.model

import androidx.annotation.DrawableRes

enum class WorkspaceTab(val label: String, val shortLabel: String) {
    EDIT("EDIT", "EDIT"),
    VFX("VFX", "VFX"),
    MAGIC("MAGIC", "MAGIC"),
    ACTORS("ACTORS", "ACTORS"),
    HEIGHT("HEIGHT", "HEIGHT"),
    BACKGROUNDS("BACKGROUNDS", "BG"),
    THREE_D("3D", "3D"),
    ANIMATION("ANIMATION", "ANIM"),
    AUDIO("AUDIO", "AUDIO"),
    COLOUR("COLOUR", "GRADE"),
    EXPORT("EXPORT", "EXPORT")
}

enum class AspectRatioPreset(
    val label: String,
    val shortLabel: String,
    val ratioFloat: Float,
    val width: Int,
    val height: Int
) {
    RATIO_16_9("16:9 Cinema", "16:9", 16f / 9f, 1920, 1080),
    RATIO_9_16("9:16 Shorts / Reels", "9:16", 9f / 16f, 1080, 1920),
    RATIO_1_1("1:1 Square", "1:1", 1f, 1080, 1080),
    RATIO_4_5("4:5 Social Feed", "4:5", 4f / 5f, 1080, 1350),
    RATIO_21_9("21:9 Anamorphic", "21:9", 21f / 9f, 2520, 1080)
}

enum class ClipTransitionType(val label: String) {
    NONE("Cut"),
    CROSSFADE("Crossfade"),
    WIPE_LEFT("Wipe Left"),
    ZOOM_IN("Zoom"),
    FLASH("Flash")
}

enum class ClipFilterPreset(
    val label: String,
    val contrast: Float,
    val saturation: Float,
    val tintHex: Long
) {
    ORIGINAL("Original", 1.0f, 1.0f, 0x00000000),
    VIVID("Vivid Pop", 1.15f, 1.32f, 0x10FFD166),
    CINEMA_GOLD("Cinema Gold", 1.12f, 1.18f, 0x18F5B82E),
    CYBER_NEON("Cyber Neon", 1.24f, 1.38f, 0x1A00D4FF),
    NOIR_BW("Noir B&W", 1.34f, 0.0f, 0x08000000),
    WARM_SUNSET("Sunset Glow", 1.08f, 1.22f, 0x1EFF7043)
}

enum class TextAnimStyle(val label: String) {
    STATIC("Static"),
    FADE_UP("Fade Up"),
    POP_BOUNCE("Pop Bounce"),
    SLIDE_LEFT("Slide Left"),
    TYPEWRITER("Typewriter")
}

data class TextStickerOverlay(
    val id: String,
    val text: String,
    val isSticker: Boolean = false,
    val stickerEmoji: String = "",
    val posX: Float = 0.5f,
    val posY: Float = 0.25f,
    val scale: Float = 1.0f,
    val colorHex: Long = 0xFFF5B82E,
    val animStyle: TextAnimStyle = TextAnimStyle.FADE_UP,
    val startMs: Long = 0L,
    val durationMs: Long = 6000L
)

enum class TrackType(val label: String) {
    VIDEO("V1 VIDEO"),
    ACTOR("A1 ACTORS"),
    MAGIC_VFX("FX MAGIC"),
    THREE_D("3D CAM/GFX"),
    TEXT_GFX("T1 TITLES"),
    AUDIO("AU AUDIO")
}

enum class BlendModeOption(val label: String) {
    NORMAL("Normal"),
    ADD("Linear Dodge (Add)"),
    SCREEN("Screen"),
    MULTIPLY("Multiply"),
    OVERLAY("Overlay")
}

enum class MaskShapeType(val label: String) {
    NONE("None"),
    OVAL("Feather Oval"),
    RECTANGLE("Rounded Rect"),
    POLYGON_ROTO("4-Point Roto"),
    SPLIT_WIPE("Split Matte")
}

enum class InterpolationCurve(val label: String) {
    LINEAR("Linear"),
    EASE_IN("Ease In"),
    EASE_OUT("Ease Out"),
    EASE_IN_OUT("Ease In-Out"),
    BEZIER_SPRING("Spring")
}

enum class KeyframeProperty(val label: String, val defaultVal: Float) {
    POS_X("Position X", 0.5f),
    POS_Y("Position Y", 0.5f),
    SCALE("Scale", 1f),
    ROTATION("Rotation", 0f),
    OPACITY("Opacity", 1f),
    EFFECT_INTENSITY("FX Power", 0.85f),
    CAMERA_ZOOM("Cam Zoom", 1f)
}

data class KeyframePoint(
    val id: String,
    val property: KeyframeProperty,
    val timeMs: Long,
    val value: Float,
    val curve: InterpolationCurve = InterpolationCurve.EASE_IN_OUT
)

enum class MagicEffectKind(val label: String) {
    EARTH_BLAST("Earth Blast & Quake"),
    GROUND_CRACK("Tectonic Crack"),
    ROCK_BARRAGE("Flying Boulders"),
    FIREBALL("Fireball & Flame"),
    WATER_SURGE("Hydro Blast"),
    ICE_SHARDS("Cryo Ice Attack"),
    LIGHTNING_BOLT("Thunder Lightning"),
    WIND_TORNADO("Cyclone Vortex"),
    ENERGY_BEAM("Arcane Beam"),
    MAGIC_SHIELD("Runic Shield"),
    MAGIC_PORTAL("Dimensional Portal"),
    GLOWING_EYES("Hero Glowing Eyes"),
    GLOWING_HANDS("Power Charged Hands"),
    TELEPORT_DISSOLVE("Teleportation"),
    SHOCKWAVE_RING("Shockwave Impulse"),
    SMOKE_DUST("Volumetric Smoke"),
    SPARK_SHOWER("Ember & Sparks"),
    LEVITATION_AURA("Flight & Aura"),
    SUPERHERO_TRANSFORM("Transform Burst"),
    INVISIBILITY_CLOAK("Refractive Cloak")
}

data class MagicEffectInstance(
    val id: String,
    val departmentId: Int,
    val featureId: String,
    val name: String,
    val kind: MagicEffectKind,
    val startMs: Long = 0L,
    val durationMs: Long = 5000L,
    val originX: Float = 0.5f,
    val originY: Float = 0.5f,
    val targetX: Float = 0.78f,
    val targetY: Float = 0.44f,
    val radius: Float = 0.28f,
    val intensity: Float = 0.85f,
    val turbulence: Float = 0.6f,
    val speed: Float = 1.0f,
    val primaryColorHex: Long = 0xFF00D4FF,
    val secondaryColorHex: Long = 0xFF9D4EDD,
    val particleCount: Int = 48,
    val glowRadius: Float = 0.65f,
    val blendMode: BlendModeOption = BlendModeOption.ADD,
    val enabled: Boolean = true,
    val keyframes: List<KeyframePoint> = emptyList()
)

data class TimelineClip(
    val id: String,
    val trackType: TrackType,
    val title: String,
    val mediaUri: String? = null,
    val isVideo: Boolean = false,
    val startMs: Long = 0L,
    val durationMs: Long = 5000L,
    val sourceTrimStartMs: Long = 0L,
    val sourceTrimEndMs: Long = 15000L,
    val speed: Float = 1.0f,
    val opacity: Float = 1.0f,
    val blendMode: BlendModeOption = BlendModeOption.NORMAL,
    val posX: Float = 0.5f,
    val posY: Float = 0.5f,
    val scaleX: Float = 1.0f,
    val scaleY: Float = 1.0f,
    val rotationDeg: Float = 0f,
    val cropLeft: Float = 0f,
    val cropTop: Float = 0f,
    val cropRight: Float = 1f,
    val cropBottom: Float = 1f,
    val filterPreset: ClipFilterPreset = ClipFilterPreset.ORIGINAL,
    val transitionType: ClipTransitionType = ClipTransitionType.NONE,
    val transitionDurationMs: Long = 500L,
    val maskType: MaskShapeType = MaskShapeType.NONE,
    val maskCenterX: Float = 0.5f,
    val maskCenterY: Float = 0.5f,
    val maskRadiusX: Float = 0.35f,
    val maskRadiusY: Float = 0.42f,
    val maskFeather: Float = 0.25f,
    val chromaKeyEnabled: Boolean = false,
    val chromaKeyColorHex: Long = 0xFF00C853,
    val chromaTolerance: Float = 0.36f,
    val chromaSpillSuppression: Float = 0.45f,
    val stabilized: Boolean = false,
    val stabilizationStrength: Float = 0.5f,
    val opticalFlowEnabled: Boolean = false,
    val locked: Boolean = false,
    val muted: Boolean = false,
    val activeFeatureTag: String? = null,
    val keyframes: List<KeyframePoint> = emptyList()
)

data class ActorLayerConfig(
    val id: String,
    val name: String,
    val presetId: String = "char_custom",
    val personSlotLabel: String = "Person 1",
    val detectConfidence: Float = 0.96f,
    val mediaUri: String? = null,
    val startMs: Long = 0L,
    val durationMs: Long = 8000L,
    val posX: Float = 0.5f,
    val posY: Float = 0.58f,
    val scale: Float = 1.0f,
    val heightMultiplier: Float = 1.0f,
    val widthMultiplier: Float = 1.0f,
    val rotationDeg: Float = 0f,
    val perspectiveSkewX: Float = 0f,
    val clothingColorHex: Long = 0xFF2B2D42,
    val clothingStyle: String = "Tactical Suit",
    val bodyType: String = "Athletic",
    val shadowAngleDeg: Float = 42f,
    val shadowOpacity: Float = 0.55f,
    val shadowBlur: Float = 0.5f,
    val ambientTintHex: Long = 0xFF9D4EDD,
    val ambientMix: Float = 0.18f,
    val rimLightHex: Long = 0xFF00D4FF,
    val rimIntensity: Float = 0.45f,
    val chromaKeyEnabled: Boolean = false,
    val chromaTolerance: Float = 0.38f,
    val maskFeather: Float = 0.22f,
    val faceSwapEnabled: Boolean = false,
    val faceSourceUri: String? = null,
    val faceOffsetX: Float = 0f,
    val faceOffsetY: Float = -0.22f,
    val faceScale: Float = 0.32f,
    val faceRotationDeg: Float = 0f,
    val faceSkinToneMatch: Float = 0.65f,
    val faceFeather: Float = 0.35f,
    val faceExpressionLift: Float = 0.0f,
    val likenessConsentConfirmed: Boolean = false,
    val cloneCount: Int = 1,
    val cloneSpreadX: Float = 0.14f,
    val cloneSpreadY: Float = 0.03f,
    val cloneDepthScaleStep: Float = 0.06f,
    val cloneTimeOffsetMs: Long = 180L,
    val cloneOcclusionMaskEnabled: Boolean = true,
    val cloneMaskGap: Float = 0.08f,
    val keyframes: List<KeyframePoint> = emptyList()
)

data class BackgroundPreset(
    val id: String,
    val name: String,
    val category: String,
    @DrawableRes val drawableResId: Int? = null,
    val primaryHex: Long,
    val secondaryHex: Long,
    val accentHex: Long,
    val horizonY: Float = 0.62f,
    val fogDensity: Float = 0.25f,
    val parallaxDepth: Float = 0.4f
)

data class ColorGradingState(
    val lutName: String = "Hollywood Teal & Gold",
    val exposure: Float = 0.05f,
    val contrast: Float = 1.08f,
    val highlights: Float = 0.0f,
    val shadows: Float = 0.05f,
    val saturation: Float = 1.12f,
    val vibrance: Float = 0.15f,
    val temperature: Float = 0.0f,
    val tint: Float = 0.0f,
    val vignette: Float = 0.25f,
    val filmGrain: Float = 0.12f,
    val chromaticAberration: Float = 0.05f,
    val lensFlareIntensity: Float = 0.32f,
    val dofBlur: Float = 0.0f,
    val dofFocusY: Float = 0.5f,
    val hdrToneMapEnabled: Boolean = true
)

data class ThreeDSceneState(
    val cameraPitchDeg: Float = 0f,
    val cameraYawDeg: Float = 0f,
    val cameraRollDeg: Float = 0f,
    val fovDeg: Float = 50f,
    val dollyZoom: Float = 1.0f,
    val handheldShake: Float = 0.08f,
    val keyLightAzimuthDeg: Float = 45f,
    val keyLightElevationDeg: Float = 55f,
    val keyLightIntensity: Float = 0.75f,
    val keyLightColorHex: Long = 0xFFF5B82E,
    val volumetricGodRays: Float = 0.38f,
    val castGroundShadows: Boolean = true,
    val show3DGridAndGizmos: Boolean = true,
    val motionTitleText: String = "MAGICCUT PRO",
    val titleEnabled: Boolean = false,
    val titleAnimStyle: String = "3D Extrude Reveal",
    val titleColorHex: Long = 0xFFF5B82E,
    val title3DDepth: Float = 0.45f
)

enum class AudioRole(val label: String) {
    DIALOGUE("Dialogue"),
    VOICEOVER("Voiceover"),
    SFX("Foley & SFX"),
    MUSIC("Score & Music")
}

data class AudioTrackConfig(
    val id: String,
    val name: String,
    val role: AudioRole,
    val filePath: String? = null,
    val volume: Float = 0.85f,
    val pan: Float = 0.0f,
    val bassDb: Float = 0.0f,
    val midDb: Float = 0.0f,
    val trebleDb: Float = 0.0f,
    val reverb: Float = 0.12f,
    val noiseGate: Float = 0.15f,
    val duckingEnabled: Boolean = false,
    val muted: Boolean = false,
    val solo: Boolean = false,
    val waveformSamples: List<Float> = listOf(0.2f, 0.5f, 0.8f, 0.4f, 0.9f, 0.6f, 0.3f, 0.7f, 0.5f, 0.85f, 0.45f, 0.6f)
)

data class StoryboardCard(
    val id: String,
    val sceneNumber: Int,
    val title: String,
    val shotType: String,
    val durationSec: Int,
    val scriptNotes: String,
    val vfxNote: String,
    val markerTimeMs: Long
)

data class StudioProject(
    val id: String = "proj_magiccut_main",
    val name: String = "Chronicles of Aethelgard - Scene 01",
    val width: Int = 1920,
    val height: Int = 1080,
    val fps: Int = 30,
    val aspectRatio: AspectRatioPreset = AspectRatioPreset.RATIO_16_9,
    val totalDurationMs: Long = 15000L,
    val playheadMs: Long = 2400L,
    val activeBackgroundId: String = "bg_royal_palace",
    val customBackgroundUri: String? = null,
    val clips: List<TimelineClip> = emptyList(),
    val actors: List<ActorLayerConfig> = emptyList(),
    val magicEffects: List<MagicEffectInstance> = emptyList(),
    val textOverlays: List<TextStickerOverlay> = emptyList(),
    val colorGrading: ColorGradingState = ColorGradingState(),
    val threeDScene: ThreeDSceneState = ThreeDSceneState(),
    val audioTracks: List<AudioTrackConfig> = emptyList(),
    val storyboards: List<StoryboardCard> = emptyList(),
    val appliedToolHistory: List<String> = emptyList(),
    val lastModifiedMs: Long = System.currentTimeMillis()
)
