package com.example.notewithpomodorotimer

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.notewithpomodorotimer.ui.navigation.AppNavigation
import com.example.notewithpomodorotimer.ui.notes.NotesViewModel
import com.example.notewithpomodorotimer.ui.notes.NotesViewModelFactory
import com.example.notewithpomodorotimer.ui.theme.NoteWithPomodoroTimerTheme

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            NoteWithPomodoroTimerTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val app = application as NoteApplication
                    val notesViewModel: NotesViewModel = viewModel(
                        factory = NotesViewModelFactory(app.database.noteDao())
                    )
                    AppNavigation(notesViewModel = notesViewModel)
                }
            }
        }
    }
}