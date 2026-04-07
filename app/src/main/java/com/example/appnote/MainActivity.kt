package com.example.appnote

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.*
import androidx.lifecycle.viewmodel.compose.viewModel

sealed class Screen {
    object Login : Screen()
    object List : Screen()
    data class Detail(val note: Note?) : Screen()
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                val viewModel: NoteViewModel = viewModel()
                var currentScreen by remember { mutableStateOf<Screen>(Screen.Login) }

                        when (val screen = currentScreen) {
                    is Screen.Login -> LoginScreen {
                        viewModel.checkUserRole()
                        currentScreen = Screen.List
                    }

                    is Screen.List -> NoteListScreen(
                        viewModel = viewModel,
                        onNoteClick = { currentScreen = Screen.Detail(it) },
                        onAddNewClick = { currentScreen = Screen.Detail(null) },
                        onLogout = { currentScreen = Screen.Login } // Quay về màn hình đăng nhập
                    )
                    is Screen.Detail -> NoteDetailScreen(viewModel, screen.note) {
                        currentScreen = Screen.List
                    }
                }
            }
        }
    }
}