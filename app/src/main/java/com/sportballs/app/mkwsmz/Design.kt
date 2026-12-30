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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import kotlin.math.cos
import kotlin.math.sin

val Ink = Color(0xFF0B0E14)
val Panel = Color(0xFF171B24)
val Edge = Color(0xFF292F3C)
val TextMain = Color(0xFFF6F8FD)
val Muted = Color(0xFFA3ABBC)
val Lime = Color(0xFFB7FC41)
val Coral = Color(0xFFFF797E)
val Sky = Color(0xFF71B6FF)
val Lilac = Color(0xFFCA9BFF)
val Arena.accent get() = Color(tint)
val Headline = FontFamily(Font(R.font.display))
val Brand = FontFamily(Font(R.font.brand))
val Shape = RoundedCornerShape(22.dp)
val Pill = RoundedCornerShape(50)

fun Modifier.frame(color: Color = Panel, border: Color = Edge, shape: Shape = Shape) =
    clip(shape).background(color).border(1.dp, border, shape)

@Composable
fun Display(text: String, size: Int, modifier: Modifier = Modifier, color: Color = TextMain) {
    Text(text.uppercase(), modifier, color = color, fontSize = size.sp,
        fontFamily = Headline, lineHeight = (size * .93).sp)
}

@Composable
fun Subtitle(text: String, modifier: Modifier = Modifier, color: Color = Muted, size: Int = 14) {
    Text(text, modifier, color, fontSize = size.sp, fontWeight = FontWeight.Medium,
        lineHeight = (size + 5).sp)
}

@Composable
fun Section(text: String, modifier: Modifier = Modifier) {
    Text(text, modifier, fontSize = 21.sp, letterSpacing = (-.55).sp,
        color = TextMain, fontWeight = FontWeight.Bold)
}

@Composable
fun RoundIcon(image: ImageVector, label: String, action: () -> Unit) {
    IconButton(onClick = action, modifier = Modifier.size(46.dp)) {
        Box(Modifier.size(42.dp).frame(shape = CircleShape), contentAlignment = Alignment.Center) {
            Icon(image, label, tint = TextMain, modifier = Modifier.size(22.dp))
        }
    }
}

@Composable
fun TopBar(title: String, back: () -> Unit, end: @Composable () -> Unit = {}) {
    Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = Alignment.CenterVertically) {
        RoundIcon(Icons.AutoMirrored.Rounded.ArrowBack, tr("Back"), back)
        Spacer(Modifier.width(14.dp))
        Display(title, 31, Modifier.weight(1f))
        end()
    }
}

@Composable
fun Action(label: String, accent: Color, modifier: Modifier = Modifier,
           icon: ImageVector? = null, action: () -> Unit) {
    Row(modifier.clip(RoundedCornerShape(16.dp)).background(accent)
        .clickable(role = Role.Button, onClick = action)
        .heightIn(min = 54.dp).padding(horizontal = 12.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
        if (icon != null) {
            Icon(icon, null, Modifier.size(22.dp), tint = Ink)
            Spacer(Modifier.width(8.dp))
        }
        Text(label, color = Ink, fontSize = 17.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
    }
}

@Composable
fun ChoiceRow(labels: List<String>, index: Int, accent: Color, select: (Int) -> Unit) {
    Row(Modifier.fillMaxWidth().frame(shape = RoundedCornerShape(16.dp)).padding(5.dp)) {
        labels.forEachIndexed { i, label ->
            val selected = i == index
            Box(Modifier.weight(1f).clip(RoundedCornerShape(12.dp))
                .background(if (selected) accent else Color.Transparent)
                .clickable(role = Role.Button) { select(i) }
                .heightIn(min = 40.dp).padding(vertical = 7.dp), contentAlignment = Alignment.Center) {
                Text(label, color = if (selected) Ink else Muted, fontSize = 14.sp,
                    fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
fun Difficulty(arena: Arena) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Row(horizontalArrangement = Arrangement.spacedBy(2.dp), verticalAlignment = Alignment.Bottom) {
            repeat(4) { i ->
                Spacer(Modifier.width(4.dp).height((6 + i * 3).dp)
                    .background(if (i <= arena.ordinal) arena.accent else Color.White.copy(.35f),
                        RoundedCornerShape(1.dp)))
            }
        }
        Spacer(Modifier.width(8.dp))
        Text(tr(arena.difficulty), color = TextMain, fontWeight = FontWeight.SemiBold, fontSize = 14.sp)
    }
}

@Composable
fun LevelTag(arena: Arena) {
    Text(tr("LEVEL 987654321", (arena.ordinal + 1).toString().padStart(2, '0')), Modifier.background(arena.accent, RoundedCornerShape(6.dp))
        .padding(horizontal = 9.dp, vertical = 4.dp),
        fontWeight = FontWeight.Black, fontSize = 11.sp,
        color = Ink, lineHeight = 14.sp, letterSpacing = .7.sp)
}

@Composable
fun ArenaImage(arena: Arena, modifier: Modifier, resource: Int = R.drawable.park,
               scale: ContentScale = ContentScale.Crop) {
    val filter = remember(arena) { if (arena.hue == 0f) null else hueFilter(arena.hue) }
    Image(painterResource(resource), null, modifier, contentScale = scale, colorFilter = filter)
}

private fun hueFilter(degrees: Float): ColorFilter {
    val a = degrees * Math.PI / 180
    val c = cos(a).toFloat()
    val s = sin(a).toFloat()
    val r = .213f
    val g = .715f
    val b = .072f
    return ColorFilter.colorMatrix(ColorMatrix(floatArrayOf(
        r+c*(1-r)-s*r, g-c*g-s*g, b-c*b+s*(1-b), 0f, 0f,
        r-c*r+s*.143f, g+c*(1-g)+s*.140f, b-c*b-s*.283f, 0f, 0f,
        r-c*r-s*(1-r), g-c*g+s*g, b+c*(1-b)+s*b, 0f, 0f,
        0f, 0f, 0f, 1f, 0f
    )))
}

@Composable
fun Prompt(title: String, details: String, primary: String, secondary: String,
           accent: Color, dismiss: () -> Unit, confirm: () -> Unit, alternate: () -> Unit) {
    AlertDialog(
        onDismissRequest = dismiss,
        containerColor = Panel,
        titleContentColor = TextMain,
        textContentColor = Muted,
        title = { Section(title) },
        text = { Text(details, fontSize = 16.sp, lineHeight = 23.sp) },
        confirmButton = { TextButton(onClick = confirm) { Text(primary, color = accent, fontWeight = FontWeight.Bold) } },
        dismissButton = { TextButton(onClick = alternate) { Text(secondary, color = Muted) } }
    )
}
