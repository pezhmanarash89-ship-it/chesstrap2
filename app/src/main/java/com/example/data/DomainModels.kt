package com.example.data

import com.squareup.moshi.JsonClass

enum class AppLanguage(val code: String) {
    EN("en"),
    FA("fa")
}

enum class DifficultyLevel(val labelEn: String, val labelFa: String) {
    BEGINNER("Beginner", "مبتدی"),
    INTERMEDIATE("Intermediate", "متوسط"),
    ADVANCED("Advanced", "پیشرفته");

    companion object {
        fun fromString(raw: String): DifficultyLevel =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: INTERMEDIATE
    }
}

enum class TacticalTheme(val labelEn: String, val labelFa: String) {
    MATING_NET("Mating Net", "تور مات"),
    SMOTHERED_MATE("Smothered Mate", "مات خفه"),
    FORK("Fork / Double Attack", "چنگال / حمله دوگانه"),
    PIN("Pin & Exploitation", "آچمز و بهره‌برداری"),
    SKEWER("Skewer", "سیخ"),
    DISCOVERED_ATTACK("Discovered Attack", "حمله برملا"),
    SACRIFICE("Tactical Sacrifice", "قربانی تاکتیکی"),
    TRAPPED_PIECE("Trapped Piece", "سوار به دام افتاده"),
    DEFLECTION("Deflection & Decoy", "منحرف کردن و تله"),
    BACK_RANK("Back-Rank Weakness", "ضعف عرض آخر"),
    OVERLOADING("Overloading", "اضافه‌بار دفاعی"),
    UNDERPROMOTION("Underpromotion", "ترفیع به سوار سبک");

    companion object {
        fun fromString(raw: String): TacticalTheme =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: SACRIFICE
    }
}

@JsonClass(generateAdapter = true)
data class OpeningVariation(
    val nameEn: String,
    val nameFa: String,
    val moves: String
)

@JsonClass(generateAdapter = true)
data class TrapMoveStep(
    val san: String,
    val explanationEn: String,
    val explanationFa: String
)

@JsonClass(generateAdapter = true)
data class CategoryJson(
    val id: String,
    val nameEn: String,
    val nameFa: String,
    val descriptionEn: String,
    val descriptionFa: String,
    val representativeMoves: String,
    val sortOrder: Int
)

@JsonClass(generateAdapter = true)
data class OpeningJson(
    val id: String,
    val categoryId: String,
    val ecoCode: String,
    val nameEn: String,
    val nameFa: String,
    val historyEn: String,
    val historyFa: String,
    val descriptionEn: String,
    val descriptionFa: String,
    val strategicIdeasEn: String,
    val strategicIdeasFa: String,
    val mainMoves: String,
    val variations: List<OpeningVariation>,
    val difficulty: String
)

@JsonClass(generateAdapter = true)
data class CatalogJson(
    val categories: List<CategoryJson>,
    val openings: List<OpeningJson>
)

@JsonClass(generateAdapter = true)
data class TrapJson(
    val id: String,
    val openingId: String,
    val categoryId: String,
    val variationEn: String,
    val variationFa: String,
    val nameEn: String,
    val nameFa: String,
    val shortDescEn: String,
    val shortDescFa: String,
    val difficulty: String,
    val tacticalTheme: String,
    val side: String,
    val startingFen: String,
    val moves: List<TrapMoveStep>,
    val deceptiveIdeaEn: String,
    val deceptiveIdeaFa: String,
    val criticalMistakeMove: String,
    val criticalMistakeEn: String,
    val criticalMistakeFa: String,
    val winningContinuationMoves: String,
    val winningContinuationEn: String,
    val winningContinuationFa: String,
    val bestDefenseMoves: String,
    val bestDefenseEn: String,
    val bestDefenseFa: String,
    val finalResultEn: String,
    val finalResultFa: String
)

@JsonClass(generateAdapter = true)
data class TrapPackJson(
    val traps: List<TrapJson>
)

data class CategorySummary(
    val id: String,
    val nameEn: String,
    val nameFa: String,
    val descriptionEn: String,
    val descriptionFa: String,
    val representativeMoves: String,
    val sortOrder: Int,
    val openingCount: Int,
    val trapCount: Int,
    val freeTrapCount: Int
)

data class OpeningWithStats(
    val id: String,
    val categoryId: String,
    val ecoCode: String,
    val nameEn: String,
    val nameFa: String,
    val historyEn: String,
    val historyFa: String,
    val descriptionEn: String,
    val descriptionFa: String,
    val strategicIdeasEn: String,
    val strategicIdeasFa: String,
    val mainMoves: String,
    val variations: List<OpeningVariation>,
    val difficulty: DifficultyLevel,
    val trapCount: Int
)

data class TrapItem(
    val id: String,
    val openingId: String,
    val categoryId: String,
    val openingNameEn: String,
    val openingNameFa: String,
    val ecoCode: String,
    val variationEn: String,
    val variationFa: String,
    val nameEn: String,
    val nameFa: String,
    val shortDescEn: String,
    val shortDescFa: String,
    val difficulty: DifficultyLevel,
    val tacticalTheme: TacticalTheme,
    val side: String,
    val startingFen: String,
    val moves: List<TrapMoveStep>,
    val deceptiveIdeaEn: String,
    val deceptiveIdeaFa: String,
    val criticalMistakeMove: String,
    val criticalMistakeEn: String,
    val criticalMistakeFa: String,
    val winningContinuationMoves: String,
    val winningContinuationEn: String,
    val winningContinuationFa: String,
    val bestDefenseMoves: String,
    val bestDefenseEn: String,
    val bestDefenseFa: String,
    val finalResultEn: String,
    val finalResultFa: String,
    val isFreeByDefault: Boolean,
    val isUnlocked: Boolean,
    val isFavorite: Boolean,
    val isStudied: Boolean,
    val isPracticed: Boolean
)
