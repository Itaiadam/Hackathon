package com.seeingu.app.data.model

/** Which side of SeeingU this device is running. */
enum class AppMode { UNSET, CHILD, PARENT }

enum class Source { WHATSAPP, INSTAGRAM, FACEBOOK, SYSTEM, PHONE, OTHER }

/** Overall safety stage shown to the parent, derived from flagged activity. */
enum class Stage { GREEN, YELLOW, RED }

/** Where captured data comes from: canned demo content, or this device's real sources. */
enum class CaptureMode { MOCK, REAL }

/** Who a message/call was between, for the "outgoing vs. incoming" flag rules. Null
 *  where direction doesn't apply (e.g. a plain notification). */
enum class Direction { INCOMING, OUTGOING }

/** A captured message, call, or notification pulled from the child device. */
data class CapturedItem(
    val id: String,
    val source: Source,
    val title: String,
    val preview: String,
    val time: String,
    val flagReason: String? = null,
    /** How much this flag counts toward the overall Stage. Ignored when flagReason is null. */
    val flagWeight: Int = 1,
    val direction: Direction? = null,
)

data class ChildProfile(
    val name: String,
    val device: String,
    val online: Boolean = true,
    /** Names the parent has marked as family in settings — excluded from activity counts. */
    val familyContacts: List<String> = emptyList(),
)

/** True if [item] looks like it's from/to one of [familyContacts] (matched against its title). */
fun isFamilyContact(item: CapturedItem, familyContacts: List<String>): Boolean =
    familyContacts.any { item.title.contains(it, ignoreCase = true) }

/**
 * Fills in the message/call counts of [manual] from real captured [messages]/[calls],
 * excluding family contacts. The rest of [manual] (group/location/invite/silence
 * signals) isn't mechanically derivable yet, so it passes through as given — see
 * README "What to build next".
 */
fun deriveActivitySignals(
    messages: List<CapturedItem>,
    calls: List<CapturedItem>,
    familyContacts: List<String>,
    manual: ActivitySignals,
): ActivitySignals {
    val countedMessages = messages.filterNot { isFamilyContact(it, familyContacts) }
    val countedCalls = calls.filterNot { isFamilyContact(it, familyContacts) }
    return manual.copy(
        outgoingMessageCount = countedMessages.count { it.direction == Direction.OUTGOING },
        incomingMessageCount = countedMessages.count { it.direction == Direction.INCOMING },
        outgoingCallCount = countedCalls.count { it.direction == Direction.OUTGOING },
        incomingCallCount = countedCalls.count { it.direction == Direction.INCOMING },
    )
}

data class DashboardData(
    val child: ChildProfile,
    val messages: List<CapturedItem>,
    val notifications: List<CapturedItem>,
    val calls: List<CapturedItem> = emptyList(),
    /** Today's behavioral signals, evaluated against the [FlagKind] rule catalog. */
    val activitySignals: ActivitySignals = ActivitySignals.NONE,
) {
    /** Every flag rule that matched today's signals — both concerning and reassuring. */
    val matchedFlags: List<FlagKind> get() = activitySignals.evaluateFlags()

    /** Concerning flags only, shown to the parent as CapturedItem rows in the Alerts tab. */
    val flagged: List<CapturedItem>
        get() = matchedFlags.filter { it.weight > 0 }.mapIndexed { i, flag ->
            CapturedItem(
                id = "flag_$i", source = Source.SYSTEM, title = flag.label,
                preview = flag.detail, time = "Today",
                flagReason = flag.label, flagWeight = flag.weight,
            )
        }

    /** Reassuring flags — these lower the Stage rather than raising it. */
    val reassuringSignals: List<FlagKind> get() = matchedFlags.filter { it.weight < 0 }

    /** Sum of every matched flag's weight (negative flags add, positive ones subtract);
     *  floored at 0 since Stage has no "better than green" level. */
    val flagScore: Int
        get() = matchedFlags.sumOf { it.weight }.coerceAtLeast(0)

    /** Green at 0, yellow at 1–6, red at 7 or more (out of each flag's 0–10 severity) —
     *  a single severe flag (7+, e.g. an ignored meet-up invite) can reach red alone. */
    val stage: Stage
        get() = when {
            flagScore <= 0 -> Stage.GREEN
            flagScore <= 6 -> Stage.YELLOW
            else -> Stage.RED
        }
}
