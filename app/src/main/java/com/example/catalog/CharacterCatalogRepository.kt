package com.example.catalog

enum class CharacterCategory(val label: String) {
    ACTION_HERO("Action Hero"),
    SCI_FI("Sci-Fi"),
    FANTASY("Fantasy"),
    ROYAL("Royal"),
    STUNT("Stunt"),
    HISTORICAL("Historical"),
    EVERYDAY("Everyday"),
    CROWD("Crowd")
}

data class CharacterPreset(
    val id: String,
    val name: String,
    val category: CharacterCategory,
    val heightMultiplier: Float,
    val widthMultiplier: Float,
    val clothingStyle: String,
    val bodyType: String,
    val clothingColorHex: Long,
    val rimLightHex: Long,
    val greenScreenReady: Boolean = true
)

object CharacterCatalogRepository {

    private val rolePrefixes = listOf(
        "Apex", "Nova", "Chronos", "Vanguard", "Shadow", "Solar", "Iron", "Cyber",
        "Arcane", "Sovereign", "Pulse", "Phantom", "Titan", "Aero", "Valkyrie"
    )
    private val rolesByCategory = mapOf(
        CharacterCategory.ACTION_HERO to listOf("Striker", "Agent", "Ranger", "Commander", "Defender", "Runner", "Sentinel", "Mercenary", "Brawler", "Hunter"),
        CharacterCategory.SCI_FI to listOf("Pilot", "Cyborg", "Android", "Navigator", "Exo-Trooper", "Star-Scout", "Holo-Tech", "Mech-Lead", "Laser-Guard", "Orbital"),
        CharacterCategory.FANTASY to listOf("Sorcerer", "Paladin", "Druid", "Enchanter", "Blade-Mage", "Elementalist", "Seer", "Warden", "Alchemist", "Runemaster"),
        CharacterCategory.ROYAL to listOf("Emperor", "Monarch", "Champion", "Regent", "Knight", "Viceroy", "Diplomat", "Crown-Guard", "General", "Herald"),
        CharacterCategory.STUNT to listOf("Parkour", "Wire-Lead", "Vault-Pro", "Chase-Lead", "Leap-Double", "Combat-Pro", "Flip-Lead", "Roof-Runner", "Drift-Lead", "Impact-Pro"),
        CharacterCategory.HISTORICAL to listOf("Centurion", "Samurai", "Gladiator", "Spartan", "Viking", "Musketeer", "Scribe", "Explorer", "Marshal", "Navigator"),
        CharacterCategory.EVERYDAY to listOf("Director", "Journalist", "Athlete", "Teacher", "Musician", "Chef", "Doctor", "Founder", "Traveler", "Student"),
        CharacterCategory.CROWD to listOf("Bystander", "Pedestrian", "Spectator", "Commuter", "Guard", "Dancer", "Reporter", "Shopper", "Fan", "Crew")
    )
    private val outfits = listOf(
        "Tactical Armor", "Neon Jacket", "Royal Cloak", "Stealth Suit",
        "Battle Tunic", "Urban Streetwear", "Cyber Vest", "Cinema Trench"
    )
    private val bodyTypes = listOf("Athletic", "Tall Heroic", "Agile", "Broad", "Balanced")
    private val outfitColors = listOf(
        0xFF1E293BL, 0xFF4C1D95L, 0xFF0F766EL, 0xFF991B1BL,
        0xFF92400EL, 0xFF1D4ED8L, 0xFF334155L, 0xFF6D28D9L
    )
    private val rimColors = listOf(
        0xFF00D4FFL, 0xFFF5B82EL, 0xFF9D4EDDL, 0xFF22D39AL, 0xFFFF5722L
    )

    // 8 categories * 15 prefixes * 10 roles = 1,200 unique character presets
    val allCharacters: List<CharacterPreset> by lazy {
        val list = ArrayList<CharacterPreset>(1200)
        var seq = 1
        CharacterCategory.entries.forEachIndexed { cIdx, cat ->
            val roles = rolesByCategory.getValue(cat)
            rolePrefixes.forEachIndexed { pIdx, prefix ->
                roles.forEachIndexed { rIdx, role ->
                    val id = "CHAR_%04d".format(seq)
                    val height = (0.84f + ((seq * 7 + pIdx) % 15) * 0.045f).coerceIn(0.75f, 1.55f)
                    val width = (0.86f + ((seq + rIdx) % 9) * 0.055f).coerceIn(0.80f, 1.35f)
                    val outfit = outfits[(seq + cIdx) % outfits.size]
                    val body = bodyTypes[(seq + pIdx) % bodyTypes.size]
                    val clothHex = outfitColors[(seq + rIdx) % outfitColors.size]
                    val rimHex = rimColors[(seq + cIdx) % rimColors.size]
                    list.add(
                        CharacterPreset(
                            id = id,
                            name = "$prefix $role #${seq}",
                            category = cat,
                            heightMultiplier = height,
                            widthMultiplier = width,
                            clothingStyle = outfit,
                            bodyType = body,
                            clothingColorHex = clothHex,
                            rimLightHex = rimHex,
                            greenScreenReady = true
                        )
                    )
                    seq++
                }
            }
        }
        list
    }

    val totalCharacters: Int get() = allCharacters.size

    fun searchCharacters(
        query: String,
        category: CharacterCategory? = null,
        limit: Int = 80
    ): List<CharacterPreset> {
        val q = query.trim().lowercase()
        return allCharacters.asSequence()
            .filter { category == null || it.category == category }
            .filter {
                q.isEmpty() ||
                    it.name.lowercase().contains(q) ||
                    it.clothingStyle.lowercase().contains(q) ||
                    it.category.label.lowercase().contains(q) ||
                    it.id.lowercase().contains(q)
            }
            .take(limit)
            .toList()
    }
}
