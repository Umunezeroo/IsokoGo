package com.example

import android.content.Context
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.auth.authStateFlow
import com.example.i18n.LanguageManager
import com.example.i18n.ProvideAppLanguage
import com.example.ui.navigation.IsokoApp
import com.example.ui.screens.AuthScreen
import com.example.ui.theme.IsokoGoTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun attachBaseContext(newBase: Context) {
        super.attachBaseContext(LanguageManager.wrapBaseContext(newBase))
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            ProvideAppLanguage {
                IsokoGoTheme {
                    AppContent()
                }
            }
        }
    }
}

internal fun FirebaseUser.resolvedDisplayName(): String? =
    displayName?.takeIf { it.isNotBlank() }
        ?: providerData.firstNotNullOfOrNull { it.displayName?.takeIf(String::isNotBlank) }

internal fun FirebaseUser.resolvedEmail(): String? =
    email?.takeIf { it.isNotBlank() }
        ?: providerData.firstNotNullOfOrNull { it.email?.takeIf(String::isNotBlank) }

@Composable
fun AppContent(auth: FirebaseAuth = Firebase.auth) {
    val authStateUser by remember(auth) { auth.authStateFlow() }
        .collectAsStateWithLifecycle(initialValue = auth.currentUser)
    var confirmedUser by remember(auth) { mutableStateOf(auth.currentUser) }

    LaunchedEffect(authStateUser) {
        confirmedUser = authStateUser
    }

    val user = confirmedUser ?: authStateUser
    if (user == null) {
        AuthScreen(
            onAuthSuccess = { signedInUser ->
                confirmedUser = signedInUser
            }
        )
    } else {
        val uid = user.uid
        val resolvedName = remember(user) { user.resolvedDisplayName() }
        val resolvedEmail = remember(user) { user.resolvedEmail() }
        key(uid) {
            IsokoApp(
                currentUserId = uid,
                userName = resolvedName,
                userEmail = resolvedEmail
            )
        }
    }
}
