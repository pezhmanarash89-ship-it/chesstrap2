package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.chess.ChessEngine
import com.example.chess.ChessMove
import com.example.chess.GameStatus
import com.example.chess.PieceColor
import com.example.chess.PieceType
import com.example.chess.Square
import com.example.config.AppAccessConfig
import com.example.data.CatalogJson
import com.example.data.ChessTrapDatabase
import com.example.data.ChessTrapRepository
import com.example.data.TrapPackJson
import com.example.data.UserPreferencesRepository
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ChessDatabaseAndEngineTest {

    private val moshi = Moshi.Builder().addLast(KotlinJsonAdapterFactory()).build()

    @Test
    fun `all bundled openings and traps are unique bilingual and 100 percent chess legal`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val catalogAdapter = moshi.adapter(CatalogJson::class.java)
        val trapPackAdapter = moshi.adapter(TrapPackJson::class.java)

        val catalogText = context.assets.open("chesstrap_catalog.json").bufferedReader().use { it.readText() }
        val catalog = catalogAdapter.fromJson(catalogText)
        assertNotNull("Catalog JSON failed to parse", catalog)
        catalog!!

        val requiredCategoryIds = setOf(
            "open_games",
            "semi_open",
            "closed_games",
            "semi_closed",
            "indian_defenses",
            "flank_openings",
            "gambits",
            "special_openings"
        )
        assertEquals(requiredCategoryIds, catalog.categories.map { it.id }.toSet())

        val openingIds = catalog.openings.map { it.id }.toSet()
        assertEquals("Duplicate opening IDs found", catalog.openings.size, openingIds.size)
        catalog.openings.forEach { op ->
            assertTrue("Opening ${op.id} has unknown category ${op.categoryId}", op.categoryId in requiredCategoryIds)
            assertTrue("Opening ${op.id} missing FA name", op.nameFa.isNotBlank())
            assertTrue("Opening ${op.id} missing EN history", op.historyEn.isNotBlank())
            assertTrue("Opening ${op.id} missing FA history", op.historyFa.isNotBlank())
            val playedMain = ChessEngine.playOpeningLine(op.mainMoves)
            assertTrue("Opening ${op.id} mainMoves failed to play legally: ${op.mainMoves}", playedMain.isNotEmpty())
        }

        val trapFiles = context.assets.list("traps")?.sorted()?.filter { it.endsWith(".json") }.orEmpty()
        assertTrue("Expected trap JSON files under assets/traps", trapFiles.isNotEmpty())

        val seenTrapIds = mutableSetOf<String>()
        val trapsPerCategory = mutableMapOf<String, Int>()
        val freePerCategory = mutableMapOf<String, Int>()
        var totalTraps = 0
        var totalFree = 0

        for (fileName in trapFiles) {
            val json = context.assets.open("traps/$fileName").bufferedReader().use { it.readText() }
            val pack = trapPackAdapter.fromJson(json)
            assertNotNull("Failed to parse traps/$fileName", pack)
            for (trap in pack!!.traps) {
                totalTraps++
                assertTrue("Duplicate trap id: ${trap.id}", seenTrapIds.add(trap.id))
                assertTrue("Trap ${trap.id} references missing opening ${trap.openingId}", trap.openingId in openingIds)
                assertTrue("Trap ${trap.id} references invalid category ${trap.categoryId}", trap.categoryId in requiredCategoryIds)
                assertTrue("Trap ${trap.id} missing FA title", trap.nameFa.isNotBlank())
                assertTrue("Trap ${trap.id} missing deceptiveIdea", trap.deceptiveIdeaEn.isNotBlank() && trap.deceptiveIdeaFa.isNotBlank())
                assertTrue("Trap ${trap.id} missing finalResult", trap.finalResultEn.isNotBlank() && trap.finalResultFa.isNotBlank())
                assertTrue("Trap ${trap.id} has empty moves", trap.moves.isNotEmpty())

                val fen = trap.startingFen.ifBlank { ChessEngine.STANDARD_FEN }
                val playResult = ChessEngine.playSanSequence(fen, trap.moves.map { it.san })
                assertTrue(
                    "Trap ${trap.id} (${trap.nameEn}) has illegal move sequence: ${playResult.exceptionOrNull()?.message}",
                    playResult.isSuccess
                )

                trapsPerCategory[trap.categoryId] = (trapsPerCategory[trap.categoryId] ?: 0) + 1
                if (AppAccessConfig.isTrapFreeByDefault(trap.id)) {
                    totalFree++
                    freePerCategory[trap.categoryId] = (freePerCategory[trap.categoryId] ?: 0) + 1
                }
            }
        }

        assertTrue("Expected substantial trap archive, got $totalTraps", totalTraps >= 50)
        requiredCategoryIds.forEach { catId ->
            assertTrue("Category $catId has no traps", (trapsPerCategory[catId] ?: 0) > 0)
            assertTrue("Category $catId has no free traps by default", (freePerCategory[catId] ?: 0) > 0)
        }

        val freeFraction = totalFree.toDouble() / totalTraps.toDouble()
        assertTrue("Expected ~25% free traps (got $totalFree / $totalTraps = $freeFraction)", freeFraction in 0.15..0.40)
    }

    @Test
    fun `chess engine validates castling en passant promotion checkmate and stalemate`() {
        // Fool's mate checkmate
        val foolsMate = ChessEngine.playSanSequence(
            ChessEngine.STANDARD_FEN,
            listOf("f3", "e5", "g4", "Qh4#")
        ).getOrThrow()
        assertEquals(GameStatus.CHECKMATE, foolsMate.last().statusAfter)

        // En passant test
        val epState = ChessEngine.fromFen("4k3/8/8/3pP3/8/8/8/4K3 w - d6 0 1")
        val epMove = ChessEngine.parseSan(epState, "exd6")
        assertNotNull("En passant exd6 should be legal", epMove)
        val afterEp = ChessEngine.makeMove(epState, epMove!!)!!
        assertNull("Captured pawn on d5 should be removed", afterEp.pieceAt(Square.fromAlgebraic("d5")))
        assertEquals(PieceType.PAWN, afterEp.pieceAt(Square.fromAlgebraic("d6"))?.type)

        // Castling blocked when passing through check
        val castlingBlocked = ChessEngine.fromFen("4k3/8/8/8/8/8/5r2/4K2R w K - 0 1")
        assertNull("O-O through attacked f1 must be illegal", ChessEngine.parseSan(castlingBlocked, "O-O"))

        // Underpromotion to knight checkmate
        val promoState = ChessEngine.fromFen("6bk/5P1p/8/8/8/8/8/4K3 w - - 0 1")
        val underpromo = ChessEngine.parseSan(promoState, "f8=N")
        assertNotNull(underpromo)
        assertEquals(PieceType.KNIGHT, underpromo!!.promotion)
        val afterPromo = ChessEngine.makeMove(promoState, underpromo)!!
        assertEquals(PieceColor.WHITE, afterPromo.pieceAt(Square.fromAlgebraic("f8"))?.color)
        assertEquals(PieceType.KNIGHT, afterPromo.pieceAt(Square.fromAlgebraic("f8"))?.type)

        // Stalemate detection
        val stalemateState = ChessEngine.fromFen("7k/5Q2/6K1/8/8/8/8/8 b - - 0 1")
        assertEquals(GameStatus.STALEMATE, ChessEngine.gameStatus(stalemateState))
    }

    @Test
    fun `repository activation code unlock persists and json import rejects illegal traps`() = runBlocking {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, ChessTrapDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        val prefs = UserPreferencesRepository(context)
        prefs.setPremiumActivated(false)
        prefs.setSeedVersion(0)

        val repo = ChessTrapRepository(context, db.chessTrapDao(), prefs)
        repo.ensureDatabaseSeeded()

        val initialTraps = repo.observeAllTraps().first()
        assertTrue(initialTraps.any { !it.isUnlocked })
        assertTrue(initialTraps.any { it.isUnlocked })

        // Reject wrong code
        assertFalse(repo.activateWithCode("123"))
        assertFalse(repo.isPremiumActivated.first())

        // Accept configured code ("880")
        assertTrue(repo.activateWithCode(BuildConfig.PREMIUM_ACTIVATION_CODE))
        assertTrue(repo.isPremiumActivated.first())

        val unlockedTraps = repo.observeAllTraps().first()
        assertTrue("All traps should be unlocked after activation", unlockedTraps.all { it.isUnlocked })

        // Persistence across fresh repository instance
        val repoAfterRestart = ChessTrapRepository(context, db.chessTrapDao(), UserPreferencesRepository(context))
        assertTrue(repoAfterRestart.isPremiumActivated.first())

        // Custom JSON import validates legality and rejects invalid lines
        val customPack = """
            {
              "traps": [
                {
                  "id": "custom_legal_trap",
                  "openingId": "italian_game",
                  "categoryId": "open_games",
                  "variationEn": "Custom Line",
                  "variationFa": "شاخه سفارشی",
                  "nameEn": "Custom Legal Trap",
                  "nameFa": "تله قانونی سفارشی",
                  "shortDescEn": "Quick Scholar checkmate test.",
                  "shortDescFa": "آزمایش مات چوپان.",
                  "difficulty": "BEGINNER",
                  "tacticalTheme": "MATING_NET",
                  "side": "WHITE",
                  "startingFen": "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1",
                  "moves": [
                    {"san": "e4", "explanationEn": "King pawn", "explanationFa": "پیاده شاه"},
                    {"san": "e5", "explanationEn": "Reply", "explanationFa": "پاسخ"},
                    {"san": "Qh5", "explanationEn": "Attack", "explanationFa": "حمله"},
                    {"san": "Nc6", "explanationEn": "Develop", "explanationFa": "گسترش"},
                    {"san": "Bc4", "explanationEn": "Target f7", "explanationFa": "هدف f7"},
                    {"san": "Nf6", "explanationEn": "Blunder", "explanationFa": "اشتباه"},
                    {"san": "Qxf7#", "explanationEn": "Mate", "explanationFa": "مات"}
                  ],
                  "deceptiveIdeaEn": "f7 attack",
                  "deceptiveIdeaFa": "حمله به f7",
                  "criticalMistakeMove": "3...Nf6",
                  "criticalMistakeEn": "Allows Qxf7#",
                  "criticalMistakeFa": "اجازه مات",
                  "winningContinuationMoves": "4.Qxf7#",
                  "winningContinuationEn": "Mate",
                  "winningContinuationFa": "مات",
                  "bestDefenseMoves": "3...g6",
                  "bestDefenseEn": "Block",
                  "bestDefenseFa": "مسدود کردن",
                  "finalResultEn": "Checkmate",
                  "finalResultFa": "کیش‌ومات"
                },
                {
                  "id": "custom_illegal_trap",
                  "openingId": "italian_game",
                  "categoryId": "open_games",
                  "variationEn": "Illegal",
                  "variationFa": "غیرقانونی",
                  "nameEn": "Broken Trap",
                  "nameFa": "تله خراب",
                  "shortDescEn": "Illegal move",
                  "shortDescFa": "حرکت غیرقانونی",
                  "difficulty": "BEGINNER",
                  "tacticalTheme": "FORK",
                  "side": "WHITE",
                  "startingFen": "rnbqkbnr/pppppppp/8/8/8/8/PPPPPPPP/RNBQKBNR w KQkq - 0 1",
                  "moves": [
                    {"san": "e4", "explanationEn": "e4", "explanationFa": "e4"},
                    {"san": "Kxe1#", "explanationEn": "Illegal", "explanationFa": "غیرقانونی"}
                  ],
                  "deceptiveIdeaEn": "x",
                  "deceptiveIdeaFa": "x",
                  "criticalMistakeMove": "x",
                  "criticalMistakeEn": "x",
                  "criticalMistakeFa": "x",
                  "winningContinuationMoves": "x",
                  "winningContinuationEn": "x",
                  "winningContinuationFa": "x",
                  "bestDefenseMoves": "x",
                  "bestDefenseEn": "x",
                  "bestDefenseFa": "x",
                  "finalResultEn": "x",
                  "finalResultFa": "x"
                }
              ]
            }
        """.trimIndent()

        val importResult = repo.importTrapsFromJsonString(customPack)
        assertEquals(1, importResult.importedCount)
        assertEquals(1, importResult.skippedCount)

        db.close()
    }
}
