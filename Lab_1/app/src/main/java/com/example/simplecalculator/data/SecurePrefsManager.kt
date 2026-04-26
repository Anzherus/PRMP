package com.example.simplecalculator.data

import android.content.Context
import android.content.SharedPreferences
import android.util.Log
import androidx.security.crypto.EncryptedSharedPreferences
import androidx.security.crypto.MasterKeys
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FirebaseFirestore
import java.util.UUID

class SecurePrefsManager(context: Context) {

    private val masterKeyAlias = MasterKeys.getOrCreate(MasterKeys.AES256_GCM_SPEC)

    private val encryptedPrefs: SharedPreferences = EncryptedSharedPreferences.create(
        "secure_prefs",
        masterKeyAlias,
        context,
        EncryptedSharedPreferences.PrefKeyEncryptionScheme.AES256_SIV,
        EncryptedSharedPreferences.PrefValueEncryptionScheme.AES256_GCM
    )

    private val db = FirebaseFirestore.getInstance()

    companion object {
        private const val KEY_PIN = "pin_hash"
        private const val KEY_USER_ID = "user_id"
        private const val TAG = "SecurePrefsManager"
    }

    fun getUserId(): String {
        var userId = encryptedPrefs.getString(KEY_USER_ID, null)
        if (userId == null) {
            userId = UUID.randomUUID().toString()
            encryptedPrefs.edit().putString(KEY_USER_ID, userId).apply()
            db.collection("users").document(userId)
                .set(mapOf("createdAt" to Timestamp.now()))
        }
        return userId
    }

    fun isPinSet(): Boolean = encryptedPrefs.getString(KEY_PIN, null) != null

    fun checkPin(pin: String): Boolean = encryptedPrefs.getString(KEY_PIN, null) == pin

    fun savePin(pin: String) {
        encryptedPrefs.edit().putString(KEY_PIN, pin).apply()
        val userId = getUserId()
        db.collection("user_pins").document(userId)
            .set(mapOf("pin" to pin, "updatedAt" to Timestamp.now()))
            .addOnSuccessListener { Log.d(TAG, "PIN saved to Firebase") }
            .addOnFailureListener { Log.e(TAG, "Failed to save PIN", it) }
    }

    fun resetPin() {
        encryptedPrefs.edit().remove(KEY_PIN).apply()
        val userId = getUserId()
        db.collection("user_pins").document(userId).delete()
            .addOnSuccessListener { Log.d(TAG, "PIN deleted from Firebase") }
            .addOnFailureListener { Log.e(TAG, "Failed to delete PIN", it) }
    }

    fun loadPinFromFirebase(onComplete: (restored: Boolean) -> Unit) {
        if (isPinSet()) { onComplete(false); return }
        val userId = getUserId()
        db.collection("user_pins").document(userId).get()
            .addOnSuccessListener { doc ->
                val pin = doc?.getString("pin")
                if (pin != null) {
                    encryptedPrefs.edit().putString(KEY_PIN, pin).apply()
                    Log.d(TAG, "PIN restored from Firebase")
                    onComplete(true)
                } else {
                    onComplete(false)
                }
            }
            .addOnFailureListener {
                Log.e(TAG, "Failed to load PIN from Firebase", it)
                onComplete(false)
            }
    }
}
