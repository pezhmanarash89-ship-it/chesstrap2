package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.OpeningWithStats
import com.example.data.TrapItem
import com.example.ui.LocalizedStrings
import com.example.ui.components.ChessTrapTopBar
import com.example.ui.components.DifficultyBadge
import com.example.ui.components.LtrNotationText
import com.example.ui.components.SectionHeader
import com.example.ui.components.TrapCard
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
            if (opening == null) return@Box

            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 920.dp)
                    .fillMaxSize()
                    .testTag("opening_detail_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                // Header card showing BOTH Persian and English names, ECO, difficulty, traps count, main moves
                item {
                    Card(
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = NavyCard),
                        border = BorderStroke(1.dp, GoldMetallic.copy(alpha = 0.55f))
                    ) {
                        Column(
                            modifier = Modifier.padding(16.dp),
                            verticalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Text(
                                text = opening.nameEn,
                                style = MaterialTheme.typography.headlineSmall,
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
                                Surface(
                                    color = GoldContainer,
                                    shape = RoundedCornerShape(8.dp),
                                    border = BorderStroke(1.dp, GoldMetallic.copy(alpha = 0.5f))
                                ) {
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
                                        fontWeight = FontWeight.SemiBold,
                                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                                    )
                                }
                            }

                            Surface(
                                color = NavySurface,
                                shape = RoundedCornerShape(10.dp),
                                border = BorderStroke(1.dp, NavyOutline),
                                modifier = Modifier.fillMaxWidth()
                            ) {
                                Column(modifier = Modifier.padding(12.dp)) {
                                    Text(
                                        text = strings.mainMovesLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MutedSlateText
                                    )
                                    Spacer(Modifier.height(4.dp))
                                    LtrNotationText(
                                        text = opening.mainMoves,
                                        color = GoldBright,
                                        style = MaterialTheme.typography.bodyMedium
                                    )
                                }
                            }
                        }
                    }
                }

                // Historical Background
                item {
                    OpeningTextBlock(
                        title = strings.historyTitle,
                        body = if (language == AppLanguage.FA) opening.historyFa else opening.historyEn
                    )
                }

                // Description
                item {
                    OpeningTextBlock(
                        title = strings.descriptionTitle,
                        body = if (language == AppLanguage.FA) opening.descriptionFa else opening.descriptionEn
                    )
                }

                // Main Strategic Ideas
                item {
                    OpeningTextBlock(
                        title = strings.strategicIdeasTitle,
                        body = if (language == AppLanguage.FA) opening.strategicIdeasFa else opening.strategicIdeasEn
                    )
                }

                // Important Variations
                if (opening.variations.isNotEmpty()) {
                    item {
                        SectionHeader(title = strings.importantVariationsTitle)
                    }
                    items(opening.variations) { variation ->
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(12.dp),
                            colors = CardDefaults.cardColors(containerColor = NavySurface),
                            border = BorderStroke(1.dp, NavyOutline)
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

                // Related Traps Header
                item {
                    Spacer(Modifier.height(4.dp))
                    SectionHeader(
                        title = "${strings.relatedTrapsTitle} (${traps.size})"
                    )
                }

                if (traps.isEmpty()) {
                    item {
                        Text(
                            text = strings.noTrapsFound,
                            style = MaterialTheme.typography.bodyMedium,
                            color = LightGrayText
                        )
                    }
                } else {
                    items(traps, key = { it.id }) { trap ->
                        TrapCard(
                            trap = trap,
                            language = language,
                            strings = strings,
                            showOpeningName = false,
                            onClick = { onTrapClick(trap.id) }
                        )
                    }
                }

                item { Spacer(Modifier.height(20.dp)) }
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
