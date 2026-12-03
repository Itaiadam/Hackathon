package com.seeingu.app.data.model

/**
 * Every behavioral flag the app can raise from a day's activity, with the weight it
 * contributes to the overall [Stage] score, on a 0–10 severity scale in each direction.
 *
 * Negative (concerning) flags carry a weight of **0 to 10** and push the score up —
 * higher means more severe (e.g. ignoring a friend's specific invitation to meet up in
 * person is weighted higher than simply sending few messages). Positive (reassuring)
 * flags carry a weight of **0 to -10** and pull the score back down — a strong good
 * sign can cancel out a mild concern rather than just being ignored.
 */
enum class FlagKind(val weight: Int, val label: String, val detail: String) {
    // ---------------- Negative (concerning), 0 (mild) to 10 (severe) ----------------
    IGNORED_MEETUP_INVITE(
        8, "Meet-up invite went unanswered",
        "Someone asked to meet up and Maya hasn't replied.",
    ),
    UNANSWERED_CHATS(
        7, "Messages left unanswered",
        "Several incoming messages got no reply in the same chat.",
    ),
    GROUP_ACTIVITY_NOT_PARTICIPATING(
        6, "Active group, but not participating",
        "A group chat is busy today, but Maya hasn't taken part.",
    ),
    NO_OUTGOING_MESSAGES(
        5, "No outgoing messages",
        "Maya didn't send a single message today.",
    ),
    NO_INCOMING_MESSAGES(
        4, "No incoming messages",
        "Maya hasn't received any messages today.",
    ),
    NO_CALLS(
        4, "No calls in either direction",
        "No incoming or outgoing calls today.",
    ),
    ROUTINE_LOCATION_ONLY(
        3, "Location follows only the usual routine",
        "No deviation from Maya's normal places today.",
    ),
    FEW_OUTGOING_MESSAGES(
        2, "Very few outgoing messages",
        "Maya sent 5 or fewer messages today.",
    ),
    FEW_INCOMING_MESSAGES(
        1, "Few incoming messages",
        "Maya received 10 or fewer messages today.",
    ),

    // ---------------- Positive (reassuring), 0 (mild) to -10 (strongest) ----------------
    INITIATED_AFTER_SILENCE(
        -8, "Reached out after a quiet stretch",
        "Maya messaged first after 10+ hours with no contact — a strong good sign.",
    ),
    RESPONDED_TO_INVITE(-7, "Responded to a meet-up invite", "Maya replied to a meet-up invitation."),
    GROUP_PARTICIPATION(-5, "Active in a group chat", "Maya is taking part in an active group chat."),
    PRIVATE_CHAT_ACTIVITY(-4, "Active in private conversations", "Maya is messaging normally one-on-one."),
    OUTGOING_CALLS(-3, "Made outgoing calls", "Maya placed at least one call today."),
    INCOMING_CALLS(-2, "Answered incoming calls", "Maya answered at least one call today."),
}

/**
 * The day's raw activity, already filtered to exclude family contacts (see
 * [ChildProfile.familyContacts]). Counts come from real captured messages/calls where
 * that capture exists; the rest (group/location/invite/silence signals) are supplied
 * directly until a real detection pipeline exists for them.
 */
data class ActivitySignals(
    val outgoingMessageCount: Int = 0,
    val incomingMessageCount: Int = 0,
    val outgoingCallCount: Int = 0,
    val incomingCallCount: Int = 0,
    /** True if the child hasn't gone anywhere outside their normal routine today. */
    val locationFollowsOnlyRoutine: Boolean = false,
    /** Number of chats with incoming messages the child never replied to. */
    val unansweredChatCount: Int = 0,
    val groupVeryActive: Boolean = false,
    val participatingInGroup: Boolean = false,
    val hasPendingMeetupInvite: Boolean = false,
    val respondedToMeetupInvite: Boolean = false,
    val hoursSinceLastIncomingContact: Int = 0,
    /** True if the child messaged first after a silent stretch (see [hoursSinceLastIncomingContact]). */
    val initiatedContactAfterSilence: Boolean = false,
) {
    companion object {
        val NONE = ActivitySignals()
    }
}

/** Evaluates every rule in [FlagKind] against a day's [ActivitySignals]. */
fun ActivitySignals.evaluateFlags(): List<FlagKind> {
    val flags = mutableListOf<FlagKind>()

    // Outgoing messages: 0 is concerning, a handful is mild, more than that is healthy.
    when {
        outgoingMessageCount == 0 -> flags += FlagKind.NO_OUTGOING_MESSAGES
        outgoingMessageCount <= 5 -> flags += FlagKind.FEW_OUTGOING_MESSAGES
        else -> flags += FlagKind.PRIVATE_CHAT_ACTIVITY
    }

    // Incoming messages: no positive counterpart — a healthy volume just raises no flag.
    when {
        incomingMessageCount == 0 -> flags += FlagKind.NO_INCOMING_MESSAGES
        incomingMessageCount <= 10 -> flags += FlagKind.FEW_INCOMING_MESSAGES
    }

    // Calls: activity in either direction is enough — only flag "no calls" when both are silent.
    val hasOutgoingCalls = outgoingCallCount > 0
    val hasIncomingCalls = incomingCallCount > 0
    if (!hasOutgoingCalls && !hasIncomingCalls) {
        flags += FlagKind.NO_CALLS
    } else {
        if (hasOutgoingCalls) flags += FlagKind.OUTGOING_CALLS
        if (hasIncomingCalls) flags += FlagKind.INCOMING_CALLS
    }

    if (locationFollowsOnlyRoutine) flags += FlagKind.ROUTINE_LOCATION_ONLY

    if (unansweredChatCount > 0) flags += FlagKind.UNANSWERED_CHATS

    if (groupVeryActive) {
        flags += if (participatingInGroup) FlagKind.GROUP_PARTICIPATION else FlagKind.GROUP_ACTIVITY_NOT_PARTICIPATING
    }

    if (hasPendingMeetupInvite) {
        flags += if (respondedToMeetupInvite) FlagKind.RESPONDED_TO_INVITE else FlagKind.IGNORED_MEETUP_INVITE
    }

    if (initiatedContactAfterSilence && hoursSinceLastIncomingContact >= 10) {
        flags += FlagKind.INITIATED_AFTER_SILENCE
    }

    return flags
}

/** Sum of the matched flags' weights (concerning add, reassuring subtract), floored at 0
 *  since there is no "better than green". */
fun List<FlagKind>.flagScore(): Int = sumOf { it.weight }.coerceAtLeast(0)

/** Green at 0, yellow at 1–6, red at 7 or more (each flag's severity is 0–10) —
 *  a single severe flag (7+, e.g. an ignored meet-up invite) can reach red alone. */
fun stageForScore(score: Int): Stage = when {
    score <= 0 -> Stage.GREEN
    score <= 6 -> Stage.YELLOW
    else -> Stage.RED
}
