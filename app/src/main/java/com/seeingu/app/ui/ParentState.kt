package com.seeingu.app.ui

import com.seeingu.app.data.mock.ParentMockData
import com.seeingu.app.data.model.ActivitySignals
import com.seeingu.app.data.model.FlagKind
import com.seeingu.app.data.model.Mentor
import com.seeingu.app.data.model.Stage
import com.seeingu.app.data.model.StageCopy
import com.seeingu.app.data.model.evaluateFlags
import com.seeingu.app.data.model.flagScore
import com.seeingu.app.data.model.stageForScore

/** Everything the parent-side screens show or collect. */
data class ParentState(
    val parentName: String = "",
    val phone: String = "",
    val otpSent: Boolean = false,
    val childName: String = ParentMockData.DEFAULT_CHILD_NAME,
    val childAge: Int = ParentMockData.DEFAULT_CHILD_AGE,
    val paired: Boolean = false,

    /** Today's signals from the repository (mock or real flavor); null until loaded. */
    val liveSignals: ActivitySignals? = null,
    /** Demo switcher override; null shows [liveSignals]. */
    val demoStage: Stage? = null,
    val lightFeedbackSent: Boolean = false,

    val quizAnswers: Map<String, Set<String>> = ParentMockData.defaultAnswers,
    val quizText: Map<String, String> = emptyMap(),
    val quizDone: Boolean = false,

    val chosenMentorId: String? = null,
    val chosenSlot: String? = null,
    val meetingPlace: String = ParentMockData.meetingPlaces.first(),
    val meetingDone: Boolean = false,
    val parentFeedbackSent: Boolean = false,
) {
    val signals: ActivitySignals
        get() = demoStage?.let { ParentMockData.signalPresets.getValue(it) }
            ?: liveSignals
            ?: ParentMockData.signalPresets.getValue(Stage.RED)

    /** Every flag rule that matched — concerning (weight > 0) and reassuring (weight < 0). */
    val flags: List<FlagKind> get() = signals.evaluateFlags()
    val flagScore: Int get() = flags.flagScore()
    val stage: Stage get() = stageForScore(flagScore)
    val stageCopy: StageCopy get() = ParentMockData.stageCopy.getValue(stage)

    /** Tailored tips open from yellow; questionnaire, mentors and summary only at red. */
    val tipsOpen: Boolean get() = stage != Stage.GREEN
    val redFlowOpen: Boolean get() = stage == Stage.RED

    val chosenMentor: Mentor? get() = ParentMockData.mentors.firstOrNull { it.id == chosenMentorId }
}
