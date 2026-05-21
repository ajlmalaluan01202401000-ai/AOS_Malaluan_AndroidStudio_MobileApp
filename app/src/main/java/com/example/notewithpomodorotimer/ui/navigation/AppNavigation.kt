package com.example.notewithpomodorotimer.ui.navigation

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.List
import androidx.compose.runtime.Composable
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.notewithpomodorotimer.ui.notes.NoteEditScreen
import com.example.notewithpomodorotimer.ui.notes.NotesListScreen
import com.example.notewithpomodorotimer.ui.notes.NotesViewModel

sealed class Screen(val route: String, val title: String, val icon: androidx.compose.ui.graphics.vector.ImageVector) {
    object Notes : Screen("notes", "Notes", Icons.Filled.List)
    object NoteEdit : Screen("note_edit?noteId={noteId}", "Edit Note", Icons.Filled.List) {
        fun createRoute(noteId: Int?) = "note_edit?noteId=${noteId ?: ""}"
    }
}

@Composable
fun AppNavigation(notesViewModel: NotesViewModel) {
    val navController = rememberNavController()

    NavHost(
        navController = navController,
        startDestination = Screen.Notes.route
    ) {
        composable(Screen.Notes.route) {
            NotesListScreen(
                viewModel = notesViewModel,
                onNavigateToEdit = { noteId ->
                    navController.navigate(Screen.NoteEdit.createRoute(noteId))
                }
            )
        }
        composable(
            route = Screen.NoteEdit.route,
            arguments = listOf(navArgument("noteId") {
                type = NavType.StringType
                nullable = true
            })
        ) { backStackEntry ->
            val noteIdStr = backStackEntry.arguments?.getString("noteId")
            val noteId = if (noteIdStr.isNullOrBlank()) null else noteIdStr.toIntOrNull()
            NoteEditScreen(
                noteId = noteId,
                viewModel = notesViewModel,
                onNavigateBack = { navController.navigateUp() }
            )
        }
    }
}
