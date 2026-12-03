package com.seeingu.app.data.repository

import com.seeingu.app.data.mock.MockData
import com.seeingu.app.data.model.DashboardData
import kotlinx.coroutines.delay

/**
 * Single source of truth for captured data. v1 returns mock data; later this
 * fetches from the on-device capture store (child) or the paired device (parent).
 */
class SeeingURepository {
    suspend fun loadDashboard(): DashboardData {
        delay(400) // simulate a sync round-trip
        return MockData.dashboard
    }

    fun capturedCount(): Int = MockData.messages.size + MockData.notifications.size
}
