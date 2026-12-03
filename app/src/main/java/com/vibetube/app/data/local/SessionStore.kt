package com.vibetube.app.data.local

import android.content.Context
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore("vibetube_settings")

class SessionStore(private val context: Context) {
    private object K {
        val USER_ID = stringPreferencesKey("user_id")
        val DARK = booleanPreferencesKey("dark_theme")
        val AUTOPLAY = booleanPreferencesKey("autoplay")
        val QUALITY = stringPreferencesKey("quality")
        val NOTIFS = booleanPreferencesKey("notifications")
        val SHUFFLE = booleanPreferencesKey("shuffle")
        val REPEAT = stringPreferencesKey("repeat") // off, one, all
        val EQ_ENABLED = booleanPreferencesKey("eq_enabled")
        val EQ_PRESET = stringPreferencesKey("eq_preset")
        val EQ_BANDS = stringPreferencesKey("eq_bands") // comma separated mB levels
    }

    val userId: Flow<String?> = context.dataStore.data.map { it[K.USER_ID] }
    val darkTheme: Flow<Boolean> = context.dataStore.data.map { it[K.DARK] ?: true }
    val autoplay: Flow<Boolean> = context.dataStore.data.map { it[K.AUTOPLAY] ?: true }
    val quality: Flow<String> = context.dataStore.data.map { it[K.QUALITY] ?: "Auto" }
    val notifications: Flow<Boolean> = context.dataStore.data.map { it[K.NOTIFS] ?: true }
    val shuffle: Flow<Boolean> = context.dataStore.data.map { it[K.SHUFFLE] ?: false }
    val repeat: Flow<String> = context.dataStore.data.map { it[K.REPEAT] ?: "off" }
    val eqEnabled: Flow<Boolean> = context.dataStore.data.map { it[K.EQ_ENABLED] ?: false }
    val eqPreset: Flow<String> = context.dataStore.data.map { it[K.EQ_PRESET] ?: "Custom" }
    val eqBands: Flow<String> = context.dataStore.data.map { it[K.EQ_BANDS] ?: "" }

    suspend fun setUserId(id: String?) = context.dataStore.edit { if (id == null) it.remove(K.USER_ID) else it[K.USER_ID] = id }
    suspend fun setDark(v: Boolean) = context.dataStore.edit { it[K.DARK] = v }
    suspend fun setAutoplay(v: Boolean) = context.dataStore.edit { it[K.AUTOPLAY] = v }
    suspend fun setQuality(v: String) = context.dataStore.edit { it[K.QUALITY] = v }
    suspend fun setNotifications(v: Boolean) = context.dataStore.edit { it[K.NOTIFS] = v }
    suspend fun setShuffle(v: Boolean) = context.dataStore.edit { it[K.SHUFFLE] = v }
    suspend fun setRepeat(v: String) = context.dataStore.edit { it[K.REPEAT] = v }
    suspend fun setEqEnabled(v: Boolean) = context.dataStore.edit { it[K.EQ_ENABLED] = v }
    suspend fun setEqPreset(v: String) = context.dataStore.edit { it[K.EQ_PRESET] = v }
    suspend fun setEqBands(v: String) = context.dataStore.edit { it[K.EQ_BANDS] = v }
}
