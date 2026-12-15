package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.FirstPage
import androidx.compose.material.icons.filled.FlipCameraAndroid
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LastPage
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.School
import androidx.compose.material.icons.filled.SportsEsports
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.chess.GameStatus
import com.example.chess.PlayedMoveResult
import com.example.data.AppLanguage
import com.example.data.TrapItem
import com.example.ui.LocalizedStrings
import com.example.ui.theme.DeepRed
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

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun LockedTrapGateView(
    trap: TrapItem,
    language: AppLanguage,
    strings: LocalizedStrings,
    onActivateClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val name = if (language == AppLanguage.FA) trap.nameFa else trap.nameEn
    val openingName = if (language == AppLanguage.FA) trap.openingNameFa else trap.openingNameEn
    val variation = if (language == AppLanguage.FA) trap.variationFa else trap.variationEn
    val shortDesc = if (language == AppLanguage.FA) trap.shortDescFa else trap.shortDescEn
    val themeLabel = if (language == AppLanguage.FA) trap.tacticalTheme.labelFa else trap.tacticalTheme.labelEn

    Column(
        modifier = modifier
            .fillMaxWidth()
            .padding(16.dp)
            .testTag("locked_trap_gate"),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            colors = CardDefaults.cardColors(containerColor = NavyCard),
            border = BorderStroke(1.dp, DeepRed.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier.padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Filled.Lock,
                        contentDescription = strings.lockedBadge,
                        tint = DeepRedBright
                    )
                    Text(
                        text = name,
                        style = MaterialTheme.typography.headlineSmall,
                        color = IvoryWhite,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = "${trap.ecoCode} • $openingName — $variation",
                    style = MaterialTheme.typography.bodyMedium,
                    color = GoldMetallic
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    DifficultyBadge(difficulty = trap.difficulty, language = language)
                    SideBadge(side = trap.side, strings = strings)
                    Surface(
                        color = NavyElevated,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, NavyOutline)
                    ) {
                        Text(
                            text = themeLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = LightGrayText,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                }
                Text(
                    text = shortDesc,
                    style = MaterialTheme.typography.bodyLarge,
                    color = LightGrayText
                )
            }
        }

        Card(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(20.dp),
            colors = CardDefaults.cardColors(containerColor = DeepRedContainer),
            border = BorderStroke(1.dp, GoldMetallic.copy(alpha = 0.6f))
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Image(
                    painter = painterResource(id = R.drawable.img_premium_crest),
                    contentDescription = strings.lockedTrapTitle,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier
                        .size(88.dp)
                        .clip(RoundedCornerShape(18.dp))
                )
                Text(
                    text = strings.lockedTrapTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = GoldBright,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = strings.lockedTrapDesc,
                    style = MaterialTheme.typography.bodyMedium,
                    color = IvoryWhite
                )
                Button(
                    onClick = onActivateClick,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("locked_trap_activate_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldMetallic,
                        contentColor = NavyDeep
                    )
                ) {
                    Icon(
                        imageVector = Icons.Filled.Key,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = strings.enterActivationCode,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}

@Composable
fun TrapControlsBar(
    isPracticeMode: Boolean,
    flipped: Boolean,
    canGoBack: Boolean,
    canGoForward: Boolean,
    strings: LocalizedStrings,
    onToggleMode: (Boolean) -> Unit,
    onFirst: () -> Unit,
    onPrev: () -> Unit,
    onNext: () -> Unit,
    onLast: () -> Unit,
    onFlip: () -> Unit,
    onHint: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Study / Practice mode switcher + Flip
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            ModeButton(
                selected = !isPracticeMode,
                label = strings.studyMode,
                icon = { Icon(Icons.Filled.School, contentDescription = null, modifier = Modifier.size(16.dp)) },
                onClick = { onToggleMode(false) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("study_mode_button")
            )
            ModeButton(
                selected = isPracticeMode,
                label = strings.practiceMode,
                icon = { Icon(Icons.Filled.SportsEsports, contentDescription = null, modifier = Modifier.size(16.dp)) },
                onClick = { onToggleMode(true) },
                modifier = Modifier
                    .weight(1f)
                    .testTag("practice_mode_button")
            )
            OutlinedButton(
                onClick = onFlip,
                modifier = Modifier
                    .height(48.dp)
                    .testTag("flip_board_button"),
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, if (flipped) GoldMetallic else NavyOutline),
                colors = ButtonDefaults.outlinedButtonColors(
                    containerColor = NavyCard,
                    contentColor = GoldBright
                ),
                contentPadding = PaddingValues(horizontal = 12.dp)
            ) {
                Icon(
                    imageVector = Icons.Filled.FlipCameraAndroid,
                    contentDescription = strings.flipBoard,
                    modifier = Modifier.size(18.dp)
                )
            }
        }

        // Navigation / Restart / Hint controls
        if (!isPracticeMode) {
            Surface(
                color = NavyCard,
                shape = RoundedCornerShape(12.dp),
                border = BorderStroke(1.dp, NavyOutline),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceEvenly,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = onFirst,
                        enabled = canGoBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("board_restart_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FirstPage,
                            contentDescription = strings.restartBoard,
                            tint = if (canGoBack) GoldBright else MutedSlateText
                        )
                    }
                    IconButton(
                        onClick = onPrev,
                        enabled = canGoBack,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("board_prev_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowLeft,
                            contentDescription = strings.prevMove,
                            tint = if (canGoBack) IvoryWhite else MutedSlateText
                        )
                    }
                    IconButton(
                        onClick = onNext,
                        enabled = canGoForward,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("board_next_button")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                            contentDescription = strings.nextMove,
                            tint = if (canGoForward) GoldBright else MutedSlateText
                        )
                    }
                    IconButton(
                        onClick = onLast,
                        enabled = canGoForward,
                        modifier = Modifier
                            .size(48.dp)
                            .testTag("board_last_button")
                    ) {
                        Icon(
                            imageVector = Icons.Filled.LastPage,
                            contentDescription = strings.lastMove,
                            tint = if (canGoForward) GoldBright else MutedSlateText
                        )
                    }
                }
            }
        } else {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = onFirst,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("practice_restart_button"),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, NavyOutline),
                    colors = ButtonDefaults.outlinedButtonColors(
                        containerColor = NavyCard,
                        contentColor = IvoryWhite
                    )
                ) {
                    Icon(Icons.Filled.Refresh, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.restartBoard)
                }
                Button(
                    onClick = onHint,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("practice_hint_button"),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = GoldContainer,
                        contentColor = GoldBright
                    ),
                    border = BorderStroke(1.dp, GoldMetallic.copy(alpha = 0.6f))
                ) {
                    Icon(Icons.Filled.Lightbulb, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text(strings.hintButton)
                }
            }
        }
    }
}

@Composable
private fun ModeButton(
    selected: Boolean,
    label: String,
    icon: @Composable () -> Unit,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        modifier = modifier.height(48.dp),
        shape = RoundedCornerShape(12.dp),
        colors = ButtonDefaults.buttonColors(
            containerColor = if (selected) GoldMetallic else NavyCard,
            contentColor = if (selected) NavyDeep else IvoryWhite
        ),
        border = if (selected) null else BorderStroke(1.dp, NavyOutline),
        contentPadding = PaddingValues(horizontal = 10.dp)
    ) {
        icon()
        Spacer(Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = FontWeight.Bold
        )
    }
}

@Composable
fun GameStatusBanner(
    status: GameStatus,
    strings: LocalizedStrings
) {
    val (label, bg, fg) = when (status) {
        GameStatus.CHECK -> Triple(strings.checkStatus, GoldContainer, GoldBright)
        GameStatus.CHECKMATE -> Triple(strings.checkmateStatus, DeepRedContainer, DeepRedBright)
        GameStatus.STALEMATE -> Triple(strings.stalemateStatus, NavyElevated, LightGrayText)
        GameStatus.DRAW_FIFTY_MOVE,
        GameStatus.DRAW_INSUFFICIENT_MATERIAL,
        GameStatus.DRAW_THREEFOLD -> Triple(strings.drawStatus, NavyElevated, LightGrayText)
        GameStatus.ONGOING -> return
    }
    Surface(
        color = bg,
        shape = RoundedCornerShape(10.dp),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.6f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = fg,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun MoveSequenceGrid(
    trap: TrapItem,
    playedSequence: List<PlayedMoveResult>,
    currentPly: Int,
    language: AppLanguage,
    onSelectPly: (Int) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = NavyCard),
        border = BorderStroke(1.dp, NavyOutline)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                trap.moves.forEachIndexed { idx, step ->
                    val plyNumber = idx + 1
                    val isSelected = currentPly == plyNumber
                    val moveNumPrefix = if (idx % 2 == 0) "${idx / 2 + 1}." else ""
                    val sanDisplay = playedSequence.getOrNull(idx)?.san ?: step.san
                    Surface(
                        color = if (isSelected) GoldMetallic else NavySurface,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(
                            1.dp,
                            if (isSelected) GoldBright else NavyOutline
                        ),
                        modifier = Modifier
                            .testTag("move_chip_$plyNumber")
                            .clickable { onSelectPly(plyNumber) }
                    ) {
                        LtrNotationText(
                            text = "$moveNumPrefix$sanDisplay",
                            color = if (isSelected) NavyDeep else IvoryWhite,
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            // Full move-by-move explanations list
            trap.moves.forEachIndexed { idx, step ->
                val ply = idx + 1
                val isCurrent = currentPly == ply
                val moveLabel = "${idx / 2 + 1}${if (idx % 2 == 0) "." else "..."} ${playedSequence.getOrNull(idx)?.san ?: step.san}"
                val explanation = if (language == AppLanguage.FA) step.explanationFa else step.explanationEn
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(10.dp))
                        .background(if (isCurrent) GoldContainer else Color.Transparent)
                        .clickable { onSelectPly(ply) }
                        .padding(horizontal = 8.dp, vertical = 6.dp),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.Top
                ) {
                    LtrNotationText(
                        text = moveLabel,
                        color = if (isCurrent) GoldBright else GoldMetallic,
                        style = MaterialTheme.typography.labelLarge
                    )
                    Text(
                        text = explanation,
                        style = MaterialTheme.typography.bodySmall,
                        color = if (isCurrent) IvoryWhite else LightGrayText,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
fun TacticalAnalysisCard(
    title: String,
    movesNotation: String? = null,
    body: String,
    accentColor: Color = GoldMetallic
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = NavyCard),
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.4f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = accentColor,
                fontWeight = FontWeight.Bold
            )
            if (!movesNotation.isNullOrBlank()) {
                Surface(
                    color = NavySurface,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, NavyOutline)
                ) {
                    LtrNotationText(
                        text = movesNotation,
                        color = GoldBright,
                        style = MaterialTheme.typography.bodySmall,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
            Text(
                text = body,
                style = MaterialTheme.typography.bodyMedium,
                color = LightGrayText
            )
        }
    }
}
