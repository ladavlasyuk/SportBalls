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
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.toSize
import androidx.lifecycle.compose.LifecycleResumeEffect
import kotlin.math.sin

private class Round(val arena: Arena) {
    var time by mutableFloatStateOf(0f)
    var shot by mutableStateOf<Kick?>(null)
    var flight by mutableFloatStateOf(0f)
    var kicks by mutableStateOf(listOf<Outcome>())
    val shots = mutableListOf<Kick>()
    var aim by mutableStateOf<Offset?>(null)
    val finished get() = kicks.size == attempts
    val goals get() = kicks.count { it == Outcome.Goal }
    val keeper get() = .59f * sin(time * (1.45f + arena.ordinal * .65f))

    fun shoot(x: Float, y: Float): Boolean {
        if (shot != null || finished || y !in -.7f..1.55f) return false
        flight = 0f
        shot = takeKick(arena, x, y, keeper)
        return true
    }

    fun tick(dt: Float, onResult: (Outcome) -> Unit) {
        val active = shot
        if (active == null) {
            time += dt
        } else {
            val previous = flight
            flight += dt
            if (previous < travel && flight >= travel) {
                shots += active
                kicks += active.outcome
                onResult(active.outcome)
            }
            if (flight >= 1.36f) {
                shot = null
                flight = 0f
            }
        }
    }
}

const val travel = .46f

class GoalArea(size: Size) {
    val half = size.width * .435f
    val height = (half * .70f).coerceAtMost(size.height * .25f)
    val line = size.height * .55f
    val top = line - height
    val center = size.width / 2
    val spot = Offset(center, size.height * .81f)
    fun x(relative: Float) = center + half * relative
    fun y(relative: Float) = top + height * relative
    fun target(point: Offset) = Offset((point.x - center) / half, (point.y - top) / height)
}

@Composable
fun PenaltyScreen(season: Season) {
    val arena = season.arena
    var round by remember { mutableStateOf(Round(arena)) }
    var leave by remember { mutableStateOf(false) }
    var visible by remember { mutableStateOf(false) }
    val feedback = LocalHapticFeedback.current
    val back = {
        if (round.finished || (round.kicks.isEmpty() && round.shot == null)) season.back()
        else leave = true
    }
    BackHandler { back() }
    LifecycleResumeEffect(Unit) {
        visible = true
        onPauseOrDispose { visible = false }
    }
    LaunchedEffect(round, leave, visible) {
        if (leave || !visible) return@LaunchedEffect
        var last = withFrameNanos { it }
        while (!round.finished || round.shot != null) {
            val now = withFrameNanos { it }
            val dt = ((now - last) * 1e-9f).coerceIn(0f, .05f)
            last = now
            round.tick(dt) { outcome ->
                if (season.haptics && outcome == Outcome.Goal) {
                    feedback.performHapticFeedback(HapticFeedbackType.LongPress)
                }
                if (round.finished) season.record(Record.fromKicks(arena, round.kicks))
            }
        }
    }
    val shoot: (Float, Float) -> Boolean = { x, y ->
        val accepted = round.shoot(x, y)
        if (accepted && season.haptics) feedback.performHapticFeedback(HapticFeedbackType.TextHandleMove)
        accepted
    }

    Column(Modifier.fillMaxSize()) {
        TopBar(tr("Penalties"), back) { LevelTag(arena) }
        if (round.finished && round.shot == null) {
            FinalRound(season, round) { round = Round(arena) }
        } else {
            Box(Modifier.fillMaxWidth().weight(1f).frame(border = arena.accent.copy(.38f))) {
                ArenaImage(arena, Modifier.matchParentSize(), R.drawable.ground, ContentScale.FillBounds)
                Box(Modifier.matchParentSize().background(Brush.verticalGradient(
                    0f to Ink.copy(.9f), .26f to Ink.copy(.2f), .55f to Ink.copy(.05f), 1f to Ink.copy(.5f))))
                val aimLabel = tr("Aim at the goal")
                val shootLeft = tr("Shoot left")
                val shootCenter = tr("Shoot center")
                val shootRight = tr("Shoot right")
                Canvas(Modifier.matchParentSize().semantics {
                    contentDescription = aimLabel
                    customActions = listOf(
                        CustomAccessibilityAction(shootLeft) { shoot(-.85f, .28f) },
                        CustomAccessibilityAction(shootCenter) { shoot(0f, .35f) },
                        CustomAccessibilityAction(shootRight) { shoot(.85f, .28f) }
                    )
                }.pointerInput(round) {
                    awaitEachGesture {
                        val down = awaitFirstDown()
                        down.consume()
                        if (round.shot != null || round.finished) return@awaitEachGesture
                        val field = GoalArea(size.toSize())
                        round.aim = down.position
                        try {
                            while (true) {
                                val event = awaitPointerEvent()
                                val pointer = event.changes.firstOrNull { it.id == down.id } ?: break
                                if (pointer.isConsumed) break
                                pointer.consume()
                                round.aim = pointer.position
                                if (!pointer.pressed) {
                                    val aim = field.target(pointer.position)
                                    shoot(aim.x, aim.y)
                                    break
                                }
                            }
                        } finally {
                            round.aim = null
                        }
                    }
                }) {
                    drawScene(GoalArea(size), arena, round.keeper, round.shot, round.flight, round.aim)
                }
                Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Display(tr(arena.title), 24, Modifier.weight(1f))
                        Text("${round.goals} / $attempts", fontWeight = FontWeight.Bold,
                            fontSize = 21.sp, color = arena.accent)
                    }
                    Spacer(Modifier.height(14.dp))
                    ShotTracker(round.kicks, arena.accent)
                }
                val shot = round.shot
                if (shot != null && round.flight >= travel) {
                    Display(tr(shot.outcome.message), 36, Modifier.align(Alignment.BottomCenter).padding(bottom = 26.dp)
                        .background(Ink.copy(.86f), Pill).padding(horizontal = 24.dp, vertical = 10.dp),
                        if (shot.outcome == Outcome.Goal) Lime else Coral)
                }
            }
            Column(Modifier.fillMaxWidth().padding(vertical = 20.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Text(tr("Tap the goal to shoot"), fontSize = 18.sp, fontWeight = FontWeight.Bold, color = TextMain)
                Spacer(Modifier.height(4.dp))
                Subtitle(tr("Or drag to aim and release to shoot."))
            }
        }
    }
}

@Composable
private fun ShotTracker(kicks: List<Outcome>, accent: Color) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
        repeat(attempts) { i ->
            val result = kicks.getOrNull(i)
            val color = when (result) {
                Outcome.Goal -> Lime
                Outcome.Saved -> Sky
                Outcome.Wide -> Coral
                null -> if (i == kicks.size) accent else Color.White.copy(.35f)
            }
            Box(Modifier.size(33.dp).frame(if (result != null) color else Ink.copy(.70f), color, CircleShape),
                contentAlignment = Alignment.Center) {
                if (result == null) {
                    Text("${i + 1}", color = if (i == kicks.size) accent else TextMain,
                        fontSize = 14.sp, fontWeight = FontWeight.Bold)
                } else {
                    Icon(when (result) {
                        Outcome.Goal -> Icons.Rounded.Check
                        Outcome.Saved -> Icons.Rounded.PanTool
                        Outcome.Wide -> Icons.Rounded.Close
                    }, tr(result.message), Modifier.size(19.dp), tint = Ink)
                }
            }
        }
    }
}

@Composable
private fun FinalRound(season: Season, round: Round, replay: () -> Unit) {
    val arena = season.arena
    Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 6.dp),
        verticalArrangement = Arrangement.spacedBy(11.dp)) {
        Box(Modifier.fillMaxWidth().frame(border = arena.accent.copy(.35f))) {
            ArenaImage(arena, Modifier.matchParentSize(), R.drawable.ground)
            Column(Modifier.fillMaxWidth().background(Ink.copy(.65f)).padding(16.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Text(tr(arena.title).uppercase(), color = arena.accent, fontWeight = FontWeight.Bold,
                    letterSpacing = 1.3.sp, fontSize = 13.sp)
                Spacer(Modifier.height(8.dp))
                Display("${round.goals} / $attempts", 80)
                Display(if (round.goals == attempts) tr("Perfect round") else tr("Round complete"), 29)
                Spacer(Modifier.height(20.dp))
                ShotTracker(round.kicks, arena.accent)
            }
        }
        ShotMap(round.shots)
        Column(Modifier.fillMaxWidth().frame().padding(horizontal = 18.dp, vertical = 13.dp)) {
            StatLine(tr("Goals"), round.goals, Lime)
            StatLine(tr("Saved"), round.kicks.count { it == Outcome.Saved }, Sky)
            StatLine(tr("Off target"), round.kicks.count { it == Outcome.Wide }, Coral)
            Rule()
            StatLine(tr("Conversion"), "${percent(round.goals, attempts)}%")
            StatLine(tr("Level best"), "${Statistics(arena, season.records).best} / $attempts")
        }
        Column { EndActions(season, replay) }
    }
}

@Composable
private fun ShotMap(shots: List<Kick>) {
    Column(Modifier.fillMaxWidth().frame().padding(horizontal = 18.dp, vertical = 10.dp)) {
        Text(tr("Shot map"), color = TextMain, fontWeight = FontWeight.Bold, fontSize = 17.sp)
        BoxWithConstraints(Modifier.fillMaxWidth().aspectRatio(2.8f)) {
            Canvas(Modifier.matchParentSize()) {
                val left = size.width * .1f
                val top = size.height * .18f
                val w = size.width * .8f
                val h = size.height * .68f
                val net = Color.White.copy(.15f)
                val rim = Color.White.copy(.79f)
                for (i in 0..24) {
                    val x = left + i * w / 24
                    drawLine(net, Offset(x, top), Offset(x, top + h), 1.dp.toPx())
                }
                for (i in 0..8) {
                    val y = top + i * h / 8
                    drawLine(net, Offset(left, y), Offset(left + w, y), 1.dp.toPx())
                }
                drawLine(rim, Offset(0f, top + h), Offset(size.width, top + h), 1.dp.toPx())
                drawLine(rim, Offset(left, top), Offset(left + w, top), 2.dp.toPx())
                for (x in listOf(left, left + w)) {
                    drawLine(rim, Offset(x, top), Offset(x, top + h), 2.dp.toPx())
                }
            }
            shots.forEachIndexed { index, kick ->
                val x = maxWidth * (.5f + .4f * kick.x).coerceIn(.04f, .96f)
                val y = maxHeight * (.18f + .68f * kick.y).coerceIn(.09f, .92f)
                val color = when (kick.outcome) {
                    Outcome.Goal -> Lime
                    Outcome.Saved -> Sky
                    Outcome.Wide -> Coral
                }
                Box(Modifier.offset(x - 11.dp, y - 11.dp).size(22.dp).frame(color, Ink, CircleShape),
                    contentAlignment = Alignment.Center) {
                    Text("${index + 1}", color = Ink, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
