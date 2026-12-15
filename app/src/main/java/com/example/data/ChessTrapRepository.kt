package com.example.data

import android.content.Context
import com.example.chess.ChessEngine
import com.example.config.AppAccessConfig
import com.squareup.moshi.Moshi
import com.squareup.moshi.Types
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.withContext

data class ImportResult(
    val importedCount: Int,
    val skippedCount: Int,
    val errorMessages: List<String>
)

class ChessTrapRepository(
    private val context: Context,
    private val dao: ChessTrapDao,
    private val prefs: UserPreferencesRepository
) {
    private val moshi: Moshi = Moshi.Builder()
        .addLast(KotlinJsonAdapterFactory())
        .build()

    private val catalogAdapter = moshi.adapter(CatalogJson::class.java)
    private val trapPackAdapter = moshi.adapter(TrapPackJson::class.java)
    private val variationsType = Types.newParameterizedType(List::class.java, OpeningVariation::class.java)
    private val variationsAdapter = moshi.adapter<List<OpeningVariation>>(variationsType)
    private val movesType = Types.newParameterizedType(List::class.java, TrapMoveStep::class.java)
    private val movesAdapter = moshi.adapter<List<TrapMoveStep>>(movesType)

    companion object {
        const val CURRENT_SEED_VERSION = 1
    }

    val isPremiumActivated: Flow<Boolean> = prefs.isPremiumActivated
    val appLanguage: Flow<AppLanguage> = prefs.appLanguage

    suspend fun ensureDatabaseSeeded() = withContext(Dispatchers.IO) {
        val currentVersion = prefs.seedVersion.first()
        val trapCount = dao.getTrapCount()
        if (currentVersion >= CURRENT_SEED_VERSION && trapCount > 0) {
            return@withContext
        }

        val catalogText = context.assets.open("chesstrap_catalog.json")
            .bufferedReader()
            .use { it.readText() }
        val catalog = catalogAdapter.fromJson(catalogText)
            ?: throw IllegalStateException("Failed to parse chesstrap_catalog.json")

        val categoryEntities = catalog.categories.map { cat ->
            CategoryEntity(
                id = cat.id,
                nameEn = cat.nameEn,
                nameFa = cat.nameFa,
                descriptionEn = cat.descriptionEn,
                descriptionFa = cat.descriptionFa,
                representativeMoves = cat.representativeMoves,
                sortOrder = cat.sortOrder
            )
        }

        val openingEntities = catalog.openings.map { op ->
            OpeningEntity(
                id = op.id,
                categoryId = op.categoryId,
                ecoCode = op.ecoCode,
                nameEn = op.nameEn,
                nameFa = op.nameFa,
                historyEn = op.historyEn,
                historyFa = op.historyFa,
                descriptionEn = op.descriptionEn,
                descriptionFa = op.descriptionFa,
                strategicIdeasEn = op.strategicIdeasEn,
                strategicIdeasFa = op.strategicIdeasFa,
                mainMoves = op.mainMoves,
                variationsJson = variationsAdapter.toJson(op.variations),
                difficulty = op.difficulty
            )
        }

        val trapFiles = context.assets.list("traps")?.sorted().orEmpty()
        val allTraps = mutableListOf<TrapEntity>()
        for (fileName in trapFiles) {
            if (!fileName.endsWith(".json")) continue
            val jsonText = context.assets.open("traps/$fileName")
                .bufferedReader()
                .use { it.readText() }
            val pack = trapPackAdapter.fromJson(jsonText) ?: continue
            for (trap in pack.traps) {
                allTraps.add(trap.toEntity())
            }
        }

        dao.replaceCatalogAndTraps(categoryEntities, openingEntities, allTraps)
        prefs.setSeedVersion(CURRENT_SEED_VERSION)
    }

    suspend fun importTrapsFromJsonString(jsonContent: String): ImportResult = withContext(Dispatchers.IO) {
        val pack = runCatching { trapPackAdapter.fromJson(jsonContent) }.getOrNull()
            ?: return@withContext ImportResult(
                importedCount = 0,
                skippedCount = 0,
                errorMessages = listOf("Invalid JSON format. Expected { \"traps\": [...] }.")
            )

        val existingOpeningIds = dao.observeAllOpenings().first().associateBy { it.id }
        val validTraps = mutableListOf<TrapEntity>()
        val errors = mutableListOf<String>()

        for (trap in pack.traps) {
            if (trap.id.isBlank() || trap.moves.isEmpty()) {
                errors.add("Skipped trap '${trap.id}': missing id or empty move list.")
                continue
            }
            val opening = existingOpeningIds[trap.openingId]
            if (opening == null) {
                errors.add("Skipped '${trap.nameEn}': unknown openingId '${trap.openingId}'.")
                continue
            }
            val fen = trap.startingFen.ifBlank { ChessEngine.STANDARD_FEN }
            val validation = ChessEngine.playSanSequence(fen, trap.moves.map { it.san })
            if (validation.isFailure) {
                errors.add("Skipped '${trap.nameEn}': illegal move sequence (${validation.exceptionOrNull()?.message}).")
                continue
            }
            validTraps.add(trap.copy(categoryId = opening.categoryId, startingFen = fen).toEntity())
        }

        if (validTraps.isNotEmpty()) {
            dao.upsertTraps(validTraps)
        }
        ImportResult(
            importedCount = validTraps.size,
            skippedCount = pack.traps.size - validTraps.size,
            errorMessages = errors
        )
    }

    private fun TrapJson.toEntity(): TrapEntity = TrapEntity(
        id = id,
        openingId = openingId,
        categoryId = categoryId,
        variationEn = variationEn,
        variationFa = variationFa,
        nameEn = nameEn,
        nameFa = nameFa,
        shortDescEn = shortDescEn,
        shortDescFa = shortDescFa,
        difficulty = difficulty,
        tacticalTheme = tacticalTheme,
        side = side,
        startingFen = startingFen.ifBlank { ChessEngine.STANDARD_FEN },
        movesJson = movesAdapter.toJson(moves),
        deceptiveIdeaEn = deceptiveIdeaEn,
        deceptiveIdeaFa = deceptiveIdeaFa,
        criticalMistakeMove = criticalMistakeMove,
        criticalMistakeEn = criticalMistakeEn,
        criticalMistakeFa = criticalMistakeFa,
        winningContinuationMoves = winningContinuationMoves,
        winningContinuationEn = winningContinuationEn,
        winningContinuationFa = winningContinuationFa,
        bestDefenseMoves = bestDefenseMoves,
        bestDefenseEn = bestDefenseEn,
        bestDefenseFa = bestDefenseFa,
        finalResultEn = finalResultEn,
        finalResultFa = finalResultFa
    )

    fun observeCategorySummaries(): Flow<List<CategorySummary>> =
        combine(
            dao.observeCategories(),
            dao.observeAllOpenings(),
            dao.observeAllTraps(),
            prefs.isPremiumActivated
        ) { categories, openings, traps, isPremium ->
            val openingsByCat = openings.groupBy { it.categoryId }
            val trapsByCat = traps.groupBy { it.categoryId }
            categories.map { cat ->
                val catTraps = trapsByCat[cat.id].orEmpty()
                val freeCount = if (isPremium) {
                    catTraps.size
                } else {
                    catTraps.count { AppAccessConfig.isTrapFreeByDefault(it.id) }
                }
                CategorySummary(
                    id = cat.id,
                    nameEn = cat.nameEn,
                    nameFa = cat.nameFa,
                    descriptionEn = cat.descriptionEn,
                    descriptionFa = cat.descriptionFa,
                    representativeMoves = cat.representativeMoves,
                    sortOrder = cat.sortOrder,
                    openingCount = openingsByCat[cat.id]?.size ?: 0,
                    trapCount = catTraps.size,
                    freeTrapCount = freeCount
                )
            }
        }

    fun observeOpeningsForCategory(categoryId: String): Flow<List<OpeningWithStats>> =
        combine(
            dao.observeOpeningsByCategory(categoryId),
            dao.observeAllTraps()
        ) { openings, traps ->
            val trapCountByOpening = traps.groupingBy { it.openingId }.eachCount()
            openings.map { op -> op.toDomain(trapCountByOpening[op.id] ?: 0) }
        }

    fun observeAllOpeningsWithStats(): Flow<List<OpeningWithStats>> =
        combine(
            dao.observeAllOpenings(),
            dao.observeAllTraps()
        ) { openings, traps ->
            val trapCountByOpening = traps.groupingBy { it.openingId }.eachCount()
            openings.map { op -> op.toDomain(trapCountByOpening[op.id] ?: 0) }
        }

    fun observeOpening(openingId: String): Flow<OpeningWithStats?> =
        combine(
            dao.observeOpeningById(openingId),
            dao.observeTrapsByOpening(openingId)
        ) { opening, traps ->
            opening?.toDomain(traps.size)
        }

    fun observeAllTraps(): Flow<List<TrapItem>> =
        combine(
            dao.observeAllTraps(),
            dao.observeAllOpenings(),
            dao.observeAllProgress(),
            prefs.isPremiumActivated
        ) { traps, openings, progressList, isPremium ->
            val openingMap = openings.associateBy { it.id }
            val progressMap = progressList.associateBy { it.trapId }
            traps.map { trap ->
                val op = openingMap[trap.openingId]
                val prog = progressMap[trap.id]
                trap.toDomain(op, prog, isPremium)
            }
        }

    fun observeTrapsForOpening(openingId: String): Flow<List<TrapItem>> =
        combine(
            dao.observeTrapsByOpening(openingId),
            dao.observeOpeningById(openingId),
            dao.observeAllProgress(),
            prefs.isPremiumActivated
        ) { traps, opening, progressList, isPremium ->
            val progressMap = progressList.associateBy { it.trapId }
            traps.map { trap ->
                trap.toDomain(opening, progressMap[trap.id], isPremium)
            }
        }

    fun observeTrap(trapId: String): Flow<TrapItem?> =
        combine(
            dao.observeTrapById(trapId),
            dao.observeAllOpenings(),
            dao.observeAllProgress(),
            prefs.isPremiumActivated
        ) { trap, openings, progressList, isPremium ->
            trap ?: return@combine null
            val op = openings.firstOrNull { it.id == trap.openingId }
            val prog = progressList.firstOrNull { it.trapId == trap.id }
            trap.toDomain(op, prog, isPremium)
        }

    suspend fun toggleFavorite(trapId: String) {
        val current = dao.getProgress(trapId) ?: TrapProgressEntity(trapId = trapId)
        dao.upsertProgress(current.copy(isFavorite = !current.isFavorite))
    }

    suspend fun markStudied(trapId: String) {
        val current = dao.getProgress(trapId) ?: TrapProgressEntity(trapId = trapId)
        dao.upsertProgress(
            current.copy(
                isStudied = true,
                lastStudiedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun markPracticed(trapId: String) {
        val current = dao.getProgress(trapId) ?: TrapProgressEntity(trapId = trapId)
        dao.upsertProgress(
            current.copy(
                isStudied = true,
                isPracticed = true,
                lastStudiedAt = System.currentTimeMillis()
            )
        )
    }

    suspend fun activateWithCode(enteredCode: String): Boolean {
        val trimmed = enteredCode.trim()
        val expected = AppAccessConfig.PREMIUM_ACTIVATION_CODE.trim()
        return if (trimmed.isNotEmpty() && trimmed == expected) {
            prefs.setPremiumActivated(true)
            true
        } else {
            false
        }
    }

    suspend fun setLanguage(language: AppLanguage) {
        prefs.setAppLanguage(language)
    }

    private fun OpeningEntity.toDomain(trapCount: Int): OpeningWithStats {
        val vars = runCatching { variationsAdapter.fromJson(variationsJson) }.getOrNull().orEmpty()
        return OpeningWithStats(
            id = id,
            categoryId = categoryId,
            ecoCode = ecoCode,
            nameEn = nameEn,
            nameFa = nameFa,
            historyEn = historyEn,
            historyFa = historyFa,
            descriptionEn = descriptionEn,
            descriptionFa = descriptionFa,
            strategicIdeasEn = strategicIdeasEn,
            strategicIdeasFa = strategicIdeasFa,
            mainMoves = mainMoves,
            variations = vars,
            difficulty = DifficultyLevel.fromString(difficulty),
            trapCount = trapCount
        )
    }

    private fun TrapEntity.toDomain(
        opening: OpeningEntity?,
        progress: TrapProgressEntity?,
        isPremiumActivated: Boolean
    ): TrapItem {
        val movesList = runCatching { movesAdapter.fromJson(movesJson) }.getOrNull().orEmpty()
        val freeByDefault = AppAccessConfig.isTrapFreeByDefault(id)
        return TrapItem(
            id = id,
            openingId = openingId,
            categoryId = categoryId,
            openingNameEn = opening?.nameEn ?: openingId,
            openingNameFa = opening?.nameFa ?: openingId,
            ecoCode = opening?.ecoCode ?: "",
            variationEn = variationEn,
            variationFa = variationFa,
            nameEn = nameEn,
            nameFa = nameFa,
            shortDescEn = shortDescEn,
            shortDescFa = shortDescFa,
            difficulty = DifficultyLevel.fromString(difficulty),
            tacticalTheme = TacticalTheme.fromString(tacticalTheme),
            side = side,
            startingFen = startingFen,
            moves = movesList,
            deceptiveIdeaEn = deceptiveIdeaEn,
            deceptiveIdeaFa = deceptiveIdeaFa,
            criticalMistakeMove = criticalMistakeMove,
            criticalMistakeEn = criticalMistakeEn,
            criticalMistakeFa = criticalMistakeFa,
            winningContinuationMoves = winningContinuationMoves,
            winningContinuationEn = winningContinuationEn,
            winningContinuationFa = winningContinuationFa,
            bestDefenseMoves = bestDefenseMoves,
            bestDefenseEn = bestDefenseEn,
            bestDefenseFa = bestDefenseFa,
            finalResultEn = finalResultEn,
            finalResultFa = finalResultFa,
            isFreeByDefault = freeByDefault,
            isUnlocked = freeByDefault || isPremiumActivated,
            isFavorite = progress?.isFavorite ?: false,
            isStudied = progress?.isStudied ?: false,
            isPracticed = progress?.isPracticed ?: false
        )
    }
}
