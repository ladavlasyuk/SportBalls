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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.drawscope.Stroke
import java.text.DateFormat
import androidx.compose.ui.platform.LocalConfiguration
import java.util.Date

@Composable
fun Levels(season: Season) {
    Column(Modifier.fillMaxSize()) {
        TopBar(tr("Levels"), season::back)
        BoxWithConstraints(Modifier.weight(1f)) {
            val cardHeight = ((maxHeight - 60.dp) / 4).coerceIn(145.dp, 186.dp)
            Column(Modifier.verticalScroll(rememberScrollState()).padding(bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Arena.entries.forEach { arena ->
                    val active = season.arena == arena
                    Box(Modifier.fillMaxWidth().height(cardHeight)
                        .frame(border = if (active) arena.accent else arena.accent.copy(.25f))
                        .clickable {
                            season.select(arena)
                            season.go(Page.Home)
                        }) {
                        ArenaImage(arena, Modifier.matchParentSize())
                        Box(Modifier.matchParentSize().background(Brush.horizontalGradient(
                            0f to Color.Black.copy(.7f), .45f to Color.Black.copy(.36f), .8f to Color.Transparent)))
                        Column(Modifier.fillMaxHeight().padding(19.dp),
                            verticalArrangement = Arrangement.SpaceBetween) {
                            LevelTag(arena)
                            Display(tr(arena.title), if (cardHeight > 155.dp) 34 else 30)
                            Difficulty(arena)
                        }
                        Box(Modifier.align(Alignment.TopEnd).padding(15.dp).size(30.dp)
                            .frame(if (active) arena.accent else Ink.copy(.72f),
                                Color.White.copy(.24f), CircleShape), contentAlignment = Alignment.Center) {
                            Icon(if (active) Icons.Rounded.Check else Icons.Rounded.ChevronRight,
                                if (active) tr("Selected") else tr("Select level"), Modifier.size(20.dp),
                                tint = if (active) Ink else TextMain)
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StatsPage(season: Season, stats: Statistics) {
    val arena = season.arena
    Column(Modifier.fillMaxSize()) {
        TopBar(tr("Level stats"), season::back)
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Box(Modifier.fillMaxWidth().height(116.dp).frame(border = arena.accent.copy(.4f))) {
                ArenaImage(arena, Modifier.matchParentSize())
                Box(Modifier.matchParentSize().background(Brush.horizontalGradient(
                    0f to Color.Black.copy(.6f), .45f to Color.Black.copy(.36f), .8f to Color.Transparent)))
                Column(Modifier.align(Alignment.CenterStart).padding(18.dp)) {
                    LevelTag(arena)
                    Spacer(Modifier.height(6.dp))
                    Display(tr(arena.title), 33)
                }
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Arena.entries.forEach { entry ->
                    val current = entry == arena
                    Row(Modifier.weight(1f).clip(RoundedCornerShape(13.dp))
                        .background(if (current) entry.accent else Panel)
                        .clickable { season.select(entry) }.height(44.dp),
                        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                        Spacer(Modifier.size(8.dp).background(if (current) Ink else entry.accent, CircleShape))
                        Spacer(Modifier.width(6.dp))
                        Text("0${entry.ordinal + 1}", color = if (current) Ink else TextMain,
                            fontWeight = FontWeight.Bold, fontSize = 16.sp)
                    }
                }
            }
            Section(tr("Match Sim"))
            Column(Modifier.fillMaxWidth().frame().padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Ring(stats.winRate, tr("Win rate"), arena.accent)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatLine(tr("Wins"), stats.wins, Lime)
                        StatLine(tr("Draws"), stats.draws, Sky)
                        StatLine(tr("Losses"), stats.losses, Coral)
                    }
                }
                Rule()
                StatLine(tr("Matches played"), stats.played)
                StatLine(tr("Goals scored"), stats.goals)
                StatLine(tr("Goals conceded"), stats.conceded)
                StatLine(tr("Clean sheets"), stats.cleanSheets)
                StatLine(tr("Shots on target"), "${stats.accurate} / ${stats.shots}")
                StatLine(tr("Average possession"), "${stats.possession}%")
            }
            Section(tr("Penalties"))
            Column(Modifier.fillMaxWidth().frame().padding(18.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Ring(stats.conversion, tr("Scored"), arena.accent)
                    Spacer(Modifier.width(14.dp))
                    Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        StatLine(tr("Goals"), stats.converted, Lime)
                        StatLine(tr("Saved"), stats.saved, Sky)
                        StatLine(tr("Off target"), stats.wide, Coral)
                    }
                }
                Rule()
                StatLine(tr("Rounds played"), stats.series)
                StatLine(tr("Penalties taken"), stats.penalties)
                StatLine(tr("Best round"), "${stats.best} / $attempts")
                StatLine(tr("Perfect rounds"), stats.perfect)
            }
        }
    }
}

@Composable
private fun Ring(percent: Int, label: String, color: Color) {
    Box(Modifier.size(110.dp), contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize().padding(5.dp)) {
            val stroke = Stroke(width = 8.dp.toPx(), cap = StrokeCap.Round)
            drawCircle(Edge, style = stroke)
            if (percent > 0) drawArc(color, -90f, 3.6f * percent, false, Offset.Zero, size, style = stroke)
        }
        Column(horizontalAlignment = Alignment.CenterHorizontally) {
            Text("$percent%", color = TextMain, fontWeight = FontWeight.Bold, fontSize = 23.sp)
            Subtitle(label, size = 12)
        }
    }
}

@Composable
fun Rule() {
    HorizontalDivider(Modifier.padding(vertical = 14.dp), color = Edge)
}

@Composable
fun StatLine(label: String, number: Any, marker: Color? = null) {
    Row(Modifier.fillMaxWidth().heightIn(min = 32.dp), verticalAlignment = Alignment.CenterVertically) {
        if (marker != null) {
            Spacer(Modifier.size(8.dp).background(marker, CircleShape))
            Spacer(Modifier.width(9.dp))
        }
        Subtitle(label, Modifier.weight(1f), size = 15)
        Text(number.toString(), fontWeight = FontWeight.Bold, color = TextMain, fontSize = 16.sp)
    }
}

@Composable
fun History(season: Season) {
    var filter by remember { mutableIntStateOf(0) }
    val rows = remember(season.records, filter) {
        season.records.filter { filter == 0 || it.mode.ordinal + 1 == filter }
    }
    Column(Modifier.fillMaxSize()) {
        TopBar(tr("History"), season::back)
        ChoiceRow(listOf(tr("All"), tr("Match Sim"), tr("Penalties")), filter, season.arena.accent) { filter = it }
        Spacer(Modifier.height(18.dp))
        if (rows.isEmpty()) {
            Column(Modifier.fillMaxWidth().weight(1f), verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.size(90.dp).background(Panel, CircleShape), contentAlignment = Alignment.Center) {
                    Icon(Icons.Rounded.History, null, Modifier.size(46.dp), tint = season.arena.accent)
                }
                Spacer(Modifier.height(18.dp))
                Section(tr("No results yet"))
                Spacer(Modifier.height(8.dp))
                Subtitle(tr("Finish a game to see your results here."))
                Spacer(Modifier.height(24.dp))
                Action(tr("Play now"), season.arena.accent, Modifier.width(190.dp)) {
                    season.go(when (filter) {
                        1 -> Page.Match
                        2 -> Page.Penalty
                        else -> Page.Home
                    })
                }
            }
        } else {
            val locale = LocalConfiguration.current.locales[0]
            val format = remember(locale) { DateFormat.getDateTimeInstance(DateFormat.MEDIUM, DateFormat.SHORT, locale) }
            key(filter) {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 20.dp)) {
                    itemsIndexed(rows) { _, record ->
                        var expanded by remember(record) { mutableStateOf(false) }
                        Column(Modifier.fillMaxWidth().frame().clickable { expanded = !expanded }.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Image(painterResource(if (record.isMatch) R.drawable.tactics else R.drawable.strike),
                                    tr(record.mode.label), Modifier.size(54.dp).clip(RoundedCornerShape(14.dp)),
                                    contentScale = ContentScale.Crop)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(tr(record.arena.title), color = record.arena.accent,
                                        fontSize = 16.sp, fontWeight = FontWeight.Bold)
                                    Subtitle(tr(record.mode.label), color = TextMain)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Display(record.score, 26)
                                    Subtitle(tr(record.result), size = 13)
                                }
                            }
                            if (expanded) {
                                Rule()
                                if (record.isMatch) {
                                    StatLine(tr("Opponent"), tr(record.arena.opponent))
                                    StatLine(tr("Shots on target"), "${record.onTarget} / ${record.shots}")
                                    StatLine(tr("Possession"), "${record.possession}%")
                                } else {
                                    StatLine(tr("Goals"), record.scored, Lime)
                                    StatLine(tr("Saved"), record.onTarget - record.scored, Sky)
                                    StatLine(tr("Off target"), record.shots - record.onTarget, Coral)
                                }
                            }
                            Row(Modifier.padding(top = 12.dp), verticalAlignment = Alignment.CenterVertically) {
                                Subtitle(format.format(Date(record.date)), Modifier.weight(1f), size = 13)
                                Icon(if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    if (expanded) tr("Collapse") else tr("Details"), Modifier.size(20.dp), tint = Muted)
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun Settings(season: Season, openPolicy: () -> Unit) {
    val arena = season.arena
    var reset by remember { mutableStateOf(false) }
    Column(Modifier.fillMaxSize()) {
        TopBar(tr("Settings"), season::back)
        Column(Modifier.verticalScroll(rememberScrollState()).padding(bottom = 20.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)) {
            Section(tr("Match speed"))
            ChoiceRow(listOf("1×", "2×", "4×"), listOf(1, 2, 4).indexOf(season.speed), arena.accent) {
                season.changeSpeed(1 shl it)
            }
            Row(Modifier.fillMaxWidth().frame().clickable { season.toggleFeedback() }.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text(tr("Haptic feedback"), color = TextMain, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                    Subtitle(tr("Feel each shot and goal."))
                }
                Switch(checked = season.haptics, onCheckedChange = null,
                    colors = SwitchDefaults.colors(checkedTrackColor = arena.accent, checkedThumbColor = Ink))
            }
            Section(tr("How to play"))
            Column(Modifier.fillMaxWidth().frame().padding(18.dp)) {
                Display(tr("Match Sim"), 24, color = Sky)
                Spacer(Modifier.height(6.dp))
                Subtitle(tr("Manage the Strikers for 90 minutes. Attack to create chances at the cost of leaving gaps, or defend to protect your lead. Change tactics at any time."))
                Rule()
                Display(tr("Penalties"), 24, color = Lilac)
                Spacer(Modifier.height(6.dp))
                Subtitle(tr("Tap inside the goal or drag to aim and release to shoot. Watch the keeper and aim for the open side. You get five shots per round."))
            }
            Section(tr("Privacy"))
            Row(Modifier.fillMaxWidth().frame().clickable { openPolicy() }.padding(18.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Rounded.Shield, null, tint = arena.accent)
                Spacer(Modifier.width(12.dp))
                Text(tr("Privacy Policy"), Modifier.weight(1f), color = TextMain, fontWeight = FontWeight.Bold, fontSize = 17.sp)
                Icon(Icons.Rounded.ChevronRight, null, tint = Muted)
            }
            Section(tr("Level data"))
            Column(Modifier.fillMaxWidth().frame().padding(18.dp)) {
                Subtitle(tr("Clear match and penalty results for 987654321. Your other levels will stay unchanged.", tr(arena.title)))
                Spacer(Modifier.height(12.dp))
                TextButton(onClick = { reset = true }) {
                    Icon(Icons.Rounded.DeleteOutline, null, tint = Coral)
                    Spacer(Modifier.width(8.dp))
                    Text(tr("Reset 987654321", tr(arena.title)), color = Coral)
                }
            }
        }
    }
    if (reset) Prompt(tr("Reset 987654321?", tr(arena.title)), tr("All results for this level will be permanently deleted."),
        tr("Reset"), tr("Cancel"), Coral, { reset = false }, { season.clearLevel(); reset = false }, { reset = false })
}
