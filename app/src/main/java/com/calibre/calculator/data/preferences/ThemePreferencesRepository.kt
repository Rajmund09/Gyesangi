package com.calibre.calculator.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.calibre.calculator.domain.calculator.HistoryEntry
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

enum class ButtonSoundStyle(val id: String, val label: String, val description: String) {
    APPLE("apple", "Apple Tock", "Soft muted tap inspired by iOS"),
    SAMSUNG("samsung", "Samsung Crisp", "Bright snappy One UI glass click"),
    VIVO("vivo", "Vivo Soft", "Warm rounded OriginOS pop"),
    RETRO_BEEP("retro_beep", "Retro Beep", "Classic LCD pocket-calculator chirp");

    companion object {
        fun fromId(id: String?): ButtonSoundStyle = entries.firstOrNull { it.id == id } ?: APPLE
    }
}

enum class AppDesignStyle(val id: String, val label: String, val description: String) {
    RETRO_3D("retro_3d", "Retro 3D", "Tactile hardware keys & inverted LCD"),
    CLASSIC_MINIMAL("classic_minimal", "Classic Minimal", "Clean flat editorial interface");

    companion object {
        fun fromId(id: String?): AppDesignStyle = entries.firstOrNull { it.id == id } ?: RETRO_3D
    }
}

private val Context.themeDataStore: DataStore<Preferences> by preferencesDataStore(name = "calibre_preferences")

data class UserPreferences(
    val isDarkTheme: Boolean? = null,
    val designStyleId: String = AppDesignStyle.RETRO_3D.id,
    val buttonSoundsEnabled: Boolean = false,
    val buttonSoundStyle: String = ButtonSoundStyle.APPLE.id,
    val fontStyleId: String = "retro_tech",
    val hapticsEnabled: Boolean = true,
    val history: List<HistoryEntry> = emptyList()
)

class ThemePreferencesRepository(private val context: Context) {

    private val isDarkThemeKey = booleanPreferencesKey("is_dark_theme")
    private val designStyleKey = stringPreferencesKey("design_style")
    private val buttonSoundsKey = booleanPreferencesKey("button_sounds")
    private val buttonSoundStyleKey = stringPreferencesKey("button_sound_style")
    private val fontStyleKey = stringPreferencesKey("calc_font_style")
    private val hapticsKey = booleanPreferencesKey("haptics_enabled")
    private val historyKey = stringPreferencesKey("calculation_history")

    private val recordSeparator = "\u001E"
    private val fieldSeparator = "\u001F"

    val preferences: Flow<UserPreferences> = context.themeDataStore.data.map { prefs ->
        UserPreferences(
            isDarkTheme = prefs[isDarkThemeKey],
            designStyleId = prefs[designStyleKey] ?: AppDesignStyle.RETRO_3D.id,
            buttonSoundsEnabled = prefs[buttonSoundsKey] ?: false,
            buttonSoundStyle = prefs[buttonSoundStyleKey] ?: ButtonSoundStyle.APPLE.id,
            fontStyleId = prefs[fontStyleKey] ?: "retro_tech",
            hapticsEnabled = prefs[hapticsKey] ?: true,
            history = decodeHistory(prefs[historyKey].orEmpty())
        )
    }

    suspend fun setDarkTheme(isDark: Boolean) {
        context.themeDataStore.edit { it[isDarkThemeKey] = isDark }
    }

    suspend fun setDesignStyle(styleId: String) {
        context.themeDataStore.edit { it[designStyleKey] = styleId }
    }

    suspend fun setButtonSounds(enabled: Boolean) {
        context.themeDataStore.edit { it[buttonSoundsKey] = enabled }
    }

    suspend fun setButtonSoundStyle(styleId: String) {
        context.themeDataStore.edit { it[buttonSoundStyleKey] = styleId }
    }

    suspend fun setFontStyle(fontStyleId: String) {
        context.themeDataStore.edit { it[fontStyleKey] = fontStyleId }
    }

    suspend fun setHaptics(enabled: Boolean) {
        context.themeDataStore.edit { it[hapticsKey] = enabled }
    }

    suspend fun saveHistory(entries: List<HistoryEntry>) {
        context.themeDataStore.edit {
            it[historyKey] = encodeHistory(entries.take(100))
        }
    }

    private fun encodeHistory(entries: List<HistoryEntry>): String {
        return entries.joinToString(separator = recordSeparator) { entry ->
            listOf(entry.dateGroup, entry.expression, entry.result, entry.rawResult)
                .joinToString(separator = fieldSeparator)
        }
    }

    private fun decodeHistory(encoded: String): List<HistoryEntry> {
        if (encoded.isBlank()) return emptyList()
        return encoded.split(recordSeparator).mapNotNull { row ->
            val parts = row.split(fieldSeparator)
            if (parts.size == 4) {
                HistoryEntry(
                    dateGroup = parts[0],
                    expression = parts[1],
                    result = parts[2],
                    rawResult = parts[3]
                )
            } else {
                null
            }
        }
    }
}
