package com.smapp.brinme.storage

import android.content.Context
import android.content.SharedPreferences
import com.smapp.brinme.data.User
import kotlinx.serialization.json.Json

class AndroidUserStorage(context: Context) : UserStorage {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("user_prefs", Context.MODE_PRIVATE)

    override fun saveUser(user: User) {
        val json = Json.encodeToString(user)
        prefs.edit().putString("user", json).apply()
    }

    override fun getUser(): User? {
        val json = prefs.getString("user", null) ?: return null
        return try {
            Json.decodeFromString<User>(json)
        } catch (e: Exception) {
            null
        }
    }

    override fun clearUser() {
        prefs.edit().remove("user").apply()
    }
}