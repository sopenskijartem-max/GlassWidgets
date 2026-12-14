package com.artem.glasswidgets.data

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.*
import androidx.datastore.preferences.preferencesDataStore
import com.artem.glasswidgets.model.HapticStrength
import com.artem.glasswidgets.model.WidgetConfig
import com.artem.glasswidgets.model.WidgetStyle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.runBlocking

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "glass_widgets_prefs")

class SettingsRepository(private val context: Context) {

    companion object {
        private val KEY_STYLE = stringPreferencesKey("style")
        private val KEY_ACCENT = longPreferencesKey("accent_color")
        private val KEY_TEXT_COLOR = longPreferencesKey("text_color")
        private val KEY_OPACITY = floatPreferencesKey("opacity")
        private val KEY_EDGE = floatPreferencesKey("edge_highlight")
        private val KEY_HAPTIC = stringPreferencesKey("haptic_strength")
        private val KEY_FAVORITES = stringSetPreferencesKey("favorite_packages")
    }

    val configFlow: Flow<WidgetConfig> = context.dataStore.data.map { prefs ->
        val styleName = prefs[KEY_STYLE] ?: WidgetStyle.LIQUID_GLASS.name
        val style = runCatching { WidgetStyle.valueOf(styleName) }.getOrDefault(WidgetStyle.LIQUID_GLASS)

        val hapticName = prefs[KEY_HAPTIC] ?: HapticStrength.LIGHT.name
        val haptic = runCatching { HapticStrength.valueOf(hapticName) }.getOrDefault(HapticStrength.LIGHT)

        WidgetConfig(
            style = style,
            accentColor = prefs[KEY_ACCENT] ?: 0xFF38BDF8L,
            textColor = prefs[KEY_TEXT_COLOR] ?: 0xFFFFFFFFL,
            opacity = (prefs[KEY_OPACITY] ?: 0.35f).coerceIn(0.05f, 0.95f),
            edgeHighlight = (prefs[KEY_EDGE] ?: 0.75f).coerceIn(0f, 1f),
            hapticStrength = haptic,
            favoritePackages = prefs[KEY_FAVORITES]?.toList()?.take(8) ?: emptyList()
        )
    }

    fun getConfigSync(): WidgetConfig = runBlocking {
        configFlow.first()
    }

    suspend fun saveConfig(config: WidgetConfig) {
        context.dataStore.edit { prefs ->
            prefs[KEY_STYLE] = config.style.name
            prefs[KEY_ACCENT] = config.accentColor
            prefs[KEY_TEXT_COLOR] = config.textColor
            prefs[KEY_OPACITY] = config.opacity.coerceIn(0.05f, 0.95f)
            prefs[KEY_EDGE] = config.edgeHighlight.coerceIn(0f, 1f)
            prefs[KEY_HAPTIC] = config.hapticStrength.name
            prefs[KEY_FAVORITES] = config.favoritePackages.take(8).toSet()
        }
    }
}

