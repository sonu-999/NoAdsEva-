package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.AppColorPalette
import com.example.domain.model.SurfaceMode
import com.example.domain.model.ThemeModePreference
import com.example.domain.model.UpstreamDnsProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.shieldDataStore: DataStore<Preferences> by preferencesDataStore(name = "shield_prefs")

data class ShieldSettings(
    val dynamicColor: Boolean = false,
    val themeMode: ThemeModePreference = ThemeModePreference.DARK,
    val surfaceMode: SurfaceMode = SurfaceMode.PURE_BLACK_AMOLED,
    val colorPalette: AppColorPalette = AppColorPalette.DYNAMIC_ACCENT,
    val glassBlurIntensity: Float = 0.72f,
    val glassTintIntensity: Float = 0.50f,
    val amoledAmbientGlow: Boolean = true,
    val reducedMotion: Boolean = false,
    val upstreamDns: UpstreamDnsProvider = UpstreamDnsProvider.CLOUDFLARE,
    val zeroIpResponse: Boolean = false,
)

class ShieldPreferences(private val context: Context) {

    private object Keys {
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val SURFACE_MODE = stringPreferencesKey("surface_mode")
        val COLOR_PALETTE = stringPreferencesKey("color_palette")
        val GLASS_BLUR_INTENSITY = floatPreferencesKey("glass_blur_intensity")
        val GLASS_TINT_INTENSITY = floatPreferencesKey("glass_tint_intensity")
        val AMOLED_AMBIENT_GLOW = booleanPreferencesKey("amoled_ambient_glow")
        val REDUCED_MOTION = booleanPreferencesKey("reduced_motion")
        val UPSTREAM_DNS = stringPreferencesKey("upstream_dns")
        val ZERO_IP_RESPONSE = booleanPreferencesKey("zero_ip_response")
    }

    val settings: Flow<ShieldSettings> = context.shieldDataStore.data.map { prefs ->
        val legacyThemeMode = prefs[Keys.THEME_MODE]
            ?.let { name -> ThemeModePreference.entries.firstOrNull { it.name == name } }
        val resolvedSurfaceMode = prefs[Keys.SURFACE_MODE]
            ?.let { name -> SurfaceMode.entries.firstOrNull { it.name == name } }
            ?: when (legacyThemeMode) {
                ThemeModePreference.LIGHT -> SurfaceMode.FROST_WHITE
                ThemeModePreference.DARK -> SurfaceMode.PURE_BLACK_AMOLED
                ThemeModePreference.SYSTEM -> SurfaceMode.SYSTEM_ADAPTIVE
                null -> SurfaceMode.PURE_BLACK_AMOLED
            }

        val resolvedThemeMode = legacyThemeMode ?: when (resolvedSurfaceMode) {
            SurfaceMode.FROST_WHITE -> ThemeModePreference.LIGHT
            SurfaceMode.PURE_BLACK_AMOLED, SurfaceMode.DEEP_SLATE_DARK -> ThemeModePreference.DARK
            SurfaceMode.SYSTEM_ADAPTIVE -> ThemeModePreference.SYSTEM
        }

        val legacyDynamicColor = prefs[Keys.DYNAMIC_COLOR]
        val resolvedPalette = prefs[Keys.COLOR_PALETTE]
            ?.let { name -> AppColorPalette.entries.firstOrNull { it.name == name } }
            ?: if (legacyDynamicColor == true) AppColorPalette.MATERIAL_YOU else AppColorPalette.DYNAMIC_ACCENT

        ShieldSettings(
            dynamicColor = legacyDynamicColor ?: (resolvedPalette == AppColorPalette.MATERIAL_YOU),
            themeMode = resolvedThemeMode,
            surfaceMode = resolvedSurfaceMode,
            colorPalette = resolvedPalette,
            glassBlurIntensity = (prefs[Keys.GLASS_BLUR_INTENSITY] ?: 0.72f).coerceIn(0f, 1f),
            glassTintIntensity = (prefs[Keys.GLASS_TINT_INTENSITY] ?: 0.50f).coerceIn(0f, 1f),
            amoledAmbientGlow = prefs[Keys.AMOLED_AMBIENT_GLOW] ?: true,
            reducedMotion = prefs[Keys.REDUCED_MOTION] ?: false,
            upstreamDns = prefs[Keys.UPSTREAM_DNS]
                ?.let { addr -> UpstreamDnsProvider.fromAddress(addr) }
                ?: UpstreamDnsProvider.CLOUDFLARE,
            zeroIpResponse = prefs[Keys.ZERO_IP_RESPONSE] ?: false,
        )
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        context.shieldDataStore.edit { prefs ->
            prefs[Keys.DYNAMIC_COLOR] = enabled
            prefs[Keys.COLOR_PALETTE] = if (enabled) {
                AppColorPalette.MATERIAL_YOU.name
            } else {
                AppColorPalette.DYNAMIC_ACCENT.name
            }
        }
    }

    suspend fun setThemeMode(mode: ThemeModePreference) {
        context.shieldDataStore.edit { prefs ->
            prefs[Keys.THEME_MODE] = mode.name
            prefs[Keys.SURFACE_MODE] = when (mode) {
                ThemeModePreference.LIGHT -> SurfaceMode.FROST_WHITE.name
                ThemeModePreference.DARK -> SurfaceMode.PURE_BLACK_AMOLED.name
                ThemeModePreference.SYSTEM -> SurfaceMode.SYSTEM_ADAPTIVE.name
            }
        }
    }

    suspend fun setSurfaceMode(mode: SurfaceMode) {
        context.shieldDataStore.edit { prefs ->
            prefs[Keys.SURFACE_MODE] = mode.name
            prefs[Keys.THEME_MODE] = when (mode) {
                SurfaceMode.FROST_WHITE -> ThemeModePreference.LIGHT.name
                SurfaceMode.PURE_BLACK_AMOLED, SurfaceMode.DEEP_SLATE_DARK -> ThemeModePreference.DARK.name
                SurfaceMode.SYSTEM_ADAPTIVE -> ThemeModePreference.SYSTEM.name
            }
        }
    }

    suspend fun setColorPalette(palette: AppColorPalette) {
        context.shieldDataStore.edit { prefs ->
            prefs[Keys.COLOR_PALETTE] = palette.name
            prefs[Keys.DYNAMIC_COLOR] = (palette == AppColorPalette.MATERIAL_YOU)
        }
    }

    suspend fun setGlassBlurIntensity(intensity: Float) {
        context.shieldDataStore.edit { it[Keys.GLASS_BLUR_INTENSITY] = intensity.coerceIn(0f, 1f) }
    }

    suspend fun setGlassTintIntensity(intensity: Float) {
        context.shieldDataStore.edit { it[Keys.GLASS_TINT_INTENSITY] = intensity.coerceIn(0f, 1f) }
    }

    suspend fun setAmoledAmbientGlow(enabled: Boolean) {
        context.shieldDataStore.edit { it[Keys.AMOLED_AMBIENT_GLOW] = enabled }
    }

    suspend fun setReducedMotion(enabled: Boolean) {
        context.shieldDataStore.edit { it[Keys.REDUCED_MOTION] = enabled }
    }

    suspend fun setUpstreamDns(provider: UpstreamDnsProvider) {
        context.shieldDataStore.edit { it[Keys.UPSTREAM_DNS] = provider.address }
    }

    suspend fun setZeroIpResponse(enabled: Boolean) {
        context.shieldDataStore.edit { it[Keys.ZERO_IP_RESPONSE] = enabled }
    }
}
