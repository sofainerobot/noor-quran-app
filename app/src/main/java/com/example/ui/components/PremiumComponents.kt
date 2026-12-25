package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.clipToBounds
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.graphics.luminance
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.audio.AppSoundManager
import com.example.audio.LocalButtonSoundEnabled
import com.example.model.AccentStyle
import com.example.ui.theme.AmiriFontFamily
import com.example.ui.theme.CairoFontFamily
import com.example.ui.theme.LocalAccentStyle

enum class PremiumButtonStyle {
    EMERALD_PRIMARY,
    GOLD_HIGHLIGHT,
    OUTLINED_GLASS
}

/**
 * Modern gradient button with 16dp corners, subtle shadow/glow, centered icon + text,
 * and smooth 0.97 press scale animation.
 */
@Composable
fun PremiumButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    style: PremiumButtonStyle = PremiumButtonStyle.EMERALD_PRIMARY,
    enabled: Boolean = true,
    isLoading: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(horizontal = 10.dp, vertical = 12.dp)
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed && enabled) 0.97f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "premium_btn_scale"
    )

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    val accentStyle = LocalAccentStyle.current
    val buttonSoundEnabled = LocalButtonSoundEnabled.current

    val gradientColors = when (style) {
        PremiumButtonStyle.EMERALD_PRIMARY -> if (enabled) {
            when (accentStyle) {
                AccentStyle.EMERALD -> listOf(Color(0xFF0E4D30), Color(0xFF0A3D27))
                AccentStyle.GOLD -> listOf(Color(0xFF8C6419), Color(0xFFC4922B))
                AccentStyle.TEAL -> listOf(Color(0xFF0E4D30), Color(0xFF0A3D27))
            }
        } else {
            listOf(Color(0xFF28423B), Color(0xFF28423B))
        }

        PremiumButtonStyle.GOLD_HIGHLIGHT -> if (enabled) {
            listOf(Color(0xFFE7C77A), Color(0xFFB68A35))
        } else {
            listOf(Color(0xFF6B5A36), Color(0xFF56482B))
        }

        PremiumButtonStyle.OUTLINED_GLASS -> listOf(
            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = if (isDark) 0.72f else 0.85f),
            MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
        )
    }

    val contentColor = when (style) {
        PremiumButtonStyle.EMERALD_PRIMARY -> Color.White.copy(alpha = if (enabled) 1f else 0.6f)
        PremiumButtonStyle.GOLD_HIGHLIGHT -> Color(0xFF1A1304).copy(alpha = if (enabled) 1f else 0.6f)
        PremiumButtonStyle.OUTLINED_GLASS -> MaterialTheme.colorScheme.onSurface.copy(alpha = if (enabled) 1f else 0.5f)
    }

    val glowColor = when (style) {
        PremiumButtonStyle.EMERALD_PRIMARY -> when (accentStyle) {
            AccentStyle.EMERALD -> Color(0xFFC9A44C)
            AccentStyle.GOLD -> Color(0xFFC4922B)
            AccentStyle.TEAL -> Color(0xFFC9A44C)
        }
        PremiumButtonStyle.GOLD_HIGHLIGHT -> Color(0xFFDFB96B)
        PremiumButtonStyle.OUTLINED_GLASS -> MaterialTheme.colorScheme.secondary.copy(alpha = 0.35f)
    }

    val borderStroke = when (style) {
        PremiumButtonStyle.EMERALD_PRIMARY -> BorderStroke(1.dp, Color(0x55FFFFFF))
        PremiumButtonStyle.GOLD_HIGHLIGHT -> BorderStroke(1.dp, Color(0x88FFF0C2))
        PremiumButtonStyle.OUTLINED_GLASS -> BorderStroke(1.dp, MaterialTheme.colorScheme.secondary.copy(alpha = 0.45f))
    }

    val shape = RoundedCornerShape(999.dp)

    Box(
        modifier = modifier
            .graphicsLayer {
                scaleX = scale
                scaleY = scale
            }
            .shadow(
                elevation = if (enabled) 8.dp else 0.dp,
                shape = shape,
                ambientColor = glowColor.copy(alpha = 0.45f),
                spotColor = glowColor.copy(alpha = 0.55f)
            )
            .clip(shape)
            .background(remember(gradientColors) { Brush.linearGradient(gradientColors) })
            .border(borderStroke, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = ripple(color = contentColor),
                enabled = enabled && !isLoading,
                onClick = {
                    AppSoundManager.playButtonClick(buttonSoundEnabled)
                    onClick()
                }
            )
            .defaultMinSize(minHeight = 48.dp)
            .padding(contentPadding),
        contentAlignment = Alignment.Center
    ) {
        Row(
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier.size(18.dp),
                    strokeWidth = 2.dp,
                    color = contentColor
                )
                Spacer(modifier = Modifier.width(8.dp))
            } else if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = contentColor,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = contentColor,
                maxLines = 2,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}

/**
 * Gold-bordered gradient card container with optional press scale animation.
 */
@Composable
fun PremiumGradientCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    isHighlighted: Boolean = false,
    contentPadding: PaddingValues = PaddingValues(16.dp),
    content: @Composable ColumnScope.() -> Unit
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed) 0.985f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "card_press_scale"
    )

    val isDark = MaterialTheme.colorScheme.background.luminance() < 0.5f
    // Identity-dark card in every theme: callers use cream/gold text,
    // which was invisible on the old cream light-theme gradient.
    val gradient = listOf(Color(0xFF0A3D27), Color(0xFF052417))

    val borderColor = if (isHighlighted) {
        MaterialTheme.colorScheme.secondary.copy(alpha = 0.75f)
    } else {
        MaterialTheme.colorScheme.secondary.copy(alpha = 0.28f)
    }

    val shape = NoorArchShape
    val baseModifier = modifier
        .graphicsLayer {
            scaleX = scale
            scaleY = scale
        }
        .shadow(
            elevation = if (isHighlighted) 10.dp else 1.dp,
            shape = shape,
            ambientColor = MaterialTheme.colorScheme.secondary.copy(alpha = 0.22f),
            spotColor = MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)
        )
        .clip(shape)
        .background(remember(gradient) { Brush.linearGradient(gradient) })
        .border(1.dp, NoorPalette.Champagne.copy(alpha = if (isHighlighted) 0.7f else 0.45f), shape)

    val clickableModifier = if (onClick != null) {
        baseModifier.clickable(
            interactionSource = interactionSource,
            indication = ripple(),
            onClick = onClick
        )
    } else {
        baseModifier
    }

    NoorDarkContent {
        Column(
            modifier = clickableModifier.padding(contentPadding),
            content = content
        )
    }
}

/**
 * Section title with a small gold Islamic diamond ornament and Amiri/Cairo typography.
 */
@Composable
fun PremiumSectionHeader(
    title: String,
    isArabicUi: Boolean,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    trailing: (@Composable () -> Unit)? = null
) {
    val goldColor = MaterialTheme.colorScheme.secondary
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            modifier = Modifier.weight(1f)
        ) {
            // Gold 8-point / diamond ornament
            Canvas(modifier = Modifier.size(16.dp)) {
                val cx = size.width / 2f
                val cy = size.height / 2f
                val r = size.minDimension * 0.45f
                val diamond = Path().apply {
                    moveTo(cx, cy - r)
                    lineTo(cx + r, cy)
                    lineTo(cx, cy + r)
                    lineTo(cx - r, cy)
                    close()
                }
                drawPath(diamond, color = goldColor)
                drawCircle(
                    color = goldColor.copy(alpha = 0.32f),
                    radius = r * 1.15f,
                    center = Offset(cx, cy)
                )
            }
            Column(modifier = Modifier.clipToBounds()) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    fontFamily = if (isArabicUi) AmiriFontFamily else CairoFontFamily,
                    fontWeight = FontWeight.ExtraBold,
                    color = MaterialTheme.colorScheme.onBackground,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                if (!subtitle.isNullOrBlank()) {
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
        trailing?.invoke()
    }
}

data class NavTabSpec<T>(
    val tab: T,
    val label: String,
    val activeIcon: ImageVector,
    val inactiveIcon: ImageVector,
    val testTag: String,
    val iconRes: Int? = null
)

/**
 * Bottom navigation matching سفيان's reference (2026-12-21): five
 * INDEPENDENT clickable arch-topped emerald tiles with thin gold borders,
 * gold icons, label + small gold dash. The centre tile (Prayer) is raised
 * and larger. Switching tabs animates scale + gold glow to the newly
 * active tile; the active tile is gold-illuminated, inactive ones dimmer.
 * The mosque silhouette is only a decorative backdrop strip above the
 * tiles — the reference image is NOT used as a whole nav-bar picture;
 * every button is its own Compose element with its own icon/label/shape.
 */
@Composable
fun <T> FloatingQuranNavBar(
    items: List<NavTabSpec<T>>,
    selectedTab: T,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    val buttonSoundEnabled = LocalButtonSoundEnabled.current
    val gold = Color(0xFFE8C476)
    val goldLight = Color(0xFFF3D38A)
    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    listOf(Color(0xFF06231A), Color(0xFF04150F))
                )
            )
    ) {
        // Decorative mosque-silhouette arch backdrop above the tiles.
        Image(
            painter = painterResource(id = R.drawable.img_nav_mosque_silhouette),
            contentDescription = null,
            contentScale = ContentScale.Crop,
            alignment = Alignment.BottomCenter,
            modifier = Modifier.fillMaxWidth().height(14.dp)
        )
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 8.dp)
                .padding(top = 2.dp, bottom = 8.dp),
            verticalAlignment = Alignment.Bottom,
            horizontalArrangement = Arrangement.spacedBy(7.dp)
        ) {
            items.forEachIndexed { index, item ->
                val isSelected = item.tab == selectedTab
                val isCenter = index == items.size / 2
                // Smooth transition: scale + glow animate to the active tile.
                val scale by animateFloatAsState(
                    targetValue = when {
                        isSelected && isCenter -> 1.10f
                        isSelected -> 1.06f
                        isCenter -> 1.05f
                        else -> 1f
                    },
                    animationSpec = spring(
                        dampingRatio = Spring.DampingRatioMediumBouncy,
                        stiffness = Spring.StiffnessMediumLow
                    ),
                    label = "nav_tile_scale"
                )
                val glowAlpha by animateFloatAsState(
                    targetValue = if (isSelected) 0.95f else 0f,
                    animationSpec = spring(stiffness = Spring.StiffnessLow),
                    label = "nav_tile_glow"
                )
                val borderColor by animateColorAsState(
                    targetValue = if (isSelected) goldLight else gold.copy(alpha = 0.45f),
                    label = "nav_tile_border"
                )
                val iconTint by animateColorAsState(
                    targetValue = if (isSelected) goldLight else gold.copy(alpha = 0.75f),
                    label = "nav_tile_icon"
                )
                val labelColor by animateColorAsState(
                    targetValue = if (isSelected) goldLight else Color(0xFFFFF8E7).copy(alpha = 0.88f),
                    label = "nav_tile_label"
                )
                val archShape = RoundedCornerShape(
                    topStart = 30.dp, topEnd = 30.dp,
                    bottomStart = 16.dp, bottomEnd = 16.dp
                )
                Column(
                    modifier = Modifier
                        .weight(1f)
                        .offset(y = if (isCenter) (-7).dp else 0.dp)
                        .graphicsLayer {
                            scaleX = scale
                            scaleY = scale
                        }
                        .shadow(
                            elevation = if (isSelected) 18.dp else 4.dp,
                            shape = archShape,
                            ambientColor = gold.copy(alpha = glowAlpha),
                            spotColor = gold.copy(alpha = glowAlpha)
                        )
                        .clip(archShape)
                        .background(
                            Brush.verticalGradient(
                                if (isSelected) {
                                    listOf(Color(0xFF0E4D30), Color(0xFF07301F))
                                } else {
                                    listOf(Color(0xFF0A3D27), Color(0xFF052417))
                                }
                            )
                        )
                        .border(
                            width = if (isSelected) 1.8.dp else 1.dp,
                            color = borderColor,
                            shape = archShape
                        )
                        .clickable {
                            AppSoundManager.playButtonClick(buttonSoundEnabled)
                            onSelect(item.tab)
                        }
                        .defaultMinSize(minHeight = if (isCenter) 62.dp else 56.dp)
                        .padding(vertical = 5.dp, horizontal = 2.dp)
                        .testTag(item.testTag),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.Center
                ) {
                    if (item.iconRes != null) {
                        Image(
                            painter = painterResource(id = item.iconRes),
                            contentDescription = item.label,
                            contentScale = ContentScale.Fit,
                            alpha = if (isSelected) 1f else 0.82f,
                            modifier = Modifier.size(
                                width = if (isCenter) 42.dp else 34.dp,
                                height = if (isCenter) 29.dp else 25.dp
                            )
                        )
                    } else {
                        Icon(
                            imageVector = if (isSelected) item.activeIcon else item.inactiveIcon,
                            contentDescription = item.label,
                            tint = iconTint,
                            modifier = Modifier.size(if (isCenter) 30.dp else 26.dp)
                        )
                    }
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = item.label,
                        color = labelColor,
                        fontFamily = CairoFontFamily,
                        fontSize = 12.sp,
                        fontWeight = if (isSelected) FontWeight.ExtraBold else FontWeight.SemiBold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Box(
                        Modifier
                            .padding(top = 3.dp)
                            .width(if (isSelected) 20.dp else 14.dp)
                            .height(2.5.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(gold.copy(alpha = if (isSelected) 1f else 0.65f))
                    )
                }
            }
        }
        // Gold light line under the centre tile.
        Box(
            Modifier
                .fillMaxWidth()
                .height(2.dp)
                .background(
                    Brush.horizontalGradient(
                        listOf(
                            Color.Transparent,
                            gold.copy(alpha = 0.25f),
                            goldLight,
                            gold.copy(alpha = 0.25f),
                            Color.Transparent
                        )
                    )
                )
        )
    }
}
