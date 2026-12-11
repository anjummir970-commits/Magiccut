package com.example.engine

import com.example.R
import com.example.model.BackgroundPreset

object BackgroundLibrary {
    val presets: List<BackgroundPreset> = listOf(
        BackgroundPreset(
            id = "bg_royal_palace",
            name = "Royal Palace Throne Hall",
            category = "Magical Palaces",
            drawableResId = R.drawable.img_bg_royal_palace,
            primaryHex = 0xFF2B1B42,
            secondaryHex = 0xFF0D0916,
            accentHex = 0xFFF5B82E,
            horizonY = 0.66f,
            fogDensity = 0.22f
        ),
        BackgroundPreset(
            id = "bg_magic_forest",
            name = "Bioluminescent Magic Forest",
            category = "Magical Forests",
            drawableResId = R.drawable.img_bg_magic_forest,
            primaryHex = 0xFF102A3A,
            secondaryHex = 0xFF07131D,
            accentHex = 0xFF00D4FF,
            horizonY = 0.62f,
            fogDensity = 0.34f
        ),
        BackgroundPreset(
            id = "bg_superhero_hq",
            name = "Superhero Command HQ",
            category = "Superhero HQs",
            drawableResId = R.drawable.img_bg_superhero_hq,
            primaryHex = 0xFF0A1D36,
            secondaryHex = 0xFF040A14,
            accentHex = 0xFF00D4FF,
            horizonY = 0.64f,
            fogDensity = 0.14f
        ),
        BackgroundPreset(
            id = "bg_ancient_temple",
            name = "Floating Temple & Portal",
            category = "Ancient Temples",
            drawableResId = R.drawable.img_bg_ancient_temple,
            primaryHex = 0xFF2E1D12,
            secondaryHex = 0xFF110A08,
            accentHex = 0xFFF5B82E,
            horizonY = 0.58f,
            fogDensity = 0.28f
        ),
        BackgroundPreset(
            id = "bg_fantasy_kingdom",
            name = "Skyline Fantasy Kingdom",
            category = "Fantasy Kingdoms",
            primaryHex = 0xFF2B1055,
            secondaryHex = 0xFF090514,
            accentHex = 0xFFE0AAFF,
            horizonY = 0.60f,
            fogDensity = 0.30f
        ),
        BackgroundPreset(
            id = "bg_underground_kingdom",
            name = "Underground Crystal Kingdom",
            category = "Underground Kingdoms",
            primaryHex = 0xFF111C3D,
            secondaryHex = 0xFF050814,
            accentHex = 0xFF7B2CBF,
            horizonY = 0.68f,
            fogDensity = 0.38f
        ),
        BackgroundPreset(
            id = "bg_villain_hq",
            name = "Obsidian Villain Citadel",
            category = "Villain Headquarters",
            primaryHex = 0xFF2D0A18,
            secondaryHex = 0xFF080306,
            accentHex = 0xFFFF2A5F,
            horizonY = 0.64f,
            fogDensity = 0.25f
        ),
        BackgroundPreset(
            id = "bg_fantasy_cave",
            name = "Amethyst Mana Cavern",
            category = "Magical Caves",
            primaryHex = 0xFF1B1238,
            secondaryHex = 0xFF06040D,
            accentHex = 0xFF9D4EDD,
            horizonY = 0.70f,
            fogDensity = 0.32f
        ),
        BackgroundPreset(
            id = "bg_mountain_castle",
            name = "Snowy Mountain Castle",
            category = "Mountain Castles",
            primaryHex = 0xFF16273B,
            secondaryHex = 0xFF08101A,
            accentHex = 0xFF72EFDD,
            horizonY = 0.56f,
            fogDensity = 0.36f
        ),
        BackgroundPreset(
            id = "bg_magic_lab",
            name = "Arcane Alchemy Laboratory",
            category = "Magical Laboratories",
            primaryHex = 0xFF192438,
            secondaryHex = 0xFF070B14,
            accentHex = 0xFF22D39A,
            horizonY = 0.65f,
            fogDensity = 0.20f
        ),
        BackgroundPreset(
            id = "bg_flying_castle",
            name = "Cloudspire Flying Castle",
            category = "Flying Castles",
            primaryHex = 0xFF1E2D52,
            secondaryHex = 0xFF0B1124,
            accentHex = 0xFFF5B82E,
            horizonY = 0.54f,
            fogDensity = 0.42f
        ),
        BackgroundPreset(
            id = "bg_battlefield",
            name = "Volcanic Fantasy Battlefield",
            category = "Fantasy Battlefields",
            primaryHex = 0xFF3B150E,
            secondaryHex = 0xFF0D0504,
            accentHex = 0xFFFF6D00,
            horizonY = 0.63f,
            fogDensity = 0.35f
        ),
        BackgroundPreset(
            id = "bg_magical_city",
            name = "Twilight Arcane Metropolis",
            category = "Magical Cities",
            primaryHex = 0xFF12183A,
            secondaryHex = 0xFF050712,
            accentHex = 0xFF00D4FF,
            horizonY = 0.66f,
            fogDensity = 0.18f
        ),
        BackgroundPreset(
            id = "bg_desert",
            name = "Amber Storm Dunes",
            category = "Deserts",
            primaryHex = 0xFF42230E,
            secondaryHex = 0xFF120905,
            accentHex = 0xFFFFB703,
            horizonY = 0.61f,
            fogDensity = 0.27f
        ),
        BackgroundPreset(
            id = "bg_waterfall",
            name = "Emerald Mystic Waterfalls",
            category = "Waterfalls",
            primaryHex = 0xFF0E2F36,
            secondaryHex = 0xFF051114,
            accentHex = 0xFF38BDF8,
            horizonY = 0.60f,
            fogDensity = 0.38f
        ),
        BackgroundPreset(
            id = "bg_cinematic_sky",
            name = "Aurora Storm Nebula Sky",
            category = "Cinematic Skies",
            primaryHex = 0xFF14183E,
            secondaryHex = 0xFF04050E,
            accentHex = 0xFF9D4EDD,
            horizonY = 0.72f,
            fogDensity = 0.22f
        )
    )

    fun findById(id: String): BackgroundPreset {
        return presets.firstOrNull { it.id == id } ?: presets.first()
    }
}
