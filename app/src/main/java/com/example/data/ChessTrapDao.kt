package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import kotlinx.coroutines.flow.Flow

@Dao
interface ChessTrapDao {
    @Query("SELECT * FROM categories ORDER BY sortOrder ASC")
    fun observeCategories(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM openings ORDER BY ecoCode ASC, nameEn ASC")
    fun observeAllOpenings(): Flow<List<OpeningEntity>>

    @Query("SELECT * FROM openings WHERE categoryId = :categoryId ORDER BY ecoCode ASC, nameEn ASC")
    fun observeOpeningsByCategory(categoryId: String): Flow<List<OpeningEntity>>

    @Query("SELECT * FROM openings WHERE id = :openingId LIMIT 1")
    fun observeOpeningById(openingId: String): Flow<OpeningEntity?>

    @Query("SELECT * FROM traps ORDER BY nameEn ASC")
    fun observeAllTraps(): Flow<List<TrapEntity>>

    @Query("SELECT * FROM traps WHERE openingId = :openingId ORDER BY difficulty ASC, nameEn ASC")
    fun observeTrapsByOpening(openingId: String): Flow<List<TrapEntity>>

    @Query("SELECT * FROM traps WHERE id = :trapId LIMIT 1")
    fun observeTrapById(trapId: String): Flow<TrapEntity?>

    @Query("SELECT * FROM trap_progress")
    fun observeAllProgress(): Flow<List<TrapProgressEntity>>

    @Query("SELECT * FROM trap_progress WHERE trapId = :trapId LIMIT 1")
    suspend fun getProgress(trapId: String): TrapProgressEntity?

    @Query("SELECT COUNT(*) FROM traps")
    suspend fun getTrapCount(): Int

    @Query("SELECT COUNT(*) FROM openings")
    suspend fun getOpeningCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCategories(categories: List<CategoryEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertOpenings(openings: List<OpeningEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertTraps(traps: List<TrapEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertProgress(progress: TrapProgressEntity)

    @Transaction
    suspend fun replaceCatalogAndTraps(
        categories: List<CategoryEntity>,
        openings: List<OpeningEntity>,
        traps: List<TrapEntity>
    ) {
        upsertCategories(categories)
        upsertOpenings(openings)
        upsertTraps(traps)
    }
}
