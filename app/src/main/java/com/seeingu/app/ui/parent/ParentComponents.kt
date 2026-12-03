package com.seeingu.app.ui.parent

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.seeingu.app.data.model.FlagKind
import com.seeingu.app.data.model.Stage
import com.seeingu.app.ui.theme.*

/** Stage → traffic-light color. */
fun Stage.color(): Color = when (this) {
    Stage.GREEN -> Good
    Stage.YELLOW -> Caution
    Stage.RED -> Warn
}

/** Weekly flag score → traffic-light color (same thresholds as [stageForScore]). */
fun scoreColor(score: Int): Color = when {
    score <= 0 -> Good
    score <= 2 -> Caution
    else -> Warn
}

/**
 * Standard parent screen: top bar with a back arrow, a scrollable body, and an
 * optional pinned bottom bar.
 */
@Composable
fun ParentScreen(
    title: String,
    onBack: (() -> Unit)?,
    bottomBar: (@Composable () -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
        Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
            if (onBack != null) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = Txt)
                }
            } else {
                Spacer(Modifier.width(12.dp))
            }
            Text(title, color = Txt, fontSize = 17.sp, fontWeight = FontWeight.Bold)
        }
        Column(
            Modifier.weight(1f).fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 18.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            content()
            Spacer(Modifier.height(12.dp))
        }
        if (bottomBar != null) {
            Box(Modifier.fillMaxWidth().background(Bg).padding(horizontal = 18.dp, vertical = 12.dp)) { bottomBar() }
        }
    }
}

@Composable
fun InfoCard(modifier: Modifier = Modifier, accent: Color? = null, content: @Composable ColumnScope.() -> Unit) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = accent?.copy(alpha = 0.10f)?.compositeOver(Panel) ?: Panel,
        border = BorderStroke(1.dp, accent?.copy(alpha = 0.45f) ?: Line),
        modifier = modifier.fillMaxWidth(),
    ) { Column(Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp), content = content) }
}

private fun Color.compositeOver(bg: Color): Color {
    val a = alpha
    return Color(red * a + bg.red * (1 - a), green * a + bg.green * (1 - a), blue * a + bg.blue * (1 - a), 1f)
}

@Composable
fun CardTitle(text: String) = Text(text, color = Txt, fontSize = 16.sp, fontWeight = FontWeight.Bold)

@Composable
fun Body(text: String, color: Color = Txt.copy(alpha = 0.85f), size: Int = 14) =
    Text(text, color = color, fontSize = size.sp, lineHeight = (size * 1.5).sp)

@Composable
fun MutedText(text: String, size: Int = 12, align: TextAlign? = null, modifier: Modifier = Modifier) =
    Text(text, color = Muted, fontSize = size.sp, lineHeight = (size * 1.45).sp, textAlign = align, modifier = modifier)

/** Teal info note; [alert] turns it red. */
@Composable
fun Note(text: String, alert: Boolean = false) {
    val c = if (alert) Warn else Brand2
    Surface(
        shape = RoundedCornerShape(14.dp), color = c.copy(alpha = 0.08f).compositeOver(Bg),
        border = BorderStroke(1.dp, c.copy(alpha = 0.4f)), modifier = Modifier.fillMaxWidth(),
    ) { Text(text, color = Txt.copy(alpha = 0.9f), fontSize = 13.sp, lineHeight = 20.sp, modifier = Modifier.padding(12.dp)) }
}

/** Emoji + bold title + muted subtitle, used for bullet lists and status rows. */
@Composable
fun IconRow(emoji: String, title: String, subtitle: String? = null, trailing: (@Composable () -> Unit)? = null) {
    Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.Top) {
        Text(emoji, fontSize = 18.sp, modifier = Modifier.width(30.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Txt, fontSize = 14.sp, fontWeight = FontWeight.SemiBold, lineHeight = 20.sp)
            if (subtitle != null) MutedText(subtitle)
        }
        if (trailing != null) { Spacer(Modifier.width(8.dp)); trailing() }
    }
}

/** Vertical three-lamp traffic light with the active lamp lit. */
@Composable
fun TrafficLight(stage: Stage, modifier: Modifier = Modifier) {
    Column(
        modifier.background(Color(0xFF05060F), RoundedCornerShape(14.dp)).padding(horizontal = 7.dp, vertical = 6.dp),
        verticalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        listOf(Stage.RED, Stage.YELLOW, Stage.GREEN).forEach { s ->
            Box(Modifier.size(22.dp).alpha(if (s == stage) 1f else 0.25f).background(s.color(), CircleShape))
        }
    }
}

/** Large stage card used on the home and flags screens. */
@Composable
fun StageCard(
    stage: Stage,
    name: String,
    label: String,
    onClick: (() -> Unit)? = null,
    extra: @Composable ColumnScope.() -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(18.dp),
        color = stage.color().copy(alpha = 0.12f).compositeOver(Panel),
        border = BorderStroke(1.dp, Line),
        modifier = Modifier.fillMaxWidth().then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    ) {
        Row(Modifier.padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
            TrafficLight(stage)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text("$name · $label", color = stage.color(), fontSize = 20.sp, fontWeight = FontWeight.ExtraBold)
                extra()
            }
        }
    }
}

/** Green / yellow / red segmented bar with the active segment highlighted. */
@Composable
fun StageBar(stage: Stage) {
    Column {
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(4.dp)) {
            listOf(Stage.GREEN, Stage.YELLOW, Stage.RED).forEach { s ->
                Box(
                    Modifier.weight(1f).height(10.dp).alpha(if (s == stage) 1f else 0.3f)
                        .background(s.color(), RoundedCornerShape(4.dp))
                        .then(if (s == stage) Modifier.border(1.dp, Color.White, RoundedCornerShape(4.dp)) else Modifier),
                )
            }
        }
        Spacer(Modifier.height(4.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
            MutedText("Green · 0", 10); MutedText("Yellow · 1–2", 10); MutedText("Red · 3+", 10)
        }
    }
}

/** A flag row: emoji, title + detail, and its signed weight. */
@Composable
fun FlagRow(flag: FlagKind, title: String, detail: String, emoji: String) {
    val color = when {
        flag.weight < 0 -> Good
        flag.weight >= 3 -> Warn
        else -> Caution
    }
    val sign = if (flag.weight > 0) "+" else "−"
    IconRow(emoji, title, detail) {
        Text("$sign${kotlin.math.abs(flag.weight)}", color = color, fontWeight = FontWeight.Bold, fontSize = 14.sp)
    }
    HorizontalDivider(color = Line)
}

/** Home-screen link tile. Locked tiles are dimmed and explain when they open. */
@Composable
fun LinkTile(
    emoji: String,
    title: String,
    subtitle: String,
    modifier: Modifier = Modifier,
    locked: Boolean = false,
    badge: String? = null,
    onClick: () -> Unit,
) {
    Surface(
        shape = RoundedCornerShape(16.dp), color = Panel, border = BorderStroke(1.dp, Line),
        modifier = modifier.alpha(if (locked) 0.45f else 1f).clickable(onClick = onClick),
    ) {
        Box {
            Column(Modifier.padding(14.dp).fillMaxWidth()) {
                Text(emoji, fontSize = 22.sp)
                Spacer(Modifier.height(6.dp))
                Text(title, color = Txt, fontSize = 14.sp, fontWeight = FontWeight.Bold)
                MutedText(subtitle, 11)
            }
            if (badge != null) {
                Text(
                    badge, color = Color.White, fontSize = 10.sp,
                    modifier = Modifier.align(Alignment.TopEnd).padding(10.dp)
                        .background(Warn, RoundedCornerShape(10.dp)).padding(horizontal = 7.dp, vertical = 2.dp),
                )
            }
        }
    }
}

/** Selectable pill. */
@Composable
fun Pill(text: String, selected: Boolean, modifier: Modifier = Modifier, onClick: (() -> Unit)? = null) {
    Surface(
        shape = RoundedCornerShape(20.dp),
        color = if (selected) Brand2.copy(alpha = 0.18f).compositeOver(Panel) else Panel2,
        border = BorderStroke(1.dp, if (selected) Brand2 else Line),
        modifier = modifier.then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier),
    ) {
        Text(
            text, color = if (selected) Color(0xFF9FF5E6) else Txt, fontSize = 12.sp, textAlign = TextAlign.Center,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
        )
    }
}

@Composable
fun StatusDot(color: Color) = Box(Modifier.size(12.dp).background(color, CircleShape))
