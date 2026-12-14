package com.hardbasych.app.ui.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.hardbasych.app.feature.catalog.ExerciseCatalogScreen
import com.hardbasych.app.feature.create.CreateExerciseScreen
import com.hardbasych.app.feature.detail.ExerciseDetailScreen
import com.hardbasych.app.ui.haptics.HapticFeedbackHelper

object Routes {
    const val CATALOG = "catalog"
    const val DETAIL = "exercise/{exerciseId}"
    const val CREATE_EXERCISE = "create_exercise"

    fun detail(exerciseId: Long): String = "exercise/$exerciseId"
}

@Composable
fun HardbasychNavHost(
    haptics: HapticFeedbackHelper
) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Routes.CATALOG
    ) {
        composable(route = Routes.CATALOG) {
            ExerciseCatalogScreen(
                onExerciseClick = { id ->
                    navController.navigate(Routes.detail(id))
                },
                onCreateExerciseClick = {
                    navController.navigate(Routes.CREATE_EXERCISE)
                },
                onHapticTick = haptics::tick,
                onHapticClick = haptics::click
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
}
