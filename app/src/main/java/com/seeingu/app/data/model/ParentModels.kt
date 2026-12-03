package com.seeingu.app.data.model

/**
 * Parent-side models: the traffic-light copy, tailored tips, mentor
 * (volunteer) suggestions, the hobby questionnaire, and the post-meeting summary.
 *
 * Text may contain the token [CHILD_TOKEN], replaced with the registered child's
 * first name at render time via [withChild].
 */
const val CHILD_TOKEN = "{child}"

fun String.withChild(name: String): String = replace(CHILD_TOKEN, name)

/** Copy for one traffic-light stage. */
data class StageCopy(
    val name: String,
    val label: String,
    /** Careful, non-labelling description of what the pattern looks like. */
    val description: String,
    /** How often the parent hears from us at this stage, and what happens next. */
    val cadence: String,
    val confidence: String,
    /** Weekly flag score for the last 6 weeks, oldest first (same units as [flagScore]). */
    val history: List<Int>,
)

data class Tip(
    val emoji: String,
    val title: String,
    val body: String,
    val why: String,
    /** True for the tip that leads into the questionnaire → mentors flow. */
    val leadsToMentors: Boolean = false,
)

/** A verified community volunteer. Never sees the child's stage or sensitive data. */
data class Mentor(
    val id: String,
    val name: String,
    val age: Int,
    val emoji: String,
    val area: String,
    val verifiedBy: String,
    val interests: List<String>,
    /** Match reasons only — no numeric score is ever shown. */
    val reasons: List<String>,
    /** Time windows shared by the child and the mentor. */
    val slots: List<String>,
)

enum class QuizKind { MULTI, SINGLE, TEXT, AVAILABILITY, AREA }

data class QuizQuestion(
    val id: String,
    val title: String,
    val hint: String,
    val kind: QuizKind,
    val options: List<String> = emptyList(),
    val withFreeText: Boolean = false,
)

/** What the mentor reported after the meeting, plus follow-up tracking. */
data class MeetingSummary(
    val howWas: String,
    val wantsToMeetAgain: Boolean,
    val mentorNote: String,
    val insights: List<Pair<String, String>>, // emoji to text
    val scoreBefore: Int,
    val scoreNow: Int,
)
