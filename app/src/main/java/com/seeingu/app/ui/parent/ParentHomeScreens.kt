package com.seeingu.app.ui.parent

import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.seeingu.app.data.mock.ParentMockData
import com.seeingu.app.data.model.Stage
import com.seeingu.app.data.model.withChild
import com.seeingu.app.ui.ParentState
import com.seeingu.app.ui.components.GhostButton
import com.seeingu.app.ui.components.PrimaryButton
import com.seeingu.app.ui.theme.*

/** FlagKind copy is written about the demo child "Maya"; show the registered name instead. */
private fun String.forChild(name: String) = replace(ParentMockData.DEFAULT_CHILD_NAME, name)

@Composable
private fun rememberToast(): (String) -> Unit {
    val context = LocalContext.current
    return remember(context) { { msg: String -> Toast.makeText(context, msg, Toast.LENGTH_SHORT).show() } }
}

// ---------------------------------------------------------------------------
// 5. Child home with links
// ---------------------------------------------------------------------------
@Composable
fun ParentHomeScreen(
    state: ParentState,
    onFlags: () -> Unit,
    onTips: () -> Unit,
    onQuiz: () -> Unit,
    onMentors: () -> Unit,
    onSummary: () -> Unit,
    onDemoStage: (Stage?) -> Unit,
    onExit: () -> Unit,
) {
    val toast = rememberToast()
    val copy = state.stageCopy
    val name = state.childName
    val red = state.redFlowOpen
    val lockedRed = { toast("Opens at red") }

    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        // header
        Row(Modifier.fillMaxWidth().background(Panel).padding(horizontal = 18.dp, vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
            Box(
                Modifier.size(36.dp).background(Brush.linearGradient(listOf(Brand, Instagram)), CircleShape),
                contentAlignment = Alignment.Center,
            ) { Text(name.take(1), color = Txt, fontWeight = FontWeight.Bold) }
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(name, color = Txt, fontSize = 17.sp, fontWeight = FontWeight.Bold)
                MutedText("Connected · updated today 08:00", 11)
            }
            TextButton(onClick = onExit) { Text("Exit", color = Muted) }
        }
        Column(
            Modifier.weight(1f).verticalScroll(rememberScrollState()).padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            StageCard(state.stage, copy.name, copy.label, onClick = onFlags) {
                MutedText("This week", 12)
                Spacer(Modifier.height(4.dp))
                Body(copy.cadence.withChild(name), size = 13)
            }
            if (red) Note("🔔 We sent you an alert this week. You can start with the questionnaire; it takes about 3 minutes.", alert = true)

            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LinkTile("🚩", "Flags & traffic light", "What we noticed and why", Modifier.weight(1f), onClick = onFlags)
                LinkTile(
                    "💡", "Tailored tips", if (state.tipsOpen) "Ideas for this week" else "From yellow and up",
                    Modifier.weight(1f), locked = !state.tipsOpen,
                    onClick = { if (state.tipsOpen) onTips() else toast("Tailored tips open at yellow or red") },
                )
            }
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LinkTile(
                    "📝", "Hobbies questionnaire", if (state.quizDone) "Done ✓ · you can edit" else "Under 3 minutes",
                    Modifier.weight(1f), locked = !red, badge = if (red && !state.quizDone) "New" else null,
                    onClick = { if (red) onQuiz() else lockedRed() },
                )
                LinkTile(
                    "🤝", "Mentors", state.chosenMentor?.let { "Invited: ${it.name}" } ?: "Up to 3 suggestions",
                    Modifier.weight(1f), locked = !red,
                    onClick = { if (red) onMentors() else lockedRed() },
                )
            }
            LinkTile(
                "📋", "Meeting takeaways",
                if (state.meetingDone) "The mentor sent a summary" else "Appears after the first meeting",
                Modifier.fillMaxWidth(), locked = !red,
                onClick = { if (red) onSummary() else lockedRed() },
            )
            InfoCard {
                IconRow("👁️", "$name can see what's collected and turn sources off")
                IconRow("📱", "3 active sources: connections, coarse location, activity patterns")
            }
            // Demo-only: replay canned days so every screen can be reached.
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                MutedText("Demo: ", 12)
                Pill("Today", state.demoStage == null) { onDemoStage(null) }
                listOf(Stage.GREEN, Stage.YELLOW, Stage.RED).forEach { s ->
                    Spacer(Modifier.width(6.dp))
                    Pill(ParentMockData.stageCopy.getValue(s).name, state.demoStage == s) { onDemoStage(s) }
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// 6. Flags + traffic light
// ---------------------------------------------------------------------------
@Composable
fun ParentFlagsScreen(
    state: ParentState,
    onBack: () -> Unit,
    onTips: () -> Unit,
    onQuiz: () -> Unit,
    onSendFeedback: () -> Unit,
    onRawData: (() -> Unit)?,
) {
    val copy = state.stageCopy
    val name = state.childName
    val concerning = state.flags.filter { it.weight > 0 }
    val reassuring = state.flags.filter { it.weight < 0 }
    var showFeedback by remember { mutableStateOf(false) }

    ParentScreen(title = "Flags & traffic light", onBack = onBack) {
        StageCard(state.stage, copy.name, copy.label) {
            Row(verticalAlignment = Alignment.Bottom) {
                Text("${state.flagScore}", color = Txt, fontSize = 30.sp, fontWeight = FontWeight.ExtraBold)
                Spacer(Modifier.width(6.dp))
                MutedText("flag points today", 13)
            }
            MutedText("Confidence: ${copy.confidence}", 12)
        }
        StageBar(state.stage)
        InfoCard {
            CardTitle("What we're seeing")
            Body(copy.description.withChild(name))
        }
        InfoCard {
            CardTitle("🚩 Flags raising the light (${concerning.size})")
            if (concerning.isEmpty()) MutedText("No concerning flags today 🎉", 13)
            concerning.forEach { f -> FlagRow(f, f.label, f.detail.forChild(name), ParentMockData.flagEmoji[f] ?: "🚩") }
        }
        InfoCard {
            CardTitle("💚 Good signs lowering it (${reassuring.size})")
            if (reassuring.isEmpty()) MutedText("No good signs detected today.", 13)
            reassuring.forEach { f -> FlagRow(f, f.label, f.detail.forChild(name), ParentMockData.flagEmoji[f] ?: "💚") }
        }
        InfoCard {
            CardTitle("Trend · 6 weeks")
            WeeklyBars(copy.history)
            MutedText("Red is only shown after at least two weeks in a row, with changes in at least two data sources.", 11)
        }
        InfoCard {
            CardTitle("What you can do")
            when (state.stage) {
                Stage.GREEN -> MutedText("Everything looks steady. We'll keep watching and send a monthly summary.", 13)
                Stage.YELLOW -> PrimaryButton("💡 See tailored tips", onClick = onTips)
                Stage.RED -> {
                    PrimaryButton("📝 Fill in the questionnaire (3 min)", onClick = onQuiz)
                    GhostButton("💡 Tailored tips", onClick = onTips)
                    Note("🏫 If this continues or worries you, consider reaching out to the school counselor or a professional.", alert = true)
                }
            }
        }
        if (state.lightFeedbackSent) {
            Note("Thanks! Your feedback helps us fine-tune $name's traffic light.")
        } else {
            GhostButton("🤔 The light isn't accurate") { showFeedback = true }
        }
        MutedText(
            "This is not a diagnosis or a label. It's a careful estimate based only on metadata: counts and direction of messages and calls, and coarse location. We never read content. Contacts marked as family aren't counted.",
            11, TextAlign.Center, Modifier.fillMaxWidth(),
        )
        if (onRawData != null) {
            TextButton(onClick = onRawData, modifier = Modifier.fillMaxWidth()) {
                Text("🛠 Raw data (debug builds only)", color = Muted, fontSize = 12.sp)
            }
        }
    }

    if (showFeedback) LightFeedbackDialog(
        onDismiss = { showFeedback = false },
        onSend = { showFeedback = false; onSendFeedback() },
    )
}

@Composable
private fun WeeklyBars(history: List<Int>) {
    val max = (history.maxOrNull() ?: 1).coerceAtLeast(3)
    Row(Modifier.fillMaxWidth().height(100.dp), horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.Bottom) {
        history.forEachIndexed { i, v ->
            Column(Modifier.weight(1f).fillMaxHeight(), verticalArrangement = Arrangement.Bottom, horizontalAlignment = Alignment.CenterHorizontally) {
                Box(
                    Modifier.fillMaxWidth().fillMaxHeight(((v.toFloat() / max) * 0.8f).coerceAtLeast(0.06f))
                        .background(scoreColor(v), RoundedCornerShape(topStart = 6.dp, topEnd = 6.dp, bottomStart = 2.dp, bottomEnd = 2.dp)),
                )
                Spacer(Modifier.height(4.dp))
                MutedText(if (i == history.lastIndex) "This wk" else "Wk ${i + 1}", 10)
            }
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun LightFeedbackDialog(onDismiss: () -> Unit, onSend: () -> Unit) {
    val picked = remember { mutableStateListOf<String>() }
    var note by remember { mutableStateOf("") }
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = Panel,
        title = { Text("What's not accurate?", color = Txt) },
        text = {
            run {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    MutedText("This helps us adjust the baseline.", 13)
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        ParentMockData.lightFeedbackReasons.forEach { r ->
                            Pill(r, r in picked) { if (r in picked) picked.remove(r) else picked.add(r) }
                        }
                    }
                    OutlinedTextField(note, { note = it }, label = { Text("Anything to add? (optional)") }, modifier = Modifier.fillMaxWidth())
                }
            }
        },
        confirmButton = { TextButton(onClick = onSend) { Text("Send", color = Brand2) } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = Muted) } },
    )
}

// ---------------------------------------------------------------------------
// 7. Tailored tips (yellow / red)
// ---------------------------------------------------------------------------
@Composable
fun ParentTipsScreen(state: ParentState, onBack: () -> Unit, onQuestionnaire: () -> Unit, onMentors: () -> Unit) {
    val toast = rememberToast()
    val tips = ParentMockData.tips[state.stage] ?: ParentMockData.tips.getValue(Stage.YELLOW)
    val name = state.childName
    ParentScreen(title = "Tailored tips", onBack = onBack) {
        Note(
            (if (state.stage == Stage.RED) "The light is red this week. Start with the first tip." else "The light is yellow this week. Here are a few small ideas.") +
                " Tips are based on the trend and what you told us about $name.",
        )
        tips.forEach { t ->
            InfoCard {
                Row(verticalAlignment = Alignment.Top) {
                    Text(t.emoji, fontSize = 24.sp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(t.title, color = Txt, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                        Body(t.body.withChild(name), size = 13)
                        MutedText("Why this fits: ${t.why.withChild(name)}", 11)
                        if (t.leadsToMentors) {
                            Spacer(Modifier.height(4.dp))
                            PrimaryButton(
                                if (state.quizDone) "See mentors" else "Fill in the questionnaire", color = Brand2,
                                onClick = if (state.quizDone) onMentors else onQuestionnaire,
                            )
                        }
                    }
                }
            }
        }
        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            GhostButton("👍 Helpful", Modifier.weight(1f)) { toast("Thanks! We'll suggest more like this") }
            GhostButton("👎 Not a fit", Modifier.weight(1f)) { toast("Thanks, we'll improve") }
        }
    }
}
