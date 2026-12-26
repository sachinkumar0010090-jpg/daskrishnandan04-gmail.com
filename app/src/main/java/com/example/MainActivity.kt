package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalContext
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.auth.AuthScreen
import com.example.auth.authStateFlow
import com.example.data.SchoolRepository
import com.example.ui.MainAppScaffold
import com.example.ui.SchoolViewModel
import com.example.ui.theme.StXavierSmartTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            StXavierSmartTheme {
                StXavierSmartRoot()
            }
        }
    }
}

@Composable
private fun StXavierSmartRoot() {
    val authFlow = remember { authStateFlow() }
    val currentUser by authFlow.collectAsStateWithLifecycle(initialValue = Firebase.auth.currentUser)

    val user = currentUser
    if (user == null) {
        AuthScreen()
    } else {
        key(user.uid) {
            AuthenticatedPortal(user = user)
        }
    }
}

@Composable
private fun AuthenticatedPortal(user: FirebaseUser) {
    val context = LocalContext.current.applicationContext
    val repository = remember(context) { SchoolRepository(context) }
    val viewModel: SchoolViewModel = viewModel(
        key = user.uid,
        factory = viewModelFactory {
            initializer {
                SchoolViewModel(
                    repository = repository,
                    currentUserId = user.uid,
                )
            }
        },
    )
    MainAppScaffold(user = user, viewModel = viewModel)
}
