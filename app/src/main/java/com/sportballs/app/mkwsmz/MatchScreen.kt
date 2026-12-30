package com.sportballs.app.mkwsmz

import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.*
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.activity.compose.BackHandler
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.lifecycle.compose.LifecycleResumeEffect
import kotlinx.coroutines.delay
import kotlin.math.sin

@Composable
fun MatchScreen(season: Season) {
    val arena = season.arena
    var match by remember { mutableStateOf(Match()) }
    var running by remember { mutableStateOf(false) }
    var tactic by remember { mutableStateOf(Tactic.Balanced) }
    var leaving by remember { mutableStateOf(false) }
    val feedback = LocalHapticFeedback.current
    val currentTactic by rememberUpdatedState(tactic)
    val back = {
        if (match.finished || (match.minute == 0 && !running)) season.back()
        else leaving = true
    }
    BackHandler { back() }
    LifecycleResumeEffect(Unit) {
        onPauseOrDispose { running = false }
    }
    val step = 400 / season.speed
    LaunchedEffect(running, leaving, step) {
        if (!running || leaving) return@LaunchedEffect
        while (!match.finished) {
            delay(step.toLong())
            val next = match.advance(arena, currentTactic)
            val scored = next.home.goals != match.home.goals || next.away.goals != match.away.goals
            match = next
            if (match.finished) {
                season.record(Record.fromMatch(arena, match))
                running = false
            }
            if (scored) {
                if (season.haptics) feedback.performHapticFeedback(HapticFeedbackType.LongPress)
                delay(750L)
            }
        }
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val tight = maxHeight < 755.dp
        val spacing = if (tight) 10.dp else 15.dp
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 16.dp)) {
            TopBar(tr("Match Sim"), back) {
                if (!match.finished) {
                    Row(Modifier.frame(shape = Pill).clickable {
                        season.changeSpeed(if (season.speed == 4) 1 else season.speed * 2)
                    }.padding(horizontal = 13.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.FastForward, tr("Change speed"), Modifier.size(19.dp), tint = arena.accent)
                        Spacer(Modifier.width(4.dp))
                        Text("${season.speed}×", fontWeight = FontWeight.Bold, color = TextMain)
                    }
                }
            }
            Scoreboard(arena, match, running, tight)
            Spacer(Modifier.height(spacing))
            Column(Modifier.frame()) {
                if (match.finished) {
                    Row(Modifier.fillMaxWidth().padding(20.dp),
                        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
                        Icon(if (match.home.goals > match.away.goals) Icons.Rounded.EmojiEvents else Icons.Rounded.Flag,
                            null, Modifier.size(36.dp), tint = arena.accent)
                        Spacer(Modifier.width(12.dp))
                        Display(tr(match.result), 36)
                    }
                } else {
                    Pitch(match, arena, step, tight)
                    Row(Modifier.padding(horizontal = 16.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically) {
                        if (match.eventMinute > 0) {
                            Text("${match.eventMinute}′", fontSize = 15.sp, fontWeight = FontWeight.Bold,
                                color = arena.accent)
                            Spacer(Modifier.width(10.dp))
                        }
                        Subtitle(tr(match.event), color = TextMain, size = 15)
                    }
                }
            }
            Spacer(Modifier.height(spacing))
            Column(Modifier.frame().padding(horizontal = 16.dp, vertical = if (match.finished) 17.dp else 9.dp)) {
                val color = if (match.finished) arena.accent else null
                Compare(tr("Possession"), match.possession, 100 - match.possession, color, "%")
                Compare(tr("Shots"), match.home.shots, match.away.shots, color)
                Compare(tr("On target"), match.home.onTarget, match.away.onTarget, color)
                if (match.finished) {
                    Compare(tr("Off target"), match.home.shots - match.home.onTarget, match.away.shots - match.away.onTarget, color)
                    Compare(tr("Saves"), match.away.onTarget - match.away.goals, match.home.onTarget - match.home.goals, color)
                    Compare(tr("Conversion"), percent(match.home.goals, match.home.shots),
                        percent(match.away.goals, match.away.shots), color, "%")
                }
            }
            Spacer(Modifier.height(spacing))
            if (!match.finished) {
                if (!tight) {
                    Section(tr("Team tactics"))
                    Spacer(Modifier.height(10.dp))
                }
                ChoiceRow(Tactic.entries.map { tr(it.label) }, tactic.ordinal, arena.accent) { tactic = Tactic.entries[it] }
                if (!tight) {
                    Spacer(Modifier.height(9.dp))
                    Subtitle(when (tactic) {
                        Tactic.Attack -> tr("Push forward and risk a counterattack.")
                        Tactic.Defend -> tr("Stay compact and limit chances on both sides.")
                        Tactic.Balanced -> tr("Balance scoring chances and defensive cover.")
                    }, size = 13)
                }
                Spacer(Modifier.height(spacing))
                val label = when {
                    running -> tr("Pause match")
                    match.minute == 0 -> tr("Start match")
                    else -> tr("Resume match")
                }
                Action(label, arena.accent, Modifier.fillMaxWidth(),
                    if (running) Icons.Rounded.Pause else Icons.Rounded.PlayArrow) { running = !running }
            } else {
                EndActions(season) {
                    match = Match()
                    tactic = Tactic.Balanced
                }
            }
        }
    }
    if (leaving) LeavePrompt(arena, "match", { leaving = false }, season::back)
}

@Composable
fun LeavePrompt(arena: Arena, game: String, resume: () -> Unit, leave: () -> Unit) {
    Prompt(tr(if (game == "match") "Leave this match?" else "Leave this round?"), tr(if (game == "match") "This unfinished match won’t count toward your stats." else "This unfinished round won’t count toward your stats."),
        tr("Keep playing"), tr("Leave"), arena.accent, resume, resume, leave)
}

@Composable
fun EndActions(season: Season, replay: () -> Unit) {
    Action(tr("Play again"), season.arena.accent, Modifier.fillMaxWidth(), Icons.Rounded.Replay, replay)
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceEvenly) {
        TextButton(onClick = { season.go(Page.Stats) }) { Text(tr("Level stats"), color = TextMain) }
        TextButton(onClick = { season.go(Page.Home) }) { Text(tr("Back to home"), color = TextMain) }
    }
}

@Composable
private fun Compare(label: String, ours: Int, theirs: Int, color: Color?, suffix: String = "") {
    Row(Modifier.fillMaxWidth().heightIn(min = 33.dp), verticalAlignment = Alignment.CenterVertically) {
        Text("$ours$suffix", Modifier.weight(1f), color = TextMain, fontWeight = FontWeight.Bold)
        Subtitle(label, color = if (color == null) Muted else TextMain)
        Text("$theirs$suffix", Modifier.weight(1f), color = TextMain, fontWeight = FontWeight.Bold,
            textAlign = TextAlign.End)
    }
    if (color != null) {
        val total = (ours + theirs).coerceAtLeast(1)
        Row(Modifier.fillMaxWidth().padding(top = 3.dp, bottom = 10.dp), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
            Box(Modifier.weight(1f).height(7.dp).background(Edge, Pill), contentAlignment = Alignment.CenterEnd) {
                Box(Modifier.fillMaxWidth(ours.toFloat() / total).fillMaxHeight().background(color, Pill))
            }
            Box(Modifier.weight(1f).height(7.dp).background(Edge, Pill)) {
                Box(Modifier.fillMaxWidth(theirs.toFloat() / total).fillMaxHeight().background(Coral, Pill))
            }
        }
    }
}

@Composable
private fun Scoreboard(arena: Arena, match: Match, running: Boolean, tight: Boolean) {
    Box(Modifier.fillMaxWidth().frame(border = arena.accent.copy(.35f))) {
        ArenaImage(arena, Modifier.matchParentSize(), R.drawable.ground)
        Box(Modifier.matchParentSize().background(Brush.verticalGradient(
            listOf(Ink.copy(.6f), Ink.copy(.72f), Ink.copy(.96f)))))
        Column(Modifier.fillMaxWidth().padding(horizontal = 12.dp, vertical = if (tight) 12.dp else 17.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Text(tr(arena.title).uppercase(), color = arena.accent, fontWeight = FontWeight.Bold,
                fontSize = 12.sp, letterSpacing = 1.4.sp)
            Spacer(Modifier.height(9.dp))
            Row(Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Crest(tr("Strikers"), arena.accent, true)
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Display("${match.home.goals}  –  ${match.away.goals}", if (tight) 44 else 52)
                    Spacer(Modifier.height(7.dp))
                    val clock = when {
                        match.finished -> tr("FULL TIME")
                        running -> tr("LIVE 987654321′", match.minute.toString())
                        match.minute > 0 -> tr("PAUSED 987654321′", match.minute.toString())
                        else -> "00′"
                    }
                    Text(clock, Modifier.background(Ink.copy(.8f), Pill).padding(horizontal = 12.dp, vertical = 4.dp),
                        fontSize = 12.sp, fontWeight = FontWeight.Bold, color = arena.accent)
                }
                Crest(tr(arena.opponent), Coral, false)
            }
        }
        Box(Modifier.align(Alignment.BottomStart).fillMaxWidth(match.minute / 90f)
            .height(3.dp).background(arena.accent))
    }
}

@Composable
private fun RowScope.Crest(team: String, color: Color, home: Boolean) {
    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(52.dp), contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.Shield, null, Modifier.fillMaxSize(), tint = color)
            Icon(if (home) Icons.Rounded.Bolt else Icons.Rounded.LocalFireDepartment,
                null, Modifier.size(25.dp), tint = Ink)
        }
        Text(team, fontSize = 15.sp, fontWeight = FontWeight.Bold, color = TextMain)
    }
}

private val formation = listOf(
    .055f to .50f, .22f to .16f, .19f to .39f, .19f to .61f, .22f to .84f,
    .36f to .23f, .33f to .5f, .36f to .77f, .48f to .15f, .49f to .5f, .48f to .85f
)

@Composable
private fun Pitch(match: Match, arena: Arena, step: Int, tight: Boolean) {
    val progress by animateFloatAsState(match.minute.toFloat(), tween(step, easing = LinearEasing), label = "Clock")
    val x by animateFloatAsState(match.x, tween(step), label = "Pass")
    val y by animateFloatAsState(match.y, tween(step), label = "Cross")
    Canvas(Modifier.fillMaxWidth().aspectRatio(if (tight) 2.25f else 1.86f)
        .background(lerp(Color(0xFF0A2020), arena.accent, .14f)).padding(12.dp)) {
        val w = size.width
        val h = size.height
        val white = Color.White.copy(.46f)
        val line = 1.1.dp.toPx()
        val stroke = Stroke(line)
        repeat(6) { drawRect(Color.White.copy(.035f), Offset(it * w / 6, 0f), Size(w / 12, h)) }
        drawRect(white, style = stroke)
        drawLine(white, Offset(w / 2, 0f), Offset(w / 2, h), line)
        drawCircle(white, h * .185f, center, style = stroke)
        drawCircle(white, line * 1.5f)
        for (away in listOf(false, true)) {
            val side = if (away) 1f else 0f
            drawRect(white, Offset(side * w * .85f, h * .2f), Size(w * .15f, h * .60f), style = stroke)
            drawRect(white, Offset(side * w * .942f, h * .36f), Size(w * .058f, h * .28f), style = stroke)
            drawCircle(white, line * 1.5f, Offset((.10f + side * .80f) * w, h * .50f))
            formation.forEachIndexed { index, (px, py) ->
                val moving = if (index == 0) .06f else .50f
                val wave = sin(progress * .74f + index * 2.1f + side * 4f)
                val mx = (if (away) 1 - px else px) + moving * (x - .5f) + wave * .025f
                val my = py + (y - .5f) * .19f + sin(index * 3f + progress * 1.1f) * .048f
                val spot = Offset(w * mx.coerceIn(.025f, .975f), h * my.coerceIn(.05f, .95f))
                val radius = 5.2.dp.toPx()
                drawCircle(Ink.copy(.55f), radius * 1.25f, spot)
                drawCircle(if (away) Coral else arena.accent, radius, spot)
                drawCircle(Color.White.copy(.65f), radius, spot, style = Stroke(line * .7f))
            }
        }
        val point = Offset(x * w, y * h)
        drawCircle(Color.White.copy(.24f), 12.dp.toPx(), point)
        drawCircle(Ink, 6.dp.toPx(), point)
        drawCircle(Color.White, 4.5.dp.toPx(), point)
    }
}
