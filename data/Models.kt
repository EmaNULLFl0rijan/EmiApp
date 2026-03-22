package hr.ferit.emanuelflorijan.emiapp.data

import java.util.UUID

data class TodoItem(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val isDone: Boolean = false
)

data class StuckProblem(
    val title: String,
    val solution: String,
    val details: String
)

enum class Rarity {
    COMMON, RARE, EPIC, LEGENDARY
}

data class DailyChallenge(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val points: Int,
    var isDone: Boolean = false
)

data class EarnedAward(
    val id: String = UUID.randomUUID().toString(),
    val text: String,
    val rarity: Rarity,
    var isClaimed: Boolean = false
)