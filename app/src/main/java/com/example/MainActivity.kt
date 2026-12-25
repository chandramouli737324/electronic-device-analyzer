package com.example

import android.os.Bundle
import android.os.SystemClock
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.key
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.platform.LocalContext
import androidx.credentials.CredentialManager
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.example.data.repository.FirestoreRepository
import com.example.firebase.configureAppCheck
import com.example.firebase.signOut
import com.example.security.AppSecurity
import com.example.ui.ElectroVisionShell
import com.example.ui.MainViewModel
import com.example.ui.screens.AppLockScreen
import com.example.ui.screens.AuthScreen
import com.example.ui.theme.ElectroVisionTheme
import com.google.firebase.Firebase
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.auth

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        // Configure Firebase App Check with launch intent before any UI, ViewModels, or Firebase calls.
        configureAppCheck(this, intent)

        // Apply optional screen protection (screenshots/recents blocking).
        AppSecurity.applyScreenProtection(this, AppSecurity.isScreenProtectionEnabled(this))

        enableEdgeToEdge()
        setContent {
            ElectroVisionTheme {
                AppContent(
                    onUpdateScreenProtection = { enabled ->
                        AppSecurity.setScreenProtectionEnabled(this, enabled)
                        AppSecurity.applyScreenProtection(this, enabled)
                    },
                )
            }
        }
    }
}

@Composable
private fun AppContent(
    onUpdateScreenProtection: (Boolean) -> Unit,
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val lifecycleOwner = LocalLifecycleOwner.current
    val credentialManager = remember(context) { CredentialManager.create(context) }

    var currentUser by remember { mutableStateOf(Firebase.auth.currentUser) }
    var screenProtectionEnabled by remember { mutableStateOf(AppSecurity.isScreenProtectionEnabled(context)) }
    var appLockEnabled by remember { mutableStateOf(AppSecurity.isAppLockEnabled(context)) }
    var deviceLockConfigured by remember { mutableStateOf(AppSecurity.isDeviceLockConfigured(context)) }
    var isAppUnlocked by remember {
        mutableStateOf(!(AppSecurity.isAppLockEnabled(context) && AppSecurity.isDeviceLockConfigured(context)))
    }
    var lastStoppedAtMs by remember { mutableLongStateOf(0L) }

    DisposableEffect(Unit) {
        val listener = FirebaseAuth.AuthStateListener { auth ->
            currentUser = auth.currentUser
        }
        Firebase.auth.addAuthStateListener(listener)
        onDispose { Firebase.auth.removeAuthStateListener(listener) }
    }

    DisposableEffect(lifecycleOwner, appLockEnabled) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_STOP -> {
                    lastStoppedAtMs = SystemClock.elapsedRealtime()
                }
                Lifecycle.Event.ON_START -> {
                    val configured = AppSecurity.isDeviceLockConfigured(context)
                    deviceLockConfigured = configured
                    if (appLockEnabled && configured && lastStoppedAtMs > 0L) {
                        val elapsed = SystemClock.elapsedRealtime() - lastStoppedAtMs
                        if (elapsed >= AppSecurity.AUTO_LOCK_GRACE_MS) {
                            isAppUnlocked = false
                        }
                    }
                }
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val performSignOut: () -> Unit = {
        signOut(credentialManager, scope) {
            currentUser = null
            isAppUnlocked = false
        }
    }

    when {
        currentUser == null -> {
            AuthScreen(onAuthSuccess = {
                currentUser = Firebase.auth.currentUser
                isAppUnlocked = true
            })
        }
        appLockEnabled && deviceLockConfigured && !isAppUnlocked -> {
            AppLockScreen(
                ownerEmail = currentUser?.email,
                onUnlocked = { isAppUnlocked = true },
                onSignOut = performSignOut,
            )
        }
        else -> {
            val uid = currentUser!!.uid
            val email = currentUser!!.email
            key(uid) {
                val factory = remember(uid) {
                    viewModelFactory {
                        initializer {
                            MainViewModel(
                                firestoreRepo = FirestoreRepository(context.applicationContext),
                            )
                        }
                    }
                }
                val vm: MainViewModel = viewModel(key = uid, factory = factory)
                ElectroVisionShell(
                    userEmail = email,
                    viewModel = vm,
                    screenProtectionEnabled = screenProtectionEnabled,
                    appLockEnabled = appLockEnabled,
                    deviceLockConfigured = deviceLockConfigured,
                    onToggleScreenProtection = { enabled ->
                        screenProtectionEnabled = enabled
                        onUpdateScreenProtection(enabled)
                    },
                    onToggleAppLock = { enabled ->
                        appLockEnabled = enabled
                        AppSecurity.setAppLockEnabled(context, enabled)
                        if (!enabled) isAppUnlocked = true
                    },
                    onLockNow = {
                        if (deviceLockConfigured) {
                            isAppUnlocked = false
                        }
                    },
                    onSignedOut = {
                        currentUser = null
                        isAppUnlocked = false
                    },
                )
            }
        }
    }
}
