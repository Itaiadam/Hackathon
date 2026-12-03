package com.seeingu.app.data.repository

import android.content.Context
import com.seeingu.app.BuildConfig
import com.seeingu.app.data.mock.MockData
import com.seeingu.app.data.model.CaptureMode
import com.seeingu.app.data.model.DashboardData
import com.seeingu.app.data.model.deriveActivitySignals
import com.seeingu.app.data.real.CallLogReader
import kotlinx.coroutines.delay

/**
 * Single source of truth for captured data.
 *
 * Mock vs. real isn't a setting you flip at runtime — it's which version of the
 * app you built/installed (the "mock" and "real" Gradle product flavors; see
 * app/build.gradle.kts). The "mock" version always returns canned [MockData].
 * The "real" version reads from actual on-device sources where they're wired up
 * — currently just the call log, whose answered calls also feed the real
 * OUTGOING_CALLS/INCOMING_CALLS/NO_CALLS flags. Messages, notifications, and
 * the rest of the activity signals (location, groups, invites) are still
 * mock-backed pending a real capture/sync pipeline (see README "What to build next").
 */
class SeeingURepository(context: Context) {
    private val callLogReader = CallLogReader(context)

    /** Which version of the app this build is — read-only, fixed at build time. */
    val captureMode: CaptureMode = if (BuildConfig.REAL_CAPTURE) CaptureMode.REAL else CaptureMode.MOCK

    suspend fun loadDashboard(): DashboardData {
        delay(400) // simulate a sync round-trip
        return when (captureMode) {
            CaptureMode.MOCK -> MockData.dashboard
            CaptureMode.REAL -> {
                val realCalls = callLogReader.readRecentCalls()
                MockData.dashboard.copy(
                    calls = realCalls,
                    activitySignals = deriveActivitySignals(
                        messages = MockData.messages,
                        calls = realCalls,
                        familyContacts = MockData.child.familyContacts,
                        manual = MockData.dashboard.activitySignals,
                    ),
                )
            }
        }
    }

    fun capturedCount(): Int = MockData.messages.size + MockData.notifications.size
}
