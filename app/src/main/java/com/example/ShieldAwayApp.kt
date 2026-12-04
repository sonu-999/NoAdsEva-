package com.example

import android.app.Application
import com.example.data.local.ShieldDatabase
import com.example.data.preferences.ShieldPreferences
import com.example.data.repository.ShieldRepository
import com.example.domain.engine.FilterEngine
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class ShieldAwayApp : Application() {
    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    val database: ShieldDatabase by lazy { ShieldDatabase.getInstance(this) }
    val preferences: ShieldPreferences by lazy { ShieldPreferences(this) }
    val filterEngine: FilterEngine by lazy { FilterEngine() }
    val repository: ShieldRepository by lazy {
        ShieldRepository(
            context = this,
            dao = database.shieldDao(),
            filterEngine = filterEngine,
        )
    }

    override fun onCreate() {
        super.onCreate()
        appScope.launch {
            repository.initialize()
        }
    }
}
