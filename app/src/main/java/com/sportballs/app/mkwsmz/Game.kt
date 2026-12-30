package com.sportballs.app.mkwsmz

import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.random.Random

enum class Arena(
    val title: String,
    val difficulty: String,
    val opponent: String,
    val tint: Long,
    val hue: Float
) {
    Emerald("Emerald Park", "Rookie", "Rovers", 0xFFB7FC41, 0f),
    Azure("Azure Bay", "Skilled", "Sharks", 0xFF58CEFF, 116f),
    Sunset("Sunset Ridge", "Pro", "Blaze", 0xFFFF9853, -64f),
    Violet("Violet Peak", "Elite", "Royals", 0xFFC19AFF, 179f);

    val tag get() = "LEVEL 0${ordinal + 1}"
}

enum class Tactic(val label: String, val risk: Int) {
    Defend("Defend", -1), Balanced("Balanced", 0), Attack("Attack", 1)
}

data class Team(val goals: Int = 0, val shots: Int = 0, val onTarget: Int = 0) {
    fun shoot(hit: Boolean, scored: Boolean) = Team(
        goals + if (scored) 1 else 0,
        shots + 1,
        onTarget + if (hit) 1 else 0
    )
}

data class Match(
    val minute: Int = 0,
    val home: Team = Team(),
    val away: Team = Team(),
    val control: Int = 0,
    val event: String = "Choose a tactic to get started",
    val eventMinute: Int = 0,
    val x: Float = .5f,
    val y: Float = .5f
) {
    val finished get() = minute == 90
    val possession get() = if (minute == 0) 50 else percent(control, minute)
    val result get() = verdict(home.goals, away.goals)

    fun advance(arena: Arena, tactic: Tactic, random: Random = Random.Default): Match {
        if (finished) return this
        val level = arena.ordinal
        val ours = random.nextDouble() < .58 - .045 * level + .025 * tactic.risk
        val player = if (ours) "Strikers" else arena.opponent
        val risk = tactic.risk
        val next = copy(
            minute = minute + 1,
            control = control + if (ours) 1 else 0,
            x = (if (ours) .50f else .14f) + random.nextFloat() * .36f,
            y = .17f + random.nextFloat() * .66f
        )
        val attempt = if (ours) .24 + risk * .065 else .20 + level * .017 + risk * .06
        if (random.nextDouble() >= attempt) {
            if (minute == 44) return next.copy(event = "Half-time", eventMinute = 45)
            if (minute - eventMinute < 4 && minute != 0) return next
            val action = listOf("push forward", "win a corner", "break down the wing", "press high").random(random)
            return next.copy(event = "$player $action", eventMinute = minute + 1)
        }
        val onTarget = random.nextDouble() < if (ours) .53 - level * .025 else .40 + level * .045
        val scored = onTarget && random.nextDouble() < if (ours) .38 - level * .025 else .26 + level * .043 + risk * .035
        val action = when {
            scored -> "Goal for $player!"
            onTarget -> "$player shot saved"
            else -> "$player shoot wide"
        }
        return next.copy(
            home = if (ours) home.shoot(onTarget, scored) else home,
            away = if (!ours) away.shoot(onTarget, scored) else away,
            event = action, eventMinute = minute + 1,
            x = if (ours) .98f else .02f,
            y = if (onTarget) .46f + random.nextFloat() * .08f else if (random.nextBoolean()) .27f else .73f
        )
    }
}

fun verdict(ours: Int, theirs: Int) = when {
    ours > theirs -> "Victory"
    ours < theirs -> "Defeat"
    else -> "Draw"
}

fun percent(value: Int, total: Int) = if (total == 0) 0 else (value * 100.0 / total).roundToInt()

const val attempts = 5

enum class Outcome(val message: String) {
    Goal("Goal!"), Saved("Saved"), Wide("Off target")
}

data class Kick(val x: Float, val y: Float, val keeper: Float, val dive: Float, val outcome: Outcome)

fun takeKick(arena: Arena, x: Float, y: Float, keeper: Float): Kick {
    val level = arena.ordinal
    val reach = .26f + level * .12f
    val dive = (keeper + (x - keeper).coerceIn(-reach, reach)).coerceIn(-.93f, .93f)
    val outcome = when {
        abs(x) > 1f || y !in 0f..1f -> Outcome.Wide
        abs(x - dive) <= .16f - abs(y - .55f) * .10f -> Outcome.Saved
        else -> Outcome.Goal
    }
    return Kick(x, y, keeper, dive, outcome)
}

enum class Mode(val label: String) {
    MatchSim("Match Sim"), Penalties("Penalties")
}

data class Record(
    val arena: Arena,
    val mode: Mode,
    val scored: Int,
    val conceded: Int,
    val shots: Int,
    val onTarget: Int,
    val possession: Int,
    val date: Long = System.currentTimeMillis()
) {
    val isMatch get() = mode == Mode.MatchSim
    val score get() = if (isMatch) "$scored – $conceded" else "$scored / $attempts"
    val result get() = if (isMatch) verdict(scored, conceded) else "${percent(scored, shots)}% scored"

    companion object {
        fun fromMatch(arena: Arena, match: Match): Record {
            require(match.finished)
            return Record(arena, Mode.MatchSim, match.home.goals, match.away.goals,
                match.home.shots, match.home.onTarget, match.possession)
        }

        fun fromKicks(arena: Arena, kicks: List<Outcome>): Record {
            require(kicks.size == attempts)
            return Record(arena, Mode.Penalties, kicks.count { it == Outcome.Goal },
                0, attempts, kicks.count { it != Outcome.Wide }, 0)
        }
    }
}

class Statistics(arena: Arena, records: List<Record>) {
    val entries = records.filter { it.arena == arena }
    private val matches = entries.filter { it.isMatch }
    private val rounds = entries.filterNot { it.isMatch }
    val played = matches.size
    val wins = matches.count { it.scored > it.conceded }
    val draws = matches.count { it.scored == it.conceded }
    val losses = played - wins - draws
    val winRate = percent(wins, played)
    val goals = matches.sumOf { it.scored }
    val conceded = matches.sumOf { it.conceded }
    val cleanSheets = matches.count { it.conceded == 0 }
    val shots = matches.sumOf { it.shots }
    val accurate = matches.sumOf { it.onTarget }
    val possession = if (played == 0) 0 else matches.map { it.possession }.average().roundToInt()
    val series = rounds.size
    val penalties = rounds.sumOf { it.shots }
    val converted = rounds.sumOf { it.scored }
    val saved = rounds.sumOf { it.onTarget } - converted
    val wide = penalties - converted - saved
    val conversion = percent(converted, penalties)
    val perfect = rounds.count { it.scored == attempts }
    val best = rounds.maxOfOrNull { it.scored } ?: 0
}
