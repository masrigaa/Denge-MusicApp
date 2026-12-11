package com.asla.denge.data.repository

import android.content.Context
import android.content.SharedPreferences
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.asla.denge.domain.model.AudioQuality
import com.asla.denge.domain.model.ThemeMode
import com.asla.denge.domain.repository.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private val Context.settingsDataStore: DataStore<Preferences> by preferencesDataStore(name = "denge_user_settings")

class SettingsRepositoryImpl(
    private val context: Context,
) : SettingsRepository {

    private val prefs: SharedPreferences =
        context.getSharedPreferences("denge_settings_prefs", Context.MODE_PRIVATE)

    private val _audioQuality = MutableStateFlow(
        AudioQuality.fromId(prefs.getString(KEY_AUDIO_QUALITY, AudioQuality.HIGH.id))
    )

    private val initialTheme = prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.id)
    private val _themeMode = MutableStateFlow(ThemeMode.fromId(initialTheme))

    private val _autoShowRomanization = MutableStateFlow(
        prefs.getBoolean(KEY_AUTO_SHOW_ROMANIZATION, true)
    )
    private val _autoSyncLyrics = MutableStateFlow(
        prefs.getBoolean(KEY_AUTO_SYNC_LYRICS, true)
    )
    private val _hasSeenLyricsHint = MutableStateFlow(
        prefs.getBoolean(KEY_HAS_SEEN_LYRICS_HINT, false)
    )

    init {
        CoroutineScope(Dispatchers.IO).launch {
            context.settingsDataStore.data
                .map { preferences ->
                    preferences[THEME_MODE_PREF_KEY]?.let { ThemeMode.fromId(it) }
                        ?: ThemeMode.fromId(prefs.getString(KEY_THEME_MODE, ThemeMode.SYSTEM.id))
                }
                .collect { mode ->
                    _themeMode.value = mode
                }
        }
    }

    override fun getAudioQuality(): Flow<AudioQuality> = _audioQuality.asStateFlow()

    override suspend fun setAudioQuality(quality: AudioQuality) {
        prefs.edit().putString(KEY_AUDIO_QUALITY, quality.id).apply()
        _audioQuality.value = quality
    }

    override fun getAudioQualitySync(): AudioQuality {
        return _audioQuality.value
    }

    override fun getThemeMode(): Flow<ThemeMode> = _themeMode.asStateFlow()

    override suspend fun setThemeMode(mode: ThemeMode) {
        _themeMode.value = mode
        prefs.edit().putString(KEY_THEME_MODE, mode.id).apply()
        context.settingsDataStore.edit { preferences ->
            preferences[THEME_MODE_PREF_KEY] = mode.id
        }
    }

    override fun getThemeModeSync(): ThemeMode {
        return _themeMode.value
    }

    override fun getAutoShowRomanization(): Flow<Boolean> = _autoShowRomanization.asStateFlow()

    override suspend fun setAutoShowRomanization(enabled: Boolean) {
        _autoShowRomanization.value = enabled
        prefs.edit().putBoolean(KEY_AUTO_SHOW_ROMANIZATION, enabled).apply()
    }

    override fun getAutoShowRomanizationSync(): Boolean = _autoShowRomanization.value

    override fun getAutoSyncLyrics(): Flow<Boolean> = _autoSyncLyrics.asStateFlow()

    override suspend fun setAutoSyncLyrics(enabled: Boolean) {
        _autoSyncLyrics.value = enabled
        prefs.edit().putBoolean(KEY_AUTO_SYNC_LYRICS, enabled).apply()
    }

    override fun getAutoSyncLyricsSync(): Boolean = _autoSyncLyrics.value

    override fun isBatteryPromptDismissed(): Boolean {
        return prefs.getBoolean(KEY_BATTERY_PROMPT_DISMISSED, false)
    }

    override fun setBatteryPromptDismissed(dismissed: Boolean) {
        prefs.edit().putBoolean(KEY_BATTERY_PROMPT_DISMISSED, dismissed).apply()
    }

    override fun getHasSeenLyricsHint(): Flow<Boolean> = _hasSeenLyricsHint.asStateFlow()

    override fun getHasSeenLyricsHintSync(): Boolean = _hasSeenLyricsHint.value

    override fun setLyricsHintSeen(seen: Boolean) {
        _hasSeenLyricsHint.value = seen
        prefs.edit().putBoolean(KEY_HAS_SEEN_LYRICS_HINT, seen).apply()
    }

    companion object {
        private const val KEY_AUDIO_QUALITY = "audio_quality"
        private const val KEY_THEME_MODE = "theme_mode"
        private const val KEY_AUTO_SHOW_ROMANIZATION = "auto_show_romanization"
        private const val KEY_AUTO_SYNC_LYRICS = "auto_sync_lyrics"
        private const val KEY_BATTERY_PROMPT_DISMISSED = "battery_prompt_dismissed"
        private const val KEY_HAS_SEEN_LYRICS_HINT = "has_seen_lyrics_hint"
        val THEME_MODE_PREF_KEY = stringPreferencesKey("theme_mode")
    }
}

