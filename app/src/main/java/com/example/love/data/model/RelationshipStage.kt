package com.example.love.data.model

enum class RelationshipStage(
    val title: String,
    val emoji: String,
    val constellationName: String,
    val constellationSymbol: String,
    val colorHex: String
) {
    SPARK(
        title = "Вспышка",
        emoji = "🔥",
        constellationName = "Близнецы",
        constellationSymbol = "♊",
        colorHex = "#FF6B9D"
    ),
    LANDING(
        title = "Приземление",
        emoji = "🌤",
        constellationName = "Лира",
        constellationSymbol = "🎵",
        colorHex = "#A78BFA"
    ),
    TURBULENCE(
        title = "Турбулентность",
        emoji = "⚡",
        constellationName = "Феникс",
        constellationSymbol = "🦅",
        colorHex = "#EF4444"
    ),
    FOUNDATION(
        title = "Фундамент",
        emoji = "🏗",
        constellationName = "Орион",
        constellationSymbol = "⚔️",
        colorHex = "#3B82F6"
    ),
    HARMONY(
        title = "Гармония",
        emoji = "🌿",
        constellationName = "Лебедь",
        constellationSymbol = "🦢",
        colorHex = "#14B8A6"
    )
}

