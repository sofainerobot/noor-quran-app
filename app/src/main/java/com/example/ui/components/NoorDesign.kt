package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.theme.CairoFontFamily
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Noor Quran ultimate identity: deep emerald, champagne, arch geometry. */
object NoorPalette {
    val DeepEmerald = Color(0xFF04150F)
    val Emerald = Color(0xFF0A3D27)
    val EmeraldBright = Color(0xFF0E4D30)
    val Champagne = Color(0xFFE8C476)
    val ChampagneDeep = Color(0xFF8A6414)
    val Ivory = Color(0xFFFBF7EE)
    val Night = Color(0xFF04150F)
}

val NoorArchShape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp, bottomStart = 20.dp, bottomEnd = 20.dp)
val NoorCardShape = RoundedCornerShape(topStart = 26.dp, topEnd = 26.dp, bottomStart = 20.dp, bottomEnd = 20.dp)
val NoorPillShape = RoundedCornerShape(999.dp)

/**
 * Content on the always-dark emerald identity surfaces. Forces cream body
 * text + gold headings regardless of the selected app theme: without this,
 * Text with no explicit color used the default LocalContentColor (black),
 * which was unreadable on the dark green cards (prophets/ruqyah, 2026-12-25).
 */
@Composable
fun NoorDarkContent(content: @Composable () -> Unit) {
    val base = MaterialTheme.colorScheme
    val dark = remember(base) {
        base.copy(
            primary = NoorPalette.Champagne,
            onPrimary = Color(0xFF3A2A05),
            primaryContainer = Color(0xFF0E4D30),
            onPrimaryContainer = Color(0xFFFFF8E7),
            secondary = NoorPalette.Champagne,
            onSecondary = Color(0xFF3A2A05),
            secondaryContainer = Color(0xFF0E4D30),
            onSecondaryContainer = Color(0xFFF3D38A),
            background = NoorPalette.DeepEmerald,
            onBackground = Color(0xFFFFF8E7),
            surface = Color(0xFF07301F),
            onSurface = Color(0xFFFFF8E7),
            surfaceVariant = Color(0xFF0E4D30),
            onSurfaceVariant = Color(0xFFD8E8DC),
            outline = NoorPalette.Champagne
        )
    }
    MaterialTheme(colorScheme = dark, typography = MaterialTheme.typography, shapes = MaterialTheme.shapes) {
        CompositionLocalProvider(LocalContentColor provides Color(0xFFFFF8E7)) { content() }
    }
}

/** Subtle eight-point geometric pattern drawn behind heroes; never a card. */
@Composable
fun NoorPattern(modifier: Modifier = Modifier, color: Color = NoorPalette.Champagne, alpha: Float = 0.10f) {
    Canvas(modifier) {
        val step = 56.dp.toPx(); val r = 17.dp.toPx()
        var row = 0; var y = step / 2
        while (y < size.height + step) {
            var x = if (row % 2 == 0) step / 2 else step
            while (x < size.width + step) {
                val p = Path()
                for (i in 0 until 16) {
                    val rad = if (i % 2 == 0) r else r * 0.48f
                    val a = i * PI / 8 - PI / 2
                    val px = x + (rad * cos(a)).toFloat(); val py = y + (rad * sin(a)).toFloat()
                    if (i == 0) p.moveTo(px, py) else p.lineTo(px, py)
                }
                p.close(); drawPath(p, color.copy(alpha = alpha), style = Stroke(1.1.dp.toPx()))
                drawCircle(color.copy(alpha = alpha * 0.8f), 2.dp.toPx(), Offset(x, y))
                x += step
            }
            y += step * 0.82f; row++
        }
    }
}

/** Full-bleed arch hero used with a different composition on each major screen. */
@Composable
fun NoorHero(
    modifier: Modifier = Modifier,
    contentPadding: PaddingValues = PaddingValues(22.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val dark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    Box(
        modifier.clip(NoorArchShape)
            .background(Brush.linearGradient(listOf(NoorPalette.DeepEmerald, NoorPalette.Emerald, if (dark) Color(0xFF0A2E24) else Color(0xFF0E6B53))))
            .border(1.dp, NoorPalette.Champagne.copy(alpha = 0.45f), NoorArchShape)
    ) {
        NoorPattern(Modifier.matchParentSize(), alpha = 0.09f)
        // inner arch line
        Box(Modifier.matchParentSize().padding(8.dp).border(0.8.dp, NoorPalette.Champagne.copy(alpha = 0.28f), NoorArchShape))
        NoorDarkContent { Column(Modifier.fillMaxWidth().padding(contentPadding), content = content) }
    }
}

@Composable
fun NoorEyebrow(text: String, color: Color = NoorPalette.Champagne) {
    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        Box(Modifier.size(7.dp).clip(CircleShape).background(color))
        Text(text.uppercase(), style = MaterialTheme.typography.labelMedium, color = color, fontWeight = FontWeight.ExtraBold, letterSpacing = if (text.any { it in '\u0600'..'\u06FF' }) 0.sp else 1.2.sp)
        Box(Modifier.width(28.dp).height(1.dp).background(color.copy(alpha = 0.55f)))
    }
}

@Composable
fun NoorScreenHeader(
    title: String, subtitle: String?, isArabicUi: Boolean,
    modifier: Modifier = Modifier,
    trailing: (@Composable () -> Unit)? = null
) {
    // Reference identity on every screen: emerald arch hero, gold border,
    // geometric pattern, cream/gold typography (not a plain text header).
    Box(
        modifier.fillMaxWidth().clip(NoorArchShape)
            .background(Brush.linearGradient(listOf(Color(0xFF0E4D30), Color(0xFF052417))))
            .border(1.dp, NoorPalette.Champagne.copy(alpha = 0.55f), NoorArchShape)
    ) {
        NoorPattern(Modifier.matchParentSize(), alpha = 0.08f)
        Box(Modifier.matchParentSize().padding(7.dp).border(0.8.dp, NoorPalette.Champagne.copy(alpha = 0.25f), NoorArchShape))
        Row(
            Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(Modifier.weight(1f)) {
                NoorEyebrow(if (isArabicUi) "نور القرآن" else "NOOR QURAN", NoorPalette.Champagne)
                Spacer(Modifier.height(4.dp))
                Text(title, style = MaterialTheme.typography.headlineMedium.copy(fontSize = 27.sp, lineHeight = 36.sp), fontFamily = if (isArabicUi) CairoFontFamily else MaterialTheme.typography.headlineMedium.fontFamily, fontWeight = FontWeight.ExtraBold, color = Color(0xFFFFF8E7), maxLines = 2, overflow = TextOverflow.Ellipsis)
                if (!subtitle.isNullOrBlank()) Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFEDE3C8).copy(alpha = 0.88f))
            }
            trailing?.invoke()
        }
    }
}

@Composable
fun NoorSectionTitle(title: String, subtitle: String? = null, modifier: Modifier = Modifier, trailing: (@Composable () -> Unit)? = null) {
    Row(modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Box(Modifier.width(4.dp).height(34.dp).clip(NoorPillShape).background(Brush.verticalGradient(listOf(NoorPalette.Champagne, MaterialTheme.colorScheme.primary))))
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, color = MaterialTheme.colorScheme.onBackground)
            if (!subtitle.isNullOrBlank()) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        trailing?.invoke()
    }
}

/** De-carded list row: icon medallion, text, trailing; divider handled by caller. */
@Composable
fun NoorListRow(
    title: String, subtitle: String? = null, icon: ImageVector? = null,
    modifier: Modifier = Modifier, selected: Boolean = false,
    trailing: (@Composable () -> Unit)? = null, onClick: (() -> Unit)? = null
) {
    val bg by animateColorAsState(if (selected) Color(0xFF0E4D30) else Color(0xFF07301F), label = "row_bg")
    Row(
        modifier.fillMaxWidth().clip(NoorCardShape).background(bg).border(1.dp, NoorPalette.Champagne.copy(alpha = if (selected) 0.65f else 0.35f), NoorCardShape)
            .then(if (onClick != null) Modifier.clickable(role = Role.Button, onClick = onClick) else Modifier)
            .defaultMinSize(minHeight = 60.dp).padding(horizontal = 12.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (icon != null) {
            Box(Modifier.size(44.dp).clip(RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp, bottomStart = 12.dp, bottomEnd = 12.dp))
                .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant), contentAlignment = Alignment.Center) {
                Icon(icon, null, tint = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary, modifier = Modifier.size(22.dp))
            }
            Spacer(Modifier.width(14.dp))
        }
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold, color = Color(0xFFFFF8E7), maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (!subtitle.isNullOrBlank()) Text(subtitle, style = MaterialTheme.typography.bodySmall, color = Color(0xFFEDE3C8).copy(alpha = 0.85f), maxLines = 2, overflow = TextOverflow.Ellipsis)
        }
        trailing?.invoke()
    }
}

@Composable
fun NoorDivider(modifier: Modifier = Modifier) {
    HorizontalDivider(modifier.padding(horizontal = 12.dp), color = MaterialTheme.colorScheme.outline.copy(alpha = 0.35f), thickness = 0.8.dp)
}

@Composable
fun NoorChip(label: String, selected: Boolean, onClick: () -> Unit, modifier: Modifier = Modifier, icon: ImageVector? = null) {
    val bg by animateColorAsState(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f), label = "chip_bg")
    val fg = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface
    Row(modifier.clip(NoorPillShape).background(bg).border(1.dp, if (selected) NoorPalette.Champagne.copy(alpha = 0.7f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.4f), NoorPillShape)
        .clickable(role = Role.Button, onClick = onClick).defaultMinSize(minHeight = 48.dp).padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.Center) {
        if (icon != null) { Icon(icon, null, tint = fg, modifier = Modifier.size(18.dp)); Spacer(Modifier.width(7.dp)) }
        Text(label, color = fg, style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun NoorProgressRing(progress: Float, modifier: Modifier = Modifier, stroke: androidx.compose.ui.unit.Dp = 8.dp, content: @Composable BoxScope.() -> Unit = {}) {
    val animated by animateFloatAsState(progress.coerceIn(0f, 1f), spring(stiffness = 90f), label = "ring")
    val track = MaterialTheme.colorScheme.surfaceVariant; val arc = MaterialTheme.colorScheme.secondary; val arc2 = MaterialTheme.colorScheme.primary
    Box(modifier, contentAlignment = Alignment.Center) {
        Canvas(Modifier.fillMaxSize()) {
            val sw = stroke.toPx(); val inset = sw / 2
            drawArc(track, -90f, 360f, false, Offset(inset, inset), androidx.compose.ui.geometry.Size(size.width - sw, size.height - sw), style = Stroke(sw, cap = StrokeCap.Round))
            drawArc(Brush.sweepGradient(listOf(arc2, arc, arc2)), -90f, 360f * animated, false, Offset(inset, inset), androidx.compose.ui.geometry.Size(size.width - sw, size.height - sw), style = Stroke(sw, cap = StrokeCap.Round))
        }
        content()
    }
}

@Composable
fun NoorQuickAction(label: String, icon: ImageVector, onClick: () -> Unit, modifier: Modifier = Modifier) {
    val interaction = remember { MutableInteractionSource() }; val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.94f else 1f, spring(), label = "qa")
    Column(modifier.graphicsLayer { scaleX = scale; scaleY = scale }.clickable(interactionSource = interaction, indication = null, role = Role.Button, onClick = onClick)
        .semantics { contentDescription = label }.padding(vertical = 4.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(58.dp).clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 16.dp, bottomEnd = 16.dp))
            .background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.surfaceVariant)))
            .border(1.dp, NoorPalette.Champagne.copy(alpha = 0.5f), RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp, bottomStart = 16.dp, bottomEnd = 16.dp)), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(26.dp))
        }
        Spacer(Modifier.height(7.dp))
        Text(label, style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSurface, textAlign = TextAlign.Center, maxLines = 2, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun NoorEmptyState(title: String, message: String, icon: ImageVector, modifier: Modifier = Modifier, actionLabel: String? = null, onAction: (() -> Unit)? = null) {
    Column(modifier.fillMaxWidth().padding(28.dp), horizontalAlignment = Alignment.CenterHorizontally) {
        Box(Modifier.size(84.dp).clip(NoorArchShape).background(MaterialTheme.colorScheme.primaryContainer), contentAlignment = Alignment.Center) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(38.dp))
        }
        Spacer(Modifier.height(16.dp))
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.ExtraBold, textAlign = TextAlign.Center)
        Spacer(Modifier.height(6.dp))
        Text(message, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, textAlign = TextAlign.Center)
        if (actionLabel != null && onAction != null) { Spacer(Modifier.height(16.dp)); PremiumButton(actionLabel, onAction) }
    }
}
