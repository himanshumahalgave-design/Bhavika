package com.example.model

import androidx.compose.ui.graphics.Color

data class GameCharacter(
    val id: String,
    val name: String,
    val description: String,
    val costCoins: Int,
    val costGems: Int,
    val accentColor: Color,
    val perkName: String,
    val perkDescription: String
) {
    companion object {
        val ALL = listOf(
            GameCharacter(
                id = "apex",
                name = "Apex",
                description = "The cybernetic speed demon. Agile, high-tech, and balanced.",
                costCoins = 0,
                costGems = 0,
                accentColor = Color(0xFF00FFCC), // Neon Turquoise
                perkName = "Nanoshield Alpha",
                perkDescription = "Starts every run with an active personal nanoshield."
            ),
            GameCharacter(
                id = "neon",
                name = "Neon",
                description = "Vibrant hyper-parkour runner from the electric underground.",
                costCoins = 3000,
                costGems = 30,
                accentColor = Color(0xFFFF007F), // Neon Pink
                perkName = "Gem Attractor",
                perkDescription = "Gems collected are automatically doubled!"
            ),
            GameCharacter(
                id = "chrono",
                name = "Chrono",
                description = "Quantum engineer manipulating temporal timeline streams.",
                costCoins = 6000,
                costGems = 60,
                accentColor = Color(0xFF3300FF), // Deep Blue
                perkName = "Temporal Overdrive",
                perkDescription = "Magnet and Speed Boost power-ups last +50% longer."
            ),
            GameCharacter(
                id = "titan",
                name = "Titan",
                description = "Vanguard sentinel clad in heavy impact-absorbing plating.",
                costCoins = 10000,
                costGems = 100,
                accentColor = Color(0xFFFFCC00), // Safety Orange / Gold
                perkName = "Impact Buffer",
                perkDescription = "Shield absorbs up to two impacts before dissipating."
            )
        )

        fun getById(id: String): GameCharacter {
            return ALL.find { it.id == id } ?: ALL[0]
        }
    }
}

enum class Lane(val value: Int) {
    LEFT(0),
    CENTER(1),
    RIGHT(2);

    fun left(): Lane = when (this) {
        LEFT -> LEFT
        CENTER -> LEFT
        RIGHT -> CENTER
    }

    fun right(): Lane = when (this) {
        LEFT -> CENTER
        CENTER -> RIGHT
        RIGHT -> RIGHT
    }
}

enum class ObstacleType {
    ROCK,          // Jump over
    TREE_BRANCH,   // Slide under
    BROKEN_BRIDGE, // Jump over
    FIRE_BARRIER   // Double lane obstacle or high damage, jump/dodge
}

data class Obstacle(
    val id: Long,
    val type: ObstacleType,
    val lane: Lane,
    var z: Float, // Distance from player (starts around 100f, hits player at 0f)
    val width: Float = 1.0f,
    val height: Float = 1.2f
)

enum class CollectibleType {
    COIN,
    GEM,
    MAGNET,
    SHIELD,
    DOUBLE_COINS,
    SPEED_BOOST
}

data class Collectible(
    val id: Long,
    val type: CollectibleType,
    val lane: Lane,
    var z: Float, // Distance from player (starts around 100f, hits player at 0f)
    var isAttracted: Boolean = false // True if being sucked by magnet
)
