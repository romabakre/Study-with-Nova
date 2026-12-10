package com.example.data

import androidx.compose.ui.graphics.Color

enum class AvatarCategory(val label: String) {
    SKIN("Skin"),
    HAIR("Headgear"),
    OUTFIT("Outfit"),
    ACCESSORY("Accessory"),
    ACCENT("Accent")
}

data class AvatarOption(
    val id: String,
    val label: String,
    val category: AvatarCategory,
    val previewColor: Color,
    val secondaryColor: Color = previewColor,
    val price: Long = 0L,
    val description: String = ""
)

object AvatarCatalog {
    val defaultOwnedIds = listOf(
        "peach", "honey", "cocoa",
        "classic_cap", "block_hair",
        "varsity_hoodie", "cozy_cardigan",
        "none", "book_satchel",
        "periwinkle", "mint", "strawberry"
    )

    val skins = listOf(
        AvatarOption("peach", "Pastel Peach", AvatarCategory.SKIN, Color(0xFFFFD8BE), price = 0L, description = "Warm marshmallow peach"),
        AvatarOption("honey", "Toasted Honey", AvatarCategory.SKIN, Color(0xFFE7B68A), price = 0L, description = "Golden sunlit tone"),
        AvatarOption("cocoa", "Velvet Cocoa", AvatarCategory.SKIN, Color(0xFF9F6D52), price = 0L, description = "Rich warm cocoa"),
        AvatarOption("mint_bot", "Mint Bot", AvatarCategory.SKIN, Color(0xFF9EF0D6), price = 60L, description = "Friendly mint android shell"),
        AvatarOption("lavender_cloud", "Cloud Sprite", AvatarCategory.SKIN, Color(0xFFD8CCFF), price = 80L, description = "Dreamy pastel cloud voxel"),
        AvatarOption("sky_slime", "Sky Cube", AvatarCategory.SKIN, Color(0xFFA2DCFF), price = 100L, description = "Translucent sky blue block")
    )

    val hairs = listOf(
        AvatarOption("classic_cap", "Pastel Cap", AvatarCategory.HAIR, Color(0xFF6B7BFF), price = 0L, description = "Campus snapback cap"),
        AvatarOption("block_hair", "Voxel Fringe", AvatarCategory.HAIR, Color(0xFF6A4C42), price = 0L, description = "Classic blocky bangs"),
        AvatarOption("grad_cap", "Scholar Cap", AvatarCategory.HAIR, Color(0xFF28C397), Color(0xFFFFCA45), price = 75L, description = "Mint mortarboard with gold tassel"),
        AvatarOption("bunny_ears", "Bunny Hood", AvatarCategory.HAIR, Color(0xFFFFB5C8), Color(0xFFFFF5F8), price = 90L, description = "Fluffy pastel bunny ears"),
        AvatarOption("wizard_hat", "Star Wizard", AvatarCategory.HAIR, Color(0xFF8C67FF), Color(0xFFFFCA45), price = 120L, description = "Pointed wizard hat with gold band"),
        AvatarOption("crown", "Block Crown", AvatarCategory.HAIR, Color(0xFFFFCA45), Color(0xFFFF6B8E), price = 180L, description = "Royal voxel scholar crown")
    )

    val outfits = listOf(
        AvatarOption("varsity_hoodie", "Varsity Hoodie", AvatarCategory.OUTFIT, Color(0xFF6B7BFF), Color(0xFFFFFFFF), price = 0L, description = "Cozy academy hoodie"),
        AvatarOption("cozy_cardigan", "Mint Cardigan", AvatarCategory.OUTFIT, Color(0xFF4CD3AC), Color(0xFFFFF8E8), price = 0L, description = "Knitted campus sweater"),
        AvatarOption("explorer_vest", "Quest Vest", AvatarCategory.OUTFIT, Color(0xFFF5A623), Color(0xFF6B4F3B), price = 80L, description = "Field explorer multi-pocket vest"),
        AvatarOption("space_suit", "Astro Suit", AvatarCategory.OUTFIT, Color(0xFFF4F6FF), Color(0xFF5E6BFF), price = 140L, description = "Orbital academy spacesuit"),
        AvatarOption("cyber_tunic", "Neon Tunic", AvatarCategory.OUTFIT, Color(0xFF3E3A68), Color(0xFF3DF5C8), price = 160L, description = "Glowing cyber-block tunic")
    )

    val accessories = listOf(
        AvatarOption("none", "No Gear", AvatarCategory.ACCESSORY, Color(0xFFDAD6EE), price = 0L, description = "Clean minimalist look"),
        AvatarOption("book_satchel", "Book Satchel", AvatarCategory.ACCESSORY, Color(0xFFA86F4D), Color(0xFFFFCA45), price = 0L, description = "Classic leather book bag"),
        AvatarOption("pixel_glasses", "Pixel Shades", AvatarCategory.ACCESSORY, Color(0xFF28254A), Color(0xFF7BE8C6), price = 70L, description = "Cool 8-bit visor glasses"),
        AvatarOption("star_pack", "Star Jetpack", AvatarCategory.ACCESSORY, Color(0xFFFF7597), Color(0xFFFFCA45), price = 110L, description = "Rocket pack with star boosters"),
        AvatarOption("cube_buddy", "Cube Buddy", AvatarCategory.ACCESSORY, Color(0xFF8C67FF), Color(0xFF3DF5C8), price = 150L, description = "Floating mini voxel pet")
    )

    val accents = listOf(
        AvatarOption("periwinkle", "Periwinkle", AvatarCategory.ACCENT, Color(0xFF6B7BFF), price = 0L, description = "Signature academy blue-violet"),
        AvatarOption("mint", "Mint Meadow", AvatarCategory.ACCENT, Color(0xFF28C397), price = 0L, description = "Fresh spring mint"),
        AvatarOption("strawberry", "Berry Pop", AvatarCategory.ACCENT, Color(0xFFFF6B8E), price = 0L, description = "Playful strawberry pink"),
        AvatarOption("buttercup", "Buttercup", AvatarCategory.ACCENT, Color(0xFFFFBA35), price = 50L, description = "Warm sunny gold"),
        AvatarOption("lilac", "Lilac Spark", AvatarCategory.ACCENT, Color(0xFF9C72FF), price = 50L, description = "Dreamy amethyst pastel")
    )

    val allOptions: List<AvatarOption> = skins + hairs + outfits + accessories + accents
    val shopItems: List<AvatarOption> = allOptions.filter { it.price > 0L }

    val expressions = listOf(
        "happy" to "Happy",
        "excited" to "Excited",
        "focused" to "Focused",
        "cool" to "Cool"
    )

    val learningTracks = listOf(
        "Voxel Engineering",
        "Cosmic Math",
        "Storycraft & Words",
        "Eco Science"
    )

    fun findById(id: String): AvatarOption? = allOptions.firstOrNull { it.id == id }
}
