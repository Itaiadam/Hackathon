package com.seeingu.app.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seeingu.app.data.model.AppMode
import com.seeingu.app.data.model.CaptureMode
import com.seeingu.app.data.model.DashboardData
import com.seeingu.app.data.repository.SeeingURepository
import com.seeingu.app.prefs.AppPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.launch

/** Holds cross-screen state: chosen mode, the pending PIN, and dashboard data. */
class AppViewModel(private val prefs: AppPreferences, appContext: Context) : ViewModel() {

    private val repo = SeeingURepository(appContext)

    private val _dashboard = MutableStateFlow<DashboardData?>(null)
    val dashboard: StateFlow<DashboardData?> = _dashboard

    /** Fixed for the lifetime of the app — it's a build flavor, not a runtime setting. */
    val captureMode: CaptureMode = repo.captureMode

    var pendingPin: String = ""
        private set

    fun setPendingPin(pin: String) { pendingPin = pin }

    fun chooseMode(mode: AppMode) = viewModelScope.launch { prefs.setMode(mode) }

    fun completeChildSetup() = viewModelScope.launch {
        prefs.setParentPin(pendingPin)
        prefs.markSetupDone()
    }

    suspend fun verifyPin(input: String): Boolean = prefs.verifyPin(input)

    fun loadDashboard() = viewModelScope.launch { _dashboard.value = repo.loadDashboard() }

    fun capturedCount() = repo.capturedCount()

    fun wipe() = viewModelScope.launch { prefs.wipeAll() }
}
