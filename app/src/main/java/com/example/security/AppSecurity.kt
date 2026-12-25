package com.example.security

import android.app.Activity
import android.app.KeyguardManager
import android.content.Context
import android.content.Intent
import android.hardware.biometrics.BiometricManager
import android.hardware.biometrics.BiometricPrompt
import android.os.Build
import android.os.CancellationSignal
import android.view.WindowManager
import androidx.core.content.ContextCompat

object AppSecurity {
    private const val PREFS_NAME = "electrovision_security_prefs"
    private const val KEY_SCREEN_PROTECTION = "flag_secure_enabled"
    private const val KEY_APP_LOCK_ENABLED = "app_lock_enabled"
    const val AUTO_LOCK_GRACE_MS = 30_000L

    fun isScreenProtectionEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_SCREEN_PROTECTION, false)

    fun setScreenProtectionEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_SCREEN_PROTECTION, enabled)
            .apply()
    }

    fun isAppLockEnabled(context: Context): Boolean =
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .getBoolean(KEY_APP_LOCK_ENABLED, false)

    fun setAppLockEnabled(context: Context, enabled: Boolean) {
        context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)
            .edit()
            .putBoolean(KEY_APP_LOCK_ENABLED, enabled)
            .apply()
    }

    fun isDeviceLockConfigured(context: Context): Boolean {
        val keyguard = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        return keyguard?.isDeviceSecure == true
    }

    fun applyScreenProtection(activity: Activity, enabled: Boolean) {
        if (enabled) {
            activity.window.setFlags(
                WindowManager.LayoutParams.FLAG_SECURE,
                WindowManager.LayoutParams.FLAG_SECURE,
            )
        } else {
            activity.window.clearFlags(WindowManager.LayoutParams.FLAG_SECURE)
        }
    }

    /**
     * Launches Android's native Biometric / Device Credential prompt on API 29+.
     * Returns true if the native prompt was launched, or false if the caller should
     * fall back to [createLegacyCredentialIntent].
     */
    fun promptBiometricUnlock(
        context: Context,
        title: String = "Unlock ElectroVision AI",
        subtitle: String = "Verify your identity to unlock your lab workspace",
        onSuccess: () -> Unit,
        onError: (String) -> Unit,
    ): Boolean {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
            val builder = BiometricPrompt.Builder(context)
                .setTitle(title)
                .setSubtitle(subtitle)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.R) {
                builder.setAllowedAuthenticators(
                    BiometricManager.Authenticators.BIOMETRIC_STRONG or
                        BiometricManager.Authenticators.DEVICE_CREDENTIAL
                )
            } else {
                @Suppress("DEPRECATION")
                builder.setDeviceCredentialAllowed(true)
            }

            val callback = object : BiometricPrompt.AuthenticationCallback() {
                override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult?) {
                    onSuccess()
                }

                override fun onAuthenticationError(errorCode: Int, errString: CharSequence?) {
                    if (errorCode != BiometricPrompt.BIOMETRIC_ERROR_USER_CANCELED &&
                        errorCode != BiometricPrompt.BIOMETRIC_ERROR_CANCELED
                    ) {
                        onError(errString?.toString() ?: "Authentication failed.")
                    }
                }

                override fun onAuthenticationFailed() {
                    onError("Verification did not match. Please try again.")
                }
            }

            val cancellationSignal = CancellationSignal()
            val executor = ContextCompat.getMainExecutor(context)
            return try {
                builder.build().authenticate(cancellationSignal, executor, callback)
                true
            } catch (e: Exception) {
                onError(e.localizedMessage ?: "Biometric unlock unavailable.")
                false
            }
        }
        return false
    }

    @Suppress("DEPRECATION")
    fun createLegacyCredentialIntent(context: Context): Intent? {
        val keyguard = context.getSystemService(Context.KEYGUARD_SERVICE) as? KeyguardManager
        return keyguard?.createConfirmDeviceCredentialIntent(
            "Unlock ElectroVision AI",
            "Verify your device lock to continue",
        )
    }
}
