package com.asla.denge.domain.repository

import com.asla.denge.domain.model.AudioQuality
import com.asla.denge.domain.model.ThemeMode
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun getAudioQuality(): Flow<AudioQuality>
    suspend fun setAudioQuality(quality: AudioQuality)
    fun getAudioQualitySync(): AudioQuality

    fun getThemeMode(): Flow<ThemeMode>
    suspend fun setThemeMode(mode: ThemeMode)
    fun getThemeModeSync(): ThemeMode

    fun getAutoShowRomanization(): Flow<Boolean>
    suspend fun setAutoShowRomanization(enabled: Boolean)
    fun getAutoShowRomanizationSync(): Boolean

    fun getAutoSyncLyrics(): Flow<Boolean>
    suspend fun setAutoSyncLyrics(enabled: Boolean)
    fun getAutoSyncLyricsSync(): Boolean

    fun isBatteryPromptDismissed(): Boolean
    fun setBatteryPromptDismissed(dismissed: Boolean)

    fun getHasSeenLyricsHint(): Flow<Boolean>
    fun getHasSeenLyricsHintSync(): Boolean
    fun setLyricsHintSeen(seen: Boolean)
}

