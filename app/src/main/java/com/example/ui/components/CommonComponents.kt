package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LockOpen
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalLayoutDirection
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.LayoutDirection
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.DifficultyLevel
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
import com.example.ui.theme.JetBrainsMonoFontFamily
import com.example.ui.theme.LightGrayText
import com.example.ui.theme.MutedSlateText
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyElevated
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.NavySurface

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ChessTrapTopBar(
    title: String,
    strings: LocalizedStrings,
    onBack: (() -> Unit)? = null,
    actions: @Composable () -> Unit = {}
) {
    TopAppBar(
        title = {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = IvoryWhite,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        },
        navigationIcon = {
            if (onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.testTag("top_bar_back_button")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = strings.backLabel,
                        tint = GoldBright
                    )
                }
            }
        },
        actions = { actions() },
        colors = TopAppBarDefaults.topAppBarColors(
            containerColor = NavyDeep,
            titleContentColor = IvoryWhite
        )
    )
}

@Composable
fun LtrNotationText(
    text: String,
    modifier: Modifier = Modifier,
    color: Color = GoldBright,
    style: androidx.compose.ui.text.TextStyle = MaterialTheme.typography.labelLarge
) {
    CompositionLocalProvider(LocalLayoutDirection provides LayoutDirection.Ltr) {
        Text(
            text = text,
            modifier = modifier,
            color = color,
            style = style.copy(fontFamily = JetBrainsMonoFontFamily)
        )
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(4.dp)
                    .height(20.dp)
                    .clip(RoundedCornerShape(2.dp))
                    .background(GoldMetallic)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = GoldBright,
                fontWeight = FontWeight.Bold
            )
        }
        trailing?.invoke()
    }
}

@Composable
fun DifficultyBadge(
    difficulty: DifficultyLevel,
    language: AppLanguage,
    modifier: Modifier = Modifier
) {
    val label = if (language == AppLanguage.FA) difficulty.labelFa else difficulty.labelEn
    val (bg, fg, borderAlpha) = when (difficulty) {
        DifficultyLevel.BEGINNER -> Triple(EmeraldContainer, GoldBright, 0.45f)
        DifficultyLevel.INTERMEDIATE -> Triple(Color(0xFF332914), Color(0xFFF3C95D), 0.45f)
        DifficultyLevel.ADVANCED -> Triple(com.example.ui.theme.BlushBadgeBg, com.example.ui.theme.BlushBadgeText, 0.0f)
    }
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(8.dp),
        border = if (borderAlpha > 0f) BorderStroke(1.dp, fg.copy(alpha = borderAlpha)) else null
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
fun SideBadge(
    side: String,
    strings: LocalizedStrings,
    modifier: Modifier = Modifier
) {
    val isWhite = side.equals("WHITE", ignoreCase = true)
    val label = if (isWhite) strings.whiteSide else strings.blackSide
    val bg = if (isWhite) IvoryWhite.copy(alpha = 0.92f) else NavyDeep
    val fg = if (isWhite) NavyDeep else GoldBright
    val border = if (isWhite) GoldMetallic else GoldMetallic.copy(alpha = 0.6f)

    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(5.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(8.dp)
                    .clip(CircleShape)
                    .background(if (isWhite) NavyDeep else GoldBright)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
fun AccessStatusBadge(
    isUnlocked: Boolean,
    isFreeByDefault: Boolean,
    strings: LocalizedStrings,
    modifier: Modifier = Modifier
) {
    val (bg, fg, label) = when {
        !isUnlocked -> Triple(DeepRedContainer, DeepRedBright, strings.lockedBadge)
        isFreeByDefault -> Triple(EmeraldContainer, EmeraldUnlocked, strings.freeBadge)
        else -> Triple(GoldContainer, GoldBright, strings.premiumActivatedBadge)
    }
    Surface(
        modifier = modifier,
        color = bg,
        shape = RoundedCornerShape(8.dp),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = if (isUnlocked) Icons.Filled.LockOpen else Icons.Filled.Lock,
                contentDescription = label,
                tint = fg,
                modifier = Modifier.size(12.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = fg,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TrapCard(
    trap: TrapItem,
    language: AppLanguage,
    strings: LocalizedStrings,
    showOpeningName: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val name = if (language == AppLanguage.FA) trap.nameFa else trap.nameEn
    val openingName = if (language == AppLanguage.FA) trap.openingNameFa else trap.openingNameEn
    val variation = if (language == AppLanguage.FA) trap.variationFa else trap.variationEn
    val shortDesc = if (language == AppLanguage.FA) trap.shortDescFa else trap.shortDescEn
    val themeLabel = if (language == AppLanguage.FA) trap.tacticalTheme.labelFa else trap.tacticalTheme.labelEn

    val borderColor = if (trap.isUnlocked) NavyOutline else DeepRed.copy(alpha = 0.55f)

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("trap_card_${trap.id}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = NavyCard),
        border = BorderStroke(1.dp, borderColor)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.Top,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.titleMedium,
                        color = IvoryWhite,
                        fontWeight = FontWeight.Bold
                    )
                    if (showOpeningName) {
                        Spacer(Modifier.height(2.dp))
                        Text(
                            text = "${trap.ecoCode} • $openingName",
                            style = MaterialTheme.typography.bodySmall,
                            color = GoldMetallic
                        )
                    }
                    if (variation.isNotBlank()) {
                        Text(
                            text = variation,
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSlateText
                        )
                    }
                }
                Spacer(Modifier.width(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (trap.isFavorite) {
                        Icon(
                            imageVector = Icons.Filled.Favorite,
                            contentDescription = strings.favoriteLabel,
                            tint = DeepRedBright,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    if (trap.isPracticed) {
                        Icon(
                            imageVector = Icons.Filled.Verified,
                            contentDescription = strings.practicedBadge,
                            tint = GoldBright,
                            modifier = Modifier.size(16.dp)
                        )
                    } else if (trap.isStudied) {
                        Icon(
                            imageVector = Icons.Filled.CheckCircle,
                            contentDescription = strings.studiedBadge,
                            tint = EmeraldUnlocked,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                    AccessStatusBadge(
                        isUnlocked = trap.isUnlocked,
                        isFreeByDefault = trap.isFreeByDefault,
                        strings = strings
                    )
                }
            }

            Text(
                text = shortDesc,
                style = MaterialTheme.typography.bodyMedium,
                color = LightGrayText,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis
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
        }
    }
}
