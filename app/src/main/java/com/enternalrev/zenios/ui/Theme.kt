package com.enternalrev.zenios.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.material3.LocalTextStyle
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.enternalrev.zenios.R
import com.enternalrev.zenios.model.Accent
import com.enternalrev.zenios.model.WallpaperStyle
import com.enternalrev.zenios.model.ZenTheme

val ZenFont = FontFamily(
    Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold),
    Font(R.font.plus_jakarta_sans_extrabold, FontWeight.ExtraBold),
)

data class ZenStyle(val theme: ZenTheme = ZenTheme.GLASS, val accent: Accent = Accent.ZEN) {
    val c1: Color get() = Color(accent.c1)
    val c2: Color get() = Color(accent.c2)
    val c3: Color get() = Color(accent.c3)
    val accentBrush: Brush get() = Brush.linearGradient(listOf(c1, c2))
    val softAccentBrush: Brush get() = Brush.linearGradient(listOf(c1.copy(alpha = 0.28f), c2.copy(alpha = 0.20f)))
}

val LocalZenStyle = staticCompositionLocalOf { ZenStyle() }

private data class GlassSpec(
    val topAlpha: Float,
    val bottomAlpha: Float,
    val borderTop: Float,
    val borderBottom: Float,
    val darkBase: Float,
    val neutralBase: Float,
)

private fun glassSpec(theme: ZenTheme): GlassSpec = when (theme) {
    ZenTheme.GLASS -> GlassSpec(0.21f, 0.08f, 0.46f, 0.13f, 0.0f, 0.12f)
    ZenTheme.CLEAR -> GlassSpec(0.09f, 0.035f, 0.55f, 0.17f, 0.0f, 0.02f)
    ZenTheme.MIDNIGHT -> GlassSpec(0.095f, 0.045f, 0.25f, 0.07f, 0.52f, 0.0f)
}

/**
 * Liquid-glass surface: translucent vertical gradient, inner specular sweep, crisp rim light
 * and a soft drop shadow. Keeps content readable on any wallpaper or theme.
 */
@Composable
fun Modifier.glass(
    shape: Shape = RoundedCornerShape(28.dp),
    strength: Float = 1f,
    elevated: Boolean = true,
    accentTint: Boolean = false,
): Modifier {
    val style = LocalZenStyle.current
    val spec = glassSpec(style.theme)
    val shadow = if (elevated) {
        Modifier.shadow(
            elevation = 18.dp,
            shape = shape,
            clip = false,
            ambientColor = Color.Black.copy(alpha = 0.34f),
            spotColor = Color.Black.copy(alpha = 0.26f),
        )
    } else Modifier
    val top = if (accentTint) style.c1.copy(alpha = 0.26f * strength) else Color.White.copy(alpha = spec.topAlpha * strength)
    val bottom = if (accentTint) style.c2.copy(alpha = 0.14f * strength) else Color.White.copy(alpha = spec.bottomAlpha * strength)
    return this
        .then(shadow)
        .clip(shape)
        .background(
            Brush.verticalGradient(
                listOf(
                    Color(0xFF0B0A14).copy(alpha = spec.darkBase * strength),
                    Color(0xFF090812).copy(alpha = spec.darkBase * 0.78f * strength),
                )
            )
        )
        .background(
            Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = spec.neutralBase * strength).takeIf { spec.neutralBase > 0f } ?: Color.Transparent,
                    Color.Transparent,
                )
            )
        )
        .background(Brush.verticalGradient(listOf(top, bottom)))
        .drawBehind {
            drawRect(
                brush = Brush.linearGradient(
                    colors = listOf(Color.White.copy(alpha = 0.10f * strength), Color.Transparent, Color.Transparent),
                    start = Offset(0f, 0f),
                    end = Offset(size.width * 0.72f, size.height * 0.95f),
                )
            )
        }
        .border(
            width = 1.dp,
            brush = Brush.verticalGradient(
                listOf(
                    Color.White.copy(alpha = spec.borderTop * strength),
                    Color.White.copy(alpha = spec.borderBottom * strength),
                )
            ),
            shape = shape,
        )
}

/** Thin luminous hairline divider. */
@Composable
fun ZenDivider(
    modifier: Modifier = Modifier,
    color: Color = Color.White.copy(alpha = 0.12f),
) {
    Box(
        modifier
            .fillMaxWidth()
            .height(1.dp)
            .background(Brush.horizontalGradient(listOf(Color.Transparent, color, Color.Transparent)))
    )
}

private val ZenTypography = Typography(
    displayLarge = TextStyle(fontFamily = ZenFont, fontWeight = FontWeight.ExtraBold, fontSize = 62.sp, lineHeight = 64.sp, letterSpacing = (-2.2).sp),
    displayMedium = TextStyle(fontFamily = ZenFont, fontWeight = FontWeight.ExtraBold, fontSize = 46.sp, lineHeight = 50.sp, letterSpacing = (-1.4).sp),
    displaySmall = TextStyle(fontFamily = ZenFont, fontWeight = FontWeight.Bold, fontSize = 36.sp, lineHeight = 42.sp, letterSpacing = (-0.8).sp),
    headlineLarge = TextStyle(fontFamily = ZenFont, fontWeight = FontWeight.Bold, fontSize = 30.sp, lineHeight = 36.sp, letterSpacing = (-0.6).sp),
    headlineMedium = TextStyle(fontFamily = ZenFont, fontWeight = FontWeight.Bold, fontSize = 25.sp, lineHeight = 31.sp, letterSpacing = (-0.4).sp),
    headlineSmall = TextStyle(fontFamily = ZenFont, fontWeight = FontWeight.Bold, fontSize = 21.sp, lineHeight = 27.sp, letterSpacing = (-0.2).sp),
    titleLarge = TextStyle(fontFamily = ZenFont, fontWeight = FontWeight.Bold, fontSize = 19.sp, lineHeight = 25.sp),
    titleMedium = TextStyle(fontFamily = ZenFont, fontWeight = FontWeight.SemiBold, fontSize = 16.sp, lineHeight = 22.sp),
    titleSmall = TextStyle(fontFamily = ZenFont, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 19.sp),
    bodyLarge = TextStyle(fontFamily = ZenFont, fontWeight = FontWeight.Medium, fontSize = 15.sp, lineHeight = 22.sp),
    bodyMedium = TextStyle(fontFamily = ZenFont, fontWeight = FontWeight.Normal, fontSize = 13.5.sp, lineHeight = 19.sp),
    bodySmall = TextStyle(fontFamily = ZenFont, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 17.sp),
    labelLarge = TextStyle(fontFamily = ZenFont, fontWeight = FontWeight.SemiBold, fontSize = 13.5.sp, lineHeight = 18.sp),
    labelMedium = TextStyle(fontFamily = ZenFont, fontWeight = FontWeight.SemiBold, fontSize = 12.sp, lineHeight = 16.sp),
    labelSmall = TextStyle(fontFamily = ZenFont, fontWeight = FontWeight.Bold, fontSize = 10.5.sp, lineHeight = 14.sp, letterSpacing = 0.4.sp),
)

@Composable
fun ZeniosTheme(style: ZenStyle, content: @Composable () -> Unit) {
    val colors = remember(style.accent) {
        darkColorScheme(
            primary = style.c1,
            onPrimary = Color(0xFF1B1002),
            secondary = style.c2,
            onSecondary = Color(0xFF120722),
            tertiary = style.c3,
            background = Color(0xFF07060C),
            onBackground = Color.White,
            surface = Color(0xFF14111F),
            onSurface = Color.White,
            surfaceVariant = Color(0xFF1C1830),
            onSurfaceVariant = Color.White.copy(alpha = 0.72f),
            outline = Color.White.copy(alpha = 0.22f),
        )
    }
    MaterialTheme(colorScheme = colors, typography = ZenTypography) {
        CompositionLocalProvider(
            LocalZenStyle provides style,
            LocalTextStyle provides TextStyle(fontFamily = ZenFont, color = Color.White, fontSize = 14.sp),
            content = content,
        )
    }
}

// ---------------------------------------------------------------------------
// Procedural wallpapers
// ---------------------------------------------------------------------------

/** Full-bleed wallpaper with soft aurora light blobs, ribbons and a readability scrim. */
@Composable
fun ZenWallpaper(
    styleId: String,
    custom: ImageBitmap?,
    modifier: Modifier = Modifier,
    parallax: Float = 0f,
    scrim: Boolean = true,
) {
    val style = WallpaperStyle.from(styleId)
    Box(modifier) {
        if (style == WallpaperStyle.CUSTOM && custom != null) {
            Image(
                bitmap = custom,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
            // gentle dark veil so white glass text stays legible on bright photos
            Box(
                Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            listOf(
                                Color(0xFF06050B).copy(alpha = 0.34f),
                                Color(0xFF06050B).copy(alpha = 0.12f),
                                Color(0xFF06050B).copy(alpha = 0.48f),
                            )
                        )
                    )
            )
        } else {
            Canvas(Modifier.matchParentSize()) {
                drawWallpaperArt(if (style == WallpaperStyle.CUSTOM) WallpaperStyle.AURORA else style, parallax)
            }
        }
        if (scrim && style != WallpaperStyle.CUSTOM) {
            Box(
                Modifier
                    .matchParentSize()
                    .background(
                        Brush.verticalGradient(
                            0f to Color.Black.copy(alpha = 0.06f),
                            0.55f to Color.Transparent,
                            1f to Color.Black.copy(alpha = 0.34f),
                        )
                    )
            )
        }
    }
}

/** Small rounded preview of a wallpaper for pickers. */
@Composable
fun WallpaperThumb(
    style: WallpaperStyle,
    custom: ImageBitmap?,
    modifier: Modifier = Modifier,
    shape: Shape = RoundedCornerShape(20.dp),
) {
    Box(modifier.clip(shape)) {
        if (style == WallpaperStyle.CUSTOM && custom != null) {
            Image(
                bitmap = custom,
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.matchParentSize(),
            )
        } else {
            Canvas(Modifier.matchParentSize()) {
                drawWallpaperArt(if (style == WallpaperStyle.CUSTOM) WallpaperStyle.AURORA else style, 0f)
            }
        }
        Box(
            Modifier
                .matchParentSize()
                .background(
                    Brush.verticalGradient(
                        listOf(Color.Black.copy(alpha = 0.05f), Color.Black.copy(alpha = 0.24f))
                    )
                )
        )
    }
}

private fun DrawScope.softBlob(color: Color, cx: Float, cy: Float, radius: Float, alpha: Float = 1f) {
    if (radius <= 0f) return
    drawCircle(
        brush = Brush.radialGradient(
            colorStops = arrayOf(
                0f to color.copy(alpha = 0.98f * alpha),
                0.42f to color.copy(alpha = 0.56f * alpha),
                0.78f to color.copy(alpha = 0.16f * alpha),
                1f to Color.Transparent,
            ),
            center = Offset(cx, cy),
            radius = radius,
        ),
        radius = radius,
        center = Offset(cx, cy),
    )
}

private fun DrawScope.drawWallpaperArt(style: WallpaperStyle, parallax: Float) {
    val w = size.width
    val h = size.height
    val p = parallax * w * 0.09f
    val unit = density
    when (style) {
        WallpaperStyle.AURORA -> {
            drawRect(Color(0xFF050714))
            softBlob(Color(0xFF22D3EE), w * 0.10f + p, h * 0.14f, w * 0.82f, 0.72f)
            softBlob(Color(0xFF7C3AED), w * 0.98f - p * 0.6f, h * 0.33f, w * 0.80f, 0.86f)
            softBlob(Color(0xFF2563EB), w * 0.42f + p * 0.3f, h * 0.54f, w * 0.70f, 0.55f)
            softBlob(Color(0xFFF472B6), w * 0.04f - p * 0.3f, h * 0.80f, w * 0.64f, 0.50f)
            softBlob(Color(0xFFFF8A2A), w * 0.92f + p * 0.4f, h * 0.78f, w * 0.52f, 0.50f)
            softBlob(Color(0xFF0EA5E9), w * 0.62f - p * 0.2f, h * 1.0f, w * 0.62f, 0.42f)
        }
        WallpaperStyle.EMBER -> {
            drawRect(Color(0xFF150806))
            softBlob(Color(0xFFFF6A1A), w * 0.16f + p, h * 0.16f, w * 0.86f, 0.82f)
            softBlob(Color(0xFFFFC857), w * 0.92f - p * 0.5f, h * 0.20f, w * 0.62f, 0.70f)
            softBlob(Color(0xFFE11D48), w * 0.90f + p * 0.4f, h * 0.62f, w * 0.74f, 0.68f)
            softBlob(Color(0xFF6D28D9), w * 0.12f - p * 0.3f, h * 0.86f, w * 0.80f, 0.62f)
            softBlob(Color(0xFFFF9F43), w * 0.50f, h * 0.50f, w * 0.58f, 0.30f)
        }
        WallpaperStyle.DUSK -> {
            drawRect(Color(0xFF0A0618))
            softBlob(Color(0xFF7C3AED), w * 0.18f + p, h * 0.22f, w * 0.82f, 0.80f)
            softBlob(Color(0xFFEC4899), w * 0.92f - p * 0.5f, h * 0.26f, w * 0.72f, 0.72f)
            softBlob(Color(0xFF3B82F6), w * 0.86f + p * 0.4f, h * 0.78f, w * 0.74f, 0.64f)
            softBlob(Color(0xFFF59E0B), w * 0.10f - p * 0.3f, h * 0.84f, w * 0.56f, 0.46f)
            softBlob(Color(0xFFA855F7), w * 0.48f, h * 0.52f, w * 0.58f, 0.36f)
        }
        WallpaperStyle.LAGOON -> {
            drawRect(Color(0xFF031319))
            softBlob(Color(0xFF0EA5E9), w * 0.14f + p, h * 0.18f, w * 0.82f, 0.78f)
            softBlob(Color(0xFF14B8A6), w * 0.94f - p * 0.5f, h * 0.34f, w * 0.72f, 0.72f)
            softBlob(Color(0xFF6366F1), w * 0.84f + p * 0.4f, h * 0.82f, w * 0.78f, 0.62f)
            softBlob(Color(0xFFF0ABFC), w * 0.12f - p * 0.3f, h * 0.84f, w * 0.58f, 0.42f)
            softBlob(Color(0xFF22D3EE), w * 0.50f, h * 0.50f, w * 0.56f, 0.34f)
        }
        else -> Unit
    }

    // Flowing glass ribbons
    val ribbon1 = Path().apply {
        moveTo(-w * 0.15f + p, h * 0.70f)
        cubicTo(w * 0.20f + p, h * 0.44f, w * 0.42f + p, h * 0.82f, w * 0.72f + p, h * 0.52f)
        cubicTo(w * 0.92f + p, h * 0.32f, w * 1.06f + p, h * 0.42f, w * 1.18f + p, h * 0.30f)
    }
    drawPath(
        ribbon1,
        brush = Brush.linearGradient(
            listOf(Color.Transparent, Color.White.copy(alpha = 0.22f), Color.White.copy(alpha = 0.06f), Color.Transparent),
            start = Offset(0f, h * 0.4f),
            end = Offset(w, h * 0.6f),
        ),
        style = Stroke(width = 1.6.dp.toPx(), cap = StrokeCap.Round),
    )
    val ribbon2 = Path().apply {
        moveTo(-w * 0.10f - p, h * 0.84f)
        cubicTo(w * 0.24f - p, h * 0.68f, w * 0.50f - p, h * 0.92f, w * 0.82f - p, h * 0.66f)
        cubicTo(w * 0.98f - p, h * 0.52f, w * 1.05f - p, h * 0.55f, w * 1.20f - p, h * 0.44f)
    }
    drawPath(
        ribbon2,
        brush = Brush.linearGradient(
            listOf(Color.Transparent, Color.White.copy(alpha = 0.12f), Color.Transparent),
            start = Offset(0f, h * 0.6f),
            end = Offset(w, h * 0.8f),
        ),
        style = Stroke(width = 1.0.dp.toPx(), cap = StrokeCap.Round),
    )
    // A soft arc of warm brand light
    val arc = Path().apply {
        moveTo(w * 0.55f, -h * 0.04f + p)
        cubicTo(w * 0.98f, h * 0.12f + p, w * 1.02f, h * 0.38f + p, w * 1.08f, h * 0.62f + p)
    }
    drawPath(
        arc,
        brush = Brush.linearGradient(
            listOf(Color.Transparent, Color(0xFFFFD6A1).copy(alpha = 0.20f), Color.Transparent),
        ),
        style = Stroke(width = 1.2.dp.toPx(), cap = StrokeCap.Round),
    )

    // Deterministic star dust
    for (i in 0 until 32) {
        val x = (((i * 73 + 17) % 100) / 100f) * w
        val y = (((i * 37 + 11) % 58) / 100f) * h
        val radius = (1.0f + (i % 3) * 0.55f) * unit
        val alpha = 0.10f + ((i * 7) % 5) * 0.035f
        drawCircle(Color.White.copy(alpha = alpha), radius = radius, center = Offset(x, y))
    }
}

/** Common display helpers. */
fun compactCount(count: Int): String = if (count > 99) "99+" else count.toString()

fun amountText(prefix: String, value: String, size: TextUnit, color: Color = Color.White): TextStyle =
    TextStyle(fontFamily = ZenFont, fontWeight = FontWeight.Bold, fontSize = size, color = color)

@Composable
fun zenDp(value: Float): Dp = value.dp

@Composable
fun rememberZenDensity(): Float = LocalDensity.current.density

@Suppress("unused")
private val unusedSize = Size.Zero
