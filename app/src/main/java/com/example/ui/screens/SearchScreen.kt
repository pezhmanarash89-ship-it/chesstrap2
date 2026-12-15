package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import com.example.data.AppLanguage
import com.example.data.DifficultyLevel
import com.example.data.TacticalTheme
import com.example.data.TrapItem
import com.example.ui.AccessFilter
import com.example.ui.LocalizedStrings
import com.example.ui.SearchFilterState
import com.example.ui.components.ChessTrapTopBar
import com.example.ui.components.TrapCard
import com.example.ui.theme.GoldBright
import com.example.ui.theme.GoldContainer
import com.example.ui.theme.GoldMetallic
import com.example.ui.theme.IvoryWhite
import com.example.ui.theme.LightGrayText
import com.example.ui.theme.MutedSlateText
import com.example.ui.theme.NavyCard
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyOutline
import com.example.ui.theme.NavySurface

@Composable
fun SearchScreen(
    filters: SearchFilterState,
    results: List<TrapItem>,
    language: AppLanguage,
    strings: LocalizedStrings,
    onBack: () -> Unit,
    onFiltersChange: ((SearchFilterState) -> SearchFilterState) -> Unit,
    onResetFilters: () -> Unit,
    onTrapClick: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = NavyDeep,
        topBar = {
            ChessTrapTopBar(
                title = strings.searchAndFilters,
                strings = strings,
                onBack = onBack,
                actions = {
                    TextButton(
                        onClick = onResetFilters,
                        modifier = Modifier.testTag("search_reset_button")
                    ) {
                        Text(strings.allFilter, color = GoldBright)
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
            LazyColumn(
                modifier = Modifier
                    .widthIn(max = 920.dp)
                    .fillMaxSize()
                    .testTag("search_results_list"),
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                item {
                    OutlinedTextField(
                        value = filters.query,
                        onValueChange = { q -> onFiltersChange { it.copy(query = q) } },
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_query_input"),
                        placeholder = {
                            Text(strings.searchAllPlaceholder, color = MutedSlateText)
                        },
                        leadingIcon = {
                            Icon(Icons.Filled.Search, contentDescription = null, tint = GoldMetallic)
                        },
                        trailingIcon = {
                            if (filters.query.isNotEmpty()) {
                                IconButton(onClick = { onFiltersChange { it.copy(query = "") } }) {
                                    Icon(Icons.Filled.Close, contentDescription = "Clear", tint = LightGrayText)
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

                // Difficulty & Side & Access & Favorites filter chips
                item {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = "${strings.difficultyLabel} & ${strings.accessLabel}",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldMetallic
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            DifficultyLevel.entries.forEach { diff ->
                                val selected = filters.difficulty == diff
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        onFiltersChange {
                                            it.copy(difficulty = if (selected) null else diff)
                                        }
                                    },
                                    label = { Text(if (language == AppLanguage.FA) diff.labelFa else diff.labelEn) },
                                    modifier = Modifier.testTag("filter_diff_${diff.name.lowercase()}"),
                                    colors = chessFilterChipColors(),
                                    border = chessChipBorder(selected)
                                )
                            }

                            listOf(
                                AccessFilter.FREE_ONLY to strings.freeOnlyFilter,
                                AccessFilter.LOCKED_ONLY to strings.lockedOnlyFilter
                            ).forEach { (access, label) ->
                                val selected = filters.access == access
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        onFiltersChange {
                                            it.copy(access = if (selected) AccessFilter.ALL else access)
                                        }
                                    },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag("filter_access_${access.name.lowercase()}"),
                                    colors = chessFilterChipColors(),
                                    border = chessChipBorder(selected)
                                )
                            }

                            FilterChip(
                                selected = filters.favoritesOnly,
                                onClick = {
                                    onFiltersChange { it.copy(favoritesOnly = !it.favoritesOnly) }
                                },
                                label = { Text(strings.favoritesOnlyFilter) },
                                modifier = Modifier.testTag("filter_favorites"),
                                colors = chessFilterChipColors(),
                                border = chessChipBorder(filters.favoritesOnly)
                            )
                        }

                        Text(
                            text = "${strings.sideLabel} & ${strings.tacticalThemeLabel}",
                            style = MaterialTheme.typography.labelMedium,
                            color = GoldMetallic
                        )
                        Row(
                            modifier = Modifier.horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            listOf("WHITE" to strings.whiteSide, "BLACK" to strings.blackSide).forEach { (code, label) ->
                                val selected = filters.side == code
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        onFiltersChange { it.copy(side = if (selected) null else code) }
                                    },
                                    label = { Text(label) },
                                    modifier = Modifier.testTag("filter_side_${code.lowercase()}"),
                                    colors = chessFilterChipColors(),
                                    border = chessChipBorder(selected)
                                )
                            }

                            TacticalTheme.entries.forEach { theme ->
                                val selected = filters.theme == theme
                                FilterChip(
                                    selected = selected,
                                    onClick = {
                                        onFiltersChange { it.copy(theme = if (selected) null else theme) }
                                    },
                                    label = { Text(if (language == AppLanguage.FA) theme.labelFa else theme.labelEn) },
                                    modifier = Modifier.testTag("filter_theme_${theme.name.lowercase()}"),
                                    colors = chessFilterChipColors(),
                                    border = chessChipBorder(selected)
                                )
                            }
                        }
                    }
                }

                item {
                    Text(
                        text = strings.trapsCountLabel(results.size),
                        style = MaterialTheme.typography.labelLarge,
                        color = GoldBright
                    )
                }

                if (results.isEmpty()) {
                    item {
                        Text(
                            text = strings.noTrapsFound,
                            style = MaterialTheme.typography.bodyMedium,
                            color = LightGrayText,
                            modifier = Modifier.padding(vertical = 12.dp)
                        )
                    }
                } else {
                    items(results, key = { it.id }) { trap ->
                        TrapCard(
                            trap = trap,
                            language = language,
                            strings = strings,
                            showOpeningName = true,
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
private fun chessFilterChipColors() = FilterChipDefaults.filterChipColors(
    containerColor = NavyCard,
    labelColor = LightGrayText,
    selectedContainerColor = GoldContainer,
    selectedLabelColor = GoldBright
)

@Composable
private fun chessChipBorder(selected: Boolean) = BorderStroke(
    width = 1.dp,
    color = if (selected) GoldMetallic else NavyOutline
)
