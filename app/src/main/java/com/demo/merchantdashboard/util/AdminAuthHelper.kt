package com.demo.merchantdashboard.util

import android.content.Context
import android.util.Base64
import java.security.MessageDigest
import java.security.SecureRandom

class AdminAuthHelper(context: Context) {

    private val prefs = context.applicationContext.getSharedPreferences(
        "admin_auth_prefs",
        Context.MODE_PRIVATE
    )

    fun isPasswordConfigured(): Boolean {
        val hash = prefs.getString(KEY_HASH, null)
        val salt = prefs.getString(KEY_SALT, null)
        return !hash.isNullOrBlank() && !salt.isNullOrBlank()
    }

    fun setupInitialPassword(password: String): Boolean {
        if (isPasswordConfigured()) return false
        val trimmed = password.trim()
        if (trimmed.length < 4) return false
        storePasswordHash(trimmed)
        return true
    }

    fun verifyPassword(password: String): Boolean {
        val storedSalt = prefs.getString(KEY_SALT, null) ?: return false
        val storedHash = prefs.getString(KEY_HASH, null) ?: return false
        val saltBytes = try {
            Base64.decode(storedSalt, Base64.NO_WRAP)
        } catch (_: IllegalArgumentException) {
            return false
        }
        val expectedHash = try {
            Base64.decode(storedHash, Base64.NO_WRAP)
        } catch (_: IllegalArgumentException) {
            return false
        }
        val candidateHash = deriveHash(saltBytes, password.trim())
        return MessageDigest.isEqual(candidateHash, expectedHash)
    }

    fun changePassword(currentPassword: String, newPassword: String): Boolean {
        if (!verifyPassword(currentPassword)) return false
        val trimmedNew = newPassword.trim()
        if (trimmedNew.length < 4) return false
        storePasswordHash(trimmedNew)
        return true
    }

    private fun storePasswordHash(password: String) {
        val salt = ByteArray(16)
        SecureRandom().nextBytes(salt)
        val hash = deriveHash(salt, password)
        prefs.edit()
            .putString(KEY_SALT, Base64.encodeToString(salt, Base64.NO_WRAP))
            .putString(KEY_HASH, Base64.encodeToString(hash, Base64.NO_WRAP))
            .apply()
    }

    private fun deriveHash(salt: ByteArray, password: String): ByteArray {
        val digest = MessageDigest.getInstance("SHA-256")
        digest.update(salt)
        digest.update(":".toByteArray(Charsets.UTF_8))
        var current = digest.digest(password.toByteArray(Charsets.UTF_8))
        repeat(1000) {
            digest.reset()
            digest.update(salt)
            current = digest.digest(current)
        }
        return current
    }

    companion object {
        private const val KEY_SALT = "admin_salt_b64"
        private const val KEY_HASH = "admin_hash_b64"
    }
}
