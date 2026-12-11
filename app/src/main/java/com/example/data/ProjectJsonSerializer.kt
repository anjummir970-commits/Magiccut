package com.example.data

import com.example.model.ActorLayerConfig
import com.example.model.AspectRatioPreset
import com.example.model.AudioRole
import com.example.model.AudioTrackConfig
import com.example.model.BlendModeOption
import com.example.model.ClipFilterPreset
import com.example.model.ClipTransitionType
import com.example.model.ColorGradingState
import com.example.model.InterpolationCurve
import com.example.model.KeyframePoint
import com.example.model.KeyframeProperty
import com.example.model.MagicEffectInstance
import com.example.model.MagicEffectKind
import com.example.model.MaskShapeType
import com.example.model.StoryboardCard
import com.example.model.StudioProject
import com.example.model.TextAnimStyle
import com.example.model.TextStickerOverlay
import com.example.model.ThreeDSceneState
import com.example.model.TimelineClip
import com.example.model.TrackType
import org.json.JSONArray
import org.json.JSONObject

object ProjectJsonSerializer {

    fun toJson(project: StudioProject): String {
        val root = JSONObject()
        root.put("id", project.id)
        root.put("name", project.name)
        root.put("width", project.width)
        root.put("height", project.height)
        root.put("fps", project.fps)
        root.put("aspectRatio", project.aspectRatio.name)
        root.put("totalDurationMs", project.totalDurationMs)
        root.put("playheadMs", project.playheadMs)
        root.put("activeBackgroundId", project.activeBackgroundId)
        root.put("customBackgroundUri", project.customBackgroundUri ?: JSONObject.NULL)
        root.put("lastModifiedMs", project.lastModifiedMs)

        val clipsArr = JSONArray()
        project.clips.forEach { c ->
            clipsArr.put(JSONObject().apply {
                put("id", c.id)
                put("trackType", c.trackType.name)
                put("title", c.title)
                put("mediaUri", c.mediaUri ?: JSONObject.NULL)
                put("isVideo", c.isVideo)
                put("startMs", c.startMs)
                put("durationMs", c.durationMs)
                put("sourceTrimStartMs", c.sourceTrimStartMs)
                put("sourceTrimEndMs", c.sourceTrimEndMs)
                put("speed", c.speed.toDouble())
                put("opacity", c.opacity.toDouble())
                put("blendMode", c.blendMode.name)
                put("posX", c.posX.toDouble())
                put("posY", c.posY.toDouble())
                put("scaleX", c.scaleX.toDouble())
                put("scaleY", c.scaleY.toDouble())
                put("rotationDeg", c.rotationDeg.toDouble())
                put("cropLeft", c.cropLeft.toDouble())
                put("cropTop", c.cropTop.toDouble())
                put("cropRight", c.cropRight.toDouble())
                put("cropBottom", c.cropBottom.toDouble())
                put("filterPreset", c.filterPreset.name)
                put("transitionType", c.transitionType.name)
                put("transitionDurationMs", c.transitionDurationMs)
                put("maskType", c.maskType.name)
                put("maskCenterX", c.maskCenterX.toDouble())
                put("maskCenterY", c.maskCenterY.toDouble())
                put("maskRadiusX", c.maskRadiusX.toDouble())
                put("maskRadiusY", c.maskRadiusY.toDouble())
                put("maskFeather", c.maskFeather.toDouble())
                put("chromaKeyEnabled", c.chromaKeyEnabled)
                put("chromaKeyColorHex", c.chromaKeyColorHex)
                put("chromaTolerance", c.chromaTolerance.toDouble())
                put("chromaSpillSuppression", c.chromaSpillSuppression.toDouble())
                put("stabilized", c.stabilized)
                put("stabilizationStrength", c.stabilizationStrength.toDouble())
                put("opticalFlowEnabled", c.opticalFlowEnabled)
                put("locked", c.locked)
                put("muted", c.muted)
                put("activeFeatureTag", c.activeFeatureTag ?: JSONObject.NULL)
                put("keyframes", keyframesToJson(c.keyframes))
            })
        }
        root.put("clips", clipsArr)

        val actorsArr = JSONArray()
        project.actors.forEach { a ->
            actorsArr.put(JSONObject().apply {
                put("id", a.id)
                put("name", a.name)
                put("presetId", a.presetId)
                put("personSlotLabel", a.personSlotLabel)
                put("detectConfidence", a.detectConfidence.toDouble())
                put("mediaUri", a.mediaUri ?: JSONObject.NULL)
                put("startMs", a.startMs)
                put("durationMs", a.durationMs)
                put("posX", a.posX.toDouble())
                put("posY", a.posY.toDouble())
                put("scale", a.scale.toDouble())
                put("heightMultiplier", a.heightMultiplier.toDouble())
                put("widthMultiplier", a.widthMultiplier.toDouble())
                put("rotationDeg", a.rotationDeg.toDouble())
                put("perspectiveSkewX", a.perspectiveSkewX.toDouble())
                put("clothingColorHex", a.clothingColorHex)
                put("clothingStyle", a.clothingStyle)
                put("bodyType", a.bodyType)
                put("shadowAngleDeg", a.shadowAngleDeg.toDouble())
                put("shadowOpacity", a.shadowOpacity.toDouble())
                put("shadowBlur", a.shadowBlur.toDouble())
                put("ambientTintHex", a.ambientTintHex)
                put("ambientMix", a.ambientMix.toDouble())
                put("rimLightHex", a.rimLightHex)
                put("rimIntensity", a.rimIntensity.toDouble())
                put("chromaKeyEnabled", a.chromaKeyEnabled)
                put("chromaTolerance", a.chromaTolerance.toDouble())
                put("maskFeather", a.maskFeather.toDouble())
                put("faceSwapEnabled", a.faceSwapEnabled)
                put("faceSourceUri", a.faceSourceUri ?: JSONObject.NULL)
                put("faceOffsetX", a.faceOffsetX.toDouble())
                put("faceOffsetY", a.faceOffsetY.toDouble())
                put("faceScale", a.faceScale.toDouble())
                put("faceRotationDeg", a.faceRotationDeg.toDouble())
                put("faceSkinToneMatch", a.faceSkinToneMatch.toDouble())
                put("faceFeather", a.faceFeather.toDouble())
                put("faceExpressionLift", a.faceExpressionLift.toDouble())
                put("likenessConsentConfirmed", a.likenessConsentConfirmed)
                put("cloneCount", a.cloneCount)
                put("cloneSpreadX", a.cloneSpreadX.toDouble())
                put("cloneSpreadY", a.cloneSpreadY.toDouble())
                put("cloneDepthScaleStep", a.cloneDepthScaleStep.toDouble())
                put("cloneTimeOffsetMs", a.cloneTimeOffsetMs)
                put("cloneOcclusionMaskEnabled", a.cloneOcclusionMaskEnabled)
                put("cloneMaskGap", a.cloneMaskGap.toDouble())
                put("keyframes", keyframesToJson(a.keyframes))
            })
        }
        root.put("actors", actorsArr)

        val fxArr = JSONArray()
        project.magicEffects.forEach { fx ->
            fxArr.put(JSONObject().apply {
                put("id", fx.id)
                put("departmentId", fx.departmentId)
                put("featureId", fx.featureId)
                put("name", fx.name)
                put("kind", fx.kind.name)
                put("startMs", fx.startMs)
                put("durationMs", fx.durationMs)
                put("originX", fx.originX.toDouble())
                put("originY", fx.originY.toDouble())
                put("targetX", fx.targetX.toDouble())
                put("targetY", fx.targetY.toDouble())
                put("radius", fx.radius.toDouble())
                put("intensity", fx.intensity.toDouble())
                put("turbulence", fx.turbulence.toDouble())
                put("speed", fx.speed.toDouble())
                put("primaryColorHex", fx.primaryColorHex)
                put("secondaryColorHex", fx.secondaryColorHex)
                put("particleCount", fx.particleCount)
                put("glowRadius", fx.glowRadius.toDouble())
                put("blendMode", fx.blendMode.name)
                put("enabled", fx.enabled)
                put("keyframes", keyframesToJson(fx.keyframes))
            })
        }
        root.put("magicEffects", fxArr)

        val overlayArr = JSONArray()
        project.textOverlays.forEach { ov ->
            overlayArr.put(JSONObject().apply {
                put("id", ov.id)
                put("text", ov.text)
                put("isSticker", ov.isSticker)
                put("stickerEmoji", ov.stickerEmoji)
                put("posX", ov.posX.toDouble())
                put("posY", ov.posY.toDouble())
                put("scale", ov.scale.toDouble())
                put("colorHex", ov.colorHex)
                put("animStyle", ov.animStyle.name)
                put("startMs", ov.startMs)
                put("durationMs", ov.durationMs)
            })
        }
        root.put("textOverlays", overlayArr)

        val cg = project.colorGrading
        root.put("colorGrading", JSONObject().apply {
            put("lutName", cg.lutName)
            put("exposure", cg.exposure.toDouble())
            put("contrast", cg.contrast.toDouble())
            put("highlights", cg.highlights.toDouble())
            put("shadows", cg.shadows.toDouble())
            put("saturation", cg.saturation.toDouble())
            put("vibrance", cg.vibrance.toDouble())
            put("temperature", cg.temperature.toDouble())
            put("tint", cg.tint.toDouble())
            put("vignette", cg.vignette.toDouble())
            put("filmGrain", cg.filmGrain.toDouble())
            put("chromaticAberration", cg.chromaticAberration.toDouble())
            put("lensFlareIntensity", cg.lensFlareIntensity.toDouble())
            put("dofBlur", cg.dofBlur.toDouble())
            put("dofFocusY", cg.dofFocusY.toDouble())
            put("hdrToneMapEnabled", cg.hdrToneMapEnabled)
        })

        val td = project.threeDScene
        root.put("threeDScene", JSONObject().apply {
            put("cameraPitchDeg", td.cameraPitchDeg.toDouble())
            put("cameraYawDeg", td.cameraYawDeg.toDouble())
            put("cameraRollDeg", td.cameraRollDeg.toDouble())
            put("fovDeg", td.fovDeg.toDouble())
            put("dollyZoom", td.dollyZoom.toDouble())
            put("handheldShake", td.handheldShake.toDouble())
            put("keyLightAzimuthDeg", td.keyLightAzimuthDeg.toDouble())
            put("keyLightElevationDeg", td.keyLightElevationDeg.toDouble())
            put("keyLightIntensity", td.keyLightIntensity.toDouble())
            put("keyLightColorHex", td.keyLightColorHex)
            put("volumetricGodRays", td.volumetricGodRays.toDouble())
            put("castGroundShadows", td.castGroundShadows)
            put("show3DGridAndGizmos", td.show3DGridAndGizmos)
            put("motionTitleText", td.motionTitleText)
            put("titleEnabled", td.titleEnabled)
            put("titleAnimStyle", td.titleAnimStyle)
            put("titleColorHex", td.titleColorHex)
            put("title3DDepth", td.title3DDepth.toDouble())
        })

        val audioArr = JSONArray()
        project.audioTracks.forEach { au ->
            audioArr.put(JSONObject().apply {
                put("id", au.id)
                put("name", au.name)
                put("role", au.role.name)
                put("filePath", au.filePath ?: JSONObject.NULL)
                put("volume", au.volume.toDouble())
                put("pan", au.pan.toDouble())
                put("bassDb", au.bassDb.toDouble())
                put("midDb", au.midDb.toDouble())
                put("trebleDb", au.trebleDb.toDouble())
                put("reverb", au.reverb.toDouble())
                put("noiseGate", au.noiseGate.toDouble())
                put("duckingEnabled", au.duckingEnabled)
                put("muted", au.muted)
                put("solo", au.solo)
                put("waveformSamples", JSONArray(au.waveformSamples.map { it.toDouble() }))
            })
        }
        root.put("audioTracks", audioArr)

        val sbArr = JSONArray()
        project.storyboards.forEach { sb ->
            sbArr.put(JSONObject().apply {
                put("id", sb.id)
                put("sceneNumber", sb.sceneNumber)
                put("title", sb.title)
                put("shotType", sb.shotType)
                put("durationSec", sb.durationSec)
                put("scriptNotes", sb.scriptNotes)
                put("vfxNote", sb.vfxNote)
                put("markerTimeMs", sb.markerTimeMs)
            })
        }
        root.put("storyboards", sbArr)
        root.put("appliedToolHistory", JSONArray(project.appliedToolHistory))

        return root.toString()
    }

    fun fromJson(json: String): StudioProject {
        val root = JSONObject(json)
        val clips = mutableListOf<TimelineClip>()
        val clipsArr = root.optJSONArray("clips") ?: JSONArray()
        for (i in 0 until clipsArr.length()) {
            val o = clipsArr.getJSONObject(i)
            clips.add(
                TimelineClip(
                    id = o.getString("id"),
                    trackType = safeEnum(o.optString("trackType"), TrackType.VIDEO),
                    title = o.getString("title"),
                    mediaUri = o.optString("mediaUri").takeIf { it.isNotEmpty() && it != "null" },
                    isVideo = o.optBoolean("isVideo", false),
                    startMs = o.optLong("startMs", 0L),
                    durationMs = o.optLong("durationMs", 5000L),
                    sourceTrimStartMs = o.optLong("sourceTrimStartMs", 0L),
                    sourceTrimEndMs = o.optLong("sourceTrimEndMs", 15000L),
                    speed = o.optDouble("speed", 1.0).toFloat(),
                    opacity = o.optDouble("opacity", 1.0).toFloat(),
                    blendMode = safeEnum(o.optString("blendMode"), BlendModeOption.NORMAL),
                    posX = o.optDouble("posX", 0.5).toFloat(),
                    posY = o.optDouble("posY", 0.5).toFloat(),
                    scaleX = o.optDouble("scaleX", 1.0).toFloat(),
                    scaleY = o.optDouble("scaleY", 1.0).toFloat(),
                    rotationDeg = o.optDouble("rotationDeg", 0.0).toFloat(),
                    cropLeft = o.optDouble("cropLeft", 0.0).toFloat(),
                    cropTop = o.optDouble("cropTop", 0.0).toFloat(),
                    cropRight = o.optDouble("cropRight", 1.0).toFloat(),
                    cropBottom = o.optDouble("cropBottom", 1.0).toFloat(),
                    filterPreset = safeEnum(o.optString("filterPreset"), ClipFilterPreset.ORIGINAL),
                    transitionType = safeEnum(o.optString("transitionType"), ClipTransitionType.NONE),
                    transitionDurationMs = o.optLong("transitionDurationMs", 500L),
                    maskType = safeEnum(o.optString("maskType"), MaskShapeType.NONE),
                    maskCenterX = o.optDouble("maskCenterX", 0.5).toFloat(),
                    maskCenterY = o.optDouble("maskCenterY", 0.5).toFloat(),
                    maskRadiusX = o.optDouble("maskRadiusX", 0.35).toFloat(),
                    maskRadiusY = o.optDouble("maskRadiusY", 0.42).toFloat(),
                    maskFeather = o.optDouble("maskFeather", 0.25).toFloat(),
                    chromaKeyEnabled = o.optBoolean("chromaKeyEnabled", false),
                    chromaKeyColorHex = o.optLong("chromaKeyColorHex", 0xFF00C853),
                    chromaTolerance = o.optDouble("chromaTolerance", 0.36).toFloat(),
                    chromaSpillSuppression = o.optDouble("chromaSpillSuppression", 0.45).toFloat(),
                    stabilized = o.optBoolean("stabilized", false),
                    stabilizationStrength = o.optDouble("stabilizationStrength", 0.5).toFloat(),
                    opticalFlowEnabled = o.optBoolean("opticalFlowEnabled", false),
                    locked = o.optBoolean("locked", false),
                    muted = o.optBoolean("muted", false),
                    activeFeatureTag = o.optString("activeFeatureTag").takeIf { it.isNotEmpty() && it != "null" },
                    keyframes = keyframesFromJson(o.optJSONArray("keyframes"))
                )
            )
        }

        val actors = mutableListOf<ActorLayerConfig>()
        val actorsArr = root.optJSONArray("actors") ?: JSONArray()
        for (i in 0 until actorsArr.length()) {
            val o = actorsArr.getJSONObject(i)
            actors.add(
                ActorLayerConfig(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    presetId = o.optString("presetId", "char_custom"),
                    personSlotLabel = o.optString("personSlotLabel", "Person ${i + 1}"),
                    detectConfidence = o.optDouble("detectConfidence", 0.96).toFloat(),
                    mediaUri = o.optString("mediaUri").takeIf { it.isNotEmpty() && it != "null" },
                    startMs = o.optLong("startMs", 0L),
                    durationMs = o.optLong("durationMs", 8000L),
                    posX = o.optDouble("posX", 0.5).toFloat(),
                    posY = o.optDouble("posY", 0.58).toFloat(),
                    scale = o.optDouble("scale", 1.0).toFloat(),
                    heightMultiplier = o.optDouble("heightMultiplier", 1.0).toFloat(),
                    widthMultiplier = o.optDouble("widthMultiplier", 1.0).toFloat(),
                    rotationDeg = o.optDouble("rotationDeg", 0.0).toFloat(),
                    perspectiveSkewX = o.optDouble("perspectiveSkewX", 0.0).toFloat(),
                    clothingColorHex = o.optLong("clothingColorHex", 0xFF2B2D42),
                    clothingStyle = o.optString("clothingStyle", "Tactical Suit"),
                    bodyType = o.optString("bodyType", "Athletic"),
                    shadowAngleDeg = o.optDouble("shadowAngleDeg", 42.0).toFloat(),
                    shadowOpacity = o.optDouble("shadowOpacity", 0.55).toFloat(),
                    shadowBlur = o.optDouble("shadowBlur", 0.5).toFloat(),
                    ambientTintHex = o.optLong("ambientTintHex", 0xFF9D4EDD),
                    ambientMix = o.optDouble("ambientMix", 0.18).toFloat(),
                    rimLightHex = o.optLong("rimLightHex", 0xFF00D4FF),
                    rimIntensity = o.optDouble("rimIntensity", 0.45).toFloat(),
                    chromaKeyEnabled = o.optBoolean("chromaKeyEnabled", false),
                    chromaTolerance = o.optDouble("chromaTolerance", 0.38).toFloat(),
                    maskFeather = o.optDouble("maskFeather", 0.22).toFloat(),
                    faceSwapEnabled = o.optBoolean("faceSwapEnabled", false),
                    faceSourceUri = o.optString("faceSourceUri").takeIf { it.isNotEmpty() && it != "null" },
                    faceOffsetX = o.optDouble("faceOffsetX", 0.0).toFloat(),
                    faceOffsetY = o.optDouble("faceOffsetY", -0.22).toFloat(),
                    faceScale = o.optDouble("faceScale", 0.32).toFloat(),
                    faceRotationDeg = o.optDouble("faceRotationDeg", 0.0).toFloat(),
                    faceSkinToneMatch = o.optDouble("faceSkinToneMatch", 0.65).toFloat(),
                    faceFeather = o.optDouble("faceFeather", 0.35).toFloat(),
                    faceExpressionLift = o.optDouble("faceExpressionLift", 0.0).toFloat(),
                    likenessConsentConfirmed = o.optBoolean("likenessConsentConfirmed", false),
                    cloneCount = o.optInt("cloneCount", 1),
                    cloneSpreadX = o.optDouble("cloneSpreadX", 0.14).toFloat(),
                    cloneSpreadY = o.optDouble("cloneSpreadY", 0.03).toFloat(),
                    cloneDepthScaleStep = o.optDouble("cloneDepthScaleStep", 0.06).toFloat(),
                    cloneTimeOffsetMs = o.optLong("cloneTimeOffsetMs", 180L),
                    cloneOcclusionMaskEnabled = o.optBoolean("cloneOcclusionMaskEnabled", true),
                    cloneMaskGap = o.optDouble("cloneMaskGap", 0.08).toFloat(),
                    keyframes = keyframesFromJson(o.optJSONArray("keyframes"))
                )
            )
        }

        val effects = mutableListOf<MagicEffectInstance>()
        val fxArr = root.optJSONArray("magicEffects") ?: JSONArray()
        for (i in 0 until fxArr.length()) {
            val o = fxArr.getJSONObject(i)
            effects.add(
                MagicEffectInstance(
                    id = o.getString("id"),
                    departmentId = o.optInt("departmentId", 9),
                    featureId = o.optString("featureId", "D09_F01"),
                    name = o.getString("name"),
                    kind = safeEnum(o.optString("kind"), MagicEffectKind.MAGIC_PORTAL),
                    startMs = o.optLong("startMs", 0L),
                    durationMs = o.optLong("durationMs", 5000L),
                    originX = o.optDouble("originX", 0.5).toFloat(),
                    originY = o.optDouble("originY", 0.5).toFloat(),
                    targetX = o.optDouble("targetX", 0.78).toFloat(),
                    targetY = o.optDouble("targetY", 0.44).toFloat(),
                    radius = o.optDouble("radius", 0.28).toFloat(),
                    intensity = o.optDouble("intensity", 0.85).toFloat(),
                    turbulence = o.optDouble("turbulence", 0.6).toFloat(),
                    speed = o.optDouble("speed", 1.0).toFloat(),
                    primaryColorHex = o.optLong("primaryColorHex", 0xFF00D4FF),
                    secondaryColorHex = o.optLong("secondaryColorHex", 0xFF9D4EDD),
                    particleCount = o.optInt("particleCount", 48),
                    glowRadius = o.optDouble("glowRadius", 0.65).toFloat(),
                    blendMode = safeEnum(o.optString("blendMode"), BlendModeOption.ADD),
                    enabled = o.optBoolean("enabled", true),
                    keyframes = keyframesFromJson(o.optJSONArray("keyframes"))
                )
            )
        }

        val overlays = mutableListOf<TextStickerOverlay>()
        val ovArr = root.optJSONArray("textOverlays") ?: JSONArray()
        for (i in 0 until ovArr.length()) {
            val o = ovArr.getJSONObject(i)
            overlays.add(
                TextStickerOverlay(
                    id = o.getString("id"),
                    text = o.optString("text", ""),
                    isSticker = o.optBoolean("isSticker", false),
                    stickerEmoji = o.optString("stickerEmoji", ""),
                    posX = o.optDouble("posX", 0.5).toFloat(),
                    posY = o.optDouble("posY", 0.25).toFloat(),
                    scale = o.optDouble("scale", 1.0).toFloat(),
                    colorHex = o.optLong("colorHex", 0xFFF5B82E),
                    animStyle = safeEnum(o.optString("animStyle"), TextAnimStyle.FADE_UP),
                    startMs = o.optLong("startMs", 0L),
                    durationMs = o.optLong("durationMs", 6000L)
                )
            )
        }

        val cgObj = root.optJSONObject("colorGrading")
        val cg = if (cgObj != null) {
            ColorGradingState(
                lutName = cgObj.optString("lutName", "Hollywood Teal & Gold"),
                exposure = cgObj.optDouble("exposure", 0.05).toFloat(),
                contrast = cgObj.optDouble("contrast", 1.08).toFloat(),
                highlights = cgObj.optDouble("highlights", 0.0).toFloat(),
                shadows = cgObj.optDouble("shadows", 0.05).toFloat(),
                saturation = cgObj.optDouble("saturation", 1.12).toFloat(),
                vibrance = cgObj.optDouble("vibrance", 0.15).toFloat(),
                temperature = cgObj.optDouble("temperature", 0.0).toFloat(),
                tint = cgObj.optDouble("tint", 0.0).toFloat(),
                vignette = cgObj.optDouble("vignette", 0.25).toFloat(),
                filmGrain = cgObj.optDouble("filmGrain", 0.12).toFloat(),
                chromaticAberration = cgObj.optDouble("chromaticAberration", 0.05).toFloat(),
                lensFlareIntensity = cgObj.optDouble("lensFlareIntensity", 0.32).toFloat(),
                dofBlur = cgObj.optDouble("dofBlur", 0.0).toFloat(),
                dofFocusY = cgObj.optDouble("dofFocusY", 0.5).toFloat(),
                hdrToneMapEnabled = cgObj.optBoolean("hdrToneMapEnabled", true)
            )
        } else ColorGradingState()

        val tdObj = root.optJSONObject("threeDScene")
        val td = if (tdObj != null) {
            ThreeDSceneState(
                cameraPitchDeg = tdObj.optDouble("cameraPitchDeg", 0.0).toFloat(),
                cameraYawDeg = tdObj.optDouble("cameraYawDeg", 0.0).toFloat(),
                cameraRollDeg = tdObj.optDouble("cameraRollDeg", 0.0).toFloat(),
                fovDeg = tdObj.optDouble("fovDeg", 50.0).toFloat(),
                dollyZoom = tdObj.optDouble("dollyZoom", 1.0).toFloat(),
                handheldShake = tdObj.optDouble("handheldShake", 0.08).toFloat(),
                keyLightAzimuthDeg = tdObj.optDouble("keyLightAzimuthDeg", 45.0).toFloat(),
                keyLightElevationDeg = tdObj.optDouble("keyLightElevationDeg", 55.0).toFloat(),
                keyLightIntensity = tdObj.optDouble("keyLightIntensity", 0.75).toFloat(),
                keyLightColorHex = tdObj.optLong("keyLightColorHex", 0xFFF5B82E),
                volumetricGodRays = tdObj.optDouble("volumetricGodRays", 0.38).toFloat(),
                castGroundShadows = tdObj.optBoolean("castGroundShadows", true),
                show3DGridAndGizmos = tdObj.optBoolean("show3DGridAndGizmos", true),
                motionTitleText = tdObj.optString("motionTitleText", "MAGICCUT PRO"),
                titleEnabled = tdObj.optBoolean("titleEnabled", false),
                titleAnimStyle = tdObj.optString("titleAnimStyle", "3D Extrude Reveal"),
                titleColorHex = tdObj.optLong("titleColorHex", 0xFFF5B82E),
                title3DDepth = tdObj.optDouble("title3DDepth", 0.45).toFloat()
            )
        } else ThreeDSceneState()

        val audioTracks = mutableListOf<AudioTrackConfig>()
        val audioArr = root.optJSONArray("audioTracks") ?: JSONArray()
        for (i in 0 until audioArr.length()) {
            val o = audioArr.getJSONObject(i)
            val wfArr = o.optJSONArray("waveformSamples") ?: JSONArray()
            val wf = (0 until wfArr.length()).map { idx -> wfArr.getDouble(idx).toFloat() }
            audioTracks.add(
                AudioTrackConfig(
                    id = o.getString("id"),
                    name = o.getString("name"),
                    role = safeEnum(o.optString("role"), AudioRole.SFX),
                    filePath = o.optString("filePath").takeIf { it.isNotEmpty() && it != "null" },
                    volume = o.optDouble("volume", 0.85).toFloat(),
                    pan = o.optDouble("pan", 0.0).toFloat(),
                    bassDb = o.optDouble("bassDb", 0.0).toFloat(),
                    midDb = o.optDouble("midDb", 0.0).toFloat(),
                    trebleDb = o.optDouble("trebleDb", 0.0).toFloat(),
                    reverb = o.optDouble("reverb", 0.12).toFloat(),
                    noiseGate = o.optDouble("noiseGate", 0.15).toFloat(),
                    duckingEnabled = o.optBoolean("duckingEnabled", false),
                    muted = o.optBoolean("muted", false),
                    solo = o.optBoolean("solo", false),
                    waveformSamples = wf.ifEmpty { listOf(0.4f, 0.7f, 0.5f, 0.8f) }
                )
            )
        }

        val storyboards = mutableListOf<StoryboardCard>()
        val sbArr = root.optJSONArray("storyboards") ?: JSONArray()
        for (i in 0 until sbArr.length()) {
            val o = sbArr.getJSONObject(i)
            storyboards.add(
                StoryboardCard(
                    id = o.getString("id"),
                    sceneNumber = o.optInt("sceneNumber", i + 1),
                    title = o.getString("title"),
                    shotType = o.optString("shotType", "Wide Anamorphic"),
                    durationSec = o.optInt("durationSec", 5),
                    scriptNotes = o.optString("scriptNotes", ""),
                    vfxNote = o.optString("vfxNote", ""),
                    markerTimeMs = o.optLong("markerTimeMs", 0L)
                )
            )
        }

        val histArr = root.optJSONArray("appliedToolHistory") ?: JSONArray()
        val history = (0 until histArr.length()).map { histArr.getString(it) }

        return StudioProject(
            id = root.optString("id", "proj_magiccut_main"),
            name = root.optString("name", "Untitled Film"),
            width = root.optInt("width", 1920),
            height = root.optInt("height", 1080),
            fps = root.optInt("fps", 30),
            aspectRatio = safeEnum(root.optString("aspectRatio"), AspectRatioPreset.RATIO_16_9),
            totalDurationMs = root.optLong("totalDurationMs", 15000L),
            playheadMs = root.optLong("playheadMs", 0L),
            activeBackgroundId = root.optString("activeBackgroundId", "bg_royal_palace"),
            customBackgroundUri = root.optString("customBackgroundUri").takeIf { it.isNotEmpty() && it != "null" },
            clips = clips,
            actors = actors,
            magicEffects = effects,
            textOverlays = overlays,
            colorGrading = cg,
            threeDScene = td,
            audioTracks = audioTracks,
            storyboards = storyboards,
            appliedToolHistory = history,
            lastModifiedMs = root.optLong("lastModifiedMs", System.currentTimeMillis())
        )
    }

    private inline fun <reified T : Enum<T>> safeEnum(raw: String?, fallback: T): T {
        if (raw.isNullOrBlank()) return fallback
        return runCatching { enumValueOf<T>(raw) }.getOrDefault(fallback)
    }

    private fun keyframesToJson(kfs: List<KeyframePoint>): JSONArray {
        val arr = JSONArray()
        kfs.forEach { kf ->
            arr.put(JSONObject().apply {
                put("id", kf.id)
                put("property", kf.property.name)
                put("timeMs", kf.timeMs)
                put("value", kf.value.toDouble())
                put("curve", kf.curve.name)
            })
        }
        return arr
    }

    private fun keyframesFromJson(arr: JSONArray?): List<KeyframePoint> {
        if (arr == null) return emptyList()
        val out = mutableListOf<KeyframePoint>()
        for (i in 0 until arr.length()) {
            val o = arr.getJSONObject(i)
            out.add(
                KeyframePoint(
                    id = o.getString("id"),
                    property = safeEnum(o.optString("property"), KeyframeProperty.POS_X),
                    timeMs = o.optLong("timeMs", 0L),
                    value = o.optDouble("value", 0.5).toFloat(),
                    curve = safeEnum(o.optString("curve"), InterpolationCurve.EASE_IN_OUT)
                )
            )
        }
        return out
    }
}
