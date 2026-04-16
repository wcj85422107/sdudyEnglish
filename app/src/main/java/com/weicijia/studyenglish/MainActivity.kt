package com.weicijia.studyenglish

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.weicijia.studyenglish.ui.CleanupScreen
import com.weicijia.studyenglish.ui.CourseScreen
import com.weicijia.studyenglish.ui.FavoriteShuffleScreen
import com.weicijia.studyenglish.ui.LearnScreen
import com.weicijia.studyenglish.ui.ReviewScreen
import com.weicijia.studyenglish.ui.StudyEnglishApp
import com.weicijia.studyenglish.ui.StudyEnglishViewModel
import com.weicijia.studyenglish.ui.WordDetailScreen
import com.weicijia.studyenglish.ui.WordsScreen
import com.weicijia.studyenglish.ui.theme.StudyEnglishTheme

class MainActivity : ComponentActivity() {
    private val viewModel: StudyEnglishViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            StudyEnglishTheme {
                StudyEnglishNavHost(viewModel)
            }
        }
    }
}

@Composable
private fun StudyEnglishNavHost(viewModel: StudyEnglishViewModel) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = "home") {
        composable("home") {
            StudyEnglishApp(navController = navController, viewModel = viewModel)
        }
        composable("words") {
            WordsScreen(navController = navController, viewModel = viewModel)
        }
        composable("favorites/random") {
            FavoriteShuffleScreen(navController = navController, viewModel = viewModel)
        }
        composable(
            route = "word/{wordId}",
            arguments = listOf(navArgument("wordId") { type = NavType.LongType })
        ) { entry ->
            WordDetailScreen(
                navController = navController,
                viewModel = viewModel,
                wordId = entry.arguments?.getLong("wordId") ?: 0L
            )
        }
        composable(
            route = "course/{courseId}",
            arguments = listOf(navArgument("courseId") { type = NavType.LongType })
        ) { entry ->
            CourseScreen(
                navController = navController,
                viewModel = viewModel,
                courseId = entry.arguments?.getLong("courseId") ?: 0L
            )
        }
        composable(
            route = "cleanup/{courseId}",
            arguments = listOf(navArgument("courseId") { type = NavType.LongType })
        ) { entry ->
            CleanupScreen(
                navController = navController,
                viewModel = viewModel,
                courseId = entry.arguments?.getLong("courseId") ?: 0L
            )
        }
        composable(
            route = "review/{courseId}",
            arguments = listOf(navArgument("courseId") { type = NavType.LongType })
        ) { entry ->
            ReviewScreen(
                navController = navController,
                viewModel = viewModel,
                courseId = entry.arguments?.getLong("courseId")
            )
        }
        composable("review") {
            ReviewScreen(
                navController = navController,
                viewModel = viewModel,
                courseId = null
            )
        }
        composable(
            route = "learn/{courseId}",
            arguments = listOf(navArgument("courseId") { type = NavType.LongType })
        ) { entry ->
            LearnScreen(
                navController = navController,
                viewModel = viewModel,
                courseId = entry.arguments?.getLong("courseId") ?: 0L
            )
        }
    }
}
