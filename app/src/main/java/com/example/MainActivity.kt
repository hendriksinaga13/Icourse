package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.remote.IcourseFirestoreRepository
import com.example.ui.IcourseApp
import com.example.ui.IcourseViewModel
import com.example.ui.auth.AuthScreen
import com.example.ui.auth.GoogleAuthHelper
import com.example.ui.theme.IcourseTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.auth.auth
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()

        val repository = IcourseFirestoreRepository(applicationContext)

        setContent {
            IcourseTheme {
                val scope = rememberCoroutineScope()
                var currentUser by remember { mutableStateOf<FirebaseUser?>(Firebase.auth.currentUser) }
                var authChecked by remember { mutableStateOf(false) }

                DisposableEffect(Unit) {
                    val listener = FirebaseAuth.AuthStateListener { auth ->
                        currentUser = auth.currentUser
                    }
                    Firebase.auth.addAuthStateListener(listener)
                    onDispose {
                        Firebase.auth.removeAuthStateListener(listener)
                    }
                }

                LaunchedEffect(Unit) {
                    val minSplashJob = launch { kotlinx.coroutines.delay(900L) }
                    if (Firebase.auth.currentUser == null) {
                        val silentUser = GoogleAuthHelper.trySilentSignIn(this@MainActivity)
                        if (silentUser != null) {
                            currentUser = silentUser
                        }
                    }
                    minSplashJob.join()
                    authChecked = true
                }

                if (!authChecked) {
                    com.example.ui.components.IcourseSplashScreen(
                        statusMessage = "Menyiapkan iCourse..."
                    )
                } else {
                    val signedInUser = currentUser
                    if (signedInUser == null) {
                        AuthScreen(
                            onSignedIn = {
                                currentUser = Firebase.auth.currentUser
                            }
                        )
                    } else {
                        key(signedInUser.uid) {
                            val icourseViewModel: IcourseViewModel = viewModel(
                                key = signedInUser.uid,
                                factory = viewModelFactory {
                                    initializer {
                                        IcourseViewModel(
                                            repository = repository,
                                            currentUid = signedInUser.uid,
                                            currentEmail = signedInUser.email.orEmpty(),
                                            currentDisplayName = signedInUser.displayName.orEmpty()
                                        )
                                    }
                                }
                            )
                            IcourseApp(
                                viewModel = icourseViewModel,
                                onSignOut = {
                                    scope.launch {
                                        GoogleAuthHelper.signOut(this@MainActivity)
                                        currentUser = null
                                    }
                                }
                            )
                        }
                    }
                }
            }
        }
    }
}
