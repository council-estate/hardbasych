package com.hardbasych.app.ui.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.FitnessCenter
import androidx.compose.material.icons.rounded.Insights
import androidx.compose.material.icons.rounded.MenuBook
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.hardbasych.app.feature.analytics.AnalyticsScreen
import com.hardbasych.app.feature.analytics.ExerciseAnalyticsScreen
import com.hardbasych.app.feature.catalog.ExerciseCatalogScreen
import com.hardbasych.app.feature.create.CreateExerciseScreen
import com.hardbasych.app.feature.detail.ExerciseDetailScreen
import com.hardbasych.app.feature.history.WorkoutHistoryScreen
import com.hardbasych.app.feature.pools.PoolDetailScreen
import com.hardbasych.app.feature.pools.PoolsScreen
import com.hardbasych.app.feature.settings.SettingsScreen
import com.hardbasych.app.feature.template.TemplateEditorScreen
import com.hardbasych.app.feature.workout.ActiveWorkoutScreen
import com.hardbasych.app.ui.haptics.HapticFeedbackHelper
import com.hardbasych.app.ui.theme.GlassBorderLight
import com.hardbasych.app.ui.theme.GlassBorderSubtle
import com.hardbasych.app.ui.theme.SurfaceGlassElevated

object Routes {
    const val POOLS = "pools"
    const val POOL_DETAIL = "pool/{poolId}"
    const val TEMPLATE_EDITOR = "template_editor/{poolId}/{templateId}"
    const val ACTIVE_WORKOUT = "active_workout/{sessionId}"
    const val HISTORY = "history"
    const val SETTINGS = "settings"

    const val ANALYTICS = "analytics"
    const val EXERCISE_ANALYTICS = "exercise_analytics/{exerciseId}"

    const val CATALOG = "catalog"
    const val DETAIL = "exercise/{exerciseId}"
    const val CREATE_EXERCISE = "create_exercise"

    fun poolDetail(poolId: Long): String = "pool/$poolId"
    fun templateEditor(poolId: Long, templateId: Long = 0L): String =
        "template_editor/$poolId/$templateId"
    fun activeWorkout(sessionId: Long): String = "active_workout/$sessionId"
    fun exerciseAnalytics(exerciseId: Long): String = "exercise_analytics/$exerciseId"
    fun detail(exerciseId: Long): String = "exercise/$exerciseId"
}

private val BottomBarStroke = Brush.linearGradient(
    colors = listOf(GlassBorderLight, GlassBorderSubtle)
)

@Composable
fun HardbasychNavHost(
    haptics: HapticFeedbackHelper
) {
    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route
    val showBottomBar = currentRoute == Routes.POOLS ||
        currentRoute == Routes.ANALYTICS ||
        currentRoute == Routes.CATALOG

    val topLevelBottomPadding = PaddingValues(bottom = 86.dp)

    Box(modifier = Modifier.fillMaxSize()) {
        NavHost(
            navController = navController,
            startDestination = Routes.POOLS
        ) {
            composable(route = Routes.POOLS) {
                PoolsScreen(
                    onPoolClick = { poolId ->
                        navController.navigate(Routes.poolDetail(poolId))
                    },
                    onOpenActiveWorkout = { sessionId ->
                        navController.navigate(Routes.activeWorkout(sessionId))
                    },
                    onOpenHistory = {
                        navController.navigate(Routes.HISTORY)
                    },
                    onOpenSettings = {
                        navController.navigate(Routes.SETTINGS)
                    },
                    onHapticTick = haptics::tick,
                    onHapticClick = haptics::click,
                    onHapticConfirm = haptics::confirm,
                    bottomPadding = topLevelBottomPadding
                )
            }

            composable(route = Routes.SETTINGS) {
                SettingsScreen(
                    onBackClick = { navController.popBackStack() },
                    onHapticTick = haptics::tick,
                    onHapticClick = haptics::click,
                    onHapticConfirm = haptics::confirm
                )
            }

            composable(route = Routes.HISTORY) {
                WorkoutHistoryScreen(
                    onBackClick = { navController.popBackStack() },
                    onEditWorkout = { sessionId ->
                        navController.navigate(Routes.activeWorkout(sessionId))
                    },
                    onHapticTick = haptics::tick,
                    onHapticClick = haptics::click
                )
            }

            composable(
                route = Routes.POOL_DETAIL,
                arguments = listOf(
                    navArgument("poolId") { type = NavType.LongType }
                )
            ) {
                PoolDetailScreen(
                    onBackClick = { navController.popBackStack() },
                    onCreateTemplateClick = { poolId ->
                        navController.navigate(Routes.templateEditor(poolId, 0L))
                    },
                    onEditTemplateClick = { poolId, templateId ->
                        navController.navigate(Routes.templateEditor(poolId, templateId))
                    },
                    onStartWorkout = { sessionId ->
                        navController.navigate(Routes.activeWorkout(sessionId))
                    },
                    onHapticTick = haptics::tick,
                    onHapticClick = haptics::click,
                    onHapticConfirm = haptics::confirm
                )
            }

            composable(
                route = Routes.ACTIVE_WORKOUT,
                arguments = listOf(
                    navArgument("sessionId") { type = NavType.LongType }
                )
            ) {
                ActiveWorkoutScreen(
                    onBackClick = { navController.popBackStack() },
                    onWorkoutFinished = {
                        val prevRoute = navController.previousBackStackEntry?.destination?.route
                        if (prevRoute == Routes.HISTORY) {
                            navController.popBackStack()
                        } else {
                            navController.popBackStack(Routes.POOLS, inclusive = false)
                        }
                    },
                    onHapticTick = haptics::tick,
                    onHapticClick = haptics::click
                )
            }

            composable(
                route = Routes.TEMPLATE_EDITOR,
                arguments = listOf(
                    navArgument("poolId") { type = NavType.LongType },
                    navArgument("templateId") { type = NavType.LongType }
                )
            ) {
                TemplateEditorScreen(
                    onBackClick = { navController.popBackStack() },
                    onSaved = { navController.popBackStack() },
                    onHapticTick = haptics::tick,
                    onHapticClick = haptics::click,
                    onHapticConfirm = haptics::confirm
                )
            }

            composable(route = Routes.ANALYTICS) {
                AnalyticsScreen(
                    onExerciseAnalyticsClick = { exId ->
                        navController.navigate(Routes.exerciseAnalytics(exId))
                    },
                    onHapticTick = haptics::tick,
                    onHapticClick = haptics::click,
                    bottomPadding = topLevelBottomPadding
                )
            }

            composable(
                route = Routes.EXERCISE_ANALYTICS,
                arguments = listOf(
                    navArgument("exerciseId") { type = NavType.LongType }
                )
            ) {
                ExerciseAnalyticsScreen(
                    onBackClick = { navController.popBackStack() },
                    onHapticTick = haptics::tick
                )
            }

            composable(route = Routes.CATALOG) {
                ExerciseCatalogScreen(
                    onExerciseClick = { id ->
                        navController.navigate(Routes.detail(id))
                    },
                    onCreateExerciseClick = {
                        navController.navigate(Routes.CREATE_EXERCISE)
                    },
                    onHapticTick = haptics::tick,
                    onHapticClick = haptics::click,
                    bottomPadding = topLevelBottomPadding
                )
            }

            composable(
                route = Routes.DETAIL,
                arguments = listOf(
                    navArgument("exerciseId") { type = NavType.LongType }
                )
            ) {
                ExerciseDetailScreen(
                    onBackClick = { navController.popBackStack() },
                    onOpenAnalytics = { exId ->
                        navController.navigate(Routes.exerciseAnalytics(exId))
                    },
                    onHapticClick = haptics::click
                )
            }

            composable(route = Routes.CREATE_EXERCISE) {
                CreateExerciseScreen(
                    onBackClick = { navController.popBackStack() },
                    onSaved = { createdId ->
                        navController.popBackStack()
                        navController.navigate(Routes.detail(createdId))
                    },
                    onHapticTick = haptics::tick,
                    onHapticConfirm = haptics::confirm
                )
            }
        }

        if (showBottomBar) {
            GlassBottomBar(
                currentRoute = currentRoute,
                onSelectRoute = { targetRoute ->
                    if (targetRoute != currentRoute) {
                        haptics.tick()
                        navController.navigate(targetRoute) {
                            popUpTo(navController.graph.findStartDestination().id) {
                                saveState = true
                            }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .navigationBarsPadding()
                    .padding(horizontal = 20.dp, vertical = 12.dp)
            )
        }
    }
}

@Composable
private fun GlassBottomBar(
    currentRoute: String?,
    onSelectRoute: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(22.dp)
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clip(shape)
            .background(SurfaceGlassElevated)
            .border(1.dp, BottomBarStroke, shape)
            .padding(6.dp),
        horizontalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        GlassNavItem(
            label = "Пулы",
            icon = Icons.Rounded.FitnessCenter,
            selected = currentRoute == Routes.POOLS,
            onClick = { onSelectRoute(Routes.POOLS) },
            modifier = Modifier.weight(1f)
        )
        GlassNavItem(
            label = "Аналитика",
            icon = Icons.Rounded.Insights,
            selected = currentRoute == Routes.ANALYTICS,
            onClick = { onSelectRoute(Routes.ANALYTICS) },
            modifier = Modifier.weight(1f)
        )
        GlassNavItem(
            label = "Справочник",
            icon = Icons.Rounded.MenuBook,
            selected = currentRoute == Routes.CATALOG,
            onClick = { onSelectRoute(Routes.CATALOG) },
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun GlassNavItem(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(16.dp)
    val primary = MaterialTheme.colorScheme.primary
    val bgColor = if (selected) primary.copy(alpha = 0.18f) else Color.Transparent
    val contentColor = if (selected) primary else MaterialTheme.colorScheme.onSurfaceVariant

    Row(
        modifier = modifier
            .clip(shape)
            .background(bgColor)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalArrangement = Arrangement.Center,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = contentColor,
            modifier = Modifier.size(20.dp)
        )
        Spacer(modifier = Modifier.width(6.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = contentColor,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}
