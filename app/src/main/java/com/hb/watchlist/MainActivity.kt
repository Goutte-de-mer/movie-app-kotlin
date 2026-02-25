package com.hb.watchlist

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarDuration
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.hb.watchlist.ui.screens.AuthScreen
import com.hb.watchlist.ui.screens.CreateScreen
import com.hb.watchlist.ui.screens.FilmDetailScreen
import com.hb.watchlist.ui.screens.HomeScreen
import com.hb.watchlist.ui.screens.ListeDetailScreen
import com.hb.watchlist.ui.screens.ListesScreen
import com.hb.watchlist.ui.theme.WatchlistTheme
import com.hb.watchlist.ui.components.BottomNavBar
import com.hb.watchlist.ui.screens.ProfileScreen
import androidx.lifecycle.viewmodel.compose.viewModel
import com.hb.watchlist.viewmodel.ListeViewModel
import com.hb.watchlist.viewmodel.SyncViewModel
import com.hb.watchlist.data.repository.SyncResult
import androidx.compose.runtime.collectAsState

// Routes pour la navigation (Auth en premier, puis écran principal avec onglets)
private const val ROUTE_AUTH = "auth"
private const val ROUTE_MAIN = "main"
private const val ROUTE_HOME = "home"
private const val ROUTE_FILM_DETAIL = "film_detail/{remoteId}"
private const val ROUTE_LISTES = "listes"
private const val ROUTE_LISTE_DETAIL = "liste_detail/{listeId}"

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            WatchlistTheme {
                val navController = rememberNavController()
                NavHost(
                    navController = navController,
                    startDestination = ROUTE_AUTH
                ) {
                    composable(ROUTE_AUTH) {
                        AuthScreen(onNavigateToHome = {
                            navController.navigate(ROUTE_MAIN) {
                                popUpTo(ROUTE_AUTH) { inclusive = true }
                            }
                        })
                    }
                    composable(ROUTE_MAIN) {
                        MainScreen(
                            onLogout = {
                                navController.navigate(ROUTE_AUTH) {
                                    popUpTo(ROUTE_MAIN) { inclusive = true }
                                }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun MainScreen(
    onLogout: () -> Unit = { }
) {
    var selectedIndex by remember { mutableIntStateOf(0) }
    val syncViewModel: SyncViewModel = viewModel()
    val syncState by syncViewModel.syncState.collectAsState()
    val isSyncing by syncViewModel.isSyncing.collectAsState()
    val snackbarHostState = remember { SnackbarHostState() }

    LaunchedEffect(Unit) {
        syncViewModel.sync()
    }
    LaunchedEffect(syncState) {
        when (syncState) {
            is SyncResult.NoNetwork,
            is SyncResult.Error -> {
                snackbarHostState.showSnackbar(
                    message = "Synchronisation impossible, mode hors ligne",
                    duration = SnackbarDuration.Short
                )
            }
            else -> { }
        }
    }

    Scaffold(
        modifier = Modifier.fillMaxSize(),
        snackbarHost = { SnackbarHost(snackbarHostState) },
        bottomBar = {
            BottomNavBar(
                selectedIndex = selectedIndex,
                onItemSelected = { index ->
                    selectedIndex = index
                }
            )
        }
    ) { innerPadding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding)
        ) {
            if (isSyncing) {
                LinearProgressIndicator(
                    modifier = Modifier.fillMaxWidth()
                )
            }
            Box(
                modifier = Modifier.fillMaxSize().weight(1f)
            ) {
            when (selectedIndex) {
                0 -> {
                    val navController = rememberNavController()
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_HOME
                    ) {
                        composable(ROUTE_HOME) {
                            HomeScreen(
                                onFilmClick = { remoteId ->
                                    navController.navigate("film_detail/$remoteId")
                                }
                            )
                        }
                        composable(
                            route = ROUTE_FILM_DETAIL,
                            arguments = listOf(navArgument("remoteId") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val remoteId = backStackEntry.arguments?.getInt("remoteId") ?: 0
                            FilmDetailScreen(
                                remoteId = remoteId,
                                onBack = { navController.popBackStack() }
                            )
                        }
                    }
                }
                1 -> CreateScreen()
                2 -> {
                    val listesViewModel: ListeViewModel = viewModel()
                    val listes by listesViewModel.listes.collectAsState(initial = emptyList())
                    val navController = rememberNavController()
                    NavHost(
                        navController = navController,
                        startDestination = ROUTE_LISTES
                    ) {
                        composable(ROUTE_LISTES) {
                            ListesScreen(
                                onListeClick = { listeId ->
                                    navController.navigate("liste_detail/$listeId")
                                },
                                viewModel = listesViewModel
                            )
                        }
                        composable(
                            route = ROUTE_LISTE_DETAIL,
                            arguments = listOf(navArgument("listeId") { type = NavType.IntType })
                        ) { backStackEntry ->
                            val listeId = backStackEntry.arguments?.getInt("listeId") ?: 0
                            ListeDetailScreen(
                                listeId = listeId,
                                listes = listes,
                                onBack = { navController.popBackStack() },
                                onNavigateToHome = { selectedIndex = 0 },
                                viewModel = listesViewModel
                            )
                        }
                    }
                }
                3 -> ProfileScreen(onLogout = onLogout)
            }
            }
        }
    }
}
