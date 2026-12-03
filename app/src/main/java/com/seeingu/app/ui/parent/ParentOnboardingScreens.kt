package com.seeingu.app.ui.parent

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.seeingu.app.data.mock.ParentMockData
import com.seeingu.app.data.model.Stage
import com.seeingu.app.ui.ParentState
import com.seeingu.app.ui.components.GhostButton
import com.seeingu.app.ui.components.PrimaryButton
import com.seeingu.app.ui.theme.*

// ---------------------------------------------------------------------------
// 1. Short intro
// ---------------------------------------------------------------------------
@Composable
fun ParentIntroScreen(onBack: () -> Unit, onStart: () -> Unit, onDetails: () -> Unit) =
    ParentScreen(title = "", onBack = onBack) {
        Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
            Box(
                Modifier.size(84.dp).background(Brush.linearGradient(listOf(Brand, Brand2)), RoundedCornerShape(24.dp)),
                contentAlignment = Alignment.Center,
            ) { Text("🚦", fontSize = 40.sp) }
            Spacer(Modifier.height(14.dp))
            Text("SeeingU", color = Txt, fontSize = 24.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(6.dp))
            MutedText(
                "Helps parents notice early when a child is drifting away socially, and connects them with a volunteer from the community. Sensitively, with consent, and without labels.",
                14, TextAlign.Center,
            )
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(Stage.GREEN, Stage.YELLOW, Stage.RED).forEach { Box(Modifier.size(14.dp).background(it.color(), CircleShape)) }
            }
        }
        InfoCard {
            IconRow("🤝", "Full consent", "Your child approves on their own device and can always see what's collected and turn sources off.")
            IconRow("🔒", "No reading messages", "No access to message content, photos or screenshots. Metadata only, processed on the child's device.")
            IconRow("🚦", "A simple traffic light", "Green, yellow or red, with a careful explanation and ideas you can act on.")
            IconRow("🌱", "Community connection", "When needed, we suggest verified mentors for a safe, coordinated meeting.")
        }
        PrimaryButton("Get started", color = Brand2, onClick = onStart)
        GhostButton("How does it work?", onClick = onDetails)
    }

// ---------------------------------------------------------------------------
// 2. Detailed explanation
// ---------------------------------------------------------------------------
@Composable
fun ParentDetailsScreen(onBack: () -> Unit, onRegister: () -> Unit) =
    ParentScreen(title = "How it works", onBack = onBack, bottomBar = { PrimaryButton("Sign up", color = Brand2, onClick = onRegister) }) {
        Expandable("1 · Sign up and pair, with consent", initiallyOpen = true) {
            Body("Sign up with phone verification, then invite your child to pair with a short code or QR.")
            Body("Joining needs consent from both you and your child. Your child approves on their own device and can always see which data is collected and turn sources off.")
        }
        Expandable("2 · Privacy and data collection") {
            Body("🚫 No access to message content, photos or screenshots.")
            Body("📱 Everything is computed on the child's device, from metadata only: number and quality of connections, coarse location and activity patterns.")
            Body("📅 For the first 14 days the app learns your child's baseline. Only then does the traffic light appear.")
        }
        Expandable("3 · The traffic light") {
            LevelLine(Stage.GREEN, "Green · low", "A short monthly summary. Weekly monitoring continues.")
            LevelLine(Stage.YELLOW, "Yellow · medium", "A weekly update with ideas you can try.")
            LevelLine(Stage.RED, "Red · high", "Only after at least two weeks in a row, with changes in at least two sources. An immediate alert, a questionnaire, and mentor suggestions.")
            Body("The light shows a careful description and a confidence level. It's not a diagnosis or a label. If it looks wrong to you, you can tell us on the flags screen.")
        }
        Expandable("4 · What happens at red") {
            Body("A short questionnaire (under 3 minutes) about hobbies, availability and area. Your child can see the answers and correct them.")
            Body("Up to 3 verified mentors, shown with match reasons only. No score, and the mentor never sees the traffic-light level.")
            Body("Scheduling: pick a mentor and a time. The mentor and their parents confirm within 48 hours; if there's no answer, the request moves to the next mentor. Your child gets a friendly invite and can accept, decline or ask for another time. Saying no is fine and isn't held against them.")
            Body("The first meeting is in a public place or with a parent present, with reminders a day before and two hours before.")
        }
        Expandable("5 · After the meeting") {
            Body("Each side answers two questions: How was it? Would you like to meet again?")
            Body("We keep following the traffic light and, if needed, recommend professional support.")
        }
        Note("💡 We only use positive language. We never describe your child as \"lonely\" or \"invisible\", and a meeting is never treatment or a problem. It's a chance to meet someone with similar hobbies.")
    }

@Composable
private fun Expandable(title: String, initiallyOpen: Boolean = false, content: @Composable ColumnScope.() -> Unit) {
    var open by remember { mutableStateOf(initiallyOpen) }
    InfoCard {
        Row(Modifier.fillMaxWidth().clickable { open = !open }, verticalAlignment = Alignment.CenterVertically) {
            Text(title, color = Txt, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text(if (open) "－" else "＋", color = Muted)
        }
        AnimatedVisibility(open) { Column(verticalArrangement = Arrangement.spacedBy(6.dp), content = content) }
    }
}

@Composable
private fun LevelLine(stage: Stage, title: String, text: String) {
    Row(verticalAlignment = Alignment.Top) {
        Box(Modifier.padding(top = 5.dp).size(12.dp).background(stage.color(), CircleShape))
        Spacer(Modifier.width(10.dp))
        Column {
            Text(title, color = Txt, fontSize = 14.sp, fontWeight = FontWeight.Bold)
            Body(text, size = 13)
        }
    }
}

// ---------------------------------------------------------------------------
// 3. Sign up — phone verification, child details, privacy consent
// ---------------------------------------------------------------------------
@Composable
fun ParentRegisterScreen(
    state: ParentState,
    onBack: () -> Unit,
    onSendOtp: (name: String, phone: String) -> Unit,
    onRegistered: (childName: String, childAge: Int) -> Unit,
) {
    var name by remember { mutableStateOf(state.parentName) }
    var phone by remember { mutableStateOf(state.phone) }
    var otp by remember { mutableStateOf("") }
    var childName by remember { mutableStateOf(state.childName) }
    var childAge by remember { mutableStateOf(state.childAge.toString()) }
    var consent by remember { mutableStateOf(false) }
    var error by remember { mutableStateOf<String?>(null) }

    ParentScreen(title = "Sign up", onBack = onBack) {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            listOf(true, state.otpSent, false).forEach { done ->
                Box(Modifier.weight(1f).height(4.dp).background(if (done) Brand2 else Line, RoundedCornerShape(4.dp)))
            }
        }
        Field("Your name", name, { name = it })
        Field("Phone number", phone, { phone = it }, KeyboardType.Phone)
        if (!state.otpSent) {
            PrimaryButton("Send verification code") {
                error = when {
                    name.isBlank() -> "Please enter your name"
                    phone.count(Char::isDigit) < 9 -> "Invalid phone number"
                    else -> null
                }
                if (error == null) onSendOtp(name.trim(), phone.trim())
            }
        } else {
            Field("Verification code from SMS (demo: any 4 digits)", otp, { if (it.length <= 4 && it.all(Char::isDigit)) otp = it }, KeyboardType.Number)
            Field("Your child's first name", childName, { childName = it })
            Field("Age", childAge, { if (it.length <= 2 && it.all(Char::isDigit)) childAge = it }, KeyboardType.Number)
            Row(verticalAlignment = Alignment.Top, modifier = Modifier.clickable { consent = !consent }) {
                Checkbox(checked = consent, onCheckedChange = { consent = it }, colors = CheckboxDefaults.colors(checkedColor = Brand2))
                Body("I understand: the app never reads content, my child must approve joining on their own device, and they can see and turn off data sources at any time.", size = 13)
            }
            PrimaryButton("Verify and create pairing code", color = Brand2) {
                error = when {
                    otp.length != 4 -> "Enter the 4-digit code"
                    childName.isBlank() -> "Enter your child's name"
                    !consent -> "Please accept the privacy terms"
                    else -> null
                }
                if (error == null) onRegistered(childName.trim(), childAge.toIntOrNull() ?: state.childAge)
            }
        }
        error?.let { Text(it, color = Warn, fontSize = 13.sp) }
    }
}

@Composable
private fun Field(label: String, value: String, onChange: (String) -> Unit, keyboard: KeyboardType = KeyboardType.Text) {
    OutlinedTextField(
        value = value, onValueChange = onChange, label = { Text(label) }, singleLine = true,
        keyboardOptions = KeyboardOptions(keyboardType = keyboard), modifier = Modifier.fillMaxWidth(),
    )
}

// ---------------------------------------------------------------------------
// 4. Waiting for the child to pair
// ---------------------------------------------------------------------------
@Composable
fun ParentWaitingScreen(state: ParentState, onBack: () -> Unit, onChildApproved: () -> Unit) =
    ParentScreen(title = "Waiting for ${state.childName}", onBack = onBack) {
        MutedText(
            "On ${state.childName}'s phone: install the app, choose \"This is my child's phone\", then scan the code or type it in.",
            14, TextAlign.Center, Modifier.fillMaxWidth(),
        )
        Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) { FakeQr() }
        Text(
            ParentMockData.PAIRING_CODE, color = Txt, fontSize = 34.sp, fontWeight = FontWeight.Bold,
            letterSpacing = 6.sp, textAlign = TextAlign.Center, modifier = Modifier.fillMaxWidth(),
        )
        MutedText("Valid for 24 hours", 12, TextAlign.Center, Modifier.fillMaxWidth())
        InfoCard {
            IconRow("✅", "You signed up and gave consent")
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.width(30.dp)) { StatusDot(Caution) }
                Text("Waiting for ${state.childName} to approve on their device", color = Txt, fontSize = 14.sp)
            }
            IconRow("⏳", "14 days of learning the baseline", "The traffic light appears after the learning period")
        }
        Note("💬 A way to bring it up: \"I found an app that helps me know when to suggest more things to do with friends. It doesn't read your messages, and you can always see what it collects. Want to try it?\"")
        GhostButton("(Demo) ${state.childName} approved pairing", onClick = onChildApproved)
    }

/** Decorative QR-looking grid. Real pairing would render an actual QR of the code. */
@Composable
private fun FakeQr() {
    val n = 15
    Column(Modifier.size(150.dp).background(Color.White, RoundedCornerShape(12.dp)).padding(10.dp)) {
        for (y in 0 until n) Row(Modifier.weight(1f)) {
            for (x in 0 until n) {
                val finder = (x < 4 && y < 4) || (x > 10 && y < 4) || (x < 4 && y > 10)
                val on = if (finder) (x % 14 == 0 || y % 14 == 0 || x == 3 || y == 3 || x == 11 || y == 11 ||
                    (x in 1..2 && y in 1..2) || (x in 12..13 && y in 1..2) || (x in 1..2 && y in 12..13))
                else (x * 7 + y * 13 + x * y) % 3 == 0
                Box(Modifier.weight(1f).fillMaxHeight().background(if (on) Color(0xFF05060F) else Color.White))
            }
        }
    }
}
