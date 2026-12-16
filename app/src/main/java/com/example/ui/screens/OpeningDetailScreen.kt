package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.chess.ChessBoardState
import com.example.chess.ChessEngine
import com.example.chess.ChessMove
import com.example.chess.PieceColor
import com.example.data.AppLanguage
import com.example.data.OpeningWithStats
import com.example.data.TrapItem
import com.example.ui.LocalizedStrings
import com.example.ui.components.ChessTrapTopBar
import com.example.ui.components.DifficultyBadge
import com.example.ui.components.InteractiveChessboard
import com.example.ui.components.LtrNotationText
import com.example.ui.components.SectionHeader
import com.example.ui.components.TrapCard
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
fun OpeningDetailScreen(
    opening: OpeningWithStats?,
    traps: List<TrapItem>,
    language: AppLanguage,
    strings: LocalizedStrings,
    onBack: () -> Unit,
    onTrapClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val title = opening?.let {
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
                    if (opening != null) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            modifier = Modifier.padding(end = 10.dp)
                        ) {
                            DifficultyBadge(difficulty = opening.difficulty, language = language)
                            Surface(
                                color = GoldContainer,
                                shape = RoundedCornerShape(8.dp)
                            ) {
                                Text(
                                    text = opening.ecoCode,
                                    style = MaterialTheme.typography.labelMedium,
                                    color = IvoryWhite,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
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
            if (opening == null) return@Box

            var selectedVariationIndex by remember(opening.id) { mutableIntStateOf(-1) }
            val activeVariation = opening.variations.getOrNull(selectedVariationIndex)

            val playedLine = remember(opening.id, selectedVariationIndex) {
                ChessEngine.playOpeningLine(
                    mainMovesNotation = opening.mainMoves,
                    variationNotation = activeVariation?.moves
                )
            }
            val initialBoard = remember { ChessEngine.initialBoard() }

            var currentPly by remember(opening.id, selectedVariationIndex) { mutableIntStateOf(0) }
            var exploreStack by remember(opening.id, selectedVariationIndex) {
                mutableStateOf<List<ChessBoardState>>(emptyList())
            }
            var flipped by remember(opening.id) { mutableStateOf(false) }

            // Optional interactive Practice Mode for the opening's main line / variation
            var isPracticeMode by remember(opening.id, selectedVariationIndex) { mutableStateOf(false) }
            var practicePly by remember(opening.id, selectedVariationIndex) { mutableIntStateOf(0) }
            var practiceWrongFeedback by remember(opening.id, selectedVariationIndex) {
                mutableStateOf<String?>(null)
            }
            var practiceCompleted by remember(opening.id, selectedVariationIndex) { mutableStateOf(false) }
            val playerColor = if (flipped) PieceColor.BLACK else PieceColor.WHITE

            LaunchedEffect(isPracticeMode, practicePly, flipped, opening.id, selectedVariationIndex) {
                if (isPracticeMode && practicePly < playedLine.size) {
                    val boardBefore = if (practicePly == 0) initialBoard else playedLine[practicePly - 1].stateAfter
                    if (boardBefore.turn != playerColor) {
                        delay(300)
                        practicePly += 1
                        practiceWrongFeedback = null
                        if (practicePly >= playedLine.size) {
                            practiceCompleted = true
                        }
                    }
                }
            }

            val activeBoardState = when {
                isPracticeMode -> {
                    if (practicePly == 0) initialBoard else playedLine[practicePly - 1].stateAfter
                }
                exploreStack.isNotEmpty() -> exploreStack.last()
                currentPly == 0 -> initialBoard
                else -> playedLine[currentPly - 1].stateAfter
            }

            val handleBoardMove: (ChessMove) -> Unit = { move ->
                if (isPracticeMode) {
                    if (practicePly < playedLine.size && activeBoardState.turn == playerColor) {
                        val expected = playedLine[practicePly]
                        if (move == expected.move) {
                            practicePly += 1
                            practiceWrongFeedback = null
                            if (practicePly >= playedLine.size) {
                                practiceCompleted = true
                            }
                        } else {
                            practiceWrongFeedback = strings.practiceWrongMove(expected.san)
                        }
                    }
                } else {
                    if (exploreStack.isEmpty() &&
                        currentPly < playedLine.size &&
                        playedLine[currentPly].move == move
                    ) {
                        currentPly += 1
                    } else {
                        ChessEngine.makeMove(activeBoardState, move)?.let { next ->
                            exploreStack = exploreStack + next
                        }
                    }
                }
            }

            val boardSection: @Composable () -> Unit = {
                Column(
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    // Turn & Move pill centered above board (Screenshot 1)
                    val turnSideLabel = if (activeBoardState.turn == PieceColor.WHITE) {
                        strings.whiteSide
                    } else {
                        strings.blackSide
                    }
                    Surface(
                        color = NavyCard,
                        shape = RoundedCornerShape(50),
                        border = BorderStroke(1.dp, NavyOutline)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Box(
                                modifier = Modifier
                                    .size(10.dp)
                                    .clip(CircleShape)
                                    .background(if (activeBoardState.turn == PieceColor.WHITE) IvoryWhite else NavyElevated)
                                    .border(1.dp, LightGrayText, CircleShape)
                            )
                            Text(
                                text = strings.moveAndTurnStatus(activeBoardState.fullMoveNumber, turnSideLabel),
                                style = MaterialTheme.typography.labelLarge,
                                color = LightGrayText
                            )
                        }
                    }

                    InteractiveChessboard(
                        boardState = activeBoardState,
                        flipped = flipped,
                        interactive = !isPracticeMode || (!practiceCompleted && activeBoardState.turn == playerColor),
                        promoteTitle = strings.promotePawnTitle,
                        onMoveAttempt = handleBoardMove,
                        modifier = Modifier.testTag("opening_interactive_chessboard")
                    )

                    // Controls row matching Screenshot 1: [ Next ] [ Flip ] [ Restart ] [ Prev ]
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        val canGoForward = !isPracticeMode && exploreStack.isEmpty() && currentPly < playedLine.size
                        val canGoBack = isPracticeMode && practicePly > 0 || !isPracticeMode && (currentPly > 0 || exploreStack.isNotEmpty())

                        Button(
                            onClick = {
                                if (!isPracticeMode && currentPly < playedLine.size) {
                                    exploreStack = emptyList()
                                    currentPly += 1
                                }
                            },
                            enabled = canGoForward,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("opening_board_next_button"),
                            shape = RoundedCornerShape(24.dp),
                            colors = ButtonDefaults.buttonColors(
                                containerColor = GoldMetallic,
                                contentColor = NavyDeep,
                                disabledContainerColor = NavyCard,
                                disabledContentColor = MutedSlateText
                            )
                        ) {
                            Text(
                                text = strings.nextMove,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.width(4.dp))
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                        }

                        IconButton(
                            onClick = { flipped = !flipped },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(NavyCard)
                                .border(1.dp, NavyOutline, CircleShape)
                                .testTag("opening_board_flip_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FlipCameraAndroid,
                                contentDescription = strings.flipBoard,
                                tint = GoldBright
                            )
                        }

                        IconButton(
                            onClick = {
                                exploreStack = emptyList()
                                currentPly = 0
                                practicePly = 0
                                practiceWrongFeedback = null
                                practiceCompleted = false
                            },
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(NavyCard)
                                .border(1.dp, NavyOutline, CircleShape)
                                .testTag("opening_board_restart_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Refresh,
                                contentDescription = strings.restartBoard,
                                tint = LightGrayText
                            )
                        }

                        OutlinedButton(
                            onClick = {
                                if (isPracticeMode) {
                                    if (practicePly > 0) practicePly = (practicePly - 1).coerceAtLeast(0)
                                    practiceCompleted = false
                                    practiceWrongFeedback = null
                                } else if (exploreStack.isNotEmpty()) {
                                    exploreStack = exploreStack.dropLast(1)
                                } else if (currentPly > 0) {
                                    currentPly -= 1
                                }
                            },
                            enabled = canGoBack,
                            modifier = Modifier
                                .weight(1f)
                                .height(48.dp)
                                .testTag("opening_board_prev_button"),
                            shape = RoundedCornerShape(24.dp),
                            border = BorderStroke(1.dp, NavyOutline),
                            colors = ButtonDefaults.outlinedButtonColors(
                                containerColor = NavyCard,
                                contentColor = IvoryWhite
                            )
                        ) {
                            Icon(
                                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(Modifier.width(4.dp))
                            Text(
                                text = strings.prevMove,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }

                    // Move Chips Row (1.d4 d5 2.c4 c6 ... clickable)
                    if (playedLine.isNotEmpty()) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            playedLine.forEachIndexed { idx, played ->
                                val ply = idx + 1
                                val isActive = if (isPracticeMode) practicePly == ply else (exploreStack.isEmpty() && currentPly == ply)
                                val prefix = if (idx % 2 == 0) "${idx / 2 + 1}." else ""
                                Surface(
                                    color = if (isActive) GoldMetallic else NavyCard,
                                    shape = RoundedCornerShape(10.dp),
                                    border = BorderStroke(1.dp, if (isActive) GoldBright else NavyOutline),
                                    modifier = Modifier
                                        .testTag("opening_move_chip_$ply")
                                        .clickable {
                                            isPracticeMode = false
                                            exploreStack = emptyList()
                                            currentPly = ply
                                        }
                                ) {
                                    LtrNotationText(
                                        text = "$prefix${played.san}",
                                        color = if (isActive) NavyDeep else IvoryWhite,
                                        style = MaterialTheme.typography.labelMedium,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
                                    )
                                }
                            }
                        }
                    }

                    // Deep Forest-Green Study / Practice Callout Card (Screenshot 1)
                    val activeLineName = activeVariation?.let {
                        if (language == AppLanguage.FA) it.nameFa else it.nameEn
                    } ?: strings.mainLineLabel
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(
                            containerColor = when {
                                isPracticeMode && practiceCompleted -> EmeraldContainer
                                isPracticeMode && practiceWrongFeedback != null -> DeepRedContainer
                                else -> GoldContainer
                            }
                        ),
                        border = BorderStroke(
                            1.dp,
                            when {
                                isPracticeMode && practiceWrongFeedback != null -> DeepRedBright.copy(alpha = 0.6f)
                                else -> GoldMetallic.copy(alpha = 0.5f)
                            }
                        )
                    ) {
                        Column(
                            modifier = Modifier.padding(14.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = "${strings.moveByMoveNoteTitle} • $activeLineName",
                                        style = MaterialTheme.typography.titleSmall,
                                        color = IvoryWhite,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    val promptText = when {
                                        isPracticeMode && practiceCompleted -> strings.practiceCompleted
                                        isPracticeMode && practiceWrongFeedback != null -> practiceWrongFeedback!!
                                        isPracticeMode -> strings.practicePromptYourTurn(
                                            if (playerColor == PieceColor.WHITE) strings.whiteSide else strings.blackSide
                                        )
                                        else -> strings.tapPiecesToExploreHint
                                    }
                                    Text(
                                        text = promptText,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = LightGrayText
                                    )
                                }
                                Spacer(Modifier.width(10.dp))
                                Button(
                                    onClick = {
                                        isPracticeMode = !isPracticeMode
                                        exploreStack = emptyList()
                                        currentPly = 0
                                        practicePly = 0
                                        practiceWrongFeedback = null
                                        practiceCompleted = false
                                    },
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("opening_practice_toggle_button"),
                                    shape = RoundedCornerShape(24.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = if (isPracticeMode) NavyElevated else GoldMetallic,
                                        contentColor = if (isPracticeMode) GoldBright else NavyDeep
                                    ),
                                    contentPadding = PaddingValues(horizontal = 14.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.School,
                                        contentDescription = null,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = if (isPracticeMode) strings.studyMode else strings.practiceOnBoard,
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }

            val detailsSection: @Composable () -> Unit = {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    // Important Variations (clickable to load onto the board!)
                    if (opening.variations.isNotEmpty()) {
                        SectionHeader(
                            title = strings.importantVariationsTitle,
                            trailing = if (selectedVariationIndex >= 0) {
                                {
                                    Surface(
                                        color = NavyElevated,
                                        shape = RoundedCornerShape(8.dp),
                                        modifier = Modifier.clickable {
                                            selectedVariationIndex = -1
                                            isPracticeMode = false
                                            currentPly = 0
                                            exploreStack = emptyList()
                                        }
                                    ) {
                                        Text(
                                            text = strings.mainLineLabel,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GoldBright,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                }
                            } else null
                        )
                        opening.variations.forEachIndexed { idx, variation ->
                            val isSelected = selectedVariationIndex == idx
                            Card(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("opening_variation_$idx")
                                    .clickable {
                                        selectedVariationIndex = if (isSelected) -1 else idx
                                        isPracticeMode = false
                                        currentPly = 0
                                        exploreStack = emptyList()
                                    },
                                shape = RoundedCornerShape(12.dp),
                                colors = CardDefaults.cardColors(
                                    containerColor = if (isSelected) GoldContainer else NavySurface
                                ),
                                border = BorderStroke(1.dp, if (isSelected) GoldMetallic else NavyOutline)
                            ) {
                                Column(
                                    modifier = Modifier.padding(12.dp),
                                    verticalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = if (language == AppLanguage.FA) variation.nameFa else variation.nameEn,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = IvoryWhite,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    LtrNotationText(
                                        text = variation.moves,
                                        color = GoldBright,
                                        style = MaterialTheme.typography.bodySmall
                                    )
                                }
                            }
                        }
                    }

                    // Bilingual Titles & Metadata Card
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
                                text = opening.nameEn,
                                style = MaterialTheme.typography.titleLarge,
                                color = IvoryWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = opening.nameFa,
                                style = MaterialTheme.typography.titleMedium,
                                color = GoldBright
                            )
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Surface(color = GoldContainer, shape = RoundedCornerShape(8.dp)) {
                                    Text(
                                        text = "${strings.ecoCodeLabel}: ${opening.ecoCode}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = GoldBright,
                                        fontWeight = FontWeight.Bold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                                DifficultyBadge(difficulty = opening.difficulty, language = language)
                                Surface(
                                    color = NavyElevated,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, NavyOutline)
                                ) {
                                    Text(
                                        text = strings.trapsCountLabel(traps.size),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = IvoryWhite,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }
                            LtrNotationText(text = opening.mainMoves, color = GoldBright)
                        }
                    }

                    OpeningTextBlock(
                        title = strings.historyTitle,
                        body = if (language == AppLanguage.FA) opening.historyFa else opening.historyEn
                    )
                    OpeningTextBlock(
                        title = strings.descriptionTitle,
                        body = if (language == AppLanguage.FA) opening.descriptionFa else opening.descriptionEn
                    )
                    OpeningTextBlock(
                        title = strings.strategicIdeasTitle,
                        body = if (language == AppLanguage.FA) opening.strategicIdeasFa else opening.strategicIdeasEn
                    )

                    SectionHeader(title = "${strings.relatedTrapsTitle} (${traps.size})")
                    if (traps.isEmpty()) {
                        Text(
                            text = strings.noTrapsFound,
                            style = MaterialTheme.typography.bodyMedium,
                            color = LightGrayText
                        )
                    } else {
                        traps.forEach { trap ->
                            TrapCard(
                                trap = trap,
                                language = language,
                                strings = strings,
                                showOpeningName = false,
                                onClick = { onTrapClick(trap.id) }
                            )
                        }
                    }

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
                            boardSection()
                        }
                        LazyColumn(
                            modifier = Modifier
                                .weight(0.54f)
                                .fillMaxHeight()
                                .testTag("opening_detail_list")
                        ) {
                            item { detailsSection() }
                        }
                    }
                } else {
                    LazyColumn(
                        modifier = Modifier
                            .fillMaxSize()
                            .testTag("opening_detail_list"),
                        contentPadding = PaddingValues(16.dp),
                        verticalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        item { boardSection() }
                        item { detailsSection() }
                    }
                }
            }
        }
    }
}

@Composable
private fun OpeningTextBlock(
    title: String,
    body: String
) {
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        SectionHeader(title = title)
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(14.dp),
            colors = CardDefaults.cardColors(containerColor = NavyCard),
            border = BorderStroke(1.dp, NavyOutline)
        ) {
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = LightGrayText,
                modifier = Modifier.padding(14.dp)
            )
        }
    }
}
