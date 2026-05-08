package com.memorra.util

import android.content.Context
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKey
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class PinHelper @Inject constructor(
    @ApplicationContext private val context: Context
) {
    private val prefs by lazy {
        val masterKey = MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
        EncryptedSharedPreferences.create(
            context,
            "memorra_secure_prefs",
            masterKey,
            EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
            EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
        )
    }

    fun setPin(pin: String) {
        prefs.edit().putString("pin", pin).apply()
    }

    fun getPin(): String? = prefs.getString("pin", null)

    fun hasPin(): Boolean = getPin() != null

    fun verifyPin(pin: String): Boolean = getPin() == pin

    fun clearPin() {
        prefs.edit().remove("pin").apply()
    }

    fun setAppLockEnabled(enabled: Boolean) {
        prefs.edit().putBoolean("app_lock_enabled", enabled).apply()
    }

    fun isAppLockEnabled(): Boolean = prefs.getBoolean("app_lock_enabled", false) && hasPin()
}
