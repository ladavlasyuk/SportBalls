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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import android.os.Bundle
import android.content.Intent
import androidx.activity.ComponentActivity
import androidx.activity.SystemBarStyle
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.material.icons.outlined.*
import androidx.compose.ui.graphics.vector.ImageVector

class MainActivity : ComponentActivity() {
    private val season by viewModels<Season>()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge(SystemBarStyle.dark(0), SystemBarStyle.dark(0))
        setContent {
                MaterialTheme(colorScheme = darkColorScheme(primary = Lime, background = Ink,
                    onBackground = TextMain, surface = Panel, onSurface = TextMain)) {
                    SportBalls(season) { startActivity(Intent(this, PrivacyActivity::class.java)) }
                }
        }
    }
}

private data class Tab(val page: Page, val icon: ImageVector, val selected: ImageVector)

private val tabs = listOf(
    Tab(Page.Home, Icons.Outlined.Home, Icons.Rounded.Home),
    Tab(Page.Levels, Icons.Outlined.Layers, Icons.Rounded.Layers),
    Tab(Page.Stats, Icons.Outlined.BarChart, Icons.Rounded.BarChart),
    Tab(Page.History, Icons.Outlined.History, Icons.Rounded.History)
)

@Composable
private fun SportBalls(season: Season, openPolicy: () -> Unit) {
    val page = season.page
    val stats = remember(season.arena, season.records) { Statistics(season.arena, season.records) }
    BackHandler { season.back() }
    Box(Modifier.fillMaxSize().background(Ink).windowInsetsPadding(WindowInsets.safeDrawing),
        contentAlignment = Alignment.TopCenter) {
        Column(Modifier.widthIn(max = 550.dp).fillMaxSize()) {
            Box(Modifier.fillMaxWidth().weight(1f).padding(horizontal = 20.dp)) {
                when (page) {
                    Page.Home -> Home(season, stats)
                    Page.Levels -> Levels(season)
                    Page.Stats -> StatsPage(season, stats)
                    Page.History -> History(season)
                    Page.Settings -> Settings(season, openPolicy)
                    Page.Match -> MatchScreen(season)
                    Page.Penalty -> PenaltyScreen(season)
                }
            }
            if (tabs.any { it.page == page }) TabBar(page, season.arena.accent, season::go, openPolicy)
        }
    }
}

@Composable
private fun TabBar(current: Page, accent: Color, go: (Page) -> Unit, openPolicy: () -> Unit) {
    HorizontalDivider(color = Edge)
    Row(Modifier.fillMaxWidth().background(Color(0xFF10131B)).padding(horizontal = 8.dp)) {
        tabs.forEach { tab ->
            val selected = tab.page == current
            val color = if (selected) accent else Muted
            Column(Modifier.weight(1f).clickable { go(tab.page) }.padding(bottom = 12.dp),
                horizontalAlignment = Alignment.CenterHorizontally) {
                Box(Modifier.width(38.dp).height(3.dp)
                    .background(if (selected) accent else Color.Transparent, Pill))
                Spacer(Modifier.height(10.dp))
                Icon(if (selected) tab.selected else tab.icon, null, Modifier.size(26.dp), color)
                Spacer(Modifier.height(4.dp))
                Text(tr(tab.page.name), color = color, fontSize = 12.sp, fontWeight = FontWeight.SemiBold,
                    maxLines = 1, overflow = TextOverflow.Ellipsis)
            }
        }
        Column(Modifier.weight(1f).clickable { openPolicy() }.padding(bottom = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally) {
            Spacer(Modifier.height(13.dp))
            Icon(Icons.Outlined.Shield, tr("Privacy Policy"), Modifier.size(26.dp), Muted)
            Spacer(Modifier.height(4.dp))
            Text(tr("Privacy"), color = Muted, fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}
