package com.tamimarafat.ferngeist.core.common.ui.theme

import android.content.Context
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.runtime.Composable
import androidx.datastore.preferences.core.MutablePreferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

private val Context.themeDataStore by preferencesDataStore(name = "ferngeist_theme")

/** Whether the app is light or dark: as the system is, or fixed. */
enum class ThemeMode { SYSTEM, LIGHT, DARK }

/** The picked palette and mode. */
data class ThemeChoice(
    val palette: FernPalette,
    val mode: ThemeMode,
)

@Composable
fun ThemeMode.isDark(): Boolean =
    when (this) {
        ThemeMode.SYSTEM -> isSystemInDarkTheme()
        ThemeMode.LIGHT -> false
        ThemeMode.DARK -> true
    }

/** The picked colour theme. Built by hand where it is read or set, so it takes no injection. */
class ThemePreferences(
    context: Context,
    ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
) {
    private val dataStore = context.applicationContext.themeDataStore

    // A pick outlives the picker that made it, so the write does not run in its composition.
    private val scope = CoroutineScope(SupervisorJob() + ioDispatcher)

    val choice: Flow<ThemeChoice> =
        dataStore.data.map { prefs ->
            ThemeChoice(
                palette = FernPalette.entries.firstOrNull { it.name == prefs[keyPalette] } ?: FernPalette.PRIMER,
                mode = ThemeMode.entries.firstOrNull { it.name == prefs[keyMode] } ?: ThemeMode.SYSTEM,
            )
        }

    fun setPalette(palette: FernPalette) = write { it[keyPalette] = palette.name }

    fun setMode(mode: ThemeMode) = write { it[keyMode] = mode.name }

    private fun write(change: (MutablePreferences) -> Unit) {
        scope.launch { dataStore.edit(change) }
    }

    private companion object {
        val keyPalette = stringPreferencesKey("palette")
        val keyMode = stringPreferencesKey("mode")
    }
}
