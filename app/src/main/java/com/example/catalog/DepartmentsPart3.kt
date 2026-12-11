package com.example.catalog

import com.example.model.MagicEffectKind
import com.example.model.WorkspaceTab

internal object DepartmentsPart3 {
    val blueprints: List<DeptBlueprint> = listOf(
        DeptBlueprint(
            id = 51, name = "Cities and Landscapes", workspace = WorkspaceTab.BACKGROUNDS,
            summary = "Photorealistic metropolises, deserts, waterfalls, ancient temples, and epic skies.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.BACKGROUND_SET,
            accentColorHex = 0xFF38BDF8,
            techniques = listOf("Twilight Neon Metropolis", "Sahara Golden Dunes", "Colossal Canyon Waterfall", "Floating Temple Ruins", "Volcanic Ash Battlefield", "Alpine Glacier Ridge", "Cyberpunk Rain Alley", "Ancient Roman Colosseum", "Aurora Borealis Tundra", "Stormy Cliffside Ocean"),
            operations = CatalogBuilder.threeDOps
        ),
        DeptBlueprint(
            id = 52, name = "3D Modelling", workspace = WorkspaceTab.THREE_D,
            summary = "Parametric 3D primitives, extrusions, bevels, and prop staging in virtual space.",
            engineTier = EngineTier.ADVANCED_HARDWARE_ENGINE, actionType = ToolActionType.THREE_D_RIG,
            accentColorHex = 0xFF00D4FF,
            techniques = listOf("Hero Emblem Extrude", "Arcane Pedestal Mesh", "Architectural Pillar Array", "3D Shield Dome Mesh", "Boolean Cutout Arch", "Subdivision Smooth Pass", "UV Texture Coordinate", "3D Text Geometry", "Procedural Terrain Height", "GLTF/OBJ Asset Anchor"),
            operations = CatalogBuilder.threeDOps
        ),
        DeptBlueprint(
            id = 53, name = "3D Character Animation", workspace = WorkspaceTab.THREE_D,
            summary = "Keyframed skeletal poses, cape physics, flight rigs, and stand-in character motion.",
            engineTier = EngineTier.ADVANCED_HARDWARE_ENGINE, actionType = ToolActionType.THREE_D_RIG,
            accentColorHex = 0xFFA855F7,
            techniques = listOf("Biped Spine IK Rig", "Arm Reach Target", "Hero Landing Crouch", "Flight Hover Pose", "Sword Swing Arc", "Cape Cloth Wind Sim", "Head Look-At Constraint", "Walk Cycle Stride", "Blendshape Facial Rig", "Mocap Retarget Track"),
            operations = CatalogBuilder.threeDOps
        ),
        DeptBlueprint(
            id = 54, name = "3D Camera Animation", workspace = WorkspaceTab.THREE_D,
            summary = "Virtual crane, dolly, orbit, rack-focus, and handheld Steadicam motion curves.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.THREE_D_RIG,
            accentColorHex = 0xFF00D4FF,
            techniques = listOf("Orbital Hero Sweep", "Dolly Zoom Vertigo", "Crane Sky Rise", "Whip Pan Transition", "Dutch Angle Roll", "Handheld Action Shake", "24mm Wide Epic Lens", "85mm Portrait Telephoto", "Rack Focus Pull", "Bezier Flight Path"),
            operations = CatalogBuilder.threeDOps
        ),
        DeptBlueprint(
            id = 55, name = "3D Lighting", workspace = WorkspaceTab.THREE_D,
            summary = "Three-point cinema studio lighting, volumetric god rays, and colored rim gels.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.THREE_D_RIG,
            accentColorHex = 0xFFF5B82E,
            techniques = listOf("Golden Key Spot Light", "Cool Cyan Fill Bounce", "Purple Rim Backlight", "Volumetric God Ray Cone", "Magic Spell Point Light", "HDRI Sky Dome Light", "Flickering Firelight Rig", "Lightning Flash Strobe", "Neon Sign Area Panel", "Gobolight Window Pattern"),
            operations = CatalogBuilder.threeDOps
        ),
        DeptBlueprint(
            id = 56, name = "Realistic Shadows", workspace = WorkspaceTab.THREE_D,
            summary = "Directional ground shadow catchers, contact occlusion, and soft penumbra blur.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.THREE_D_RIG,
            accentColorHex = 0xFF64748B,
            techniques = listOf("Directional Sun Shadow", "Contact Foot Occlusion", "Soft Penumbra Falloff", "Dual-Light Cross Shadow", "Flying Actor Ground Shadow", "Floating Rock Cast Shadow", "Perspective Shadow Skew", "Colored Stained-Glass Shadow", "Dynamic Shadow Length", "Shadow Catcher Matte"),
            operations = CatalogBuilder.threeDOps
        ),
        DeptBlueprint(
            id = 57, name = "Reflections and Refractions", workspace = WorkspaceTab.THREE_D,
            summary = "Mirror marble floor reflections, water ripples, glass distortion, and metallic sheen.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.THREE_D_RIG,
            accentColorHex = 0xFF7DD3FC,
            techniques = listOf("Polished Floor Mirror", "Puddle Water Ripple", "Glass Shield Refraction", "Heat Mirage Distortion", "Portal Edge Bending", "Metallic Armor Specular", "Ice Crystal Dispersion", "Wet Asphalt Glare", "Sword Blade Glint", "Fresnel Edge Sheen"),
            operations = CatalogBuilder.threeDOps
        ),
        DeptBlueprint(
            id = 58, name = "Advanced Compositing", workspace = WorkspaceTab.VFX,
            summary = "Multi-pass node layering, blend modes, premultiplied alpha, and light wrap.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.MASK_ROTO,
            accentColorHex = 0xFF9D4EDD,
            techniques = listOf("Linear Dodge Glow Pass", "Screen Light Composite", "Multiply Shadow Pass", "Overlay Texture Blend", "Background Light Wrap", "Premultiply Edge Fix", "Z-Depth Mist Merge", "Foreground Bokeh Frame", "Split-Screen Matte Merge", "Master Over-Layer Stack"),
            operations = CatalogBuilder.maskAndVfxOps
        ),
        DeptBlueprint(
            id = 59, name = "Motion Graphics", workspace = WorkspaceTab.ANIMATION,
            summary = "HUD holographic panels, lower thirds, arcane UI overlays, and shape animators.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.KEYFRAME_CURVE,
            accentColorHex = 0xFF00D4FF,
            techniques = listOf("Superhero HUD Reticle", "Lower Third Title Bar", "Telemetry Scan Grid", "Arcane Compass Overlay", "Kinetic Shape Burst", "Callout Pointer Line", "Progress Meter Arc", "Speedline Comic Frame", "Chapter Card Banner", "End Credits Scroll"),
            operations = CatalogBuilder.threeDOps
        ),
        DeptBlueprint(
            id = 60, name = "Animated Typography", workspace = WorkspaceTab.ANIMATION,
            summary = "3D extruded cinema titles, kinetic word reveals, glowing runes, and bevel shading.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.THREE_D_RIG,
            accentColorHex = 0xFFF5B82E,
            techniques = listOf("3D Extruded Blockbuster Title", "Metallic Gold Shine Sweep", "Electric Neon Flicker Type", "Fire Ember Text Reveal", "Ice Shatter Title Drop", "Typewriter Mono Slate", "Anamorphic Flare Title", "Tracking Expansion Reveal", "Floating Magic Subtitles", "Trailer Impact Slam"),
            operations = CatalogBuilder.threeDOps
        ),
        DeptBlueprint(
            id = 61, name = "Professional Transitions", workspace = WorkspaceTab.EDIT,
            summary = "Whip pans, flash cuts, iris portals, light leaks, and seamless match dissolves.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.TIMELINE_OP,
            accentColorHex = 0xFFF5B82E,
            techniques = listOf("Film Cross Dissolve", "Whip Pan Motion Blur", "Anamorphic Flash Cut", "Portal Iris Wipe", "Burn Film Melt", "Glitch Slice Shift", "Zoom Through Warp", "Dip to Obsidian Black", "Lightning Strike Cut", "Luma Reveal Wipe"),
            operations = CatalogBuilder.timelineOps
        ),
        DeptBlueprint(
            id = 62, name = "Cinematic Colour Correction", workspace = WorkspaceTab.COLOUR,
            summary = "Primary exposure, white balance, contrast curves, shadows/highlights, and skin match.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.COLOR_GRADE,
            accentColorHex = 0xFFF5B82E,
            techniques = listOf("Primary Exposure Trim", "White Balance Kelvin", "Tint Magenta/Green Fix", "Black Point Lift Clamp", "Highlight Roll-Off", "Shadow Detail Recovery", "Midtone Contrast Pivot", "Skin Tone Vector Lock", "Shot-to-Shot Match", "Saturation Limiter"),
            operations = CatalogBuilder.colorOps
        ),
        DeptBlueprint(
            id = 63, name = "Hollywood Colour Grading", workspace = WorkspaceTab.COLOUR,
            summary = "Three-way Lift/Gamma/Gain wheels, teal-and-orange separation, and mood grades.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.COLOR_GRADE,
            accentColorHex = 0xFFFB923C,
            techniques = listOf("Blockbuster Teal & Orange", "Dark Fantasy Desaturate", "Golden Epic Sunset", "Sci-Fi Cyber Neon", "Gothic Emerald Tint", "Bleach Bypass Grit", "Noir High-Contrast", "Dreamy Pastel Bloom", "Day-for-Night Blue", "Volcanic Crimson Grade"),
            operations = CatalogBuilder.colorOps
        ),
        DeptBlueprint(
            id = 64, name = "LUT Library", workspace = WorkspaceTab.COLOUR,
            summary = "Curated studio print emulation LUTs with strength mix and skin protection.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.COLOR_GRADE,
            accentColorHex = 0xFFFBBF24,
            techniques = listOf("Kodak 2383 Print LUT", "ARRI LogC to Rec709", "Teal-Gold Summer Tentpole", "Blade Cyberpunk 2099", "Sorcerer Arcane Violet", "Nordic Winter Steel", "Desert Epic Anamorphic", "Midnight Thriller Slate", "Warm Sepia Flashback", "Custom .CUBE LUT Slot"),
            operations = CatalogBuilder.colorOps
        ),
        DeptBlueprint(
            id = 65, name = "Lens Effects", workspace = WorkspaceTab.COLOUR,
            summary = "Anamorphic streak flares, chromatic aberration, halation, and optical bokeh.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.COLOR_GRADE,
            accentColorHex = 0xFF00D4FF,
            techniques = listOf("Anamorphic Cyan Streak", "Golden Sun Starburst", "Film Halation Red Glow", "Prism Chromatic Fringe", "Vintage Corner Vignette", "Oval Bokeh Diffusion", "Raindrop Lens Smudge", "Dusty Glass Glare", "Barrel Distortion Curve", "Prism Split Kaleidoscope"),
            operations = CatalogBuilder.colorOps
        ),
        DeptBlueprint(
            id = 66, name = "Camera Effects", workspace = WorkspaceTab.VFX,
            summary = "Motion blur, rolling shutter, impact camera shake, and night-vision/HUD optics.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.THREE_D_RIG,
            accentColorHex = 0xFF9D4EDD,
            techniques = listOf("Directional Motion Blur", "Explosion Impact Shake", "180° Shutter Cadence", "VHS/Security Scanline", "Thermal Predator Vision", "Sniper Scope Vignette", "Flashbulb Strobe", "Whip Zoom Punch", "Micro Handheld Drift", "Underwater Caustic Shake"),
            operations = CatalogBuilder.threeDOps
        ),
        DeptBlueprint(
            id = 67, name = "Weather Simulation", workspace = WorkspaceTab.VFX,
            summary = "Dynamic snowfall, fog banks, wind-blown ash, hail, and atmospheric mist.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.MAGIC_PARTICLE,
            targetMagicKind = MagicEffectKind.SMOKE_DUST, accentColorHex = 0xFF94A3B8,
            techniques = listOf("Heavy Blizzard Snow", "Gentle Alpine Flurries", "Volcanic Falling Ash", "Rolling Valley Fog", "Desert Sand Gust", "Autumn Leaf Drift", "Cherry Blossom Breeze", "Heat Wave Shimmer", "Arctic Frost Mist", "Overcast Cloud Shadow"),
            operations = CatalogBuilder.magicPhysicsOps
        ),
        DeptBlueprint(
            id = 68, name = "Rain and Storms", workspace = WorkspaceTab.VFX,
            summary = "Multi-depth torrential rain streaks, ground splashes, storm flashes, and gale wind.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.MAGIC_PARTICLE,
            targetMagicKind = MagicEffectKind.WATER_SURGE, accentColorHex = 0xFF38BDF8,
            techniques = listOf("Torrential Slant Rain", "Foreground Heavy Drops", "Ground Puddle Splashes", "Storm Cloud Lightning", "Drizzle Night Mist", "Wind-Driven Downpour", "Wet Specular Highlight", "Umbrella Deflection Arc", "Monsoon Gust Sheet", "Distant Thunder Glow"),
            operations = CatalogBuilder.magicPhysicsOps
        ),
        DeptBlueprint(
            id = 69, name = "Ocean and Water Simulation", workspace = WorkspaceTab.VFX,
            summary = "Animated ocean swells, shoreline foam, underwater caustics, and wake trails.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.MAGIC_PARTICLE,
            targetMagicKind = MagicEffectKind.WATER_SURGE, accentColorHex = 0xFF0284C7,
            techniques = listOf("Stormy Ocean Swells", "Whitewater Foam Crest", "Underwater Sun Caustics", "Boat Wake Ripples", "Waterfall Mist Curtain", "Lake Mirror Ripple", "Abyssal Depth Tint", "Rising Air Bubbles", "Tsunami Wall Front", "Raindrop Ring Ripples"),
            operations = CatalogBuilder.magicPhysicsOps
        ),
        DeptBlueprint(
            id = 70, name = "Fire and Smoke Simulation", workspace = WorkspaceTab.VFX,
            summary = "Buoyant volumetric fire columns, roaring torch flames, and rising smoke plumes.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.MAGIC_PARTICLE,
            targetMagicKind = MagicEffectKind.FIREBALL, accentColorHex = 0xFFF97316,
            techniques = listOf("Torch Flame Flicker", "Bonfire Updraft Plume", "Wildfire Horizon Glow", "Burning Debris Trail", "Dense Gray Smoke Wall", "Black Fuel Smoke", "Searing Ember Updraft", "Backdraft Flash Wave", "Candlelight Warm Halo", "Lava Surface Crust"),
            operations = CatalogBuilder.magicPhysicsOps
        ),
        DeptBlueprint(
            id = 71, name = "Destruction and Debris", workspace = WorkspaceTab.VFX,
            summary = "Shattering glass, collapsing stone walls, splintered wood, and crater impact dust.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.MAGIC_PARTICLE,
            targetMagicKind = MagicEffectKind.ROCK_BARRAGE, accentColorHex = 0xFFEF4444,
            techniques = listOf("Glass Window Shatter", "Concrete Wall Breach", "Marble Pillar Crumble", "Wood Splinter Explosion", "Metallic Shrapnel Burst", "Ground Crater Rim", "Falling Ceiling Tiles", "Shockwave Dust Billow", "Brick Cascade Tumble", "Rubble Settling Haze"),
            operations = CatalogBuilder.magicPhysicsOps
        ),
        DeptBlueprint(
            id = 72, name = "Fantasy Creatures and Monsters", workspace = WorkspaceTab.MAGIC,
            summary = "Glowing monster eyes, dragon breath, shadow wisps, wing wind gusts, and roar waves.",
            engineTier = EngineTier.EXTERNAL_ASSET_PACK, actionType = ToolActionType.MAGIC_PARTICLE,
            targetMagicKind = MagicEffectKind.GLOWING_EYES, accentColorHex = 0xFFE11D48,
            techniques = listOf("Glowing Beast Eyes", "Dragon Fire Breath", "Shadow Demon Wisps", "Phoenix Flame Wings", "Sonic Roar Shockwave", "Venom Acid Mist", "Spectral Ghost Trail", "Golem Magma Veins", "Fairy Wing Sparkles", "Leviathan Water Wake"),
            operations = CatalogBuilder.magicPhysicsOps
        ),
        DeptBlueprint(
            id = 73, name = "Magical Portals", workspace = WorkspaceTab.MAGIC,
            summary = "Spinning spark-ring dimensional gateways, event horizons, and destination previews.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.MAGIC_PARTICLE,
            targetMagicKind = MagicEffectKind.MAGIC_PORTAL, accentColorHex = 0xFFF5B82E,
            techniques = listOf("Sorcerer Spark Ring", "Violet Rift Tear", "Mirror Dimension Fold", "Starlight Warp Tunnel", "Water Gate Ripple", "Fire Halo Gateway", "Time Vortex Spiral", "Hexagon Tech Portal", "Ground Summon Well", "Portal Collapse Implosion"),
            operations = CatalogBuilder.magicPhysicsOps
        ),
        DeptBlueprint(
            id = 74, name = "Time Manipulation Effects", workspace = WorkspaceTab.VFX,
            summary = "Time-freeze ripples, rewind trails, echo ghosts, and chrono-sphere distortion.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.TIMELINE_OP,
            accentColorHex = 0xFF00D4FF,
            techniques = listOf("Chrono Freeze Frame", "Reverse Rewind Scrub", "Speedster Echo Trail", "Time-Loop Seam Match", "Bullet-Time Orbit Hold", "Clockwork Ripple Ring", "Desync Frame Stutter", "Aging Dust Dissolve", "Time-Skip Flash Jump", "Temporal Echo Ghost"),
            operations = CatalogBuilder.timelineOps
        ),
        DeptBlueprint(
            id = 75, name = "Slow Motion", workspace = WorkspaceTab.EDIT,
            summary = "Smooth 0.1x–0.8x slow-motion retiming with frame blending and motion interpolation.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.TIMELINE_OP,
            accentColorHex = 0xFF38BDF8,
            techniques = listOf("0.5x Dramatic Action", "0.25x Impact Moment", "0.1x Ultra Bullet-Time", "Frame Blend Smoothing", "Optical Flow Synth", "Audio Pitch Preservation", "Hero Hair/Cape Slowdown", "Explosion Peak Hold", "Micro-Retime Ramp In", "Micro-Retime Ramp Out"),
            operations = CatalogBuilder.timelineOps
        )
    )
}
