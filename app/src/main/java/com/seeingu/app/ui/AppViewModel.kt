package com.seeingu.app.ui

import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.seeingu.app.data.model.AppMode
import com.seeingu.app.data.model.CaptureMode
import com.seeingu.app.data.model.DashboardData
import com.seeingu.app.data.model.Stage
import com.seeingu.app.data.repository.SeeingURepository
import com.seeingu.app.prefs.AppPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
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

    // ------------------------------------------------------------------
    // Parent side: registration, pairing, traffic light, mentors (mock).
    // ------------------------------------------------------------------

    private val _parent = MutableStateFlow(ParentState())
    val parent: StateFlow<ParentState> = _parent

    /** Feeds today's real/mock signals into the parent screens (once). */
    fun loadParentSignals() = viewModelScope.launch {
        if (_parent.value.liveSignals != null) return@launch
        val signals = repo.loadDashboard().activitySignals
        _parent.update { it.copy(liveSignals = signals) }
    }

    fun sendOtp(parentName: String, phone: String) =
        _parent.update { it.copy(parentName = parentName, phone = phone, otpSent = true) }

    fun completeRegistration(childName: String, childAge: Int) =
        _parent.update { it.copy(childName = childName, childAge = childAge) }

    fun markChildPaired() = _parent.update { it.copy(paired = true) }

    /** Demo-only: replay a canned green/yellow/red day; null = today's actual signals. */
    fun setDemoStage(stage: Stage?) = _parent.update { it.copy(demoStage = stage) }

    fun sendLightFeedback() = _parent.update { it.copy(lightFeedbackSent = true) }

    fun toggleQuizOption(questionId: String, option: String, single: Boolean) = _parent.update { s ->
        val current = s.quizAnswers[questionId].orEmpty()
        val next = when {
            single -> setOf(option)
            option in current -> current - option
            else -> current + option
        }
        s.copy(quizAnswers = s.quizAnswers + (questionId to next))
    }

    fun setQuizText(questionId: String, text: String) =
        _parent.update { it.copy(quizText = it.quizText + (questionId to text)) }

    fun submitQuiz() = _parent.update { it.copy(quizDone = true) }

    fun inviteMentor(mentorId: String, slot: String, place: String) =
        _parent.update { it.copy(chosenMentorId = mentorId, chosenSlot = slot, meetingPlace = place, meetingDone = false) }

    fun cancelMentorInvite() =
        _parent.update { it.copy(chosenMentorId = null, chosenSlot = null, meetingDone = false) }

    /** Demo-only: pretend the first meeting took place. */
    fun markMeetingDone() = _parent.update { it.copy(meetingDone = true) }

    fun sendParentMeetingFeedback() = _parent.update { it.copy(parentFeedbackSent = true) }
}
