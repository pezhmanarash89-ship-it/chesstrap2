package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.FilterList
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.Language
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
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.AppLanguage
import com.example.data.CategorySummary
import com.example.data.OpeningWithStats
import com.example.ui.LocalizedStrings
import com.example.ui.components.CategoryChessIllustration
import com.example.ui.components.DifficultyBadge
import com.example.ui.components.LtrNotationText
import com.example.ui.components.SectionHeader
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
fun HomeScreen(
    categories: List<CategorySummary>,
    homeQuery: String,
    matchingOpenings: List<OpeningWithStats>,
    totalOpeningsCount: Int,
    totalTrapsCount: Int,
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
    BoxWithConstraints(
        modifier = modifier
            .fillMaxSize()
            .background(NavyDeep),
        contentAlignment = Alignment.TopCenter
    ) {
        val isWide = maxWidth >= 840.dp
        val categoryRows = if (isWide) categories.chunked(2) else categories.map { listOf(it) }

        LazyColumn(
            modifier = Modifier
                .widthIn(max = 1040.dp)
                .fillMaxSize()
                .testTag("home_screen_list"),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 12.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            // Top Brand Bar
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = strings.appTitle,
                            style = MaterialTheme.typography.headlineMedium,
                            color = GoldBright,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = strings.offlineReadyBadge,
                            style = MaterialTheme.typography.labelSmall,
                            color = EmeraldUnlocked
                        )
                    }
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = onToggleLanguage,
                            modifier = Modifier.testTag("language_toggle_button"),
                            border = BorderStroke(1.dp, GoldMetallic.copy(alpha = 0.7f)),
                            colors = ButtonDefaults.outlinedButtonColors(contentColor = GoldBright),
                            contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Language,
                                contentDescription = strings.languageToggleLabel,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = strings.languageToggleLabel,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        IconButton(
                            onClick = onOpenSearch,
                            modifier = Modifier
                                .size(48.dp)
                                .clip(CircleShape)
                                .background(NavyCard)
                                .testTag("home_search_filter_button")
                        ) {
                            Icon(
                                imageVector = Icons.Filled.FilterList,
                                contentDescription = strings.searchAndFilters,
                                tint = GoldBright
                            )
                        }
                    }
                }
            }

            // Hero Banner
            item {
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(20.dp),
                    border = BorderStroke(1.dp, GoldMetallic.copy(alpha = 0.45f)),
                    colors = CardDefaults.cardColors(containerColor = NavyCard)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(176.dp)
                    ) {
                        Image(
                            painter = painterResource(id = R.drawable.img_hero_chess),
                            contentDescription = strings.appTitle,
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.fillMaxSize()
                        )
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(
                                    Brush.verticalGradient(
                                        colors = listOf(
                                            NavyDeep.copy(alpha = 0.35f),
                                            NavyDeep.copy(alpha = 0.88f)
                                        )
                                    )
                                )
                        )
                        Column(
                            modifier = Modifier
                                .fillMaxSize()
                                .padding(16.dp),
                            verticalArrangement = Arrangement.Bottom
                        ) {
                            Text(
                                text = strings.appSubtitle,
                                style = MaterialTheme.typography.titleMedium,
                                color = IvoryWhite,
                                fontWeight = FontWeight.Bold
                            )
                            Spacer(Modifier.height(10.dp))
                            FlowRow(
                                horizontalArrangement = Arrangement.spacedBy(8.dp),
                                verticalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                StatPill(
                                    text = strings.openingsCountLabel(totalOpeningsCount),
                                    bg = NavyElevated.copy(alpha = 0.92f),
                                    fg = GoldBright
                                )
                                StatPill(
                                    text = strings.trapsCountLabel(totalTrapsCount),
                                    bg = NavyElevated.copy(alpha = 0.92f),
                                    fg = IvoryWhite
                                )
                                StatPill(
                                    text = if (isPremiumActivated) strings.premiumActivatedBadge else strings.freeBadge,
                                    bg = if (isPremiumActivated) EmeraldContainer else GoldContainer,
                                    fg = if (isPremiumActivated) EmeraldUnlocked else GoldBright
                                )
                            }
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
                        border = BorderStroke(1.dp, GoldMetallic.copy(alpha = 0.5f))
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
                                    .size(52.dp)
                                    .clip(RoundedCornerShape(12.dp))
                            )
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = strings.unlockPremiumTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = GoldBright,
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

            // Quick Actions Row (Full Trap Search & Expandable JSON Import)
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedButton(
                        onClick = onOpenSearch,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("open_full_search_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, NavyOutline),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = NavyCard,
                            contentColor = IvoryWhite
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.FilterList,
                            contentDescription = null,
                            tint = GoldBright,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = strings.searchAndFilters,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    OutlinedButton(
                        onClick = onImportJsonClick,
                        modifier = Modifier
                            .weight(1f)
                            .testTag("import_json_button"),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, NavyOutline),
                        colors = ButtonDefaults.outlinedButtonColors(
                            containerColor = NavyCard,
                            contentColor = IvoryWhite
                        )
                    ) {
                        Icon(
                            imageVector = Icons.Filled.UploadFile,
                            contentDescription = null,
                            tint = GoldMetallic,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(Modifier.width(6.dp))
                        Text(
                            text = strings.importTrapsJson,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }

            // Opening Search Field on Home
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

            // Section Title: 8 Opening Categories
            item {
                SectionHeader(title = strings.openingCategoriesTitle)
            }

            // 8 Category Cards (1-column on phone, 2-column grid on tablets)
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
private fun StatPill(text: String, bg: Color, fg: Color) {
    Surface(
        color = bg,
        shape = RoundedCornerShape(50),
        border = BorderStroke(1.dp, fg.copy(alpha = 0.3f))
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
                            fg = EmeraldUnlocked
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
