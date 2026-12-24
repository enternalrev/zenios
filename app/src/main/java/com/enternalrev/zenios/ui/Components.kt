package com.enternalrev.zenios.ui

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.gestures.drag
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.GenericShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AcUnit
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.NightsStay
import androidx.compose.material.icons.rounded.Thunderstorm
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.enternalrev.zenios.R
import com.enternalrev.zenios.data.sharedAppRepository
import com.enternalrev.zenios.model.AppEntry
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.pow
import kotlin.math.sign
import kotlin.math.sin

/** Soft continuous-corner squircle used for icons and hero cards. */
val SquircleShape: Shape = GenericShape { size, _ ->
    val n = 4.4f
    val steps = 64
    val cx = size.width / 2f
    val cy = size.height / 2f
    val rx = size.width / 2f
    val ry = size.height / 2f
    for (i in 0..steps) {
        val t = 2.0 * PI * i / steps
        val ct = cos(t).toFloat()
        val st = sin(t).toFloat()
        val x = cx + rx * sign(ct) * abs(ct).pow(2f / n)
        val y = cy + ry * sign(st) * abs(st).pow(2f / n)
        if (i == 0) moveTo(x, y) else lineTo(x, y)
    }
    close()
}

@Composable
fun GlassIconButton(
    icon: ImageVector,
    contentDescription: String?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 44.dp,
    iconSize: Dp = 21.dp,
    tint: Color = Color.White,
    enabled: Boolean = true,
) {
    Box(
        modifier = modifier
            .size(size)
            .glass(CircleShape, elevated = false)
            .clickable(
                enabled = enabled,
                role = Role.Button,
                onClick = onClick,
            ),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = contentDescription,
            tint = if (enabled) tint else tint.copy(alpha = 0.35f),
            modifier = Modifier.size(iconSize),
        )
    }
}

@Composable
fun GlassPillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    prominent: Boolean = false,
    enabled: Boolean = true,
    leadingPainter: Painter? = null,
) {
    val style = LocalZenStyle.current
    val shape = RoundedCornerShape(50)
    val base = if (prominent) {
        Modifier.shadow(12.dp, shape, clip = false, ambientColor = style.c1.copy(alpha = 0.45f), spotColor = style.c2.copy(alpha = 0.35f))
            .clip(shape)
            .background(style.accentBrush)
    } else {
        Modifier.glass(shape, elevated = false)
    }
    Row(
        modifier = modifier
            .then(base)
            .clickable(enabled = enabled, role = Role.Button, onClick = onClick)
            .padding(horizontal = 16.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(7.dp, Alignment.CenterHorizontally),
    ) {
        val contentColor = if (prominent) Color(0xFF1B1002) else if (enabled) Color.White else Color.White.copy(alpha = 0.4f)
        if (leadingPainter != null) {
            Image(
                painter = leadingPainter,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.size(22.dp).clip(RoundedCornerShape(7.dp)),
            )
        }
        if (icon != null) {
            Icon(icon, contentDescription = null, tint = contentColor, modifier = Modifier.size(17.dp))
        }
        Text(
            text = text,
            color = contentColor,
            fontSize = 13.5.sp,
            fontWeight = FontWeight.SemiBold,
            maxLines = 1,
        )
    }
}

@Composable
fun ZenToggle(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    val style = LocalZenStyle.current
    val offset by animateDpAsState(
        targetValue = if (checked) 21.dp else 0.dp,
        animationSpec = spring(dampingRatio = 0.72f, stiffness = 520f),
        label = "toggleThumb",
    )
    Box(
        modifier = modifier
            .size(width = 50.dp, height = 30.dp)
            .clip(RoundedCornerShape(50))
            .background(if (checked) style.accentBrush else Brush.linearGradient(listOf(Color.White.copy(alpha = 0.16f), Color.White.copy(alpha = 0.10f))))
            .border(1.dp, if (checked) Color.White.copy(alpha = 0.35f) else Color.White.copy(alpha = 0.18f), RoundedCornerShape(50))
            .clickable(enabled = enabled, role = Role.Switch) { onCheckedChange(!checked) }
            .padding(4.dp),
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            Modifier
                .padding(start = offset)
                .size(22.dp)
                .shadow(3.dp, CircleShape)
                .background(Color.White, CircleShape)
        )
    }
}

@Composable
fun Segmented(
    options: List<String>,
    selected: Int,
    onSelect: (Int) -> Unit,
    modifier: Modifier = Modifier,
) {
    val style = LocalZenStyle.current
    val shape = RoundedCornerShape(50)
    Row(
        modifier = modifier
            .glass(shape, elevated = false)
            .padding(4.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(3.dp),
    ) {
        options.forEachIndexed { index, label ->
            val active = index == selected
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(36.dp)
                    .clip(RoundedCornerShape(50))
                    .then(if (active) Modifier.background(style.accentBrush) else Modifier)
                    .clickable(role = Role.Tab) { onSelect(index) },
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = label,
                    color = if (active) Color(0xFF1B1002) else Color.White.copy(alpha = 0.72f),
                    fontSize = 12.5.sp,
                    fontWeight = if (active) FontWeight.Bold else FontWeight.SemiBold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    textAlign = TextAlign.Center,
                    modifier = Modifier.padding(horizontal = 6.dp),
                )
            }
        }
    }
}

@Composable
fun GlassChip(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
) {
    val style = LocalZenStyle.current
    val shape = RoundedCornerShape(50)
    val activeModifier = if (selected) {
        Modifier.clip(shape).background(style.accentBrush)
    } else {
        Modifier.glass(shape, elevated = false, strength = 0.85f)
    }
    Row(
        modifier = modifier
            .then(activeModifier)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 14.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(6.dp),
    ) {
        val color = if (selected) Color(0xFF1B1002) else Color.White.copy(alpha = 0.86f)
        if (icon != null) Icon(icon, contentDescription = null, tint = color, modifier = Modifier.size(15.dp))
        Text(text, color = color, fontSize = 12.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1)
    }
}

/**
 * Liquid glass slider. Tap or drag anywhere to set a value. Used for media volume
 * and launcher brightness in Zen Center.
 */
@Composable
fun ZenSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    onValueChangeFinished: (Float) -> Unit,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    trailingText: String? = null,
) {
    val style = LocalZenStyle.current
    val clamped = value.coerceIn(0f, 1f)
    var widthPx by remember { mutableIntStateOf(1) }
    var latest by remember { mutableFloatStateOf(clamped) }
    val currentOnValueChange by rememberUpdatedState(onValueChange)
    val currentOnFinished by rememberUpdatedState(onValueChangeFinished)
    val shape = RoundedCornerShape(24.dp)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(shape)
            .background(Color.White.copy(alpha = 0.09f))
            .border(1.dp, Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.07f))), shape)
            .onSizeChanged { widthPx = it.width.coerceAtLeast(1) }
            .pointerInput(Unit) {
                awaitEachGesture {
                        val down = awaitFirstDown(requireUnconsumed = false)
                        val start = (down.position.x / widthPx).coerceIn(0f, 1f)
                        latest = start
                        currentOnValueChange(start)
                        down.consume()
                        drag(down.id) { change ->
                            val v = (change.position.x / widthPx).coerceIn(0f, 1f)
                            latest = v
                            currentOnValueChange(v)
                            change.consume()
                        }
                        currentOnFinished(latest)
                    }
            },
    ) {
        if (clamped > 0.001f) {
            Box(
                Modifier
                    .fillMaxHeight()
                    .fillMaxWidth(clamped)
                    .clip(shape)
                    .background(Brush.horizontalGradient(listOf(style.c1.copy(alpha = 0.82f), style.c2.copy(alpha = 0.88f))))
            )
        }
        Row(
            Modifier
                .fillMaxWidth()
                .fillMaxHeight()
                .padding(horizontal = 15.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween,
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(19.dp))
            Text(
                text = trailingText ?: "${(clamped * 100).toInt()}%",
                color = Color.White,
                fontSize = 12.5.sp,
                fontWeight = FontWeight.Bold,
            )
        }
    }
}

@Composable
fun ZenLogo(modifier: Modifier = Modifier, size: Dp = 44.dp) {
    Image(
        painter = painterResource(R.drawable.zenios_logo),
        contentDescription = "Zenios logo",
        contentScale = ContentScale.Fit,
        modifier = modifier
            .size(size)
            .shadow(10.dp, RoundedCornerShape((size.value * 0.225f).dp), clip = false, ambientColor = Color(0xFFFF9A3C).copy(alpha = 0.35f), spotColor = Color.Black.copy(alpha = 0.25f))
            .clip(RoundedCornerShape((size.value * 0.225f).dp)),
    )
}

@Composable
fun CreatorAvatar(modifier: Modifier = Modifier, size: Dp = 36.dp) {
    Image(
        painter = painterResource(R.drawable.creator_avatar),
        contentDescription = "enternalrev",
        contentScale = ContentScale.Crop,
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .border(1.5.dp, Brush.linearGradient(listOf(Color.White.copy(alpha = 0.75f), Color.White.copy(alpha = 0.18f))), CircleShape),
    )
}

sealed interface IconShapeKind
fun iconShapeFor(id: String): Shape = when (id) {
    "circle" -> CircleShape
    "rounded" -> RoundedCornerShape(22)
    else -> SquircleShape
}

/**
 * Loads a native or custom app icon off the main thread and draws it in the chosen shape.
 */
@Composable
fun AppIconView(
    app: AppEntry,
    iconUri: String?,
    iconShape: String,
    size: Dp,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val repo = remember(context) { sharedAppRepository(context) }
    val density = LocalDensity.current
    val px = remember(size, density) { (size.value * density.density * 1.8f).toInt().coerceIn(96, 256) }
    val bitmap by produceState<ImageBitmap?>(initialValue = null, app.key, app.stamp, iconUri, px) {
        value = withContext(Dispatchers.IO) { repo.iconFor(app, iconUri, px) }
    }
    val shape = iconShapeFor(iconShape)
    Box(
        modifier = modifier
            .size(size)
            .shadow(
                elevation = 9.dp,
                shape = shape,
                clip = false,
                ambientColor = Color.Black.copy(alpha = 0.32f),
                spotColor = Color.Black.copy(alpha = 0.24f),
            )
            .clip(shape)
            .background(Color.White.copy(alpha = 0.10f)),
        contentAlignment = Alignment.Center,
    ) {
        val bmp = bitmap
        if (bmp != null) {
            Image(
                bitmap = bmp,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
        } else {
            Text(
                text = app.label.take(1).uppercase(),
                color = Color.White.copy(alpha = 0.82f),
                fontWeight = FontWeight.Bold,
                fontSize = (size.value * 0.34f).sp,
            )
        }
        Box(
            Modifier
                .matchParentSize()
                .border(
                    width = 1.dp,
                    brush = Brush.verticalGradient(
                        listOf(Color.White.copy(alpha = 0.42f), Color.White.copy(alpha = 0.05f))
                    ),
                    shape = shape,
                )
        )
    }
}

fun weatherLabel(code: Int): String = when (code) {
    0 -> "Clear"
    1 -> "Mostly clear"
    2 -> "Partly cloudy"
    3 -> "Overcast"
    45, 48 -> "Foggy"
    51, 53, 55, 56, 57 -> "Drizzle"
    61, 63, 65, 66, 67, 80, 81, 82 -> "Rain"
    71, 73, 75, 77, 85, 86 -> "Snow"
    95, 96, 99 -> "Thunderstorm"
    else -> "Mild"
}

fun weatherIconFor(code: Int, isDay: Boolean): ImageVector = when {
    code == 0 -> if (isDay) Icons.Rounded.WbSunny else Icons.Rounded.NightsStay
    code == 1 || code == 2 -> if (isDay) Icons.Rounded.WbSunny else Icons.Rounded.NightsStay
    code == 3 -> Icons.Rounded.Cloud
    code == 45 || code == 48 -> Icons.Rounded.Cloud
    code in 51..67 || code in 80..82 -> Icons.Rounded.Grain
    code in 71..77 || code == 85 || code == 86 -> Icons.Rounded.AcUnit
    code >= 95 -> Icons.Rounded.Thunderstorm
    else -> Icons.Rounded.Cloud
}
