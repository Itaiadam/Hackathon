package com.seeingu.app.ui.parent

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.seeingu.app.data.mock.ParentMockData
import com.seeingu.app.data.model.Mentor
import com.seeingu.app.data.model.QuizKind
import com.seeingu.app.data.model.QuizQuestion
import com.seeingu.app.data.model.withChild
import com.seeingu.app.ui.ParentState
import com.seeingu.app.ui.components.GhostButton
import com.seeingu.app.ui.components.PrimaryButton
import com.seeingu.app.ui.theme.*

private val mentorTints = listOf(Brand, Brand2, Caution)
private fun Mentor.tint(): Color = mentorTints[ParentMockData.mentors.indexOf(this).coerceAtLeast(0) % mentorTints.size]

@Composable
private fun MentorAvatar(m: Mentor, size: Int) {
    Box(
        Modifier.size(size.dp).background(m.tint().copy(alpha = 0.25f), CircleShape),
        contentAlignment = Alignment.Center,
    ) { Text(m.emoji, fontSize = (size / 2).sp) }
}

// ---------------------------------------------------------------------------
// 10. Hobby / profile questionnaire (red)
// ---------------------------------------------------------------------------
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ParentQuestionnaireScreen(
    state: ParentState,
    onBack: () -> Unit,
    onToggle: (questionId: String, option: String, single: Boolean) -> Unit,
    onText: (questionId: String, text: String) -> Unit,
    onSubmit: () -> Unit,
) {
    val name = state.childName
    var error by remember { mutableStateOf<String?>(null) }
    ParentScreen(
        title = "About $name",
        onBack = onBack,
        bottomBar = {
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                error?.let { Text(it, color = Warn, fontSize = 13.sp) }
                PrimaryButton("Save and show matching mentors", color = Brand2) {
                    error = when {
                        state.quizAnswers["hobbies"].isNullOrEmpty() -> "Choose at least one hobby"
                        state.quizAnswers["avail"].isNullOrEmpty() -> "Mark at least one time window"
                        else -> null
                    }
                    if (error == null) onSubmit()
                }
            }
        },
    ) {
        Note("⏱ Under 3 minutes. $name can see the answers and correct them. The profile is stored separately from traffic-light data.")
        ParentMockData.questions.forEachIndexed { i, q ->
            InfoCard {
                Text("${i + 1}. ${q.title.withChild(name)}", color = Txt, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                MutedText(q.hint, 11)
                QuestionInput(q, state, onToggle, onText)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun QuestionInput(
    q: QuizQuestion,
    state: ParentState,
    onToggle: (String, String, Boolean) -> Unit,
    onText: (String, String) -> Unit,
) {
    val selected = state.quizAnswers[q.id].orEmpty()
    when (q.kind) {
        QuizKind.MULTI, QuizKind.AREA -> {
            val single = q.kind == QuizKind.AREA
            FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                q.options.forEach { o -> Pill(o, o in selected) { onToggle(q.id, o, single) } }
            }
            if (q.withFreeText) {
                OutlinedTextField(
                    state.quizText[q.id].orEmpty(), { onText(q.id, it) },
                    placeholder = { Text("Anything else?") }, singleLine = true, modifier = Modifier.fillMaxWidth(),
                )
            }
        }
        QuizKind.SINGLE -> Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            q.options.forEach { o -> Pill(o, o in selected, Modifier.weight(1f)) { onToggle(q.id, o, true) } }
        }
        QuizKind.TEXT -> OutlinedTextField(
            state.quizText[q.id].orEmpty(), { onText(q.id, it) },
            placeholder = { Text("e.g. doesn't like talking about grades") }, minLines = 2, modifier = Modifier.fillMaxWidth(),
        )
        QuizKind.AVAILABILITY -> AvailabilityGrid(selected) { onToggle(q.id, it, false) }
    }
}

/** Weekly grid: days × (afternoon, evening). Cell id = "day|part". */
@Composable
private fun AvailabilityGrid(selected: Set<String>, onToggle: (String) -> Unit) {
    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Spacer(Modifier.width(72.dp))
            ParentMockData.availabilityDays.forEach { d -> MutedText(d, 11, TextAlign.Center, Modifier.weight(1f)) }
        }
        ParentMockData.availabilityParts.forEach { part ->
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(4.dp)) {
                MutedText(part, 11, modifier = Modifier.width(68.dp))
                ParentMockData.availabilityDays.forEach { d ->
                    val id = "$d|$part"
                    val on = id in selected
                    Box(
                        Modifier.weight(1f).height(28.dp)
                            .background(if (on) Brand2 else Panel2, RoundedCornerShape(7.dp))
                            .clickable { onToggle(id) },
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 8. Mentors — swipe between up to 3 suggestions and pick one
// ---------------------------------------------------------------------------
@Composable
fun ParentMentorsScreen(
    state: ParentState,
    onBack: () -> Unit,
    onQuestionnaire: () -> Unit,
    onChoose: (mentorId: String) -> Unit,
    onMeetingDone: () -> Unit,
    onCancelInvite: () -> Unit,
    onSummary: () -> Unit,
) {
    val name = state.childName
    val chosen = state.chosenMentor
    when {
        !state.quizDone -> ParentScreen(title = "Mentors", onBack = onBack) {
            EmptyState("📝", "First, tell us about $name", "To suggest matching mentors we need a short questionnaire, under 3 minutes.", "Fill in the questionnaire", onQuestionnaire)
        }
        chosen != null && state.chosenSlot != null -> MentorStatus(state, chosen, onBack, onMeetingDone, onCancelInvite, onSummary)
        else -> MentorPicker(state, onBack, onChoose)
    }
}

@Composable
private fun MentorPicker(state: ParentState, onBack: () -> Unit, onChoose: (String) -> Unit) {
    val mentors = ParentMockData.mentors
    val pager = rememberPagerState { mentors.size }
    ParentScreen(title = "Suggested mentors", onBack = onBack) {
        MutedText("${mentors.size} verified mentors who match ${state.childName}. Swipe sideways and pick one.", 14)
        HorizontalPager(
            state = pager,
            contentPadding = PaddingValues(horizontal = 18.dp),
            pageSpacing = 12.dp,
            modifier = Modifier.fillMaxWidth(),
        ) { page ->
            val m = mentors[page]
            Surface(
                shape = RoundedCornerShape(20.dp), color = Panel,
                border = BorderStroke(if (page == pager.currentPage) 2.dp else 1.dp, if (page == pager.currentPage) Brand2 else Line),
                modifier = Modifier.fillMaxWidth(),
            ) {
                Column(Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                    MentorAvatar(m, 64)
                    Text("${m.name}, ${m.age}", color = Txt, fontSize = 18.sp, fontWeight = FontWeight.Bold)
                    MutedText("📍 ${m.area}\n✅ ${m.verifiedBy}", 12)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) { m.interests.forEach { Pill(it, false) } }
                    MutedText("Why ${m.name} is a good match:", 12)
                    m.reasons.forEach { r ->
                        Row { Text("✓ ", color = Brand2, fontWeight = FontWeight.Bold); Body(r, size = 13) }
                    }
                    Spacer(Modifier.height(4.dp))
                    PrimaryButton("Choose ${m.name}", color = Brand2) { onChoose(m.id) }
                }
            }
        }
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center) {
            repeat(mentors.size) { i ->
                Box(
                    Modifier.padding(horizontal = 3.dp).height(7.dp).width(if (i == pager.currentPage) 18.dp else 7.dp)
                        .background(if (i == pager.currentPage) Brand2 else Line, RoundedCornerShape(5.dp)),
                )
            }
        }
        MutedText(
            "Mentors never see the traffic-light level or sensitive data, only first name, age and shared interests.",
            11, TextAlign.Center, Modifier.fillMaxWidth(),
        )
    }
}

/** Pick a shared time window and a safe first-meeting place, then send the invite. */
@Composable
fun ParentScheduleScreen(
    state: ParentState,
    mentorId: String,
    onBack: () -> Unit,
    onInvite: (mentorId: String, slot: String, place: String) -> Unit,
) {
    val m = ParentMockData.mentors.first { it.id == mentorId }
    var slot by remember { mutableStateOf<String?>(null) }
    var place by remember { mutableStateOf(state.meetingPlace) }
    var error by remember { mutableStateOf<String?>(null) }
    val name = state.childName
    ParentScreen(title = "Schedule with ${m.name}", onBack = onBack) {
        MutedText("Time windows that work for both $name and ${m.name}:", 14)
        m.slots.chunked(2).forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                row.forEach { s -> Pill(s, slot == s, Modifier.weight(1f)) { slot = s } }
                if (row.size == 1) Spacer(Modifier.weight(1f))
            }
        }
        MutedText("First meeting place", 13)
        ParentMockData.meetingPlaces.forEach { p ->
            Row(Modifier.fillMaxWidth().clickable { place = p }, verticalAlignment = Alignment.CenterVertically) {
                RadioButton(selected = place == p, onClick = { place = p }, colors = RadioButtonDefaults.colors(selectedColor = Brand2))
                Body(p, size = 14)
            }
        }
        InfoCard {
            IconRow("⏳", "${m.name} and their parents will confirm or suggest another time within 48 hours. If there's no answer, the request moves to the next mentor.")
            IconRow("💌", "$name gets a friendly invite in the app and can accept, decline or ask for another time. Saying no is completely fine.")
            IconRow("⏰", "Reminders go out a day before and two hours before.")
        }
        error?.let { Text(it, color = Warn, fontSize = 13.sp) }
        PrimaryButton("Send invite", color = Brand2) {
            val s = slot
            if (s == null) error = "Please choose a time" else onInvite(m.id, s, place)
        }
    }
}

@Composable
private fun MentorStatus(
    state: ParentState,
    m: Mentor,
    onBack: () -> Unit,
    onMeetingDone: () -> Unit,
    onCancelInvite: () -> Unit,
    onSummary: () -> Unit,
) = ParentScreen(title = "Meeting with ${m.name}", onBack = onBack) {
    val name = state.childName
    val done = state.meetingDone
    InfoCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            MentorAvatar(m, 52)
            Spacer(Modifier.width(12.dp))
            Column {
                Text("${m.name}, ${m.age}", color = Txt, fontWeight = FontWeight.Bold)
                MutedText("${state.chosenSlot} · ${state.meetingPlace}", 12)
            }
        }
    }
    InfoCard {
        IconRow("✅", "Invite sent")
        IconRow("✅", "${m.name} and their parents confirmed")
        if (done) IconRow("✅", "$name accepted the invite")
        else Row(verticalAlignment = Alignment.CenterVertically) {
            Box(Modifier.width(30.dp)) { StatusDot(Caution) }
            Text("Waiting for $name to accept", color = Txt, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
        }
        IconRow(if (done) "✅" else "⏰", if (done) "The meeting took place" else "Reminders: a day before and two hours before")
    }
    if (done) {
        PrimaryButton("📋 See the meeting summary", color = Brand2, onClick = onSummary)
    } else {
        GhostButton("(Demo) The meeting took place") { onMeetingDone(); onSummary() }
        GhostButton("Choose a different mentor", onClick = onCancelInvite)
    }
}

// ---------------------------------------------------------------------------
// 9. Meeting takeaways from the mentor (red)
// ---------------------------------------------------------------------------
@Composable
fun ParentMeetingSummaryScreen(
    state: ParentState,
    onBack: () -> Unit,
    onGoToMentors: () -> Unit,
    onSendFeedback: () -> Unit,
    onBookAgain: () -> Unit,
) {
    val name = state.childName
    val m = state.chosenMentor
    if (!state.meetingDone || m == null) {
        ParentScreen(title = "Meeting takeaways", onBack = onBack) {
            EmptyState(
                "📋", "No meeting yet",
                "After the first meeting, the mentor's summary appears here: how it went, what worked, and what to try next.",
                if (m != null) "Meeting status" else "Choose a mentor", onGoToMentors,
            )
        }
        return
    }
    val s = ParentMockData.meetingSummary
    var howWas by remember { mutableStateOf<String?>(null) }
    var again by remember { mutableStateOf<String?>(null) }
    ParentScreen(title = "Meeting takeaways", onBack = onBack) {
        InfoCard {
            Row(verticalAlignment = Alignment.CenterVertically) {
                MentorAvatar(m, 46)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("First meeting with ${m.name}", color = Txt, fontWeight = FontWeight.Bold)
                    MutedText("${state.chosenSlot} · ${state.meetingPlace}", 12)
                }
            }
        }
        InfoCard {
            CardTitle("${m.name}'s answers")
            QaRow("How was it?", s.howWas, Txt)
            QaRow("Meet again?", if (s.wantsToMeetAgain) "Yes" else "No", if (s.wantsToMeetAgain) Good else Warn)
        }
        InfoCard {
            CardTitle("What ${m.name} shared")
            Surface(shape = RoundedCornerShape(14.dp), color = Panel2, border = BorderStroke(1.dp, Line)) {
                Text(
                    "\"${s.mentorNote.withChild(name)}\"", color = Txt, fontSize = 14.sp, lineHeight = 21.sp,
                    modifier = Modifier.padding(12.dp),
                )
            }
        }
        InfoCard {
            CardTitle("Insights and recommendations")
            s.insights.forEach { (emoji, text) -> IconRow(emoji, text.withChild(name)) }
        }
        InfoCard {
            CardTitle("And you? (2 questions)")
            if (state.parentFeedbackSent) {
                MutedText("Thanks! Your answers were saved.", 13)
            } else {
                MutedText("How was it from your side?", 13)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("😕", "😐", "🙂", "😊").forEach { e -> Pill(e, howWas == e, Modifier.weight(1f)) { howWas = e } }
                }
                MutedText("Continue to another meeting?", 13)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("Yes", "Maybe", "No").forEach { e -> Pill(e, again == e, Modifier.weight(1f)) { again = e } }
                }
                PrimaryButton("Send", color = Brand2, onClick = onSendFeedback)
            }
        }
        InfoCard {
            CardTitle("Follow-up")
            IconRow("🚦", "Flag score before the meeting → this week", "We'll keep following it across meetings") {
                Text("${s.scoreBefore} → ${s.scoreNow}", color = scoreColor(s.scoreNow), fontWeight = FontWeight.Bold)
            }
            MutedText("If there's no improvement after a few meetings, we'll also recommend professional support.", 12)
        }
        PrimaryButton("📅 Book another meeting with ${m.name}", onClick = onBookAgain)
    }
}

@Composable
private fun QaRow(q: String, a: String, color: Color) {
    Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(q, color = Txt.copy(alpha = 0.85f), fontSize = 14.sp, modifier = Modifier.weight(1f))
        Text(a, color = color, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
}

@Composable
private fun EmptyState(emoji: String, title: String, text: String, cta: String, onCta: () -> Unit) {
    Column(Modifier.fillMaxWidth().padding(top = 40.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.spacedBy(12.dp)) {
        Box(Modifier.size(84.dp).background(Brand, RoundedCornerShape(24.dp)), contentAlignment = Alignment.Center) { Text(emoji, fontSize = 38.sp) }
        Text(title, color = Txt, fontSize = 18.sp, fontWeight = FontWeight.Bold)
        MutedText(text, 14, TextAlign.Center)
        PrimaryButton(cta, color = Brand2, onClick = onCta)
    }
}
