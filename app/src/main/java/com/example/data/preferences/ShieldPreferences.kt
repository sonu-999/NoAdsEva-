package com.example.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.example.domain.model.ThemeModePreference
import com.example.domain.model.UpstreamDnsProvider
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.shieldDataStore: DataStore<Preferences> by preferencesDataStore(name = "shield_prefs")

data class ShieldSettings(
    val dynamicColor: Boolean = true,
    val themeMode: ThemeModePreference = ThemeModePreference.SYSTEM,
    val upstreamDns: UpstreamDnsProvider = UpstreamDnsProvider.CLOUDFLARE,
    val zeroIpResponse: Boolean = false,
)

class ShieldPreferences(private val context: Context) {

    private object Keys {
        val DYNAMIC_COLOR = booleanPreferencesKey("dynamic_color")
        val THEME_MODE = stringPreferencesKey("theme_mode")
        val UPSTREAM_DNS = stringPreferencesKey("upstream_dns")
        val ZERO_IP_RESPONSE = booleanPreferencesKey("zero_ip_response")
    }

    val settings: Flow<ShieldSettings> = context.shieldDataStore.data.map { prefs ->
        ShieldSettings(
            dynamicColor = prefs[Keys.DYNAMIC_COLOR] ?: true,
            themeMode = prefs[Keys.THEME_MODE]
                ?.let { name -> ThemeModePreference.entries.firstOrNull { it.name == name } }
                ?: ThemeModePreference.SYSTEM,
            upstreamDns = prefs[Keys.UPSTREAM_DNS]
                ?.let { addr -> UpstreamDnsProvider.fromAddress(addr) }
                ?: UpstreamDnsProvider.CLOUDFLARE,
            zeroIpResponse = prefs[Keys.ZERO_IP_RESPONSE] ?: false,
        )
    }

    suspend fun setDynamicColor(enabled: Boolean) {
        context.shieldDataStore.edit { it[Keys.DYNAMIC_COLOR] = enabled }
    }

    suspend fun setThemeMode(mode: ThemeModePreference) {
        context.shieldDataStore.edit { it[Keys.THEME_MODE] = mode.name }
    }

    suspend fun setUpstreamDns(provider: UpstreamDnsProvider) {
        context.shieldDataStore.edit { it[Keys.UPSTREAM_DNS] = provider.address }
    }

    suspend fun setZeroIpResponse(enabled: Boolean) {
        context.shieldDataStore.edit { it[Keys.ZERO_IP_RESPONSE] = enabled }
    }
}
