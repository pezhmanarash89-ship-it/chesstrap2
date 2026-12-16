package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.automirrored.filled.MenuBook
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.chess.ChessEngine
import com.example.data.AppLanguage
import com.example.data.CategorySummary
import com.example.data.OpeningWithStats
import com.example.ui.LocalizedStrings
import com.example.ui.components.CategoryChessIllustration
import com.example.ui.components.DifficultyBadge
import com.example.ui.components.LtrNotationText
import com.example.ui.components.MiniChessboardPreview
import com.example.ui.components.SectionHeader
import com.example.ui.theme.CreamCtaBg
import com.example.ui.theme.CreamCtaText
import com.example.ui.theme.DeepRedContainer
import com.example.ui.theme.EmeraldContainer
import com.example.ui.theme.EmeraldUnlocked
import com.example.ui.theme.ForestGreenHeroEnd
import com.example.ui.theme.ForestGreenHeroStart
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
import kotlinx.coroutines.launch

@Composable
fun HomeScreen(
    categories: List<CategorySummary>,
    homeQuery: String,
    matchingOpenings: List<OpeningWithStats>,
    featuredOpening: OpeningWithStats?,
    totalOpeningsCount: Int,
    totalTrapsCount: Int,
    studiedTrapsCount: Int,
    masteredTrapsCount: Int,
    isPremiumActivated: Boolean,
    language: AppLanguage,
    strings: LocalizedStrings,
    onQueryChange: (String) -> Unit,
    onToggleLanguage: () -> Unit,
    onCategoryClick: (String) -> Unit,
    onOpeningClick: (String) -> Unit,
    onOpenSearch: () -> Unit,
    onOpenActivation: () -> Unit,
    onImportJsonClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val listState = rememberLazyListState()
    val coroutineScope = rememberCoroutineScope()

    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(NavyDeep),
        contentAlignment = Alignment.TopCenter
    ) {
        val isWide = maxWidth >= 840.dp
        val categoryRows = if (isWide) categories.chunked(2) else categories.map { listOf(it) }

        LazyColumn(
            state = listState,
            modifier = Modifier
                .widthIn(max = 1040.dp)
                .fillMaxSize()
                .testTag("home_screen_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Top Bar (Dark Charcoal minimal bar like Screenshot 2)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        IconButton(
                            onClick = onOpenActivation,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("home_top_activation_button")
                        ) {
                            Icon(
                                imageVector = if (isPremiumActivated) Icons.Filled.Verified else Icons.Filled.Key,
                                contentDescription = strings.enterActivationCode,
                                tint = if (isPremiumActivated) GoldBright else LightGrayText
                            )
                        }
                        IconButton(
                            onClick = onOpenSearch,
                            modifier = Modifier
                                .size(48.dp)
                                .testTag("home_search_filter_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FilterList,
                                contentDescription = strings.searchAndFilters,
                                tint = LightGrayText
                            )
                        }
                    }

                    Text(
                        text = strings.appTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = IvoryWhite,
                        fontWeight = FontWeight.Bold
                    )

                    OutlinedButton(
                        onClick = onToggleLanguage,
                        modifier = Modifier.testTag("language_toggle_button"),
                        shape = RoundedCornerShape(10.dp),
                        border = BorderStroke(1.dp, NavyOutline),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = NavyCard,
                            contentColor = GoldBright
                        ),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Filled.Language,
                            contentDescription = strings.languageToggleLabel,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(Modifier.width(5.dp))
                        Text(
                            text = strings.languageToggleLabel,
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                }
            }

            // Forest-Green Hero Card with subtle checkered watermark & Cream CTA Pill (Screenshot 2)
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, GoldBright.copy(alpha = 0.2f)),
                    colors = CardDefaults.cardColors(containerColor = ForestGreenHeroEnd)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(
                                Brush.linearGradient(
                                    colors = listOf(ForestGreenHeroStart, ForestGreenHeroEnd)
                                )
                            )
                    ) {
                        // Subtle decorative chessboard grid watermark
                        Canvas(modifier = Modifier.matchParentSize()) {
                            val cell = 38.dp.toPx()
                            val cols = (size.width / cell).toInt() + 1
                            val rows = (size.height / cell).toInt() + 1
                            for (r in 0..rows) {
                                for (c in 0..cols) {
                                    if ((r + c) % 2 == 0) {
                                        drawRect(
                                            color = Color.White.copy(alpha = 0.04f),
                                            topLeft = Offset(c * cell, r * cell),
                                            size = Size(cell, cell)
                                        )
                                    }
                                }
                            }
                        }

                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(18.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = strings.appTitle,
                                style = MaterialTheme.typography.headlineSmall,
                                color = IvoryWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = strings.appSubtitle,
                                style = MaterialTheme.typography.bodyMedium,
                                color = IvoryWhite.copy(alpha = 0.88f)
                            )

                            if (featuredOpening != null) {
                                val featuredName = if (language == AppLanguage.FA) {
                                    featuredOpening.nameFa
                                } else {
                                    featuredOpening.nameEn
                                }
                                Button(
                                    onClick = { onOpeningClick(featuredOpening.id) },
                                    modifier = Modifier
                                        .fillMaxWidth()
                                        .height(48.dp)
                                        .testTag("hero_featured_cta_button"),
                                    shape = RoundedCornerShape(24.dp),
                                    colors = ButtonDefaults.buttonColors(
                                        containerColor = CreamCtaBg,
                                        contentColor = CreamCtaText
                                    )
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.PlayArrow,
                                        contentDescription = null,
                                        modifier = Modifier.size(20.dp)
                                    )
                                    Spacer(Modifier.width(6.dp))
                                    Text(
                                        text = "${strings.continueOpeningPrefix} $featuredName",
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.Bold,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                        }
                    }
                }
            }

            // Quick Access 3 Cards Row (Screenshot 2: "دسترسی سریع")
            item {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(
                        text = strings.quickAccessTitle,
                        style = MaterialTheme.typography.titleMedium,
                        color = IvoryWhite,
                        fontWeight = FontWeight.Bold
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        QuickAccessTile(
                            icon = Icons.AutoMirrored.Filled.MenuBook,
                            title = strings.openingsTabLabel,
                            subtitle = strings.openingsCountLabel(totalOpeningsCount),
                            onClick = {
                                coroutineScope.launch {
                                    listState.animateScrollToItem(6)
                                }
                            },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("quick_openings_tile")
                        )
                        QuickAccessTile(
                            icon = Icons.Filled.Bolt,
                            title = strings.trapsTabLabel,
                            subtitle = strings.trapsCountLabel(totalTrapsCount),
                            onClick = onOpenSearch,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("open_full_search_button")
                        )
                        QuickAccessTile(
                            icon = Icons.Filled.UploadFile,
                            title = strings.importTrapsJson,
                            subtitle = strings.offlineReadyBadge,
                            onClick = onImportJsonClick,
                            modifier = Modifier
                                .weight(1f)
                                .testTag("import_json_button")
                        )
                    }
                }
            }

            // Progress Summary Card (Screenshot 2: "خلاصه پیشرفت شما")
            item {
                val progress = if (totalTrapsCount > 0) {
                    (studiedTrapsCount.toFloat() / totalTrapsCount.toFloat()).coerceIn(0f, 1f)
                } else 0f

                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(18.dp),
                    colors = CardDefaults.cardColors(containerColor = NavyCard),
                    border = BorderStroke(1.dp, NavyOutline)
                ) {
                    Column(
                        modifier = Modifier.padding(16.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = strings.progressSummaryTitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = IvoryWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Surface(
                                color = if (isPremiumActivated) EmeraldContainer else GoldContainer,
                                shape = RoundedCornerShape(50),
                                border = BorderStroke(1.dp, GoldMetallic.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    text = if (isPremiumActivated) strings.premiumActivatedBadge else strings.freeBadge,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = GoldBright,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        // Lime-green progress bar
                        Box(
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(8.dp)
                                .clip(RoundedCornerShape(50))
                                .background(NavyElevated)
                        ) {
                            Box(
                                modifier = Modifier
                                    .fillMaxHeight()
                                    .fillMaxWidth(progress.coerceAtLeast(0.04f))
                                    .clip(RoundedCornerShape(50))
                                    .background(GoldMetallic)
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(
                                text = strings.studiedTrapsCount(studiedTrapsCount, totalTrapsCount),
                                style = MaterialTheme.typography.bodySmall,
                                color = LightGrayText
                            )
                            Text(
                                text = strings.masteredTrapsCount(masteredTrapsCount, totalTrapsCount),
                                style = MaterialTheme.typography.bodySmall,
                                color = GoldBright
                            )
                        }
                    }
                }
            }

            // Featured Opening Card with Live Mini Chessboard Preview (Screenshot 2: "درس روزانه")
            if (featuredOpening != null) {
                item {
                    val featuredBoard = remember(featuredOpening.id) {
                        val moves = ChessEngine.playOpeningLine(featuredOpening.mainMoves)
                        moves.lastOrNull()?.stateAfter ?: ChessEngine.initialBoard()
                    }
                    val fName = if (language == AppLanguage.FA) featuredOpening.nameFa else featuredOpening.nameEn
                    val fDesc = if (language == AppLanguage.FA) featuredOpening.descriptionFa else featuredOpening.descriptionEn

                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("featured_opening_card")
                            .clickable { onOpeningClick(featuredOpening.id) },
                        shape = RoundedCornerShape(18.dp),
                        colors = CardDefaults.cardColors(containerColor = NavyCard),
                        border = BorderStroke(1.dp, NavyOutline)
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(14.dp)
                        ) {
                            Column(
                                modifier = Modifier.weight(1f),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Filled.AutoAwesome,
                                        contentDescription = null,
                                        tint = GoldBright,
                                        modifier = Modifier.size(16.dp)
                                    )
                                    Text(
                                        text = strings.featuredOpeningTitle,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = GoldBright,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                                Text(
                                    text = fName,
                                    style = MaterialTheme.typography.titleMedium,
                                    color = IvoryWhite,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = fDesc,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LightGrayText,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Surface(
                                        color = GoldContainer,
                                        shape = RoundedCornerShape(8.dp)
                                    ) {
                                        Text(
                                            text = featuredOpening.ecoCode,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = GoldBright,
                                            fontWeight = FontWeight.Bold,
                                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                        )
                                    }
                                    DifficultyBadge(difficulty = featuredOpening.difficulty, language = language)
                                }
                            }

                            MiniChessboardPreview(
                                boardState = featuredBoard,
                                modifier = Modifier.size(108.dp)
                            )
                        }
                    }
                }
            }

            // Premium Activation Banner OR Activated Status Strip
            item {
                if (!isPremiumActivated) {
                    Card(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_unlock_banner_card")
                            .clickable(onClick = onOpenActivation),
                        shape = RoundedCornerShape(16.dp),
                        colors = CardDefaults.cardColors(containerColor = DeepRedContainer),
                        border = BorderStroke(1.dp, GoldMetallic.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(14.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Image(
                                painter = painterResource(id = R.drawable.img_premium_crest),
                                contentDescription = strings.unlockPremiumTitle,
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .size(48.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.unlockPremiumTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = IvoryWhite,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = strings.unlockPremiumSubtitle,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = LightGrayText,
                                    maxLines = 2,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Button(
                                onClick = onOpenActivation,
                                modifier = Modifier.testTag("home_activate_button"),
                                colors = ButtonDefaults.buttonColors(
                                    containerColor = GoldMetallic,
                                    contentColor = NavyDeep
                                ),
                                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Key,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(Modifier.width(4.dp))
                                Text(
                                    text = strings.activateNow,
                                    style = MaterialTheme.typography.labelLarge,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                } else {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_premium_active_banner"),
                        shape = RoundedCornerShape(14.dp),
                        color = EmeraldContainer,
                        border = BorderStroke(1.dp, EmeraldUnlocked.copy(alpha = 0.45f))
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Verified,
                                contentDescription = strings.premiumActivatedBadge,
                                tint = EmeraldUnlocked,
                                modifier = Modifier.size(20.dp)
                            )
                            Text(
                                text = strings.premiumActiveBanner,
                                style = MaterialTheme.typography.bodySmall,
                                color = IvoryWhite
                            )
                        }
                    }
                }
            }

            // Opening Search Input
            item {
                OutlinedTextField(
                    value = homeQuery,
                    onValueChange = onQueryChange,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("home_opening_search_input"),
                    placeholder = {
                        Text(
                            text = strings.searchOpeningsPlaceholder,
                            color = MutedSlateText
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Filled.Search,
                            contentDescription = strings.searchOpeningsPlaceholder,
                            tint = GoldMetallic
                        )
                    },
                    trailingIcon = {
                        if (homeQuery.isNotEmpty()) {
                            IconButton(
                                onClick = { onQueryChange("") },
                                modifier = Modifier.testTag("home_search_clear_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Filled.Close,
                                    contentDescription = "Clear",
                                    tint = LightGrayText
                                )
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = GoldMetallic,
                        unfocusedBorderColor = NavyOutline,
                        focusedContainerColor = NavySurface,
                        unfocusedContainerColor = NavySurface,
                        focusedTextColor = IvoryWhite,
                        unfocusedTextColor = IvoryWhite
                    )
                )
            }

            // Direct Opening Search Results if query is non-empty
            if (homeQuery.isNotBlank()) {
                if (matchingOpenings.isEmpty()) {
                    item {
                        Card(
                            modifier = Modifier.fillMaxWidth(),
                            colors = CardDefaults.cardColors(containerColor = NavyCard),
                            border = BorderStroke(1.dp, NavyOutline)
                        ) {
                            Text(
                                text = strings.noOpeningsFound,
                                style = MaterialTheme.typography.bodyMedium,
                                color = LightGrayText,
                                modifier = Modifier.padding(16.dp)
                            )
                        }
                    }
                } else {
                    items(matchingOpenings, key = { "search_${it.id}" }) { opening ->
                        HomeOpeningSearchResultCard(
                            opening = opening,
                            language = language,
                            strings = strings,
                            onClick = { onOpeningClick(opening.id) }
                        )
                    }
                }
            }

            // 8 Opening Classifications Header
            item {
                SectionHeader(title = strings.openingCategoriesTitle)
            }

            // 8 Opening Category Cards
            items(categoryRows) { rowItems ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    rowItems.forEach { category ->
                        CategoryCard(
                            category = category,
                            language = language,
                            strings = strings,
                            isPremiumActivated = isPremiumActivated,
                            onClick = { onCategoryClick(category.id) },
                            modifier = Modifier.weight(1f)
                        )
                    }
                    if (isWide && rowItems.size == 1) {
                        Spacer(Modifier.weight(1f))
                    }
                }
            }

            item { Spacer(Modifier.height(16.dp)) }
        }
    }
}

@Composable
private fun QuickAccessTile(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        modifier = modifier.clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = NavyCard),
        border = BorderStroke(1.dp, NavyOutline)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 14.dp, horizontal = 10.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(GoldContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = GoldBright,
                    modifier = Modifier.size(22.dp)
                )
            }
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = IvoryWhite,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.labelSmall,
                color = MutedSlateText,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun StatPill(text: String, bg: Color, fg: Color) {
    Surface(
        color = bg,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.25f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
        )
    }
}

@Composable
private fun HomeOpeningSearchResultCard(
    opening: OpeningWithStats,
    language: AppLanguage,
    strings: LocalizedStrings,
    onClick: () -> Unit
) {
    val primaryName = if (language == AppLanguage.FA) opening.nameFa else opening.nameEn
    val secondaryName = if (language == AppLanguage.FA) opening.nameEn else opening.nameFa
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .testTag("home_opening_result_${opening.id}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        colors = CardDefaults.cardColors(containerColor = NavyCard),
        border = BorderStroke(1.dp, GoldMetallic.copy(alpha = 0.45f))
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Surface(color = GoldContainer, shape = RoundedCornerShape(6.dp)) {
                        Text(
                            text = opening.ecoCode,
                            style = MaterialTheme.typography.labelSmall,
                            color = GoldBright,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 3.dp)
                        )
                    }
                    Text(
                        text = primaryName,
                        style = MaterialTheme.typography.titleSmall,
                        color = IvoryWhite,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = secondaryName,
                    style = MaterialTheme.typography.bodySmall,
                    color = MutedSlateText
                )
                Spacer(Modifier.height(4.dp))
                LtrNotationText(text = opening.mainMoves, color = GoldMetallic)
            }
            Spacer(Modifier.width(8.dp))
            Column(horizontalAlignment = Alignment.End) {
                DifficultyBadge(difficulty = opening.difficulty, language = language)
                Spacer(Modifier.height(6.dp))
                Text(
                    text = strings.trapsCountLabel(opening.trapCount),
                    style = MaterialTheme.typography.labelSmall,
                    color = LightGrayText
                )
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoryCard(
    category: CategorySummary,
    language: AppLanguage,
    strings: LocalizedStrings,
    isPremiumActivated: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val name = if (language == AppLanguage.FA) category.nameFa else category.nameEn
    val desc = if (language == AppLanguage.FA) category.descriptionFa else category.descriptionEn

    Card(
        modifier = modifier
            .fillMaxWidth()
            .testTag("category_card_${category.id}")
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = NavyCard),
        border = BorderStroke(1.dp, NavyOutline)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            CategoryChessIllustration(categoryId = category.id)

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = name,
                        style = MaterialTheme.typography.titleMedium,
                        color = IvoryWhite,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.weight(1f)
                    )
                    LtrNotationText(
                        text = category.representativeMoves,
                        color = GoldBright,
                        style = MaterialTheme.typography.labelMedium
                    )
                }

                Text(
                    text = desc,
                    style = MaterialTheme.typography.bodySmall,
                    color = LightGrayText,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    StatPill(
                        text = strings.openingsCountLabel(category.openingCount),
                        bg = NavyElevated,
                        fg = GoldBright
                    )
                    StatPill(
                        text = strings.trapsCountLabel(category.trapCount),
                        bg = NavySurface,
                        fg = LightGrayText
                    )
                    if (!isPremiumActivated && category.freeTrapCount > 0) {
                        StatPill(
                            text = strings.freeCountLabel(category.freeTrapCount),
                            bg = EmeraldContainer,
                            fg = GoldBright
                        )
                    }
                }
            }

            Icon(
                imageVector = Icons.AutoMirrored.Filled.KeyboardArrowRight,
                contentDescription = name,
                tint = GoldMetallic,
                modifier = Modifier.size(24.dp)
            )
        }
    }
}
