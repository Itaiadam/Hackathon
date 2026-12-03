package com.seeingu.app.data.mock

import com.seeingu.app.data.model.ActivitySignals
import com.seeingu.app.data.model.CHILD_TOKEN
import com.seeingu.app.data.model.FlagKind
import com.seeingu.app.data.model.MeetingSummary
import com.seeingu.app.data.model.Mentor
import com.seeingu.app.data.model.QuizKind
import com.seeingu.app.data.model.QuizQuestion
import com.seeingu.app.data.model.Stage
import com.seeingu.app.data.model.StageCopy
import com.seeingu.app.data.model.Tip

/**
 * Demo content for the parent side. Keep wording positive and respectful:
 * never describe the child as "lonely" or "invisible", and never frame a meeting as
 * treatment. Mirrors prototype/index.html.
 */
object ParentMockData {

    private const val C = CHILD_TOKEN

    const val DEFAULT_CHILD_NAME = "Maya"
    const val DEFAULT_CHILD_AGE = 12
    const val PAIRING_CODE = "482 913"

    val stageCopy: Map<Stage, StageCopy> = mapOf(
        Stage.GREEN to StageCopy(
            name = "Green", label = "Low",
            description = "$C's social activity is steady and close to their own baseline. Nothing special is needed.",
            cadence = "You'll get a short monthly summary. Weekly monitoring continues as usual.",
            confidence = "High",
            history = listOf(0, 2, 0, 0, 0, 0),
        ),
        Stage.YELLOW to StageCopy(
            name = "Yellow", label = "Medium",
            description = "Over the last two weeks there's a mild drop in $C's social activity compared with their baseline. It may be temporary (exams, illness, a holiday).",
            cadence = "You'll get a weekly update with ideas you can try. Weekly monitoring continues.",
            confidence = "Medium",
            history = listOf(0, 1, 2, 4, 4, 3),
        ),
        Stage.RED to StageCopy(
            name = "Red", label = "High",
            description = "For three weeks in a row, across two data sources, there's a clear drop in $C's social connections compared with their baseline. This is not a diagnosis. It's a sign that it's worth paying attention and offering more chances to meet people.",
            cadence = "We sent you an alert. Next step: a short questionnaire, then mentor suggestions.",
            confidence = "Medium-high",
            history = listOf(2, 5, 7, 8, 9, 9),
        ),
    )

    /** Icon per flag; the text comes from [FlagKind.label] / [FlagKind.detail]. */
    val flagEmoji: Map<FlagKind, String> = mapOf(
        FlagKind.NO_OUTGOING_MESSAGES to "✉️",
        FlagKind.FEW_OUTGOING_MESSAGES to "✉️",
        FlagKind.ROUTINE_LOCATION_ONLY to "📍",
        FlagKind.NO_CALLS to "📞",
        FlagKind.NO_INCOMING_MESSAGES to "📥",
        FlagKind.FEW_INCOMING_MESSAGES to "📥",
        FlagKind.UNANSWERED_CHATS to "💬",
        FlagKind.GROUP_ACTIVITY_NOT_PARTICIPATING to "👥",
        FlagKind.IGNORED_MEETUP_INVITE to "📅",
        FlagKind.OUTGOING_CALLS to "📞",
        FlagKind.INCOMING_CALLS to "📞",
        FlagKind.GROUP_PARTICIPATION to "👥",
        FlagKind.PRIVATE_CHAT_ACTIVITY to "💬",
        FlagKind.RESPONDED_TO_INVITE to "📅",
        FlagKind.INITIATED_AFTER_SILENCE to "🌟",
    )

    /**
     * Demo days for the green / yellow / red switcher on the parent home screen.
     * Red is the shared mock day from [MockData]; the others are hand-made.
     */
    val signalPresets: Map<Stage, ActivitySignals> = mapOf(
        Stage.RED to MockData.activitySignals,
        Stage.YELLOW to ActivitySignals(
            outgoingMessageCount = 8, incomingMessageCount = 14, outgoingCallCount = 1,
            locationFollowsOnlyRoutine = true, unansweredChatCount = 1, hoursSinceLastIncomingContact = 3,
        ),
        Stage.GREEN to ActivitySignals(
            outgoingMessageCount = 12, incomingMessageCount = 20, outgoingCallCount = 1, incomingCallCount = 2,
            groupVeryActive = true, participatingInGroup = true, hoursSinceLastIncomingContact = 1,
        ),
    )

    val tips: Map<Stage, List<Tip>> = mapOf(
        Stage.YELLOW to listOf(
            Tip("🍕", "A friend over for the evening", "Suggest $C invites one friend over for pizza or a movie. One-on-one is easier than a group.", "$C prefers one-on-one"),
            Tip("🎨", "A short class in something they love", "A few sessions of an art or music workshop at the community center. Structured activities make it easier to meet new people.", "Based on their interests"),
            Tip("💬", "Open conversation, no pressure", "Instead of \"why are you alone?\", try \"what was the most fun thing this week?\". It opens a conversation without feeling like an interrogation.", "Positive language keeps trust"),
            Tip("🚶", "A regular outing together", "A walk to the park in the afternoon, when kids their age are around.", "Their time out of the house dropped a little"),
        ),
        Stage.RED to listOf(
            Tip("🤝", "Meet a mentor from the community", "A volunteer close in age with shared interests. Fill in the questionnaire and get up to 3 matching suggestions.", "The main step at this level", leadsToMentors = true),
            Tip("🏫", "Talk to the school counselor", "The counselor can share how $C feels in class and help them connect with friends. There's no need to share traffic-light data.", "Recommended when the level stays high for weeks"),
            Tip("🎨", "A structured activity they love", "An art class or a small band. Structured activities take the pressure off meeting people.", "$C feels comfortable with structured activities"),
            Tip("🌙", "A calm evening routine", "Agree together on a time for screens off. $C is very active on the device late at night.", "Their night-time activity went up"),
            Tip("💬", "Listen without fixing", "If $C shares that things are hard, you can simply reflect it back: \"that sounds frustrating\". You don't have to solve everything right away.", "Positive, respectful language"),
        ),
    )

    val mentors = listOf(
        Mentor(
            "noa", "Noa", 14, "🎨", "Neve Sha'anan · 1.2 km", "Verified by the school coordinator",
            listOf("Drawing", "Music", "Reading"),
            listOf("Both love drawing and music", "Lives nearby, in the same neighborhood", "Free Tuesday and Thursday afternoons"),
            listOf("Tue · 4:30 PM", "Thu · 5:00 PM", "Thu · 6:00 PM"),
        ),
        Mentor(
            "shira", "Shira", 13, "📚", "Ahuza · 2.0 km", "Verified by the community center coordinator",
            listOf("Reading", "Cooking", "Board games"),
            listOf("Both love reading", "Also prefers one-on-one", "Free Sunday afternoons"),
            listOf("Sun · 4:00 PM", "Sun · 5:30 PM"),
        ),
        Mentor(
            "ido", "Ido", 15, "🎸", "Carmelia · 2.8 km", "Verified by the school coordinator",
            listOf("Guitar", "Video games", "Photography"),
            listOf("Both are into music", "Plays guitar and can lead a structured activity", "Free Wednesday afternoons"),
            listOf("Wed · 4:00 PM", "Wed · 5:30 PM"),
        ),
    )

    val meetingPlaces = listOf("City library · public place", "Community center · public place", "At home, with a parent present")

    val availabilityDays = listOf("Sun", "Mon", "Tue", "Wed", "Thu", "Fri")
    val availabilityParts = listOf("Afternoon", "Evening")

    val questions = listOf(
        QuizQuestion("hobbies", "What are $C's hobbies?", "Choose any", QuizKind.MULTI,
            listOf("Sports", "Music", "Video games", "Art", "Reading", "Cooking", "Nature", "Dance"), withFreeText = true),
        QuizQuestion("talents", "What is $C good at?", "Choose any", QuizKind.MULTI,
            listOf("Drawing", "Playing music", "Writing", "Math", "Sports", "Humor", "Listening"), withFreeText = true),
        QuizQuestion("after", "What does $C like to do after school?", "Choose any", QuizKind.MULTI,
            listOf("Outdoors", "At home", "Screens", "Crafts", "Movement")),
        QuizQuestion("social", "How does $C feel in a group?", "Choose one", QuizKind.SINGLE,
            listOf("One-on-one", "A couple of friends", "A small group")),
        QuizQuestion("helps", "What helps $C feel comfortable with someone new?", "Choose any", QuizKind.MULTI,
            listOf("A structured activity", "A familiar place", "A parent nearby")),
        QuizQuestion("avoid", "Are there topics or situations $C finds uncomfortable?", "Optional", QuizKind.TEXT),
        QuizQuestion("avail", "When is $C free?", "Mark time windows", QuizKind.AVAILABILITY),
        QuizQuestion("area", "Where is it convenient to meet?", "Neighborhood level", QuizKind.AREA,
            listOf("Neve Sha'anan", "Ahuza", "Carmelia", "Merkaz HaCarmel", "Hadar")),
        QuizQuestion("wants", "Has $C said they'd like more friends?", "Choose one", QuizKind.SINGLE,
            listOf("Yes", "No", "Not sure")),
    )

    /** Pre-filled demo answers (question id → selected options). */
    val defaultAnswers: Map<String, Set<String>> = mapOf(
        "hobbies" to setOf("Art", "Music", "Reading"),
        "talents" to setOf("Drawing"),
        "after" to setOf("At home", "Crafts"),
        "social" to setOf("One-on-one"),
        "helps" to setOf("A structured activity", "A familiar place"),
        "avail" to setOf("Tue|Afternoon", "Thu|Afternoon", "Thu|Evening"),
        "area" to setOf("Neve Sha'anan"),
        "wants" to setOf("Not sure"),
    )

    val lightFeedbackReasons = listOf("Holiday / vacation", "Illness", "Exam period", "Lots of in-person time", "New device", "Other")

    val meetingSummary = MeetingSummary(
        howWas = "😊 Fun",
        wantsToMeetAgain = true,
        mentorNote = "We drew a short comic together. $C was quiet at first, but opened up when we talked about characters they like. Really funny!",
        insights = listOf(
            "✨" to "A creative activity with a clear goal helped break the ice",
            "📅" to "Recommendation: a second meeting next week, possibly without a parent in the room",
            "🎨" to "Idea: join the library's comic workshop together, where there are other kids their age",
        ),
        scoreBefore = 9,
        scoreNow = 5,
    )
}
