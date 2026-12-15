package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chess.ChessBoardState
import com.example.chess.ChessEngine
import com.example.chess.ChessMove
import com.example.chess.PieceColor
import com.example.data.AppLanguage
import com.example.data.TrapItem
import com.example.ui.LocalizedStrings
import com.example.ui.components.AccessStatusBadge
import com.example.ui.components.ChessTrapTopBar
import com.example.ui.components.DifficultyBadge
import com.example.ui.components.GameStatusBanner
import com.example.ui.components.InteractiveChessboard
import com.example.ui.components.LockedTrapGateView
import com.example.ui.components.LtrNotationText
import com.example.ui.components.MoveSequenceGrid
import com.example.ui.components.SectionHeader
import com.example.ui.components.SideBadge
import com.example.ui.components.TacticalAnalysisCard
import com.example.ui.components.TrapControlsBar
import com.example.ui.theme.DeepRedBright
import com.example.ui.theme.DeepRedContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldUnlocked
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldMetallic
import com.example.ui.theme.IvoryWhite
import com.example.ui.theme.LightGrayText
import com.example.ui.theme.MutedSlateText
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.NavySurface
import kotlinx.coroutines.delay

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TrapDetailScreen(
    trap: TrapItem?,
    language: AppLanguage,
    strings: LocalizedStrings,
    onBack: () -> Unit,
    onToggleFavorite: (String) -> Unit,
    onMarkStudied: (String) -> Unit,
    onMarkPracticed: (String) -> Unit,
    onNavigateToActivation: () -> Unit,
    modifier: Modifier = Modifier
) {
    val title = trap?.let {
        if (language == AppLanguage.FA) it.nameFa else it.nameEn
    } ?: ""

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = NavyDeep,
        topBar = {
            ChessTrapTopBar(
                title = title,
                strings = strings,
                onBack = onBack,
                actions = {
                    if (trap != null) {
                        IconButton(
                            onClick = { onToggleFavorite(trap.id) },
                            modifier = Modifier.testTag("trap_favorite_button")
                        ) {
                            Icon(
                                imageVector = if (trap.isFavorite) Icons.Filled.Favorite else Icons.Filled.FavoriteBorder,
                                contentDescription = strings.favoriteLabel,
                                tint = if (trap.isFavorite) DeepRedBright else GoldBright
                            )
                        }
                    }
                }
            )
        }
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
                .background(NavyDeep),
            contentAlignment = Alignment.TopCenter
        ) {
            if (trap == null) return@Box

            if (!trap.isUnlocked) {
                Column(
                    modifier = Modifier
                        .widthIn(max = 700.dp)
                        .verticalScroll(rememberScrollState())
                ) {
                    LockedTrapGateView(
                        trap = trap,
                        language = language,
                        strings = strings,
                        onActivateClick = onNavigateToActivation
                    )
                }
                return@Box
            }

            LaunchedEffect(trap.id, trap.isUnlocked) {
                if (trap.isUnlocked && !trap.isStudied) {
                    onMarkStudied(trap.id)
                }
            }

            val initialBoardState = remember(trap.id) { ChessEngine.fromFen(trap.startingFen) }
            val playedSequence = remember(trap.id) {
                ChessEngine.playSanSequence(trap.startingFen, trap.moves.map { it.san })
                    .getOrElse { emptyList() }
            }
            val trapSideColor = if (trap.side.equals("BLACK", ignoreCase = true)) {
                PieceColor.BLACK
            } else {
                PieceColor.WHITE
            }

            var isPracticeMode by remember(trap.id) { mutableStateOf(false) }
            var currentPly by remember(trap.id) { mutableIntStateOf(0) }
            var exploreStack by remember(trap.id) { mutableStateOf<List<ChessBoardState>>(emptyList()) }
            var flipped by remember(trap.id) { mutableStateOf(trapSideColor == PieceColor.BLACK) }

            var practicePly by remember(trap.id) { mutableIntStateOf(0) }
            var practiceFeedback by remember(trap.id) { mutableStateOf<String?>(null) }
            var practiceCompleted by remember(trap.id) { mutableStateOf(false) }
            var hintVisible by remember(trap.id) { mutableStateOf(false) }

            // Auto-play opponent's moves in Practice Mode
            LaunchedEffect(isPracticeMode, practicePly, trap.id) {
                if (isPracticeMode && practicePly < playedSequence.size) {
                    val boardBefore = if (practicePly == 0) initialBoardState else playedSequence[practicePly - 1].stateAfter
                    if (boardBefore.turn != trapSideColor) {
                        delay(350)
                        practicePly += 1
                        practiceFeedback = null
                        hintVisible = false
                        if (practicePly >= playedSequence.size) {
                            practiceCompleted = true
                            onMarkPracticed(trap.id)
                        }
                    }
                }
            }

            val activeBoardState = when {
                isPracticeMode -> {
                    if (practicePly == 0) initialBoardState else playedSequence[practicePly - 1].stateAfter
                }
                exploreStack.isNotEmpty() -> exploreStack.last()
                currentPly == 0 -> initialBoardState
                else -> playedSequence[currentPly - 1].stateAfter
            }
            val activeGameStatus = remember(activeBoardState) {
                ChessEngine.gameStatus(activeBoardState)
            }

            val handleMoveAttempt: (ChessMove) -> Unit = { move ->
                if (isPracticeMode) {
                    if (practicePly < playedSequence.size && activeBoardState.turn == trapSideColor) {
                        val expected = playedSequence[practicePly]
                        if (move == expected.move) {
                            practicePly += 1
                            practiceFeedback = null
                            hintVisible = false
                            if (practicePly >= playedSequence.size) {
                                practiceCompleted = true
                                onMarkPracticed(trap.id)
                            }
                        } else {
                            val hintText = if (hintVisible) expected.san else "?"
                            practiceFeedback = strings.practiceWrongMove(hintText)
                        }
                    }
                } else {
                    if (exploreStack.isEmpty() &&
                        currentPly < playedSequence.size &&
                        playedSequence[currentPly].move == move
                    ) {
                        currentPly += 1
                    } else {
                        val nextBoard = ChessEngine.makeMove(activeBoardState, move)
                        if (nextBoard != null) {
                            exploreStack = exploreStack + nextBoard
                        }
                    }
                }
            }

            val boardPanel: @Composable () -> Unit = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    InteractiveChessboard(
                        boardState = activeBoardState,
                        flipped = flipped,
                        interactive = !isPracticeMode || (!practiceCompleted && activeBoardState.turn == trapSideColor),
                        promoteTitle = strings.promotePawnTitle,
                        onMoveAttempt = handleMoveAttempt,
                        modifier = Modifier.testTag("interactive_chessboard")
                    )

                    TrapControlsBar(
                        isPracticeMode = isPracticeMode,
                        flipped = flipped,
                        canGoBack = currentPly > 0 || exploreStack.isNotEmpty(),
                        canGoForward = exploreStack.isEmpty() && currentPly < playedSequence.size,
                        strings = strings,
                        onToggleMode = { practice ->
                            isPracticeMode = practice
                            exploreStack = emptyList()
                            practicePly = 0
                            practiceFeedback = null
                            practiceCompleted = false
                            hintVisible = false
                        },
                        onFirst = {
                            exploreStack = emptyList()
                            if (isPracticeMode) {
                                practicePly = 0
                                practiceFeedback = null
                                practiceCompleted = false
                                hintVisible = false
                            } else {
                                currentPly = 0
                            }
                        },
                        onPrev = {
                            if (exploreStack.isNotEmpty()) {
                                exploreStack = exploreStack.dropLast(1)
                            } else if (currentPly > 0) {
                                currentPly -= 1
                            }
                        },
                        onNext = {
                            exploreStack = emptyList()
                            if (currentPly < playedSequence.size) {
                                currentPly += 1
                            }
                        },
                        onLast = {
                            exploreStack = emptyList()
                            currentPly = playedSequence.size
                        },
                        onFlip = { flipped = !flipped },
                        onHint = {
                            if (isPracticeMode && practicePly < playedSequence.size) {
                                hintVisible = true
                                practiceFeedback = strings.practiceWrongMove(playedSequence[practicePly].san)
                            }
                        }
                    )

                    GameStatusBanner(status = activeGameStatus, strings = strings)

                    // Current move explanation / Practice feedback card
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(14.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = when {
                                isPracticeMode && practiceCompleted -> EmeraldContainer
                                isPracticeMode && practiceFeedback != null -> DeepRedContainer
                                else -> NavyCard
                            }
                        ),
                        border = BorderStroke(
                            1.dp,
                            when {
                                isPracticeMode && practiceCompleted -> EmeraldUnlocked.copy(alpha = 0.6f)
                                isPracticeMode && practiceFeedback != null -> DeepRedBright.copy(alpha = 0.6f)
                                else -> GoldMetallic.copy(alpha = 0.45f)
                            }
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            when {
                                isPracticeMode && practiceCompleted -> {
                                    Text(
                                        text = strings.practiceCompleted,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = EmeraldUnlocked,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.testTag("practice_completed_text")
                                    )
                                }
                                isPracticeMode -> {
                                    val sideLabel = if (trapSideColor == PieceColor.WHITE) strings.whiteSide else strings.blackSide
                                    Text(
                                        text = practiceFeedback ?: strings.practicePromptYourTurn(sideLabel),
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = if (practiceFeedback != null) DeepRedBright else IvoryWhite
                                    )
                                    if (hintVisible && practicePly < playedSequence.size) {
                                        LtrNotationText(
                                            text = "${strings.hintButton}: ${playedSequence[practicePly].san}",
                                            color = GoldBright
                                        )
                                    }
                                }
                                exploreStack.isNotEmpty() -> {
                                    Text(
                                        text = if (language == AppLanguage.FA) "بررسی آزاد روی تخته — برای بازگشت به خط تله دکمه قبلی یا از نو را بزنید." else "Free board exploration — tap Back or Restart to return to the trap line.",
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = GoldBright
                                    )
                                }
                                currentPly == 0 -> {
                                    Text(
                                        text = strings.startingPosition,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = LightGrayText
                                    )
                                }
                                else -> {
                                    val step = trap.moves[currentPly - 1]
                                    val san = playedSequence.getOrNull(currentPly - 1)?.san ?: step.san
                                    val moveNum = (currentPly - 1) / 2 + 1
                                    val dots = if ((currentPly - 1) % 2 == 0) "." else "..."
                                    LtrNotationText(
                                        text = "$moveNum$dots$san",
                                        color = GoldBright,
                                        style = MaterialTheme.typography.titleMedium
                                    )
                                    Text(
                                        text = if (language == AppLanguage.FA) step.explanationFa else step.explanationEn,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = IvoryWhite
                                    )
                                }
                            }
                        }
                    }
                }
            }

            val lessonContent: @Composable () -> Unit = {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // 1-5: Metadata header (Name, Opening, Difficulty, Theme, Starting Position)
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = NavyCard),
                        border = BorderStroke(1.dp, NavyOutline)
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Text(
                                text = trap.nameEn,
                                style = MaterialTheme.typography.titleLarge,
                                color = IvoryWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = trap.nameFa,
                                style = MaterialTheme.typography.titleMedium,
                                color = GoldBright
                            )
                            val openingDisplay = if (language == AppLanguage.FA) trap.openingNameFa else trap.openingNameEn
                            val variationDisplay = if (language == AppLanguage.FA) trap.variationFa else trap.variationEn
                            Text(
                                text = "${trap.ecoCode} • $openingDisplay — $variationDisplay",
                                style = MaterialTheme.typography.bodySmall,
                                color = LightGrayText
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                DifficultyBadge(difficulty = trap.difficulty, language = language)
                                SideBadge(side = trap.side, strings = strings)
                                AccessStatusBadge(
                                    isUnlocked = trap.isUnlocked,
                                    isFreeByDefault = trap.isFreeByDefault,
                                    strings = strings
                                )
                                Surface(
                                    color = NavyElevated,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, NavyOutline)
                                ) {
                                    Text(
                                        text = if (language == AppLanguage.FA) trap.tacticalTheme.labelFa else trap.tacticalTheme.labelEn,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = LightGrayText,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                            Surface(
                                color = NavySurface,
                                shape = RoundedCornerShape(8.dp),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(10.dp)) {
                                    Text(
                                        text = "FEN",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedSlateText
                                    )
                                    LtrNotationText(
                                        text = trap.startingFen,
                                        color = LightGrayText,
                                        style = MaterialTheme.typography.labelSmall
                                    )
                                }
                            }
                        }
                    }

                    // 6-7: Complete Move Sequence & Explanation of every move
                    SectionHeader(title = strings.moveSequenceTitle)
                    MoveSequenceGrid(
                        trap = trap,
                        playedSequence = playedSequence,
                        currentPly = currentPly,
                        language = language,
                        onSelectPly = { ply ->
                            isPracticeMode = false
                            exploreStack = emptyList()
                            currentPly = ply
                        }
                    )

                    // 8-12: Full Tactical Breakdown
                    SectionHeader(title = strings.trapAnalysisTitle)

                    TacticalAnalysisCard(
                        title = strings.deceptiveIdeaTitle,
                        body = if (language == AppLanguage.FA) trap.deceptiveIdeaFa else trap.deceptiveIdeaEn,
                        accentColor = GoldBright
                    )

                    TacticalAnalysisCard(
                        title = strings.criticalMistakeTitle,
                        movesNotation = trap.criticalMistakeMove,
                        body = if (language == AppLanguage.FA) trap.criticalMistakeFa else trap.criticalMistakeEn,
                        accentColor = DeepRedBright
                    )

                    TacticalAnalysisCard(
                        title = strings.winningContinuationTitle,
                        movesNotation = trap.winningContinuationMoves,
                        body = if (language == AppLanguage.FA) trap.winningContinuationFa else trap.winningContinuationEn,
                        accentColor = EmeraldUnlocked
                    )

                    TacticalAnalysisCard(
                        title = strings.bestDefenseTitle,
                        movesNotation = trap.bestDefenseMoves,
                        body = if (language == AppLanguage.FA) trap.bestDefenseFa else trap.bestDefenseEn,
                        accentColor = GoldMetallic
                    )

                    TacticalAnalysisCard(
                        title = strings.finalResultTitle,
                        body = if (language == AppLanguage.FA) trap.finalResultFa else trap.finalResultEn,
                        accentColor = IvoryWhite
                    )

                    Spacer(Modifier.height(20.dp))
                }
            }

            BoxWithConstraints(
                modifier = Modifier
                    .widthIn(max = 1120.dp)
                    .fillMaxSize()
            ) {
                if (maxWidth >= 840.dp) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        Column(
                            modifier = Modifier
                                .weight(0.46f)
                                .fillMaxHeight()
                                .verticalScroll(rememberScrollState())
                        ) {
                            boardPanel()
                        }
                        LazyColumn(
                            modifier = Modifier
                                .weight(0.54f)
                                .fillMaxHeight()
                                .testTag("trap_lesson_column")
                        ) {
                            item { lessonContent() }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("trap_lesson_column"),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item { boardPanel() }
                        item { lessonContent() }
                    }
                }
            }
        }
    }
}
