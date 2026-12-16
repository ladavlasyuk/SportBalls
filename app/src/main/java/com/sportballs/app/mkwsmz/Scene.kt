package com.sportballs.app.mkwsmz

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.unit.dp
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

fun DrawScope.drawScene(field: GoalArea, arena: Arena, keeper: Float, shot: Kick?, flight: Float, aim: Offset?) {
    val progress = (flight / travel).coerceIn(0f, 1f)
    val hit = if (shot?.outcome == Outcome.Goal) (1f - abs(flight - travel - .08f) * 7).coerceIn(0f, 1f) else 0f
    drawGoal(field, hit)
    val recovery = ((flight - .84f) / .52f).coerceIn(0f, 1f)
    val movement = sin(progress * PI * .5).toFloat() * (.5f + .5f * cos(PI * recovery).toFloat())
    val location = if (shot == null) keeper else shot.keeper + (shot.dive - shot.keeper) * movement
    val lean = if (shot == null) 0f else ((shot.dive - shot.keeper) * 2.8f).coerceIn(-1f, 1f) * movement
    val high = if (shot == null) 0f else (.6f - shot.y).coerceIn(-.33f, .52f) * movement
    val center = Offset(field.x(location), field.line + field.height * .02f)
    drawKeeper(center, field.height * .81f, lean, high, movement)
    if (aim != null && shot == null && field.target(aim).y < 1.55f) {
        for (i in 1..13) {
            val t = i / 14f
            val point = lerp(field.spot, aim, t) - Offset(0f, field.height * .23f * sin(t * PI).toFloat())
            drawCircle(Color.White.copy(.65f), 2.dp.toPx(), point)
        }
        drawCircle(arena.accent.copy(.3f), 19.dp.toPx(), aim)
        drawCircle(Color.White, 18.dp.toPx(), aim, style = Stroke(2.dp.toPx()))
        drawCircle(arena.accent, 6.dp.toPx(), aim)
    }
    val start = field.spot
    val target = if (shot == null) start else Offset(field.x(shot.x), field.y(shot.y))
    val curve = sin(progress * PI).toFloat()
    val after = ((flight - travel) / .86f).coerceIn(0f, 1f)
    val across = progress * (1.45f - .45f * progress)
    val position = lerp(start, target, across) - Offset(0f, curve * field.height * .38f)
    val end = when (shot?.outcome) {
        Outcome.Wide -> position + Offset((position.x - start.x) * after, -after * field.height)
        Outcome.Saved -> position + Offset((start.x - position.x) * after * .5f,
            field.height * (-after + 2.15f * after * after))
        Outcome.Goal -> position + Offset(0f, (field.line - position.y) * (after * after * 4f).coerceAtMost(.95f))
        null -> position
    }
    val radius = size.width * (.084f - .063f * across)
    val ground = Offset(end.x, start.y + radius * .9f + (field.line - start.y) * across)
    drawOval(Color.Black.copy(.44f), ground - Offset(radius * 1.05f, radius * .22f),
        Size(radius * 2.1f, radius * .42f))
    if (progress in 0.01f..0.99f) {
        val trail = lerp(start, end, .78f)
        drawLine(Brush.linearGradient(listOf(Color.Transparent, Color.White.copy(.8f)), trail, end),
            trail, end, radius, StrokeCap.Round)
    }
    drawSphere(end, radius, progress * 280f + after * 90f)
}

private fun DrawScope.drawGoal(area: GoalArea, hit: Float) = with(area) {
    val white = Color(0xFFF9FCFF)
    val thick = size.width * .012f
    val slim = thick * .26f
    val greenLine = Color.White.copy(.58f)
    drawLine(greenLine, Offset(0f, line), Offset(size.width, line), thick * .52f)
    drawLine(greenLine, Offset(0f, line + size.height * .115f),
        Offset(size.width, line + size.height * .115f), thick * .73f)
    drawOval(greenLine, spot + Offset(-size.width * .045f, size.width * .067f),
        Size(size.width * .09f, size.width * .032f))
    val origin = Offset(x(-1f), top)
    drawRect(Ink.copy(.42f), origin, Size(half * 2, height))
    val steps = 30
    val rows = 10
    fun node(i: Int, j: Int): Offset {
        val t = i.toFloat() / steps
        val s = j.toFloat() / rows
        val tension = sin(t * PI).toFloat() * sin(s * PI).toFloat()
        return Offset(x((2 * t - 1) * (1f - hit * tension * .15f)), y(s + tension * (.037f - .11f * hit)))
    }
    val cord = Color.White.copy(.44f)
    for (i in 0..steps) {
        for (j in 0..rows) {
            val here = node(i, j)
            if (i < steps) drawLine(cord, here, node(i + 1, j), slim)
            if (j < rows) drawLine(cord, here, node(i, j + 1), slim)
        }
    }
    val rim = Path().apply {
        moveTo(x(-1f), line)
        lineTo(x(-1f), top)
        lineTo(x(1f), top)
        lineTo(x(1f), line)
    }
    drawPath(rim, Ink.copy(.37f), style = Stroke(thick * 1.65f))
    drawPath(rim, white, style = Stroke(thick))
    drawLine(Color(0xFFA8B9C9), Offset(x(-1f), top + thick * .42f),
        Offset(x(1f), top + thick * .42f), slim)
}

private fun DrawScope.drawKeeper(base: Offset, h: Float, lean: Float, high: Float, movement: Float) {
    val kit = Color(0xFFFFAA23)
    val shade = Color(0xFFDE5419)
    val dark = Color(0xFF172134)
    val skin = Color(0xFFB36B43)
    val lift = high.coerceAtLeast(0f) * .46f
    val hip = base + Offset(-lean * h * .12f, -h * (.44f + lift))
    drawOval(Ink.copy(.45f), base - Offset(h * .28f, h * .034f), Size(h * .56f, h * .068f))
    rotate(lean * 52f, hip) {
        fun pt(x: Float, y: Float) = hip + Offset(h * x, h * y)
        fun limb(a: Offset, b: Offset, width: Float, color: Color) =
            drawLine(color, a, b, h * width, StrokeCap.Round)
        for (s in listOf(-1f, 1f)) {
            val upper = pt(.061f * s, .01f)
            val knee = pt(s * .157f, .165f)
            val foot = pt(s * .237f - lean * .07f, .40f - abs(lean) * .09f)
            limb(upper, knee, .10f, dark)
            limb(knee, foot, .071f, shade)
            limb(lerp(knee, foot, .2f), foot, .067f, kit)
            limb(foot, foot + Offset(s * .06f * h, h * .018f), .060f, dark)
            limb(foot + Offset(-s * .012f * h, h * .025f),
                foot + Offset(s * .074f * h, h * .04f), .013f, Color.White)
        }
        limb(pt(0f, -.34f), pt(0f, -.42f), .08f, skin)
        for (s in listOf(-1f, 1f)) {
            val shoulder = pt(.11f * s, -.315f)
            val elbow = pt(.22f * s, -.18f - movement * .18f - high * .12f)
            val glove = pt((.34f - movement * .08f) * s,
                -.11f - movement * .29f - high * .43f)
            limb(shoulder, elbow, .089f, kit)
            limb(elbow, glove, .067f, shade)
            limb(lerp(elbow, glove, .7f), glove, .075f, dark)
            limb(glove, glove + Offset(s * h * .033f, -movement * h * .051f), .087f, Color.White)
            drawCircle(Color(0xFFDCE6F2), h * .024f, glove + Offset(-s * h * .025f, -h * .025f))
        }
        val jersey = Path().apply {
            moveTo(pt(-.136f, -.33f).x, pt(0f, -.33f).y)
            lineTo(pt(0f, 0f).x, pt(0f, -.375f).y)
            lineTo(pt(.136f, 0f).x, pt(0f, -.33f).y)
            lineTo(pt(.095f, 0f).x, hip.y)
            lineTo(pt(-.095f, 0f).x, hip.y)
            close()
        }
        drawPath(jersey, Brush.linearGradient(listOf(kit, shade), pt(0f, -.26f), hip))
        limb(pt(-.118f, -.32f), pt(-.052f, -.34f), .028f, dark)
        limb(pt(.118f, -.32f), pt(.052f, -.34f), .028f, dark)
        limb(pt(.0f, -.24f), pt(.0f, -.14f), .028f, dark)
        drawCircle(dark, h * .082f, pt(0f, -.495f))
        drawOval(skin, pt(-.068f, -.518f), Size(.136f * h, .133f * h))
        limb(pt(-.053f, -.52f), pt(.04f, -.53f), .05f, dark)
        for (s in listOf(-1f, 1f)) drawCircle(dark, h * .009f, pt(s * .03f, -.46f))
    }
}

private fun DrawScope.drawSphere(center: Offset, radius: Float, turn: Float) {
    val dark = Color(0xFF151B28)
    drawCircle(Brush.radialGradient(listOf(Color.White, Color(0xFFEDF4FF), Color(0xFF7F8F9F)),
        center - Offset(radius * .3f, radius * .44f), radius * 1.48f), radius, center)
    rotate(turn - 16f, center) {
        fun point(i: Float, r: Float): Offset {
            val angle = (i / 5 * 2 - .5) * PI
            return center + Offset(cos(angle).toFloat(), sin(angle).toFloat()) * (radius * r)
        }
        fun panel(points: List<Offset>) {
            val path = Path().apply {
                moveTo(points.first().x, points.first().y)
                points.drop(1).forEach { lineTo(it.x, it.y) }
                close()
            }
            drawPath(path, dark)
        }
        panel(List(5) { point(it.toFloat(), .39f) })
        repeat(5) {
            val i = it.toFloat()
            drawLine(dark, point(i, .34f), point(i, .76f), radius * .037f)
            panel(listOf(point(i, .70f), point(i - .29f, .84f), point(i - .22f, .96f),
                point(i, 1f), point(i + .22f, .96f), point(i + .29f, .84f)))
        }
    }
}
