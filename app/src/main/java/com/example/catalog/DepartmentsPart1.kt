package com.example.catalog

import com.example.model.MagicEffectKind
import com.example.model.WorkspaceTab

internal object DepartmentsPart1 {
    val blueprints: List<DeptBlueprint> = listOf(
        DeptBlueprint(
            id = 1, name = "Professional Film Editing", workspace = WorkspaceTab.EDIT,
            summary = "Non-destructive NLE assembly, J/L cuts, slip/slide edits, and master sequence control.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.TIMELINE_OP,
            accentColorHex = 0xFF00D4FF,
            techniques = listOf("Three-Point Insert Edit", "Overwrite Assembly", "J-Cut Audio Lead", "L-Cut Dialogue Tail", "Extract & Lift Gap", "Match Frame Recall", "Subclip Range Marker", "Beat-Synced Assembly", "Sequence Nesting", "Master Cut Ripple"),
            operations = CatalogBuilder.timelineOps
        ),
        DeptBlueprint(
            id = 2, name = "Advanced Multi-Track Timeline", workspace = WorkspaceTab.EDIT,
            summary = "Unlimited video, actor, VFX, 3D, title, and audio bus lanes with solo/mute/lock.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.TIMELINE_OP,
            accentColorHex = 0xFF00D4FF,
            techniques = listOf("V1 Master Plate Lane", "A1 Actor Compositing Bus", "FX Magic Simulation Lane", "3D Camera & Light Track", "Title & Typography Lane", "Track Height Zoom", "Magnetic Lane Snapping", "Track Solo & Mute Matrix", "Compound Clip Grouping", "Color-Coded Track Tags"),
            operations = CatalogBuilder.timelineOps
        ),
        DeptBlueprint(
            id = 3, name = "Clip Cutting and Trimming", workspace = WorkspaceTab.EDIT,
            summary = "Frame-accurate razor splitting, rolling edits, ripple trims, and micro-nudge.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.TIMELINE_OP,
            accentColorHex = 0xFF00D4FF,
            techniques = listOf("Playhead Razor Split", "Ripple Trim Head", "Ripple Trim Tail", "Rolling Edit Junction", "Dual-Side Slip Trim", "Slide Between Cuts", "Single-Frame Nudge", "Silence Gap Auto-Trim", "Through-Edit Join", "Freeze Frame Hold"),
            operations = CatalogBuilder.timelineOps
        ),
        DeptBlueprint(
            id = 4, name = "Multi-Camera Editing", workspace = WorkspaceTab.EDIT,
            summary = "Synchronize multiple camera angles and switch live cuts across angles.",
            engineTier = EngineTier.EXTERNAL_ASSET_PACK, actionType = ToolActionType.TIMELINE_OP,
            accentColorHex = 0xFF00D4FF,
            techniques = listOf("Angle A Wide Master", "Angle B Close-Up Hero", "Angle C Over-Shoulder", "Angle D Action Crane", "Audio Waveform Sync", "Timecode Sync Bank", "Quad-View Angle Switch", "Live Cut Recording", "Angle Color Match", "Angle Audio Follow"),
            operations = CatalogBuilder.timelineOps
        ),
        DeptBlueprint(
            id = 5, name = "Scene Arrangement", workspace = WorkspaceTab.EDIT,
            summary = "Arrange acts, reels, scene transitions, and narrative pacing markers.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.TIMELINE_OP,
            accentColorHex = 0xFFF5B82E,
            techniques = listOf("Act I Hook Block", "Act II Rising Action", "Climax Battle Sequence", "Epilogue Resolution", "Flashback Scene Insert", "Montage Beat Grid", "Scene Gap Closure", "Reel Break Marker", "Pacing Rhythm Check", "Director Cut Variant"),
            operations = CatalogBuilder.timelineOps
        ),
        DeptBlueprint(
            id = 6, name = "Earth Magical Powers", workspace = WorkspaceTab.MAGIC,
            summary = "Tectonic pillar eruptions, seismic waves, boulder levitation, and crystal spires.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.MAGIC_PARTICLE,
            targetMagicKind = MagicEffectKind.EARTH_BLAST, accentColorHex = 0xFFD97706,
            techniques = listOf("Tectonic Pillar Eruption", "Seismic Shockwave Pulse", "Boulder Telekinesis", "Sandstorm Vortex", "Magma Fissure Seam", "Crystal Spire Growth", "Mudslide Avalanche", "Dust Shock Ring", "Bedrock Shield Wall", "Canyon Fracture Split"),
            operations = CatalogBuilder.magicPhysicsOps
        ),
        DeptBlueprint(
            id = 7, name = "Ground Cracking and Earthquakes", workspace = WorkspaceTab.MAGIC,
            summary = "Procedural branching fault cracks, screen-space quake impulse, and rubble.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.MAGIC_PARTICLE,
            targetMagicKind = MagicEffectKind.GROUND_CRACK, accentColorHex = 0xFFB45309,
            techniques = listOf("Branching Fault Line", "Radial Crater Fracture", "Magma Under-Glow Crack", "Camera Quake Jolt", "Asphalt Slab Heave", "Marble Floor Shatter", "Aftershock Tremor", "Dust Vent Plume", "Sinkhole Rim Collapse", "Seismic Ripple Grid"),
            operations = CatalogBuilder.magicPhysicsOps
        ),
        DeptBlueprint(
            id = 8, name = "Earth Explosions and Rock Blasts", workspace = WorkspaceTab.MAGIC,
            summary = "Ballistic boulder barrages, pulverized stone shrapnel, and impact clouds.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.MAGIC_PARTICLE,
            targetMagicKind = MagicEffectKind.ROCK_BARRAGE, accentColorHex = 0xFFEA580C,
            techniques = listOf("Flying Boulder Barrage", "Granite Shrapnel Cone", "Meteorite Ground Impact", "Quarry Blast Plume", "Tumbling Stone Debris", "Shockwave Dust Wall", "Shattering Monolith", "Kinetic Rock Cannon", "Crater Rim Ejecta", "Heavy Rubble Fallout"),
            operations = CatalogBuilder.magicPhysicsOps
        ),
        DeptBlueprint(
            id = 9, name = "Fire Magical Powers", workspace = WorkspaceTab.MAGIC,
            summary = "Conjured hand flames, inferno whips, phoenix wings, and ember trails.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.MAGIC_PARTICLE,
            targetMagicKind = MagicEffectKind.FIREBALL, accentColorHex = 0xFFFF5722,
            techniques = listOf("Palm Flame Conjure", "Inferno Spiral Whip", "Phoenix Wing Blaze", "Solar Corona Aura", "Dragon Breath Cone", "Blazing Sword Trail", "Ember Ash Updraft", "Pyre Ignition Ring", "Heat Shimmer Haze", "Blue Plasma Flame"),
            operations = CatalogBuilder.magicPhysicsOps
        ),
        DeptBlueprint(
            id = 10, name = "Fireballs and Fire Explosions", workspace = WorkspaceTab.MAGIC,
            summary = "Keyframed projectile fireballs, mushroom fire plumes, and shockwave rings.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.MAGIC_PARTICLE,
            targetMagicKind = MagicEffectKind.FIREBALL, accentColorHex = 0xFFFF3D00,
            techniques = listOf("Launched Fireball Core", "Detonation Flame Dome", "Rolling Napalm Billow", "Pyroclastic Ash Ring", "Scorched Ground Decal", "Incendiary Spark Shower", "Thermal Flash Bloom", "Soot Smoke Column", "Fuel Air Blast Wave", "Hellfire Meteor Strike"),
            operations = CatalogBuilder.magicPhysicsOps
        ),
        DeptBlueprint(
            id = 11, name = "Water Magical Powers", workspace = WorkspaceTab.MAGIC,
            summary = "Hydro blasts, tidal arcs, floating water spheres, and mist spray.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.MAGIC_PARTICLE,
            targetMagicKind = MagicEffectKind.WATER_SURGE, accentColorHex = 0xFF00B4D8,
            techniques = listOf("Hydro Pressure Cannon", "Tidal Wave Crescent", "Levitating Water Orb", "Aqua Whip Ribbon", "Whirlpool Maelstrom", "Pressurized Mist Spray", "Waterfall Curtain", "Bubble Shield Dome", "Oceanic Surge Crest", "Splash Droplet Burst"),
            operations = CatalogBuilder.magicPhysicsOps
        ),
        DeptBlueprint(
            id = 12, name = "Ice and Freezing Powers", workspace = WorkspaceTab.MAGIC,
            summary = "Crystalline frost shards, freezing mist, glacial spikes, and surface rime.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.MAGIC_PARTICLE,
            targetMagicKind = MagicEffectKind.ICE_SHARDS, accentColorHex = 0xFF72EFDD,
            techniques = listOf("Cryo Shard Volley", "Glacial Spike Eruption", "Subzero Frost Beam", "Frozen Floor Spread", "Icicle Ceiling Drop", "Snowflake Mana Halo", "Shattering Ice Prism", "Liquid Nitrogen Fog", "Permafrost Armor Coat", "Blizzard Hail Gust"),
            operations = CatalogBuilder.magicPhysicsOps
        ),
        DeptBlueprint(
            id = 13, name = "Lightning and Thunder Powers", workspace = WorkspaceTab.MAGIC,
            summary = "Recursive fractal lightning bolts, electric arcs, storm sky flashes, and static.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.MAGIC_PARTICLE,
            targetMagicKind = MagicEffectKind.LIGHTNING_BOLT, accentColorHex = 0xFF00D4FF,
            techniques = listOf("Cloud-to-Ground Bolt", "Chain Arc Lightning", "Hand Tesla Coil", "Electric Eye Surge", "Thunderclap Flash", "Plasma Static Web", "Ball Lightning Orb", "Ionized Air Corona", "Ground Burn Scorch", "Supercharged Aura"),
            operations = CatalogBuilder.magicPhysicsOps
        ),
        DeptBlueprint(
            id = 14, name = "Wind and Tornado Powers", workspace = WorkspaceTab.MAGIC,
            summary = "Spinning tornado funnels, gale gusts, swirling leaves, and dust devils.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.MAGIC_PARTICLE,
            targetMagicKind = MagicEffectKind.WIND_TORNADO, accentColorHex = 0xFF90E0EF,
            techniques = listOf("Twister Funnel Core", "Cyclone Debris Ring", "Gale Force Push Arc", "Whirling Leaf Stream", "Dust Devil Vortex", "Sonic Air Blade", "Cloud Wall Funnel", "Pressure Vacuum Pull", "Wind Tunnel Streak", "Updraft Levitation"),
            operations = CatalogBuilder.magicPhysicsOps
        ),
        DeptBlueprint(
            id = 15, name = "Air Manipulation", workspace = WorkspaceTab.MAGIC,
            summary = "Invisible air distortion ripples, shock rings, oxygen domes, and wind trails.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.MAGIC_PARTICLE,
            targetMagicKind = MagicEffectKind.SHOCKWAVE_RING, accentColorHex = 0xFFCAF0F8,
            techniques = listOf("Sonic Boom Cone", "Refractive Air Pulse", "Aero Cushion Wave", "Vacuum Implosion", "Feather Float Current", "Pressurized Palm Thrust", "Mist Slipstream", "Thermal Updraft Haze", "Whisper Wind Ribbon", "Barometric Shock Pulse"),
            operations = CatalogBuilder.magicPhysicsOps
        ),
        DeptBlueprint(
            id = 16, name = "Energy Blasts", workspace = WorkspaceTab.MAGIC,
            summary = "Plasma spheres, kinetic energy waves, cosmic bursts, and charged impact flares.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.MAGIC_PARTICLE,
            targetMagicKind = MagicEffectKind.ENERGY_BEAM, accentColorHex = 0xFFC77DFF,
            techniques = listOf("Plasma Cannon Orb", "Cosmic Nova Burst", "Kinetic Pulse Wave", "Dual-Hand Kame Surge", "Antimatter Core Flash", "Photon Shock Ring", "Overdrive Charge Aura", "Dark Matter Implosion", "Solar Flare Discharge", "Hyper Beam Impact"),
            operations = CatalogBuilder.magicPhysicsOps
        ),
        DeptBlueprint(
            id = 17, name = "Magical Shields", workspace = WorkspaceTab.MAGIC,
            summary = "Hexagonal arcane barriers, rotating mandala domes, and deflecting impact ripples.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.MAGIC_PARTICLE,
            targetMagicKind = MagicEffectKind.MAGIC_SHIELD, accentColorHex = 0xFFF5B82E,
            techniques = listOf("Eldritch Mandala Disc", "Hexagonal Force Dome", "Deflection Impact Ripple", "Aegis Golden Barrier", "Rune Ring Wall", "Spherical Bubble Ward", "Energy Absorb Vortex", "Shattered Glass Shield", "Reflective Mirror Guard", "Forearm Gauntlet Shield"),
            operations = CatalogBuilder.magicPhysicsOps
        ),
        DeptBlueprint(
            id = 18, name = "Magical Circles and Runes", workspace = WorkspaceTab.MAGIC,
            summary = "Concentric rotating arcane geometry, glowing runes, and summoning seals.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.MAGIC_PARTICLE,
            targetMagicKind = MagicEffectKind.MAGIC_SHIELD, accentColorHex = 0xFFE0AAFF,
            techniques = listOf("Tri-Ring Summon Seal", "Celestial Astrolabe", "Ancient Rune Halo", "Floor Glyph Array", "OrbitingSigil Satellites", "Alchemy Transmute Circle", "Chrono Clockwork Ring", "Pentagram Containment", "Floating Spell Scroll", "Halo Crown Glyphs"),
            operations = CatalogBuilder.magicPhysicsOps
        ),
        DeptBlueprint(
            id = 19, name = "Teleportation Effects", workspace = WorkspaceTab.MAGIC,
            summary = "Particle disintegration warps, blink flashes, spatial folds, and shadow steps.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.MAGIC_PARTICLE,
            targetMagicKind = MagicEffectKind.TELEPORT_DISSOLVE, accentColorHex = 0xFF9D4EDD,
            techniques = listOf("Quantum Particle Dissolve", "Blink Flash Afterimage", "Spatial Fold Ripple", "Shadow Smoke Vanish", "Starlight Beam-Up", "Glitch Phase Shift", "Ash Scatter Re-form", "Bifrost Pillar Drop", "Mirror Shard Warp", "Lightning Dash Trail"),
            operations = CatalogBuilder.magicPhysicsOps
        ),
        DeptBlueprint(
            id = 20, name = "Flying and Levitation", workspace = WorkspaceTab.MAGIC,
            summary = "Hover bob physics, jetstream contrails, ground dust lift, and cape/aura glow.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.MAGIC_PARTICLE,
            targetMagicKind = MagicEffectKind.LEVITATION_AURA, accentColorHex = 0xFF00D4FF,
            techniques = listOf("Zero-G Hover Float", "Supersonic Flight Trail", "Ground Pebble Lift", "Boot Thruster Plume", "Arcane Aura Halo", "Sonic Cloud Ring", "Altitude Parallax Pan", "Cape Wind Flutter", "Hero Landing Slam", "Orbital Ascent Streak"),
            operations = CatalogBuilder.magicPhysicsOps
        ),
        DeptBlueprint(
            id = 21, name = "Invisibility Effects", workspace = WorkspaceTab.MAGIC,
            summary = "Predator-style refractive cloaking, shimmer outlines, and progressive fade.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.MAGIC_PARTICLE,
            targetMagicKind = MagicEffectKind.INVISIBILITY_CLOAK, accentColorHex = 0xFF64DFDF,
            techniques = listOf("Refractive Cloak Wave", "Edge Shimmer Outline", "Scanline Wipe Vanish", "Heat-Haze Silhouette", "Active Camo Grid", "Ghostly Alpha Fade", "Impact Ripple Reveal", "Optical Bend Halo", "Shadow Blend Cloak", "De-cloak Flicker"),
            operations = CatalogBuilder.magicPhysicsOps
        ),
        DeptBlueprint(
            id = 22, name = "Superhero Transformations", workspace = WorkspaceTab.MAGIC,
            summary = "Nanotech armor sweeps, lightning suit-up flashes, and cosmic power-ups.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.MAGIC_PARTICLE,
            targetMagicKind = MagicEffectKind.SUPERHERO_TRANSFORM, accentColorHex = 0xFFF5B82E,
            techniques = listOf("Nanotech Hex Suit Sweep", "Lightning Suit-Up Burst", "Phoenix Rebirth Flare", "Symbiote Tendril Wrap", "Power-Up Ground Crater", "Glowing Eye Ignition", "Hair & Aura Surge", "Armor Plate Lock Flash", "Starlight Costume Morph", "Cosmic Crown Ascend"),
            operations = CatalogBuilder.magicPhysicsOps
        ),
        DeptBlueprint(
            id = 23, name = "Magical Weapons", workspace = WorkspaceTab.MAGIC,
            summary = "Energy blades, glowing hammer lightning, arcane whips, and conjured bows.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.MAGIC_PARTICLE,
            targetMagicKind = MagicEffectKind.ENERGY_BEAM, accentColorHex = 0xFF00D4FF,
            techniques = listOf("Plasma Saber Blade", "Enchanted Hammer Arc", "Golden Eldritch Whip", "Arcane Energy Bow", "Flaming Broadsword", "Crystal Spear Thrust", "Throwing Chakra Disc", "Shadow Scythe Sweep", "Runic Staff Orb", "Dual Energy Daggers"),
            operations = CatalogBuilder.magicPhysicsOps
        ),
        DeptBlueprint(
            id = 24, name = "Magic Beams and Rays", workspace = WorkspaceTab.MAGIC,
            summary = "Continuous laser rays, beam clashes, heat vision, and orbital energy strikes.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.MAGIC_PARTICLE,
            targetMagicKind = MagicEffectKind.ENERGY_BEAM, accentColorHex = 0xFFFF006E,
            techniques = listOf("Heat Vision Eye Rays", "Beam Clash Midpoint", "Orbital Sky Strike", "Arcane Palm Ray", "Prismatic Rainbow Beam", "Disintegration Laser", "Tractor Pull Beam", "Pulse Phalanx Ray", "Healing Light Stream", "Sniper Tracer Bolt"),
            operations = CatalogBuilder.magicPhysicsOps
        ),
        DeptBlueprint(
            id = 25, name = "Explosions and Shockwaves", workspace = WorkspaceTab.MAGIC,
            summary = "Cinematic shockwave pressure rings, concussive blasts, and camera shake.",
            engineTier = EngineTier.LIVE_COMPOSITOR, actionType = ToolActionType.MAGIC_PARTICLE,
            targetMagicKind = MagicEffectKind.SHOCKWAVE_RING, accentColorHex = 0xFFFF9E00,
            techniques = listOf("Concussive Air Dome", "Supersonic Shock Ring", "Energy Core Detonation", "Ground Dust Radial", "Debris Blast Cone", "Flashframe Exposure", "Double-Wave Echo", "Underwater Blast Bubble", "Vehicle Burst Core", "EMP Blue Shockwave"),
            operations = CatalogBuilder.magicPhysicsOps
        )
    )
}
