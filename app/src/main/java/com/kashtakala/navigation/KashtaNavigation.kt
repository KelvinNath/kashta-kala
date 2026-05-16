package com.kashtakala.navigation

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Architecture
import androidx.compose.material.icons.outlined.CameraAlt
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.PriceChange
import androidx.compose.material.icons.outlined.SpaceDashboard
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.kashtakala.di.AppContainer
import com.kashtakala.di.LocalAppContainer
import com.kashtakala.model.FurnitureCategory
import com.kashtakala.ui.screens.catalog.CatalogRoute
import com.kashtakala.ui.screens.detail.DetailRoute
import com.kashtakala.ui.screens.estimator.EstimatorRoute
import com.kashtakala.ui.screens.home.HomeRoute
import com.kashtakala.ui.screens.portfolio.PortfolioRoute
import com.kashtakala.ui.screens.profile.ProfileRoute
import com.kashtakala.ui.screens.quotes.QuotesRoute
import com.kashtakala.ui.screens.splash.SplashRoute

private data class KashtaDestination(
    val route: String,
    val icon: ImageVector,
    val label: String,
)

@Composable
fun KashtaSurfaceApp(
    container: AppContainer,
    isDarkPreference: Boolean,
) {
    CompositionLocalProvider(LocalAppContainer provides container) {
        var showSplash by remember { mutableStateOf(true) }
        if (showSplash) {
            SplashRoute(isDarkTheme = isDarkPreference) {
                showSplash = false
            }
            return@CompositionLocalProvider
        }

        val navController = rememberNavController()
        val destinations =
            remember {
                listOf(
                    KashtaDestination(NavRoutes.HOME, Icons.Outlined.SpaceDashboard, "Home"),
                    KashtaDestination(NavRoutes.estimator(null), Icons.Outlined.Architecture, "Estimator"),
                    KashtaDestination(NavRoutes.PORTFOLIO, Icons.Outlined.CameraAlt, "Portfolio"),
                    KashtaDestination(NavRoutes.QUOTES, Icons.Outlined.PriceChange, "Quotes"),
                    KashtaDestination(NavRoutes.PROFILE, Icons.Outlined.Person, "Profile"),
                )
            }

        val backStackEntry by navController.currentBackStackEntryAsState()
        val currentRoute = backStackEntry?.destination?.route.orEmpty()

        fun destinationMatches(destinationRoute: String, active: String): Boolean {
            val activeNorm = active.ifEmpty { NavRoutes.HOME }
            if (destinationRoute.startsWith("estimator") && activeNorm.startsWith("estimator")) return true
            if (destinationRoute == NavRoutes.HOME && activeNorm.startsWith("catalog")) return true
            val destRoot = destinationRoute.substringBefore("/", destinationRoute)
            val activeRoot = activeNorm.substringBefore("/", activeNorm)
            return destRoot == activeRoot
        }

        Scaffold(
            bottomBar = {
                AnimatedVisibility(!currentRoute.startsWith("detail/")) {
                    NavigationBar(tonalElevation = 6.dp, containerColor = MaterialTheme.colorScheme.surface) {
                        destinations.forEach { destination ->
                            val selected = destinationMatches(destination.route, currentRoute)
                            val scale by animateFloatAsState(
                                targetValue = if (selected) 1f else 0.93f,
                                animationSpec =
                                    spring(
                                        dampingRatio = Spring.DampingRatioNoBouncy,
                                        stiffness = Spring.StiffnessMedium,
                                    ),
                                label = "navScale",
                            )
                            NavigationBarItem(
                                selected = selected,
                                onClick = {
                                    navController.navigate(destination.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                icon = {
                                    Icon(
                                        imageVector = destination.icon,
                                        contentDescription = destination.label,
                                        modifier = Modifier.scale(scale),
                                    )
                                },
                                label = {
                                    Text(
                                        destination.label,
                                        style = MaterialTheme.typography.labelSmall,
                                        maxLines = 1,
                                        softWrap = false,
                                    )
                                },
                                colors =
                                    NavigationBarItemDefaults.colors(
                                        indicatorColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f),
                                    ),
                                alwaysShowLabel = true,
                            )
                        }
                    }
                }
            },
        ) { innerPadding ->
            NavHost(
                navController = navController,
                startDestination = NavRoutes.HOME,
                modifier = Modifier.padding(innerPadding),
            ) {
                composable(
                    route = NavRoutes.HOME,
                    enterTransition = {
                        fadeIn(tween(durationMillis = 420)) +
                            slideInHorizontally(tween(durationMillis = 420)) { it / 28 }
                    },
                    exitTransition = {
                        fadeOut(tween(durationMillis = 320)) +
                            slideOutHorizontally(tween(durationMillis = 320)) { -it / 28 }
                    },
                ) {
                    HomeRoute(
                        onOpenCatalog = { cat -> navController.navigate(NavRoutes.catalog(cat)) },
                        onOpenDesign = { id -> navController.navigate(NavRoutes.detail(id)) },
                        onNavigateEstimator = {
                            navController.navigate(NavRoutes.estimator(null))
                        },
                    )
                }

                composable(
                    route = NavRoutes.CATALOG,
                    arguments = listOf(navArgument("category") { type = NavType.StringType }),
                    enterTransition = {
                        fadeIn(tween(durationMillis = 340)) +
                            slideInHorizontally(tween(durationMillis = 340)) { it / 18 }
                    },
                    exitTransition = {
                        fadeOut(tween(durationMillis = 280)) +
                            slideOutHorizontally(tween(durationMillis = 280)) { -it / 18 }
                    },
                ) { entry ->
                    val arg = entry.arguments?.getString("category")
                    val mapped =
                        runCatching { FurnitureCategory.valueOf(arg ?: "") }
                            .getOrDefault(FurnitureCategory.ALL)

                    CatalogRoute(
                        initialCategory = mapped.takeUnless { it == FurnitureCategory.ALL },
                        onOpenDesign = { id -> navController.navigate(NavRoutes.detail(id)) },
                    )
                }

                composable(
                    route = NavRoutes.DETAIL,
                    arguments = listOf(navArgument("furnitureId") { type = NavType.StringType }),
                    enterTransition = {
                        fadeIn(tween(durationMillis = 360)) +
                            slideInHorizontally(tween(durationMillis = 380)) { it / 10 }
                    },
                    popExitTransition = {
                        fadeOut(tween(durationMillis = 340)) +
                            slideOutHorizontally(tween(durationMillis = 340)) { it / 10 }
                    },
                ) { entry ->
                    val id = entry.arguments?.getString("furnitureId").orEmpty()
                    if (id.isBlank()) {
                        return@composable
                    }

                    DetailRoute(
                        furnitureId = id,
                        onBack = { navController.popBackStack() },
                        onGenerateQuote = {
                            navController.navigate(NavRoutes.estimator(id))
                        },
                    )
                }

                composable(
                    route = NavRoutes.ESTIMATOR,
                    arguments = listOf(navArgument("prefillId") { type = NavType.StringType }),
                ) { entry ->
                    val token = entry.arguments?.getString("prefillId") ?: "none"
                    EstimatorRoute(prefillToken = token)
                }

                composable(route = NavRoutes.QUOTES) {
                    QuotesRoute()
                }

                composable(route = NavRoutes.PORTFOLIO) {
                    PortfolioRoute()
                }

                composable(route = NavRoutes.PROFILE) {
                    ProfileRoute()
                }
            }
        }
    }
}
