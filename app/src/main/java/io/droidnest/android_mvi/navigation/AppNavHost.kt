package io.droidnest.android_mvi.navigation

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import io.droidnest.android_mvi.feature.notes.presentation.NotesRoute
import io.droidnest.android_mvi.feature.notes.presentation.NotesScreen
import io.droidnest.android_mvi.feature.posts.presentation.PostsRoute
import io.droidnest.android_mvi.feature.posts.presentation.PostsScreen

@Composable
fun AppNavHost(modifier: Modifier = Modifier) {
    val navController = rememberNavController()
    NavHost(navController = navController, startDestination = PostsRoute, modifier = modifier) {
        composable<PostsRoute> {
            PostsScreen(onNavigateToNotes = { navController.navigate(NotesRoute) })
        }
        composable<NotesRoute> {
            NotesScreen(onNavigateBack = { navController.popBackStack() })
        }
    }
}
