package com.example.catalog

import com.example.model.WorkspaceTab

internal object DepartmentsPart4 {
    val blueprints: List<DeptBlueprint> = listOf(
        DeptBlueprint(
            id = 76, name = "Speed Ramping", workspace = WorkspaceTab.EDIT,
            summary = "Dynamic velocity curves for punchy action whips, fight hits, and montage surges.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.TIMELINE_OP,
            accentColorHex = 0xFF00D4FF,
            techniques = listOf("Fast-to-Slow Punch Ramp", "Slow-to-Fast Dash Surge", "Montage Flash Velocity", "Fight Impact Hold Dip", "4x Timelapse Hyperdrive", "8x Cloud Sky Lapse", "Bezier Velocity Handle", "Shutter Blur Compensation", "Audio Whoosh Sync Ramp", "Beat-Drop Speed Spike"),
            operations = CatalogBuilder.timelineOps
        ),
        DeptBlueprint(
            id = 77, name = "Video Stabilization", workspace = WorkspaceTab.EDIT,
            summary = "Smooth handheld shake, horizon lock, tripod emulation, and auto edge crop.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.MASK_ROTO,
            accentColorHex = 0xFF22D39A,
            techniques = listOf("Steadicam Smooth Pass", "Virtual Tripod Lock", "Horizon Roll Leveler", "Running Action Dampen", "Zoom-Crop Edge Guard", "Perspective Warp Stabilize", "Micro-Jitter Filter", "Pan-Only Lock", "Handheld Natural Retain", "Rolling Shutter Skew Fix"),
            operations = CatalogBuilder.maskAndVfxOps
        ),
        DeptBlueprint(
            id = 78, name = "Professional Audio Editing", workspace = WorkspaceTab.AUDIO,
            summary = "Sample-accurate audio cuts, 3-band parametric EQ, compression, and stereo bus mixing.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.AUDIO_DSP,
            accentColorHex = 0xFF22D39A,
            techniques = listOf("Master Stereo Bus", "3-Band Parametric EQ", "Dynamic Compressor", "Brickwall Peak Limiter", "Stereo Pan Automation", "Phase Polarity Invert", "J/L Audio Overlap Fade", "Silence Strip & Trim", "Broadcast Loudness -14LUFS", "Sub-Bass Crossover"),
            operations = CatalogBuilder.audioOps
        ),
        DeptBlueprint(
            id = 79, name = "Voice Recording and Editing", workspace = WorkspaceTab.AUDIO,
            summary = "Live mic voiceover recording, noise gate, de-esser, vocal presence EQ, and ADR sync.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.AUDIO_DSP,
            accentColorHex = 0xFF10B981,
            techniques = listOf("Live Studio Mic Record", "ADR Dialogue Lip-Sync", "Room Noise Gate", "Vocal Clarity Presence", "De-Esser Sibilance Clamp", "Warm Radio Chest Boost", "Monster Pitch Drop", "Hero Helmet Radio FX", "Ethereal Telepathy Echo", "Breath & Click Trim"),
            operations = CatalogBuilder.audioOps
        ),
        DeptBlueprint(
            id = 80, name = "Music and Sound Design", workspace = WorkspaceTab.AUDIO,
            summary = "Score layering, auto-ducking under dialogue, cinematic risers, and sub-drops.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.AUDIO_DSP,
            accentColorHex = 0xFF9D4EDD,
            techniques = listOf("Orchestral Score Bed", "Auto-Duck Dialogue Bus", "Trailer Tension Riser", "Sub-Bass Braaam Hit", "Arcane Shimmer Drone", "Beat Marker Snap", "Stem Loop Crossfade", "Key-Match Tempo Stretch", "Reverb Tail Wash", "Outro Resolve Fade"),
            operations = CatalogBuilder.audioOps
        ),
        DeptBlueprint(
            id = 81, name = "Foley and Impact Sounds", workspace = WorkspaceTab.AUDIO,
            summary = "Punch whooshes, thunder cracks, rock crashes, footsteps, and magic spell sizzles.",
            engineTier = EngineTier.EXTERNAL_ASSET_PACK, actionType = ToolActionType.AUDIO_DSP,
            accentColorHex = 0xFFF5B82E,
            techniques = listOf("Earth Quake Sub Rumble", "Fireball Ignition Whoosh", "Thunderclap Crack", "Sword Metallic Ring", "Ice Crystal Shatter", "Portal Hum & Sparkle", "Heavy Footstep Thud", "Cape Wind Snap", "Energy Beam Charge", "Glass Debris Tinkle"),
            operations = CatalogBuilder.audioOps
        ),
        DeptBlueprint(
            id = 82, name = "Subtitles and Captions", workspace = WorkspaceTab.ANIMATION,
            summary = "Timecoded film subtitles, speaker tags, stylized outlines, and SRT/burn-in support.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.THREE_D_RIG,
            accentColorHex = 0xFFF4F2FA,
            techniques = listOf("Cinema Yellow Subtitle", "Clean White Sans Caption", "Speaker Name Prefix", "Drop Shadow Contrast", "Translucent Pill Backing", "Safe Title Margin Lock", "Pop-In Word Highlight", "Bilingual Dual-Line", "Whisper Italic Style", "Burn-In Subtitle Track"),
            operations = CatalogBuilder.productionOps
        ),
        DeptBlueprint(
            id = 83, name = "Film Grain and Textures", workspace = WorkspaceTab.COLOUR,
            summary = "35mm/16mm silver-halide grain, gate weave, dust scratches, and paper/grunge overlays.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.COLOR_GRADE,
            accentColorHex = 0xFFD97706,
            techniques = listOf("35mm Kodak Fine Grain", "16mm Indie Grit Grain", "8mm Vintage Gate Weave", "Dust & Hair Scratch Pass", "Light Leak Burn Strip", "Anamorphic Vignette", "Halation Shadow Texture", "Parchment Map Overlay", "CRT Scanline Texture", "Soft Frost Glass Overlay"),
            operations = CatalogBuilder.colorOps
        ),
        DeptBlueprint(
            id = 84, name = "Depth of Field and Focus", workspace = WorkspaceTab.COLOUR,
            summary = "Optical bokeh blur planes, rack-focus transitions, and tilt-shift miniature focus.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.COLOR_GRADE,
            accentColorHex = 0xFF00D4FF,
            techniques = listOf("f/1.4 Shallow Hero Bokeh", "Rack Focus Foreground", "Rack Focus Background", "Tilt-Shift Miniature Blur", "Anamorphic Oval Bokeh", "Edge Soft Radial Blur", "Z-Depth Plane Split", "Dreamy Diffusion Glow", "Focus Pull Keyframe", "Highlight Bokeh Bloom"),
            operations = CatalogBuilder.colorOps
        ),
        DeptBlueprint(
            id = 85, name = "Virtual Production Tools", workspace = WorkspaceTab.THREE_D,
            summary = "LED-volume horizon calibration, frustum framing, parallax sync, and slate metadata.",
            engineTier = EngineTier.ADVANCED_HARDWARE_ENGINE, actionType = ToolActionType.THREE_D_RIG,
            accentColorHex = 0xFF00D4FF,
            techniques = listOf("Virtual Volume Frustum", "Parallax Background Lock", "Digital Slate Clapper", "Camera Sensor Gate Guide", "Aspect Ratio 2.39:1 Mask", "Live Color Pipeline Preview", "Green-to-LED Spill Check", "Virtual Dolly Calibration", "Set Extension Horizon", "Take Metadata Logger"),
            operations = CatalogBuilder.threeDOps
        ),
        DeptBlueprint(
            id = 86, name = "Storyboard Creation", workspace = WorkspaceTab.EDIT,
            summary = "Visual shot cards, camera angle specs, VFX breakdowns, and timeline jump markers.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.STORYBOARD_META,
            accentColorHex = 0xFFF5B82E,
            techniques = listOf("Opening Establishing Card", "Hero Entrance Slate", "VFX Spell Beat Card", "Actor Clone Shot Card", "Climax Explosion Slate", "Shot Type Tagging", "Camera Movement Arrow", "Duration Budget Target", "Timeline Marker Jump", "Shot Order Re-Sequence"),
            operations = CatalogBuilder.productionOps
        ),
        DeptBlueprint(
            id = 87, name = "Script and Scene Management", workspace = WorkspaceTab.EDIT,
            summary = "Scene breakdowns, dialogue notes, VFX shot lists, and continuity tracking.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.STORYBOARD_META,
            accentColorHex = 0xFFA855F7,
            techniques = listOf("INT/EXT Scene Slugline", "Dialogue Cue Notes", "VFX Supervision Tag", "Prop & Costume Continuity", "Actor Presence Checklist", "Likeness Consent Log", "Audio Cue Sheet", "Lighting Setup Note", "Take Select Star", "Director Revision Log"),
            operations = CatalogBuilder.productionOps
        ),
        DeptBlueprint(
            id = 88, name = "Media Library", workspace = WorkspaceTab.EDIT,
            summary = "Import device videos, photos, and audio clips with local caching and proxy tagging.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.TIMELINE_OP,
            accentColorHex = 0xFF00D4FF,
            techniques = listOf("Photo Picker Video Import", "Photo Picker Image Import", "SAF Audio File Import", "Actor Plate Bin", "Face Source Bin", "Fantasy Matte Backplates", "Thumbnail Strip Cache", "Duration & FPS Inspector", "Favorite Asset Star", "Unused Clip Cleanup"),
            operations = CatalogBuilder.productionOps
        ),
        DeptBlueprint(
            id = 89, name = "Project Management", workspace = WorkspaceTab.EXPORT,
            summary = "Room-backed offline project library, autosave checkpoints, crash recovery, and JSON export.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.STORYBOARD_META,
            accentColorHex = 0xFF22D39A,
            techniques = listOf("Instant Autosave Draft", "Crash Session Recovery", "Save Project Snapshot", "Load Saved Production", "Duplicate Project Fork", "Project Resolution Setup", "Master FPS Configuration", "Project History Audit", "Delete Old Drafts", "Offline Asset Relink"),
            operations = CatalogBuilder.productionOps
        ),
        DeptBlueprint(
            id = 90, name = "Advanced Keyframe Animation", workspace = WorkspaceTab.ANIMATION,
            summary = "Multi-property keyframe diamonds on position, scale, rotation, opacity, FX, and zoom.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.KEYFRAME_CURVE,
            accentColorHex = 0xFFF5B82E,
            techniques = listOf("Position X/Y Keyframe", "Scale & Stature Keyframe", "Rotation Spin Keyframe", "Opacity Fade Keyframe", "Magic Power Surge Key", "Camera Zoom Keyframe", "Jump Next/Prev Keyframe", "Delete Keyframe Diamond", "Copy/Paste Key Span", "Auto-Keyframe Toggle"),
            operations = CatalogBuilder.threeDOps
        ),
        DeptBlueprint(
            id = 91, name = "Animation Curves and Rigging", workspace = WorkspaceTab.ANIMATION,
            summary = "Interpolation curves (Linear, Ease In/Out, Bezier Spring) and parent-child rigs.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.KEYFRAME_CURVE,
            accentColorHex = 0xFF9D4EDD,
            techniques = listOf("Linear Constant Slope", "Smooth Ease-In Curve", "Smooth Ease-Out Curve", "Cinema S-Curve Ease", "Overshoot Bezier Spring", "Parent-Child Layer Rig", "Pivot Anchor Offset", "Loop Ping-Pong Cycle", "Velocity Graph Preview", "Bake Curve Samples"),
            operations = CatalogBuilder.threeDOps
        ),
        DeptBlueprint(
            id = 92, name = "2D Animation", workspace = WorkspaceTab.ANIMATION,
            summary = "Hand-drawn energy arcs, comic impact flashes, anime speedlines, and shape morphs.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.MAGIC_PARTICLE,
            accentColorHex = 0xFFEC4899,
            techniques = listOf("Anime Impact Frames", "Kinetic Speedline Border", "2D Energy Slash Arc", "Cartoon Smoke Puff", "Hand-Drawn Lightning", "Shape Morph Reveal", "Cel-Shaded Spark Ring", "Motion Trail Ribbon", "Step-2s Frame Cadence", "Glow Ink Outline"),
            operations = CatalogBuilder.magicPhysicsOps
        ),
        DeptBlueprint(
            id = 93, name = "Image Editing", workspace = WorkspaceTab.COLOUR,
            summary = "High-resolution still retouching, crop, sharpen, denoise, and matte plate prep.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.COLOR_GRADE,
            accentColorHex = 0xFF38BDF8,
            techniques = listOf("Still Plate Crop & Tilt", "Detail Clarity Sharpen", "Shadow Noise Clean", "Highlight Recovery", "Vignette Burn Edge", "Perspective Straighten", "Black & White Silver", "Glow Bloom Soften", "Poster Frame Snapshot", "Alpha PNG Export"),
            operations = CatalogBuilder.colorOps
        ),
        DeptBlueprint(
            id = 94, name = "Photo Compositing", workspace = WorkspaceTab.ACTORS,
            summary = "Seamless multi-photo layering for movie posters, fantasy portraits, and clean plates.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.ACTOR_COMP,
            accentColorHex = 0xFFA855F7,
            techniques = listOf("Poster Hero Cutout", "Fantasy Sky Merge", "Double Exposure Blend", "Face & Costume Blend", "Color Atmosphere Match", "Rim Glow Edge Paint", "Ground Reflection Flip", "Foreground Spark Layer", "Title Lockup Overlay", "4K Poster Render"),
            operations = CatalogBuilder.actorCompOps
        ),
        DeptBlueprint(
            id = 95, name = "Advanced Matte Refinement", workspace = WorkspaceTab.VFX,
            summary = "Hair strand preservation, edge choke, despill, alpha smoothing, and holdout mattes.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.MASK_ROTO,
            accentColorHex = 0xFF10B981,
            techniques = listOf("Fine Hair Edge Refine", "Matte Erosion Choke", "Matte Dilation Expand", "Alpha Contrast Clamp", "Color Spill Neutralize", "Edge Feather Taper", "Light Wrap Bleed", "Core Garbage Holdout", "Motion Blur Edge Match", "B&W Alpha Inspection"),
            operations = CatalogBuilder.maskAndVfxOps
        ),
        DeptBlueprint(
            id = 96, name = "Optical Flow and Frame Interpolation", workspace = WorkspaceTab.VFX,
            summary = "Motion-vector frame synthesis for 60fps smoothing and ultra-slow-motion.",
            engineTier = EngineTier.ADVANCED_HARDWARE_ENGINE, actionType = ToolActionType.TIMELINE_OP,
            accentColorHex = 0xFF00D4FF,
            techniques = listOf("24-to-60fps Flow Up", "0.2x Slow-Mo Synth", "Occlusion Tear Guard", "Motion Vector Smooth", "Scene Cut Reset Guard", "De-Flicker Temporal Pass", "Edge Warp Clamp", "Ghost Artifact Filter", "Hybrid Frame Blend", "Render Cache Bake"),
            operations = CatalogBuilder.maskAndVfxOps
        ),
        DeptBlueprint(
            id = 97, name = "HDR and Professional Colour Management", workspace = WorkspaceTab.COLOUR,
            summary = "Wide-gamut tone mapping, Rec.709/P3 output transforms, and luminance scopes.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.COLOR_GRADE,
            accentColorHex = 0xFFF5B82E,
            techniques = listOf("ACES Filmic Tone Map", "Rec.709 Broadcast Lock", "Display P3 Wide Gamut", "HDR Highlight Knee", "RGB Parade Scopes", "Luma Waveform Monitor", "Vectorscope Skin Line", "10-Bit Gradient Smooth", "Gamut Warning Clamp", "Cinema Black Calibration"),
            operations = CatalogBuilder.colorOps
        ),
        DeptBlueprint(
            id = 98, name = "Rendering and Exporting", workspace = WorkspaceTab.EXPORT,
            summary = "Hardware MediaCodec H.264 MP4 rendering at 720p, 1080p, and 4K where supported.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.EXPORT_PIPELINE,
            accentColorHex = 0xFF22D39A,
            techniques = listOf("1080p Full HD MP4", "4K UHD Codec Pipeline", "720p Fast Social MP4", "High-Res Frame Snapshot", "24fps Cinema Cadence", "60fps Action Smooth", "Custom Bitrate Target", "MediaStore Movies Save", "Render Progress Telemetry", "Codec Capability Audit"),
            operations = CatalogBuilder.productionOps
        ),
        DeptBlueprint(
            id = 99, name = "Performance and GPU Management", workspace = WorkspaceTab.EXPORT,
            summary = "Hardware codec inspection, preview proxy scaling, RAM budget, and cache purge.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.EXPORT_PIPELINE,
            accentColorHex = 0xFF38BDF8,
            techniques = listOf("GPU Acceleration Status", "1/2 Preview Proxy Mode", "1/4 Fast Scrub Proxy", "Bitmap Pool GC Guard", "Thermal Throttle Monitor", "Codec Profile Inspector", "Texture Cache Clear", "Background Autosave Lock", "Frame Drop Telemetry", "Low-Memory Safe Mode"),
            operations = CatalogBuilder.productionOps
        ),
        DeptBlueprint(
            id = 100, name = "Workspace Customization and Editing Controls", workspace = WorkspaceTab.EDIT,
            summary = "Tailor workspace tabs, safe zones, undo depth, snapping, and studio ergonomics.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.STORYBOARD_META,
            accentColorHex = 0xFF9D4EDD,
            techniques = listOf("10-Workspace Quick Bar", "Action/Title Safe Guides", "Rule-of-Thirds Overlay", "3D Perspective Floor Grid", "Undo/Redo Stack Depth", "Timeline Magnetic Snap", "Haptic Scrub Feedback", "Touch Handle Size Boost", "Left/Right Dock Mirror", "Studio Default Reset"),
            operations = CatalogBuilder.productionOps
        )
    )
}
