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
        val THEME_MODE = stringPreferencesKey("theme_mode") // system, day, morning, evening, night, winter
        val BG_COLOR = stringPreferencesKey("bg_color") // hex ARGB
        val ACCENT_COLOR = stringPreferencesKey("accent_color")
        val AURORA = booleanPreferencesKey("aurora")
        val SHOW_LABELS = booleanPreferencesKey("show_labels")
        val NAV_POSITION = stringPreferencesKey("nav_position") // center, left, right, top
        val PLAYER_STYLE = stringPreferencesKey("player_style") // vibe, youtube_music, minimal
        val BG_PLAY = booleanPreferencesKey("bg_play")
        val DISLIKES = stringPreferencesKey("dislikes") // videoId:state,...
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
    val themeMode: Flow<String> = context.dataStore.data.map { it[K.THEME_MODE] ?: "system" }
    val bgColor: Flow<String> = context.dataStore.data.map { it[K.BG_COLOR] ?: "#080412" }
    val accentColor: Flow<String> = context.dataStore.data.map { it[K.ACCENT_COLOR] ?: "#7B61FF" }
    val aurora: Flow<Boolean> = context.dataStore.data.map { it[K.AURORA] ?: true }
    val showLabels: Flow<Boolean> = context.dataStore.data.map { it[K.SHOW_LABELS] ?: false }
    val navPosition: Flow<String> = context.dataStore.data.map { it[K.NAV_POSITION] ?: "center" }
    val playerStyle: Flow<String> = context.dataStore.data.map { it[K.PLAYER_STYLE] ?: "vibe" }
    val bgPlay: Flow<Boolean> = context.dataStore.data.map { it[K.BG_PLAY] ?: false }
    val dislikes: Flow<String> = context.dataStore.data.map { it[K.DISLIKES] ?: "" }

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
    suspend fun setThemeMode(v: String) = context.dataStore.edit { it[K.THEME_MODE] = v }
    suspend fun setBgColor(v: String) = context.dataStore.edit { it[K.BG_COLOR] = v }
    suspend fun setAccentColor(v: String) = context.dataStore.edit { it[K.ACCENT_COLOR] = v }
    suspend fun setAurora(v: Boolean) = context.dataStore.edit { it[K.AURORA] = v }
    suspend fun setShowLabels(v: Boolean) = context.dataStore.edit { it[K.SHOW_LABELS] = v }
    suspend fun setNavPosition(v: String) = context.dataStore.edit { it[K.NAV_POSITION] = v }
    suspend fun setPlayerStyle(v: String) = context.dataStore.edit { it[K.PLAYER_STYLE] = v }
    suspend fun setBgPlay(v: Boolean) = context.dataStore.edit { it[K.BG_PLAY] = v }
    suspend fun setDislikes(v: String) = context.dataStore.edit { it[K.DISLIKES] = v }
}
