package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.CategorySummary
import com.example.data.OpeningWithStats
import com.example.ui.LocalizedStrings
import com.example.ui.components.CategoryChessIllustration
import com.example.ui.components.ChessTrapTopBar
import com.example.ui.components.DifficultyBadge
import com.example.ui.components.LtrNotationText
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

@Composable
fun CategoryOpeningsScreen(
    category: CategorySummary?,
    openings: List<OpeningWithStats>,
    language: AppLanguage,
    strings: LocalizedStrings,
    onBack: () -> Unit,
    onOpeningClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val categoryName = category?.let {
        if (language == AppLanguage.FA) it.nameFa else it.nameEn
    } ?: strings.openingCategoriesTitle

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = NavyDeep,
        topBar = {
            ChessTrapTopBar(
                title = categoryName,
                strings = strings,
                onBack = onBack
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
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 900.dp)
                    .fillMaxSize()
                    .testTag("category_openings_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                if (category != null) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(16.dp),
                            colors = CardDefaults.cardColors(containerColor = NavyCard),
                            border = BorderStroke(1.dp, GoldMetallic.copy(alpha = 0.45f))
                        ) {
                            Row(
                                modifier = Modifier.padding(16.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(14.dp)
                            ) {
                                CategoryChessIllustration(categoryId = category.id)
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = if (language == AppLanguage.FA) category.descriptionFa else category.descriptionEn,
                                        style = MaterialTheme.typography.bodyMedium,
                                        color = LightGrayText
                                    )
                                    Spacer(Modifier.height(6.dp))
                                    LtrNotationText(
                                        text = category.representativeMoves,
                                        color = GoldBright
                                    )
                                }
                            }
                        }
                    }
                }

                items(openings, key = { it.id }) { opening ->
                    OpeningListCard(
                        opening = opening,
                        language = language,
                        strings = strings,
                        onClick = { onOpeningClick(opening.id) }
                    )
                }

                item { Spacer(Modifier.height(16.dp)) }
            }
        }
    }
}

@Composable
private fun OpeningListCard(
    opening: OpeningWithStats,
    language: AppLanguage,
    strings: LocalizedStrings,
    onClick: () -> Unit
) {
    val primaryName = if (language == AppLanguage.FA) opening.nameFa else opening.nameEn
    val secondaryName = if (language == AppLanguage.FA) opening.nameEn else opening.nameFa
    val desc = if (language == AppLanguage.FA) opening.descriptionFa else opening.descriptionEn

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("opening_card_${opening.id}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = NavyCard),
        border = BorderStroke(1.dp, NavyOutline)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(
                        color = GoldContainer,
                        shape = RoundedCornerShape(8.dp),
                        border = BorderStroke(1.dp, GoldMetallic.copy(alpha = 0.5f))
                    ) {
                        Text(
                            text = opening.ecoCode,
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldBright,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                        )
                    }
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = primaryName,
                            style = MaterialTheme.typography.titleMedium,
                            color = IvoryWhite,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = secondaryName,
                            style = MaterialTheme.typography.labelSmall,
                            color = MutedSlateText
                        )
                    }
                }
                Icon(
                    imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                    contentDescription = primaryName,
                    tint = GoldMetallic,
                    modifier = Modifier.size(22.dp)
                )
            }

            LtrNotationText(
                text = opening.mainMoves,
                color = GoldBright
            )

            Text(
                text = desc,
                style = MaterialTheme.typography.bodySmall,
                color = LightGrayText,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                DifficultyBadge(difficulty = opening.difficulty, language = language)
                Surface(
                    color = NavyElevated,
                    shape = RoundedCornerShape(8.dp),
                    border = BorderStroke(1.dp, NavyOutline)
                ) {
                    Text(
                        text = strings.trapsCountLabel(opening.trapCount),
                        style = MaterialTheme.typography.labelSmall,
                        color = GoldBright,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
            }
        }
    }
}
