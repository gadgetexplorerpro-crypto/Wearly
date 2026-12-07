package com.example.data.model

import androidx.compose.ui.graphics.Color

data class WardrobeColorOption(
    val name: String,
    val hex: String,
    val color: Color,
    val isNeutral: Boolean,
    val complementaryColors: List<String>
)

object WardrobeCatalog {

    val categoryToSubcategories: Map<String, List<String>> = linkedMapOf(
        "Tops" to listOf(
            "T-shirts",
            "Shirts",
            "Polo shirts",
            "Blouses",
            "Sweaters",
            "Hoodies",
            "Sweatshirts",
            "Tank tops"
        ),
        "Bottoms" to listOf(
            "Jeans",
            "Trousers",
            "Shorts",
            "Skirts",
            "Leggings",
            "Formal pants"
        ),
        "Outerwear" to listOf(
            "Jackets",
            "Coats",
            "Blazers",
            "Cardigans",
            "Raincoats"
        ),
        "Dresses and outfits" to listOf(
            "Dresses",
            "Jumpsuits",
            "Traditional clothing",
            "Formal wear"
        ),
        "Footwear" to listOf(
            "Sneakers",
            "Boots",
            "Sandals",
            "Formal shoes",
            "Flats",
            "Heels"
        ),
        "Accessories" to listOf(
            "Watches",
            "Bags",
            "Belts",
            "Sunglasses",
            "Hats",
            "Scarves",
            "Jewelry"
        ),
        "Other" to listOf(
            "Sportswear",
            "Sleepwear",
            "Underwear",
            "Swimwear",
            "Seasonal clothing"
        )
    )

    val allCategories: List<String> = categoryToSubcategories.keys.toList()

    val seasons: List<String> = listOf(
        "All Seasons",
        "Spring",
        "Summer",
        "Autumn",
        "Winter"
    )

    val occasions: List<String> = listOf(
        "Casual",
        "Formal",
        "Work",
        "Party",
        "Sports",
        "Weekend",
        "Travel",
        "Special Occasion"
    )

    val patterns: List<String> = listOf(
        "Solid",
        "Striped",
        "Plaid / Checkered",
        "Floral",
        "Polka Dot",
        "Houndstooth",
        "Geometric",
        "Textured / Knit",
        "Graphic",
        "Animal Print"
    )

    val materials: List<String> = listOf(
        "Cotton",
        "Linen",
        "Silk",
        "Wool",
        "Cashmere",
        "Denim",
        "Leather",
        "Suede",
        "Satin",
        "Velvet",
        "Polyester / Blend",
        "Technical / Active"
    )

    val conditions: List<String> = listOf(
        "New with Tags",
        "Like New",
        "Excellent",
        "Good",
        "Gently Worn",
        "Vintage"
    )

    val slotRoles: List<String> = listOf(
        "Top",
        "Bottom",
        "Outerwear",
        "Shoes",
        "Accessories",
        "Bag",
        "Additional"
    )

    val tripTypes: List<String> = listOf(
        "City Break",
        "Business Trip",
        "Beach & Resort",
        "Weekend Getaway",
        "Formal Event",
        "Mountain & Cold",
        "Wellness & Active"
    )

    val weatherOptions: List<String> = listOf(
        "Warm & Sunny",
        "Mild & Breezy",
        "Cool & Layered",
        "Cold & Crisp",
        "Rainy & Humid"
    )

    val defaultCollections: List<Triple<String, String, String>> = listOf(
        Triple("Summer collection", "Breathable linens, sun-ready pieces & warm-weather looks", "Summer"),
        Triple("Winter collection", "Coats, knitwear, boots & cold-weather layering essentials", "Winter"),
        Triple("Work wardrobe", "Tailored blazers, shirts, trousers & polished office attire", "All Seasons"),
        Triple("Weekend wardrobe", "Relaxed denim, casual tees, sneakers & effortless staples", "All Seasons"),
        Triple("Vacation wardrobe", "Resort wear, travel-ready outfits & destination favorites", "Summer"),
        Triple("Gym wardrobe", "Performance sportswear, active sneakers & training gear", "All Seasons"),
        Triple("Traditional collection", "Cultural attire, heritage silhouettes & festive garments", "All Seasons"),
        Triple("Special occasions", "Evening wear, formal ensembles & celebration statement pieces", "All Seasons")
    )

    val colors: List<WardrobeColorOption> = listOf(
        WardrobeColorOption(
            name = "Black",
            hex = "#1C1917",
            color = Color(0xFF1C1917),
            isNeutral = true,
            complementaryColors = listOf("White", "Ivory", "Beige", "Grey", "Charcoal", "Lavender", "Camel", "Burgundy", "Navy", "Olive")
        ),
        WardrobeColorOption(
            name = "White",
            hex = "#FAF9F6",
            color = Color(0xFFFAF9F6),
            isNeutral = true,
            complementaryColors = listOf("Black", "Navy", "Beige", "Camel", "Denim Blue", "Olive", "Lavender", "Charcoal", "Terracotta")
        ),
        WardrobeColorOption(
            name = "Ivory",
            hex = "#F3EFE6",
            color = Color(0xFFF3EFE6),
            isNeutral = true,
            complementaryColors = listOf("Black", "Camel", "Beige", "Brown", "Olive", "Lavender", "Burgundy", "Charcoal")
        ),
        WardrobeColorOption(
            name = "Beige",
            hex = "#D9CBB8",
            color = Color(0xFFD9CBB8),
            isNeutral = true,
            complementaryColors = listOf("White", "Ivory", "Black", "Brown", "Olive", "Navy", "Terracotta", "Lavender")
        ),
        WardrobeColorOption(
            name = "Camel",
            hex = "#C19A6B",
            color = Color(0xFFC19A6B),
            isNeutral = true,
            complementaryColors = listOf("Black", "White", "Ivory", "Navy", "Denim Blue", "Burgundy", "Brown")
        ),
        WardrobeColorOption(
            name = "Charcoal",
            hex = "#3E3C3A",
            color = Color(0xFF3E3C3A),
            isNeutral = true,
            complementaryColors = listOf("White", "Ivory", "Grey", "Lavender", "Blush Pink", "Navy", "Burgundy")
        ),
        WardrobeColorOption(
            name = "Grey",
            hex = "#9E9B95",
            color = Color(0xFF9E9B95),
            isNeutral = true,
            complementaryColors = listOf("Black", "White", "Charcoal", "Lavender", "Navy", "Blush Pink", "Burgundy")
        ),
        WardrobeColorOption(
            name = "Navy",
            hex = "#1F2A44",
            color = Color(0xFF1F2A44),
            isNeutral = true,
            complementaryColors = listOf("White", "Ivory", "Beige", "Camel", "Grey", "Blush Pink", "Burgundy")
        ),
        WardrobeColorOption(
            name = "Brown",
            hex = "#5C4033",
            color = Color(0xFF5C4033),
            isNeutral = true,
            complementaryColors = listOf("Ivory", "Beige", "Camel", "White", "Olive", "Denim Blue", "Terracotta")
        ),
        WardrobeColorOption(
            name = "Lavender",
            hex = "#9E8FB2",
            color = Color(0xFF9E8FB2),
            isNeutral = false,
            complementaryColors = listOf("Black", "White", "Ivory", "Charcoal", "Grey", "Beige", "Navy")
        ),
        WardrobeColorOption(
            name = "Olive",
            hex = "#5F6B4E",
            color = Color(0xFF5F6B4E),
            isNeutral = false,
            complementaryColors = listOf("White", "Ivory", "Beige", "Black", "Camel", "Brown", "Denim Blue")
        ),
        WardrobeColorOption(
            name = "Denim Blue",
            hex = "#4A6B82",
            color = Color(0xFF4A6B82),
            isNeutral = true,
            complementaryColors = listOf("White", "Ivory", "Black", "Beige", "Camel", "Grey", "Olive", "Burgundy")
        ),
        WardrobeColorOption(
            name = "Burgundy",
            hex = "#6E2634",
            color = Color(0xFF6E2634),
            isNeutral = false,
            complementaryColors = listOf("Black", "Ivory", "Beige", "Camel", "Charcoal", "Grey", "Navy")
        ),
        WardrobeColorOption(
            name = "Blush Pink",
            hex = "#E2BFC4",
            color = Color(0xFFE2BFC4),
            isNeutral = false,
            complementaryColors = listOf("White", "Ivory", "Charcoal", "Grey", "Navy", "Beige")
        ),
        WardrobeColorOption(
            name = "Terracotta",
            hex = "#B85D43",
            color = Color(0xFFB85D43),
            isNeutral = false,
            complementaryColors = listOf("Ivory", "White", "Beige", "Brown", "Denim Blue", "Olive", "Black")
        ),
        WardrobeColorOption(
            name = "Sage Green",
            hex = "#8FA38A",
            color = Color(0xFF8FA38A),
            isNeutral = false,
            complementaryColors = listOf("White", "Ivory", "Beige", "Charcoal", "Brown", "Lavender")
        )
    )

    fun colorOptionForName(name: String): WardrobeColorOption {
        return colors.firstOrNull { it.name.equals(name.trim(), ignoreCase = true) }
            ?: colors.first()
    }

    fun areColorsCompatible(colorA: String, colorB: String): Boolean {
        if (colorA.equals(colorB, ignoreCase = true)) return true
        val optionA = colorOptionForName(colorA)
        val optionB = colorOptionForName(colorB)
        if (optionA.isNeutral || optionB.isNeutral) return true
        return optionA.complementaryColors.any { it.equals(optionB.name, ignoreCase = true) } ||
            optionB.complementaryColors.any { it.equals(optionA.name, ignoreCase = true) }
    }

    fun defaultRoleForCategory(category: String, subcategory: String): String {
        return when (category) {
            "Tops" -> "Top"
            "Bottoms" -> "Bottom"
            "Outerwear" -> "Outerwear"
            "Footwear" -> "Shoes"
            "Dresses and outfits" -> "Top"
            "Accessories" -> if (subcategory.equals("Bags", ignoreCase = true)) "Bag" else "Accessories"
            else -> "Additional"
        }
    }
}
