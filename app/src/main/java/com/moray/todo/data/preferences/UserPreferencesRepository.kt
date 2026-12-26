package com.moray.todo.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.intPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.moray.todo.domain.model.AppThemePalette
import com.moray.todo.domain.model.ThemeMode
import com.moray.todo.domain.model.UserPreferences
import com.moray.todo.domain.query.SmartList
import com.moray.todo.domain.query.SmartListSerializer
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.morayDataStore: DataStore<Preferences> by preferencesDataStore(
    name = "moray_user_prefs"
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val PALETTE = stringPreferencesKey("palette")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val SHOW_COMPLETED_TODAY = booleanPreferencesKey("show_completed_today")
        val DEFAULT_FOCUS_MINUTES = intPreferencesKey("default_focus_minutes")
        val CUSTOM_SMART_LISTS_JSON = stringPreferencesKey("custom_smart_lists_json")
    }

    val preferencesFlow: Flow<UserPreferences> = context.morayDataStore.data.map { prefs ->
        UserPreferences(
            themeMode = prefs[Keys.THEME_MODE]?.let {
                runCatching { ThemeMode.valueOf(it) }.getOrNull()
            } ?: ThemeMode.SYSTEM,
            dynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: false,
            palette = prefs[Keys.PALETTE]?.let {
                runCatching { AppThemePalette.valueOf(it) }.getOrNull()
            } ?: AppThemePalette.MORAY_TEAL,
            reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
            showCompletedToday = prefs[Keys.SHOW_COMPLETED_TODAY] ?: false,
            defaultFocusMinutes = (prefs[Keys.DEFAULT_FOCUS_MINUTES] ?: 25).coerceIn(5, 120)
        )
    }

    suspend fun setThemeMode(mode: ThemeMode) {
        context.morayDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        context.morayDataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
    }

    suspend fun setPalette(palette: AppThemePalette) {
        context.morayDataStore.edit { it[Keys.PALETTE] = palette.name }
    }

    suspend fun setReducedMotion(enabled: Boolean) {
        context.morayDataStore.edit { it[Keys.REDUCED_MOTION] = enabled }
    }

    suspend fun setShowCompletedToday(show: Boolean) {
        context.morayDataStore.edit { it[Keys.SHOW_COMPLETED_TODAY] = show }
    }

    suspend fun setDefaultFocusMinutes(minutes: Int) {
        context.morayDataStore.edit { it[Keys.DEFAULT_FOCUS_MINUTES] = minutes.coerceIn(5, 120) }
    }

    val customSmartListsFlow: Flow<List<SmartList>> = context.morayDataStore.data.map { prefs ->
        SmartListSerializer.decode(prefs[Keys.CUSTOM_SMART_LISTS_JSON])
    }

    suspend fun saveCustomSmartLists(lists: List<SmartList>) {
        context.morayDataStore.edit { prefs ->
            prefs[Keys.CUSTOM_SMART_LISTS_JSON] = SmartListSerializer.encode(lists)
        }
    }

    suspend fun clearCustomSmartLists() {
        context.morayDataStore.edit { prefs ->
            prefs.remove(Keys.CUSTOM_SMART_LISTS_JSON)
        }
    }
}
