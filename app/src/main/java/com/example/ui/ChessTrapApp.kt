package com.example.ui

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.ui.screens.ActivationScreen
import com.example.ui.screens.CategoryOpeningsScreen
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.OpeningDetailScreen
import com.example.ui.screens.SearchScreen
import com.example.ui.screens.TrapDetailScreen
import com.example.ui.theme.ChessTrapTheme
import com.example.ui.theme.GoldMetallic
import com.example.ui.theme.NavyDeep

object ChessTrapRoutes {
    const val HOME = "home"
    const val CATEGORY = "category/{categoryId}"
    const val OPENING = "opening/{openingId}"
    const val TRAP = "trap/{trapId}"
    const val SEARCH = "search"
    const val ACTIVATION = "activation"

    fun category(categoryId: String) = "category/${Uri.encode(categoryId)}"
    fun opening(openingId: String) = "opening/${Uri.encode(openingId)}"
    fun trap(trapId: String) = "trap/${Uri.encode(trapId)}"
}

@Composable
fun ChessTrapApp(viewModel: ChessTrapViewModel) {
    val language by viewModel.appLanguage.collectAsStateWithLifecycle()
    val isSeeded by viewModel.isSeeded.collectAsStateWithLifecycle()
    val categories by viewModel.categories.collectAsStateWithLifecycle()
    val allOpenings by viewModel.allOpenings.collectAsStateWithLifecycle()
    val allTraps by viewModel.allTraps.collectAsStateWithLifecycle()
    val homeQuery by viewModel.homeQuery.collectAsStateWithLifecycle()
    val matchingHomeOpenings by viewModel.filteredHomeOpenings.collectAsStateWithLifecycle()
    val searchFilters by viewModel.searchFilters.collectAsStateWithLifecycle()
    val filteredTraps by viewModel.filteredTraps.collectAsStateWithLifecycle()
    val isPremiumActivated by viewModel.isPremiumActivated.collectAsStateWithLifecycle()
    val activationState by viewModel.activationState.collectAsStateWithLifecycle()
    val importStatus by viewModel.importStatus.collectAsStateWithLifecycle()

    val strings = remember(language) { stringsFor(language) }
    val navController = rememberNavController()
    val snackbarHostState = remember { SnackbarHostState() }

    val jsonPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.importTrapsFromUri(uri)
        }
    }

    LaunchedEffect(importStatus) {
        val msg = importStatus ?: return@LaunchedEffect
        snackbarHostState.showSnackbar(msg)
        viewModel.clearImportStatus()
    }

    ChessTrapTheme(language = language) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = NavyDeep,
            snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
            contentWindowInsets = androidx.compose.foundation.layout.WindowInsets(0, 0, 0, 0)
        ) { outerPadding ->
            if (!isSeeded && categories.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(outerPadding)
                        .background(NavyDeep),
                    contentAlignment = Alignment.Center
                ) {
                    CircularProgressIndicator(color = GoldMetallic)
                }
            } else {
                NavHost(
                    navController = navController,
                    startDestination = ChessTrapRoutes.HOME,
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(outerPadding)
                ) {
                    composable(ChessTrapRoutes.HOME) {
                        val featuredOpening = remember(allOpenings) {
                            allOpenings.firstOrNull { it.id == "slav_defense" }
                                ?: allOpenings.firstOrNull { it.id == "italian_game" }
                                ?: allOpenings.firstOrNull()
                        }
                        val studiedCount = remember(allTraps) { allTraps.count { it.isStudied } }
                        val masteredCount = remember(allTraps) { allTraps.count { it.isPracticed } }

                        HomeScreen(
                            categories = categories,
                            homeQuery = homeQuery,
                            matchingOpenings = matchingHomeOpenings,
                            featuredOpening = featuredOpening,
                            totalOpeningsCount = allOpenings.size,
                            totalTrapsCount = allTraps.size,
                            studiedTrapsCount = studiedCount,
                            masteredTrapsCount = masteredCount,
                            isPremiumActivated = isPremiumActivated,
                            language = language,
                            strings = strings,
                            onQueryChange = viewModel::updateHomeQuery,
                            onToggleLanguage = viewModel::toggleLanguage,
                            onCategoryClick = { catId ->
                                navController.navigate(ChessTrapRoutes.category(catId))
                            },
                            onOpeningClick = { opId ->
                                navController.navigate(ChessTrapRoutes.opening(opId))
                            },
                            onOpenSearch = {
                                navController.navigate(ChessTrapRoutes.SEARCH)
                            },
                            onOpenActivation = {
                                viewModel.resetActivationFeedback()
                                navController.navigate(ChessTrapRoutes.ACTIVATION)
                            },
                            onImportJsonClick = {
                                jsonPickerLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                            },
                            modifier = Modifier.safeDrawingPadding()
                        )
                    }

                    composable(
                        route = ChessTrapRoutes.CATEGORY,
                        arguments = listOf(navArgument("categoryId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val categoryId = backStackEntry.arguments?.getString("categoryId").orEmpty()
                        val category = categories.firstOrNull { it.id == categoryId }
                        val openings by remember(categoryId) {
                            viewModel.observeOpeningsForCategory(categoryId)
                        }.collectAsStateWithLifecycle(initialValue = emptyList())

                        CategoryOpeningsScreen(
                            category = category,
                            openings = openings,
                            language = language,
                            strings = strings,
                            onBack = { navController.popBackStack() },
                            onOpeningClick = { opId ->
                                navController.navigate(ChessTrapRoutes.opening(opId))
                            }
                        )
                    }

                    composable(
                        route = ChessTrapRoutes.OPENING,
                        arguments = listOf(navArgument("openingId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val openingId = backStackEntry.arguments?.getString("openingId").orEmpty()
                        val opening by remember(openingId) {
                            viewModel.observeOpening(openingId)
                        }.collectAsStateWithLifecycle(initialValue = null)
                        val traps by remember(openingId) {
                            viewModel.observeTrapsForOpening(openingId)
                        }.collectAsStateWithLifecycle(initialValue = emptyList())

                        OpeningDetailScreen(
                            opening = opening,
                            traps = traps,
                            language = language,
                            strings = strings,
                            onBack = { navController.popBackStack() },
                            onTrapClick = { trapId ->
                                navController.navigate(ChessTrapRoutes.trap(trapId))
                            }
                        )
                    }

                    composable(
                        route = ChessTrapRoutes.TRAP,
                        arguments = listOf(navArgument("trapId") { type = NavType.StringType })
                    ) { backStackEntry ->
                        val trapId = backStackEntry.arguments?.getString("trapId").orEmpty()
                        val trap by remember(trapId) {
                            viewModel.observeTrap(trapId)
                        }.collectAsStateWithLifecycle(initialValue = null)

                        TrapDetailScreen(
                            trap = trap,
                            language = language,
                            strings = strings,
                            onBack = { navController.popBackStack() },
                            onToggleFavorite = viewModel::toggleFavorite,
                            onMarkStudied = viewModel::markStudied,
                            onMarkPracticed = viewModel::markPracticed,
                            onNavigateToActivation = {
                                viewModel.resetActivationFeedback()
                                navController.navigate(ChessTrapRoutes.ACTIVATION)
                            }
                        )
                    }

                    composable(ChessTrapRoutes.SEARCH) {
                        SearchScreen(
                            filters = searchFilters,
                            results = filteredTraps,
                            language = language,
                            strings = strings,
                            onBack = { navController.popBackStack() },
                            onFiltersChange = viewModel::updateSearchFilters,
                            onResetFilters = viewModel::resetSearchFilters,
                            onTrapClick = { trapId ->
                                navController.navigate(ChessTrapRoutes.trap(trapId))
                            }
                        )
                    }

                    composable(ChessTrapRoutes.ACTIVATION) {
                        ActivationScreen(
                            isPremiumActivated = isPremiumActivated,
                            activationState = activationState,
                            strings = strings,
                            onBack = { navController.popBackStack() },
                            onActivate = viewModel::activateCode,
                            onInputEdited = viewModel::resetActivationFeedback
                        )
                    }
                }
            }
        }
    }
}
