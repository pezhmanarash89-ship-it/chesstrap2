package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(tableName = "categories")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val nameEn: String,
    val nameFa: String,
    val descriptionEn: String,
    val descriptionFa: String,
    val representativeMoves: String,
    val sortOrder: Int
)

@Entity(
    tableName = "openings",
    indices = [Index(value = ["categoryId"])]
)
data class OpeningEntity(
    @PrimaryKey val id: String,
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
    val variationsJson: String,
    val difficulty: String
)

@Entity(
    tableName = "traps",
    indices = [
        Index(value = ["openingId"]),
        Index(value = ["categoryId"])
    ]
)
data class TrapEntity(
    @PrimaryKey val id: String,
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
    val movesJson: String,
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

@Entity(tableName = "trap_progress")
data class TrapProgressEntity(
    @PrimaryKey val trapId: String,
    val isFavorite: Boolean = false,
    val isStudied: Boolean = false,
    val isPracticed: Boolean = false,
    val lastStudiedAt: Long = 0L
)
