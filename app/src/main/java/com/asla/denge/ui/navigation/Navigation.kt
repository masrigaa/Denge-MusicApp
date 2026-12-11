package com.asla.denge.ui.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.FastOutLinearInEasing
import androidx.compose.animation.core.LinearOutSlowInEasing
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.ui.Alignment
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.LibraryMusic
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.LibraryMusic
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.compositionLocalOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.navigation.NavDestination.Companion.hierarchy
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.asla.denge.R
import com.asla.denge.ui.components.MiniPlayer
import com.asla.denge.domain.repository.GenreRepository
import com.asla.denge.ui.screens.home.HomeScreen
import com.asla.denge.ui.screens.library.LibraryScreen
import com.asla.denge.ui.screens.onboarding.OnboardingScreen
import com.asla.denge.ui.screens.player.PlayerScreen
import com.asla.denge.ui.screens.player.PlayerViewModel
import com.asla.denge.ui.screens.search.SearchScreen
import com.asla.denge.ui.screens.settings.SettingsScreen
import org.koin.androidx.compose.koinViewModel
import org.koin.compose.koinInject

/**
 * Dynamic height inset occupied by the floating MiniPlayer overlay when visible.
 */
val LocalMiniPlayerHeight = compositionLocalOf { 0.dp }

/**
 * Route definitions for the app.
 */
object Routes {
    const val HOME = "home"
    const val SEARCH = "search"
    const val LIBRARY = "library"
    const val SETTINGS = "settings"
    const val ONBOARDING = "onboarding"
    const val PLAYER = "player"
    const val QUEUE = "queue"
    const val AUTH = "auth"
    fun playlist(id: String) = "playlist/$id"
    fun artist(id: String) = "artist/$id"
    fun album(id: String) = "album/$id"
}

/**
 * Bottom navigation item definition.
 */
data class BottomNavItem(
    val route: String,
    val labelResId: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
)

val bottomNavItems = listOf(
    BottomNavItem(
        route = Routes.HOME,
        labelResId = R.string.nav_home,
        selectedIcon = Icons.Filled.Home,
        unselectedIcon = Icons.Outlined.Home,
    ),
    BottomNavItem(
        route = Routes.SEARCH,
        labelResId = R.string.nav_search,
        selectedIcon = Icons.Filled.Search,
        unselectedIcon = Icons.Outlined.Search,
    ),
    BottomNavItem(
        route = Routes.LIBRARY,
        labelResId = R.string.nav_library,
        selectedIcon = Icons.Filled.LibraryMusic,
        unselectedIcon = Icons.Outlined.LibraryMusic,
    ),
    BottomNavItem(
        route = Routes.SETTINGS,
        labelResId = R.string.nav_settings,
        selectedIcon = Icons.Filled.Settings,
        unselectedIcon = Icons.Outlined.Settings,
    ),
)

/**
 * Main navigation host with Brew and Bean Coffee DNA bottom strip.
 */
@Composable
fun AdsFreeNavHost(
    modifier: Modifier = Modifier,
    playerViewModel: PlayerViewModel = koinViewModel(),
) {
    val genreRepository: GenreRepository = koinInject()
    val hasCompletedOnboarding = remember { genreRepository.hasCompletedOnboarding() }
    val startRoute = remember { if (hasCompletedOnboarding) Routes.HOME else Routes.ONBOARDING }

    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentDestination = navBackStackEntry?.destination
    val isOnboarding = currentDestination?.route == Routes.ONBOARDING

    val playerState by playerViewModel.playerState.collectAsState()
    val miniPlayerHeight = if (!isOnboarding && playerState.currentTrack != null) 80.dp else 0.dp

    var isPlayerExpanded by rememberSaveable { mutableStateOf(false) }

    val context = LocalContext.current
    val colorScheme = MaterialTheme.colorScheme
    val isDarkTheme = colorScheme.background.luminance() < 0.5f

    DisposableEffect(isPlayerExpanded, isDarkTheme) {
        val window = (context as? android.app.Activity ?: (context as? android.content.ContextWrapper)?.baseContext as? android.app.Activity)?.window
        if (window != null) {
            window.statusBarColor = android.graphics.Color.TRANSPARENT
            window.navigationBarColor = colorScheme.background.toArgb()
            androidx.core.view.WindowCompat.getInsetsController(window, window.decorView).apply {
                isAppearanceLightStatusBars = !isDarkTheme
                isAppearanceLightNavigationBars = !isDarkTheme
            }
        }
        onDispose { }
    }


    CompositionLocalProvider(LocalMiniPlayerHeight provides miniPlayerHeight) {
    Box(modifier = modifier.fillMaxSize()) {
        Scaffold(
            containerColor = MaterialTheme.colorScheme.background,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            bottomBar = {
                if (!isOnboarding) {
                    val outlineVariant = MaterialTheme.colorScheme.outlineVariant
                    NavigationBar(
                        containerColor = MaterialTheme.colorScheme.background,
                        tonalElevation = 0.dp,
                        modifier = Modifier.drawBehind {
                            val strokeWidth = 1.dp.toPx()
                            drawLine(
                                color = outlineVariant,
                                start = Offset(0f, 0f),
                                end = Offset(size.width, 0f),
                                strokeWidth = strokeWidth
                            )
                        }
                    ) {
                        bottomNavItems.forEach { item ->
                            val isSelected = currentDestination?.hierarchy?.any {
                                it.route == item.route
                            } == true
                            NavigationBarItem(
                                icon = {
                                    Icon(
                                        imageVector = if (isSelected) item.selectedIcon else item.unselectedIcon,
                                        contentDescription = stringResource(item.labelResId),
                                        modifier = Modifier.size(24.dp)
                                    )
                                },
                                label = {
                                    Text(
                                        text = stringResource(item.labelResId),
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal
                                    )
                                },
                                selected = isSelected,
                                onClick = {
                                    navController.navigate(item.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = MaterialTheme.colorScheme.primary,
                                    selectedTextColor = MaterialTheme.colorScheme.primary,
                                    indicatorColor = Color.Transparent,
                                    unselectedIconColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                    unselectedTextColor = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            val navBottomPadding = if (isOnboarding) 0.dp else innerPadding.calculateBottomPadding()
            Box(modifier = Modifier.fillMaxSize()) {
                NavHost(
                    navController = navController,
                    startDestination = startRoute,
                    modifier = Modifier.padding(bottom = navBottomPadding),
                    enterTransition = { fadeIn(animationSpec = tween(150, easing = LinearOutSlowInEasing)) },
                    exitTransition = { fadeOut(animationSpec = tween(150, easing = FastOutLinearInEasing)) },
                    popEnterTransition = { fadeIn(animationSpec = tween(150, easing = LinearOutSlowInEasing)) },
                    popExitTransition = { fadeOut(animationSpec = tween(150, easing = FastOutLinearInEasing)) },
                ) {
                composable(Routes.ONBOARDING) {
                    OnboardingScreen(
                        onComplete = {
                            navController.navigate(Routes.HOME) {
                                popUpTo(Routes.ONBOARDING) { inclusive = true }
                            }
                        }
                    )
                }
                composable(Routes.HOME) {
                    HomeScreen()
                }
                composable(Routes.SEARCH) {
                    SearchScreen()
                }
                composable(Routes.LIBRARY) {
                    LibraryScreen()
                }
                composable(Routes.SETTINGS) {
                    SettingsScreen()
                }
            }

            if (!isOnboarding) {
                MiniPlayer(
                    playerViewModel = playerViewModel,
                    onClick = { isPlayerExpanded = true },
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = navBottomPadding),
                )
            }
        }
        }

        // Handle system back gesture: Close Now Playing player first before navigating destinations
        androidx.activity.compose.BackHandler(enabled = isPlayerExpanded) {
            isPlayerExpanded = false
        }

        // Full Player Modal / Overlay
        AnimatedVisibility(
            visible = isPlayerExpanded,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut(),
        ) {
            PlayerScreen(
                onDismiss = { isPlayerExpanded = false },
                viewModel = playerViewModel,
            )
        }
    }
    }
}

