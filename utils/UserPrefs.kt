package com.attendance.tracker.utils

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.map

val Context.dataStore: DataStore<Preferences> by preferencesDataStore("user_prefs")

object PrefKeys {
    val USER_ID   = intPreferencesKey("user_id")
    val USER_ROLE = stringPreferencesKey("user_role")
    val USER_NAME = stringPreferencesKey("user_name")
}

class UserPrefs(private val ctx: Context) {
    val userId   = ctx.dataStore.data.map { it[PrefKeys.USER_ID]   ?: -1 }
    val userRole = ctx.dataStore.data.map { it[PrefKeys.USER_ROLE] ?: "" }
    val userName = ctx.dataStore.data.map { it[PrefKeys.USER_NAME] ?: "" }

    suspend fun save(id: Int, role: String, name: String) {
        ctx.dataStore.edit {
            it[PrefKeys.USER_ID]   = id
            it[PrefKeys.USER_ROLE] = role
            it[PrefKeys.USER_NAME] = name
        }
    }
    suspend fun clear() = ctx.dataStore.edit { it.clear() }
}
