package com.example.catalog

import com.example.model.MagicEffectKind
import com.example.model.WorkspaceTab

internal object DepartmentsPart2 {
    val blueprints: List<DeptBlueprint> = listOf(
        DeptBlueprint(
            id = 26, name = "Smoke and Dust Simulation", workspace = WorkspaceTab.VFX,
            summary = "Volumetric smoke plumes, battleground haze, landing dust bursts, and fog.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.MAGIC_PARTICLE,
            targetMagicKind = MagicEffectKind.SMOKE_DUST, accentColorHex = 0xFF94A3B8,
            techniques = listOf("Hero Landing Dust Ring", "Thick Black Oil Plume", "Battlefield Ground Fog", "Bullet Impact Puff", "Footstep Dust Kick", "Steam Pipe Jet", "Incense Drift Curl", "Explosion After-Smoke", "Chalk Dust Cloud", "Volumetric Haze Layer"),
            operations = CatalogBuilder.magicPhysicsOps
        ),
        DeptBlueprint(
            id = 27, name = "Sparks and Particles", workspace = WorkspaceTab.VFX,
            summary = "Ballistic welding sparks, portal embers, fireflies, and bouncing metallic flakes.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.MAGIC_PARTICLE,
            targetMagicKind = MagicEffectKind.SPARK_SHOWER, accentColorHex = 0xFFF5B82E,
            techniques = listOf("Portal Ring Sparks", "Sword Clash Ricochet", "Welding Shower Cascade", "Enchanted Forest Fireflies", "Floating Dust Motes", "Electrical Short Burst", "Golden Celebration Glitter", "Cinder Wind Drift", "Grinder Spark Cone", "Starlight Fairy Dust"),
            operations = CatalogBuilder.magicPhysicsOps
        ),
        DeptBlueprint(
            id = 28, name = "Actor Face Replacement", workspace = WorkspaceTab.ACTORS,
            summary = "Manual consent-verified face compositing with oval/bezier masks and color blend.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.ACTOR_COMP,
            accentColorHex = 0xFFEC4899,
            techniques = listOf("Consent Verification Gate", "Oval Face Cutout", "Forehead Hairline Blend", "Jawline Edge Taper", "Skin Tone Luma Match", "Color Temperature Match", "Grain & Sharpness Match", "Shadow Side Shading", "Eye-Line Alignment", "Face Occlusion Holdout"),
            operations = CatalogBuilder.actorCompOps
        ),
        DeptBlueprint(
            id = 29, name = "Manual Face Swapping and Alignment", workspace = WorkspaceTab.ACTORS,
            summary = "Precision landmark alignment, rotation, expression lift, and seamless edge feather.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.ACTOR_COMP,
            accentColorHex = 0xFFF472B6,
            techniques = listOf("Pupil Distance Calibration", "Bridge & Nose Anchor", "Head Yaw Perspective", "Head Tilt Roll Lock", "Cheekbone Contour Warp", "Lip Corner Expression", "Brow Arch Lift", "Neck Seam Cross-Fade", "Specular Sweat Match", "Keyframe Head Follow"),
            operations = CatalogBuilder.actorCompOps
        ),
        DeptBlueprint(
            id = 30, name = "Actor Replacement When Absent", workspace = WorkspaceTab.ACTORS,
            summary = "Insert separately recorded actors into empty plates or replace missing cast members.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.ACTOR_COMP,
            accentColorHex = 0xFF9D4EDD,
            techniques = listOf("Clean Plate Subtraction", "Standalone Actor Insert", "Eye-Line Partner Match", "Over-Shoulder Double", "Animated Stand-In Rig", "Floor Shadow Synthesis", "Room Tone & Spill Match", "Depth-of-Field Plane Lock", "Foreground Prop Holdout", "Take Timing Re-Sync"),
            operations = CatalogBuilder.actorCompOps
        ),
        DeptBlueprint(
            id = 31, name = "Adding New Actors Into Existing Scenes", workspace = WorkspaceTab.ACTORS,
            summary = "Composite new talent into existing footage with perspective, lighting, and keyframes.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.ACTOR_COMP,
            accentColorHex = 0xFF00D4FF,
            techniques = listOf("Multi-Clip Actor Import", "Horizon Line Calibration", "Key Light Direction Match", "Ambient Fill Tint Match", "Color Rim Light Wrap", "Contact Ambient Occlusion", "Reflection Floor Flip", "Motion Path Keyframing", "Lens Distortion Match", "Motion Blur Synthesis"),
            operations = CatalogBuilder.actorCompOps
        ),
        DeptBlueprint(
            id = 32, name = "Actor Duplication", workspace = WorkspaceTab.ACTORS,
            summary = "Split-screen twins, echo trails, and multi-pass single-actor interactions.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.ACTOR_COMP,
            accentColorHex = 0xFF38BDF8,
            techniques = listOf("Locked-Tripod Split Twin", "Moving Camera Twin Mask", "Speedster Echo Ghost", "Mirror Reflection Twin", "Time-Offset Shadow Double", "Cross-Over Garbage Matte", "Shared Shadow Pass", "Twin Dialogue Timing", "Foreground Overlap Holdout", "Ghost Trail Opacity"),
            operations = CatalogBuilder.actorCompOps
        ),
        DeptBlueprint(
            id = 33, name = "Clone Armies", workspace = WorkspaceTab.ACTORS,
            summary = "Scale actors into massive formations of 6, 9, 12+ positioned duplicates with depth.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.ACTOR_COMP,
            accentColorHex = 0xFF818CF8,
            techniques = listOf("Phalanx Grid Formation", "Wedge V-Formation", "Circular Surround Ring", "Depth Row Atmospheric Haze", "Per-Clone Time Stagger", "Micro Scale Variation", "Depth Z-Sorting Pass", "Crowd Shadow Combine", "Occlusion Edge Cleanup", "March Keyframe Wave"),
            operations = CatalogBuilder.actorCompOps
        ),
        DeptBlueprint(
            id = 34, name = "Three-Actor Duplication and Positioning", workspace = WorkspaceTab.ACTORS,
            summary = "Duplicate 3 actors into 6, 9, or 12+ independently masked and animated copies.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.ACTOR_COMP,
            accentColorHex = 0xFFA855F7,
            techniques = listOf("Trio to 6-Copy Expansion", "Trio to 9-Copy Squadron", "Trio to 12-Copy Legion", "Independent X/Y Rig", "Non-Overlap Safety Mask", "Foreground-to-Mid Z-Order", "Staggered Action Offset", "Color-Tinted Squad Uniform", "Camera Pan Parallax Lock", "Group Keyframe Choreography"),
            operations = CatalogBuilder.actorCompOps
        ),
        DeptBlueprint(
            id = 35, name = "Height Changing", workspace = WorkspaceTab.ACTORS,
            summary = "Transform stature seamlessly—make a child look like a tall adult or shrink to miniature.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.ACTOR_COMP,
            accentColorHex = 0xFFF5B82E,
            techniques = listOf("Child-to-Adult Stature", "Giant Titan Scaling", "Miniature Hero Shrink", "Leg-Length Stretch Pivot", "Torso Proportion Balance", "Eye-Level Camera Tilt", "Doorframe Scale Reference", "Footwear Ground Anchor", "Clean-Plate Headroom Patch", "Dynamic Grow Keyframe"),
            operations = CatalogBuilder.actorCompOps
        ),
        DeptBlueprint(
            id = 36, name = "Body Scaling and Resizing", workspace = WorkspaceTab.ACTORS,
            summary = "Independent X/Y proportion warping, muscular hulk-up, and perspective depth scaling.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.ACTOR_COMP,
            accentColorHex = 0xFFFBBF24,
            techniques = listOf("Uniform Hero Scale", "Shoulder Breadth Boost", "Upper Torso Hulk Warp", "Perspective Depth Shrink", "Cape & Silhouette Expand", "Head-to-Body Ratio Lock", "Limb Motion Preservation", "Background Inpaint Buffer", "Shadow Footprint Scale", "Transformation Scale Curve"),
            operations = CatalogBuilder.actorCompOps
        ),
        DeptBlueprint(
            id = 37, name = "Costume Replacement and Compositing", workspace = WorkspaceTab.ACTORS,
            summary = "Overlay armor plates, superhero capes, royal robes, and glowing emblems onto actors.",
            engineTier = EngineTier.EXTERNAL_ASSET_PACK, actionType = ToolActionType.ACTOR_COMP,
            accentColorHex = 0xFF9D4EDD,
            techniques = listOf("Chestplate Armor Overlay", "Flowing Cape Compositor", "Glowing Chest Emblem", "Helmet & Visor Mask", "Royal Cloak Shoulder Rig", "Gauntlet Glow Overlay", "Fabric Specular Lighting", "Torso Twist Pinning", "Neck Collar Seam Blend", "Suit Materialization Wipe"),
            operations = CatalogBuilder.actorCompOps
        ),
        DeptBlueprint(
            id = 38, name = "Green Screen Studio", workspace = WorkspaceTab.VFX,
            summary = "Complete studio keying suite with garbage mattes, screen balance, and spill control.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.CHROMA_KEY,
            accentColorHex = 0xFF10B981,
            techniques = listOf("Studio Green Keyer", "Blue Screen Keyer", "Uneven Lighting Screen Fix", "Corner Garbage Matte", "Hair Detail Preserve", "Translucent Glass Veil", "Floor Shadow Extraction", "Edge Despill Neutralizer", "Matte Alpha Preview", "Foreground Wrap Blend"),
            operations = CatalogBuilder.maskAndVfxOps
        ),
        DeptBlueprint(
            id = 39, name = "Chroma Key", workspace = WorkspaceTab.VFX,
            summary = "Multi-range HSL/RGB chroma extraction with tolerance, choke, and edge wrap.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.CHROMA_KEY,
            accentColorHex = 0xFF059669,
            techniques = listOf("Primary Eyedropper Key", "Secondary Hue Range", "Luma Key Shadows", "Luminance Alpha Clamp", "Green Spill Clamp", "Blue Spill Clamp", "Edge Blur & Choke", "Light Wrap Background", "Core Solid Matte", "Soft Fringe Cleanup"),
            operations = CatalogBuilder.maskAndVfxOps
        ),
        DeptBlueprint(
            id = 40, name = "Manual Rotoscoping", workspace = WorkspaceTab.VFX,
            summary = "Frame-by-frame manual polygon and bezier cutout paths with feathering.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.MASK_ROTO,
            accentColorHex = 0xFF00D4FF,
            techniques = listOf("4-Point Polygon Matte", "Bezier Spline Contour", "Head & Hair Roto Layer", "Torso Core Roto Layer", "Moving Arm Articulation", "Weapon & Prop Holdout", "Invert Mask Cutout", "Variable Edge Feather", "Motion Blur Roto Edge", "Keyframe Shape Interpolate"),
            operations = CatalogBuilder.maskAndVfxOps
        ),
        DeptBlueprint(
            id = 41, name = "Advanced Masking", workspace = WorkspaceTab.VFX,
            summary = "Stackable additive/subtractive masks, gradient wipes, and luminance mattes.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.MASK_ROTO,
            accentColorHex = 0xFF06B6D4,
            techniques = listOf("Feather Ellipse Mask", "Rounded Cinema Rect", "Linear Gradient Wipe", "Radial Iris Reveal", "Add/Subtract Boolean Mask", "Luma Matte Keying", "Alpha Channel Invert", "Edge Contrast Choke", "Mask Expansion Grow", "Animated Mask Path"),
            operations = CatalogBuilder.maskAndVfxOps
        ),
        DeptBlueprint(
            id = 42, name = "Motion Tracking", workspace = WorkspaceTab.VFX,
            summary = "Manual & point-guided 2D planar tracking for attaching VFX, faces, and titles.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.MASK_ROTO,
            accentColorHex = 0xFFF5B82E,
            techniques = listOf("Single-Point Position Track", "Two-Point Scale & Roll", "Four-Corner Planar Pin", "Hand Palm FX Anchor", "Eye Glow Track Point", "Sword Tip Trail Anchor", "Face Center Lock", "Track Offset Adjust", "Jitter Smoothing Filter", "Bake Track to Keyframes"),
            operations = CatalogBuilder.maskAndVfxOps
        ),
        DeptBlueprint(
            id = 43, name = "Camera Tracking", workspace = WorkspaceTab.THREE_D,
            summary = "2.5D parallax and 3D camera solve markers for locking CGI into handheld plates.",
            engineTier = EngineTier.ADVANCED_HARDWARE_ENGINE, actionType = ToolActionType.THREE_D_RIG,
            accentColorHex = 0xFF00D4FF,
            techniques = listOf("Ground Plane Horizon Solve", "Parallax Depth Estimation", "Focal Length Calibration", "Lens Distortion Grid", "3D Null Locator Pin", "Pan/Tilt Whip Solver", "Dolly Push Depth Track", "Rolling Shutter Guard", "Point Cloud Anchor", "Export Camera Keyframes"),
            operations = CatalogBuilder.threeDOps
        ),
        DeptBlueprint(
            id = 44, name = "Perspective Matching", workspace = WorkspaceTab.THREE_D,
            summary = "Vanishing point guides, horizon tilt, and floor plane grid alignment.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.THREE_D_RIG,
            accentColorHex = 0xFF38BDF8,
            techniques = listOf("One-Point Vanishing Grid", "Two-Point Corner Match", "Horizon Roll Leveler", "Floor Plane Tilt", "Actor Foot Scale Grid", "Wall Poster Corner Pin", "Eye-Height Camera Match", "Wide-Angle Barrel Warp", "Foreshortening Compression", "Perspective Shadow Skew"),
            operations = CatalogBuilder.threeDOps
        ),
        DeptBlueprint(
            id = 45, name = "Background Replacement", workspace = WorkspaceTab.BACKGROUNDS,
            summary = "Replace keyed or masked backgrounds with realistic fantasy sets and parallax skies.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.BACKGROUND_SET,
            accentColorHex = 0xFF9D4EDD,
            techniques = listOf("Matte Painting Backplate", "Parallax Horizon Scroll", "Atmospheric Fog Blend", "Foreground-to-BG Light Wrap", "Sky Replacement Zenith", "Depth Blur Separation", "Color Grade Environment Match", "Floor Extension Blend", "Shadow Catcher Plane", "Animated Cloud Drift"),
            operations = CatalogBuilder.maskAndVfxOps
        ),
        DeptBlueprint(
            id = 46, name = "Realistic Magical Palaces", workspace = WorkspaceTab.BACKGROUNDS,
            summary = "Grand royal throne halls, marble colonnades, stained glass god rays, and courtyards.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.BACKGROUND_SET,
            accentColorHex = 0xFFF5B82E,
            techniques = listOf("Grand Throne Hall Set", "Stained Glass Cathedral", "Obsidian Mirror Floor", "Floating Palace Balcony", "Royal Banquet Colonnade", "Golden Rune Pillars", "Crystal Chandelier Vault", "Moonlit Courtyard Arch", "Treasury Vault Chamber", "Imperial Staircase"),
            operations = CatalogBuilder.threeDOps
        ),
        DeptBlueprint(
            id = 47, name = "Fantasy Kingdoms", workspace = WorkspaceTab.BACKGROUNDS,
            summary = "Sprawling citadel skylines, mountain fortresses, river valleys, and flying castles.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.BACKGROUND_SET,
            accentColorHex = 0xFFA855F7,
            techniques = listOf("Mountain Citadel Keep", "Floating Sky Kingdom", "Elven Bridge Metropolis", "Harbor Fortress Bay", "Crimson Desert Empire", "Snowy Peak Stronghold", "Bridge of Colossi", "Lantern Festival District", "Ancient Aqueduct Valley", "Starlight Observatory"),
            operations = CatalogBuilder.threeDOps
        ),
        DeptBlueprint(
            id = 48, name = "Magical Forests", workspace = WorkspaceTab.BACKGROUNDS,
            summary = "Bioluminescent twilight woods, glowing fungi, misty moonlight shafts, and fairy glades.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.BACKGROUND_SET,
            accentColorHex = 0xFF22D39A,
            techniques = listOf("Bioluminescent Glade", "Ancient Redwood Canopy", "Moonlight Shaft Clearing", "Glowing Mushroom Stream", "Autumn Golden Woods", "Haunted Mist Pines", "Crystal Root Hollow", "Sakura Petal Shrine", "Emerald Moss Ruin", "Firefly Twilight Path"),
            operations = CatalogBuilder.threeDOps
        ),
        DeptBlueprint(
            id = 49, name = "Fantasy Caves", workspace = WorkspaceTab.BACKGROUNDS,
            summary = "Crystal caverns, subterranean lava halls, underground kingdoms, and glow-stone tunnels.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.BACKGROUND_SET,
            accentColorHex = 0xFF00D4FF,
            techniques = listOf("Amethyst Crystal Cavern", "Underground Kingdom Hall", "Molten Magma Chasm", "Bioluminescent Grotto", "Ice Stalactite Vault", "Subterranean Waterfall", "Dwarven Forge Mine", "Echoing Bone Crypt", "Ancient Dragon Lair", "Sunken Temple Cavern"),
            operations = CatalogBuilder.threeDOps
        ),
        DeptBlueprint(
            id = 50, name = "Superhero Headquarters", workspace = WorkspaceTab.BACKGROUNDS,
            summary = "Sleek titanium command decks, holographic war tables, hangars, and villain lairs.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.BACKGROUND_SET,
            accentColorHex = 0xFF00D4FF,
            techniques = listOf("Holographic Command Deck", "Skyline Observation Bay", "Jet Hangar Launch Tube", "Armor Suit Armory", "Orbital Space Station", "Villain Obsidian Lair", "Quantum Reactor Core", "Sub-Zero Cryo Lab", "Training Danger Room", "Rooftop Helipad Beacon"),
            operations = CatalogBuilder.threeDOps
        )
    )
}
