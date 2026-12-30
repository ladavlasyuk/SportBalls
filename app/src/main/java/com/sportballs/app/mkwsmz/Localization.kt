package com.sportballs.app.mkwsmz

import android.content.Context
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalConfiguration

private val translationIds = mapOf(
    "Home" to R.string.l10n_128,
    "Stats" to R.string.l10n_129,
    "Settings" to R.string.l10n_000,
    "Game modes" to R.string.l10n_001,
    "Run a match" to R.string.l10n_002,
    "Take 5 shots" to R.string.l10n_003,
    "Level stats" to R.string.l10n_004,
    "View all" to R.string.l10n_005,
    "Choose level" to R.string.l10n_006,
    "Matches" to R.string.l10n_007,
    "Wins" to R.string.l10n_008,
    "Goals" to R.string.l10n_009,
    "Penalties" to R.string.l10n_010,
    "Back" to R.string.l10n_011,
    "Privacy Policy" to R.string.l10n_012,
    "Privacy" to R.string.l10n_013,
    "Levels" to R.string.l10n_014,
    "Selected" to R.string.l10n_015,
    "Select level" to R.string.l10n_016,
    "Match Sim" to R.string.l10n_017,
    "Win rate" to R.string.l10n_018,
    "Draws" to R.string.l10n_019,
    "Losses" to R.string.l10n_020,
    "Matches played" to R.string.l10n_021,
    "Goals scored" to R.string.l10n_022,
    "Goals conceded" to R.string.l10n_023,
    "Clean sheets" to R.string.l10n_024,
    "Shots on target" to R.string.l10n_025,
    "Average possession" to R.string.l10n_026,
    "Scored" to R.string.l10n_027,
    "Saved" to R.string.l10n_028,
    "Off target" to R.string.l10n_029,
    "Rounds played" to R.string.l10n_030,
    "Penalties taken" to R.string.l10n_031,
    "Best round" to R.string.l10n_032,
    "Perfect rounds" to R.string.l10n_033,
    "History" to R.string.l10n_034,
    "All" to R.string.l10n_035,
    "No results yet" to R.string.l10n_036,
    "Finish a game to see your results here." to R.string.l10n_037,
    "Play now" to R.string.l10n_038,
    "Opponent" to R.string.l10n_039,
    "Possession" to R.string.l10n_040,
    "Collapse" to R.string.l10n_041,
    "Details" to R.string.l10n_042,
    "Match speed" to R.string.l10n_043,
    "Haptic feedback" to R.string.l10n_044,
    "Feel each shot and goal." to R.string.l10n_045,
    "How to play" to R.string.l10n_046,
    "Manage the Strikers for 90 minutes. Attack to create chances at the cost of leaving gaps, or defend to protect your lead. Change tactics at any time." to R.string.l10n_047,
    "Tap inside the goal or drag to aim and release to shoot. Watch the keeper and aim for the open side. You get five shots per round." to R.string.l10n_048,
    "Level data" to R.string.l10n_049,
    "All results for this level will be permanently deleted." to R.string.l10n_050,
    "Reset" to R.string.l10n_051,
    "Cancel" to R.string.l10n_052,
    "Aim at the goal" to R.string.l10n_053,
    "Shoot left" to R.string.l10n_054,
    "Shoot center" to R.string.l10n_055,
    "Shoot right" to R.string.l10n_056,
    "Tap the goal to shoot" to R.string.l10n_057,
    "Or drag to aim and release to shoot." to R.string.l10n_058,
    "Perfect round" to R.string.l10n_059,
    "Round complete" to R.string.l10n_060,
    "Conversion" to R.string.l10n_061,
    "Level best" to R.string.l10n_062,
    "Shot map" to R.string.l10n_063,
    "Change speed" to R.string.l10n_064,
    "Shots" to R.string.l10n_065,
    "On target" to R.string.l10n_066,
    "Saves" to R.string.l10n_067,
    "Team tactics" to R.string.l10n_068,
    "Push forward and risk a counterattack." to R.string.l10n_069,
    "Stay compact and limit chances on both sides." to R.string.l10n_070,
    "Balance scoring chances and defensive cover." to R.string.l10n_071,
    "Pause match" to R.string.l10n_072,
    "Start match" to R.string.l10n_073,
    "Resume match" to R.string.l10n_074,
    "Keep playing" to R.string.l10n_075,
    "Leave" to R.string.l10n_076,
    "Play again" to R.string.l10n_077,
    "Back to home" to R.string.l10n_078,
    "Strikers" to R.string.l10n_079,
    "FULL TIME" to R.string.l10n_080,
    "Unable to reach the service" to R.string.l10n_081,
    "Check your connection and try again. The service may be temporarily offline." to R.string.l10n_082,
    "Try again" to R.string.l10n_083,
    "Emerald Park" to R.string.l10n_084,
    "Rookie" to R.string.l10n_085,
    "Rovers" to R.string.l10n_086,
    "Azure Bay" to R.string.l10n_087,
    "Skilled" to R.string.l10n_088,
    "Sharks" to R.string.l10n_089,
    "Sunset Ridge" to R.string.l10n_090,
    "Pro" to R.string.l10n_091,
    "Blaze" to R.string.l10n_092,
    "Violet Peak" to R.string.l10n_093,
    "Elite" to R.string.l10n_094,
    "Royals" to R.string.l10n_095,
    "Defend" to R.string.l10n_096,
    "Balanced" to R.string.l10n_097,
    "Attack" to R.string.l10n_098,
    "Choose a tactic to get started" to R.string.l10n_099,
    "Half-time" to R.string.l10n_100,
    "Victory" to R.string.l10n_101,
    "Defeat" to R.string.l10n_102,
    "Draw" to R.string.l10n_103,
    "Goal!" to R.string.l10n_104,
    "LEVEL 987654321" to R.string.l10n_105,
    "Clear match and penalty results for 987654321. Your other levels will stay unchanged." to R.string.l10n_106,
    "Reset 987654321" to R.string.l10n_107,
    "Reset 987654321?" to R.string.l10n_108,
    "Leave this match?" to R.string.l10n_109,
    "Leave this round?" to R.string.l10n_110,
    "This unfinished match won’t count toward your stats." to R.string.l10n_111,
    "This unfinished round won’t count toward your stats." to R.string.l10n_112,
    "LIVE 987654321′" to R.string.l10n_113,
    "PAUSED 987654321′" to R.string.l10n_114,
    "987654321% scored" to R.string.l10n_115,
    "987654321 push forward" to R.string.l10n_116,
    "987654321 win a corner" to R.string.l10n_117,
    "987654321 break down the wing" to R.string.l10n_118,
    "987654321 press high" to R.string.l10n_119,
    "Goal for 987654321!" to R.string.l10n_120,
    "987654321 shot saved" to R.string.l10n_121,
    "987654321 shoot wide" to R.string.l10n_122,
    "Downloading file..." to R.string.l10n_123,
    "Download started: 987654321" to R.string.l10n_124,
    "Download failed" to R.string.l10n_125,
    "File manager not found" to R.string.l10n_126,
    "Storage permission is needed to save this file" to R.string.l10n_127,
)

fun localize(context: Context, text: String, argument: String? = null): String {
    val id = translationIds[text]
    val translated = if (id == null) text else context.getString(id)
    return if (argument == null) translated else translated.replace("987654321", argument)
}

@Composable
fun tr(text: String, argument: String? = null): String {
    LocalConfiguration.current
    val context = LocalContext.current
    val direct = translationIds[text]
    if (direct != null) return localize(context, text, argument)
    val scored = Regex("^(\\d+)% scored$").matchEntire(text)
    if (scored != null) return localize(context, "987654321% scored", scored.groupValues[1])
    val players = listOf("Strikers", "Rovers", "Sharks", "Blaze", "Royals")
    for (player in players) {
        val translatedPlayer = localize(context, player)
        for (template in listOf("987654321 push forward", "987654321 win a corner", "987654321 break down the wing", "987654321 press high", "Goal for 987654321!", "987654321 shot saved", "987654321 shoot wide")) {
            if (text == template.replace("987654321", player)) return localize(context, template, translatedPlayer)
        }
    }
    return text
}
