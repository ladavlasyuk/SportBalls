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
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.unit.Dp
import kotlinx.coroutines.launch

@Composable
fun Home(season: Season, stats: Statistics) {
    val arena = season.arena
    val pager = rememberPagerState(initialPage = arena.ordinal, pageCount = { Arena.entries.size })
    val scope = rememberCoroutineScope()
    LaunchedEffect(pager) {
        snapshotFlow { pager.currentPage }.collect { season.select(Arena.entries[it]) }
    }
    BoxWithConstraints(Modifier.fillMaxSize()) {
        val compact = maxHeight < 700.dp
        val short = maxHeight < 545.dp
        val titleSize = if (maxWidth < 320.dp) 28.sp else 34.sp
        val bannerHeight = if (short) 146.dp else (maxWidth * .575f).coerceIn(188.dp, 246.dp)
        val modeHeight = if (short) 132.dp else ((maxHeight - bannerHeight) * .34f)
            .coerceIn(145.dp, (maxWidth * .63f).coerceAtLeast(145.dp))
        Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()).padding(bottom = 20.dp)) {
            Row(Modifier.fillMaxWidth().height(if (short) 56.dp else if (compact) 66.dp else 80.dp),
                verticalAlignment = Alignment.CenterVertically) {
                Image(painterResource(R.drawable.mark), null, Modifier.size(46.dp))
                Spacer(Modifier.width(5.dp))
                val title = stringResource(R.string.app_name)
                Text(buildAnnotatedString {
                    append(title)
                    addStyle(SpanStyle(color = Lime), title.lastIndexOf(' ') + 1, title.length)
                }, Modifier.weight(1f), color = TextMain, fontFamily = Brand,
                    fontSize = titleSize, letterSpacing = (-1).sp)
                RoundIcon(Icons.Outlined.Settings, tr("Settings")) { season.go(Page.Settings) }
            }
            HorizontalPager(pager, pageSpacing = 14.dp) { index ->
                Banner(Arena.entries[index], bannerHeight) { season.go(Page.Levels) }
            }
            Row(Modifier.fillMaxWidth().height(if (compact) 28.dp else 38.dp),
                horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Arena.entries.forEachIndexed { index, entry ->
                    Box(Modifier.fillMaxHeight().clickable(onClickLabel = tr(entry.title)) {
                        scope.launch { pager.animateScrollToPage(index) }
                    }.padding(horizontal = 4.dp), contentAlignment = Alignment.Center) {
                        val active = index == pager.currentPage
                        Spacer(Modifier.size(if (active) 24.dp else 7.dp, 7.dp)
                            .background(if (active) entry.accent else Color(0xFF414855), Pill))
                    }
                }
            }
            Section(tr("Game modes"))
            Spacer(Modifier.height(14.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                ModeCard(Mode.MatchSim, R.drawable.tactics, tr("Run a match"), Color(0xFF569DFF),
                    Modifier.weight(1f).height(modeHeight)) { season.go(Page.Match) }
                ModeCard(Mode.Penalties, R.drawable.strike, tr("Take 5 shots"), Color(0xFFB084FF),
                    Modifier.weight(1f).height(modeHeight)) { season.go(Page.Penalty) }
            }
            Spacer(Modifier.height(if (compact) 16.dp else 24.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Section(tr("Level stats"), Modifier.weight(1f))
                Row(Modifier.clickable { season.go(Page.Stats) }.padding(vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically) {
                    Text(tr("View all"), color = arena.accent, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
                    Icon(Icons.Rounded.ChevronRight, null, Modifier.size(19.dp), tint = arena.accent)
                }
            }
            Spacer(Modifier.height(12.dp))
            Summary(stats, arena.accent, compact) { season.go(Page.Stats) }
        }
    }
}

@Composable
private fun Banner(arena: Arena, height: Dp, action: () -> Unit) {
    Box(Modifier.fillMaxWidth().height(height).frame(border = arena.accent.copy(.3f))
        .clickable(onClickLabel = tr("Choose level"), role = Role.Button, onClick = action)) {
        ArenaImage(arena, Modifier.matchParentSize())
        Spacer(Modifier.matchParentSize().background(Brush.horizontalGradient(
            0f to Color.Black.copy(.35f), .37f to Color.Black.copy(.26f), .62f to Color.Transparent)))
        Column(Modifier.fillMaxHeight().padding(horizontal = 21.dp, vertical = if (height < 180.dp) 12.dp else 20.dp),
            verticalArrangement = Arrangement.SpaceBetween) {
            LevelTag(arena)
            Display(tr(arena.title).replace(' ', '\n'), if (height < 180.dp) 34 else if (height < 205.dp) 40 else 46)
            Difficulty(arena)
        }
        Box(Modifier.align(Alignment.BottomEnd).padding(14.dp).size(34.dp)
            .frame(Color.Black.copy(.55f), Color.White.copy(.28f), CircleShape),
            contentAlignment = Alignment.Center) {
            Icon(Icons.Rounded.SwapHoriz, null, Modifier.size(21.dp), tint = Color.White)
        }
    }
}

@Composable
private fun ModeCard(mode: Mode, resource: Int, caption: String, tint: Color,
                     modifier: Modifier, action: () -> Unit) {
    BoxWithConstraints(modifier.frame(border = tint.copy(.5f))
        .clickable(role = Role.Button, onClick = action)) {
        val small = maxWidth < 162.dp
        Image(painterResource(resource), null, Modifier.fillMaxSize(),
            contentScale = ContentScale.Crop, alignment = Alignment.TopCenter)
        Box(Modifier.matchParentSize().background(Brush.verticalGradient(
            0f to Color.Transparent, .41f to Color.Transparent, .75f to Color(0xEB0B0E1A),
            1f to Color(0xFF0F121E))))
        Row(Modifier.align(Alignment.BottomStart).fillMaxWidth().padding(if (small) 11.dp else 15.dp),
            verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Display(tr(mode.label), if (small) 20 else 24)
                Spacer(Modifier.height(4.dp))
                Subtitle(caption, color = Color(0xFFD0D5E4), size = 13)
            }
            Box(Modifier.size(if (small) 25.dp else 30.dp).background(tint, CircleShape),
                contentAlignment = Alignment.Center) {
                Icon(Icons.AutoMirrored.Rounded.ArrowForward, null, Modifier.size(19.dp), tint = Ink)
            }
        }
    }
}

@Composable
private fun Summary(stats: Statistics, accent: Color, compact: Boolean, action: () -> Unit) {
    Row(Modifier.fillMaxWidth().frame().clickable(onClick = action)
        .padding(vertical = if (compact) 14.dp else 20.dp, horizontal = 5.dp),
        verticalAlignment = Alignment.CenterVertically) {
        Metric(Icons.Outlined.Stadium, Sky, stats.played.toString(), tr("Matches"))
        Metric(Icons.Outlined.EmojiEvents, Color(0xFFFFCB60), stats.wins.toString(), tr("Wins"))
        Metric(Icons.Outlined.SportsSoccer, accent, stats.goals.toString(), tr("Goals"))
        Metric(Icons.Outlined.GpsFixed, Lilac, "${stats.conversion}%", tr("Penalties"))
    }
}

@Composable
private fun RowScope.Metric(icon: ImageVector, color: Color, number: String, label: String) {
    if (label != tr("Matches")) VerticalDivider(Modifier.height(48.dp), color = Edge)
    Column(Modifier.weight(1f), horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(icon, null, Modifier.size(24.dp), tint = color)
        Spacer(Modifier.height(5.dp))
        Text(number, fontSize = 24.sp, color = TextMain, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(2.dp))
        Subtitle(label, size = 12)
    }
}
