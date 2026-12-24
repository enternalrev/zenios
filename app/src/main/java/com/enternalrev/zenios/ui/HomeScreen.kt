package com.enternalrev.zenios.ui

import android.text.format.DateFormat
import androidx.compose.animation.animateContentSize
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.pager.HorizontalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.Cloud
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shadow
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalHapticFeedback
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.enternalrev.zenios.LauncherViewModel
import com.enternalrev.zenios.model.AppEntry
import com.enternalrev.zenios.model.WeatherState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.distinctUntilChanged
import java.time.LocalDateTime
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlin.math.ceil

@Composable
fun HomeScreen(
    vm: LauncherViewModel,
    onRequestLocation: () -> Unit,
    onParallaxChange: (Float) -> Unit,
    modifier: Modifier = Modifier,
) {
    val haptics = LocalHapticFeedback.current
    var dragTotal by remember { mutableStateOf(0f) }

    Box(
        modifier = modifier
            .fillMaxSize()
            .statusBarsPadding()
            .navigationBarsPadding()
            .pointerInputSwipeDown(
                onStart = { dragTotal = 0f },
                onDrag = { amount -> if (amount > 0f) dragTotal += amount },
                onEnd = {
                    if (dragTotal > 64f) {
                        haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                        vm.openSearch()
                    }
                    dragTotal = 0f
                },
            )
    ) {
        Column(Modifier.fillMaxSize()) {
            HomeTopBar(vm)
            Spacer(Modifier.height(4.dp))
            ClockWeatherHero(vm, onRequestLocation)
            Spacer(Modifier.height(6.dp))
            Box(Modifier.weight(1f).fillMaxWidth()) {
                when {
                    vm.appsLoading -> HomeLoading()
                    vm.homeApps.isEmpty() -> EmptyHome(vm)
                    else -> HomePager(vm, onParallaxChange)
                }
            }
            HomeBottomArea(vm)
        }
    }
}

private fun Modifier.pointerInputSwipeDown(
    onStart: () -> Unit,
    onDrag: (Float) -> Unit,
    onEnd: () -> Unit,
): Modifier = this.then(
    Modifier.pointerInput(Unit) {
        detectVerticalDragGestures(
            onDragStart = { onStart() },
            onDragCancel = { onEnd() },
            onDragEnd = { onEnd() },
            onVerticalDrag = { change, dragAmount ->
                if (dragAmount > 0f && change.position.y < size.height * 0.72f) {
                    onDrag(dragAmount)
                    change.consume()
                }
            },
        )
    }
)

@Composable
private fun HomeTopBar(vm: LauncherViewModel) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(
            modifier = Modifier
                .glass(RoundedCornerShape(50), elevated = false)
                .padding(start = 6.dp, end = 13.dp, top = 5.dp, bottom = 5.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            ZenLogo(size = 28.dp)
            Text(
                text = "Zenios",
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.2).sp,
            )
            Box(Modifier.size(3.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.4f)))
            Text(
                text = "Liquid Glass",
                color = Color.White.copy(alpha = 0.64f),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            GlassIconButton(
                icon = Icons.Rounded.Search,
                contentDescription = "Search apps",
                onClick = { vm.openSearch() },
                size = 42.dp,
                iconSize = 19.dp,
            )
            Box(
                modifier = Modifier
                    .size(42.dp)
                    .glass(CircleShape, elevated = false)
                    .clickable(role = Role.Button) { vm.openSettings() }
                    .padding(4.dp),
                contentAlignment = Alignment.Center,
            ) {
                CreatorAvatar(size = 32.dp)
            }
        }
    }
}

@Composable
private fun rememberClock(): LocalDateTime {
    var now by remember { mutableStateOf(LocalDateTime.now()) }
    LaunchedEffect(Unit) {
        while (true) {
            now = LocalDateTime.now()
            delay(1000)
        }
    }
    return now
}

@Composable
private fun ClockWeatherHero(vm: LauncherViewModel, onRequestLocation: () -> Unit) {
    val now = rememberClock()
    val context = LocalContext.current
    val is24 = remember { DateFormat.is24HourFormat(context) }
    val timeText = now.format(DateTimeFormatter.ofPattern(if (is24) "HH:mm" else "h:mm", Locale.getDefault()))
    val amPm = if (is24) "" else now.format(DateTimeFormatter.ofPattern("a", Locale.getDefault()))
    val dateText = now.format(DateTimeFormatter.ofPattern("EEEE, d MMMM", Locale.getDefault()))

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(top = 6.dp, bottom = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(
                text = timeText,
                color = Color.White,
                fontSize = 64.sp,
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-2.8).sp,
                lineHeight = 66.sp,
                style = TextStyle(
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.28f),
                        offset = androidx.compose.ui.geometry.Offset(0f, 5f),
                        blurRadius = 18f,
                    )
                ),
            )
            if (amPm.isNotBlank()) {
                Text(
                    text = amPm,
                    color = Color.White.copy(alpha = 0.72f),
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    modifier = Modifier.padding(start = 6.dp, bottom = 11.dp),
                )
            }
        }
        Text(
            text = dateText,
            color = Color.White.copy(alpha = 0.78f),
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
            letterSpacing = 0.1.sp,
        )
        Spacer(Modifier.height(12.dp))
        WeatherPill(vm, onRequestLocation)
    }
}

@Composable
private fun WeatherPill(vm: LauncherViewModel, onRequestLocation: () -> Unit) {
    val state = vm.weather
    val shape = RoundedCornerShape(50)
    val base = Modifier
        .glass(shape, elevated = false)
        .animateContentSize(spring(dampingRatio = 0.8f, stiffness = 400f))
    when (state) {
        is WeatherState.Ready -> Row(
            modifier = base
                .clickable(role = Role.Button) { vm.refreshWeather() }
                .padding(horizontal = 15.dp, vertical = 9.dp)
                .widthIn(max = 330.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(
                imageVector = weatherIconFor(state.code, state.isDay),
                contentDescription = weatherLabel(state.code),
                tint = LocalZenStyle.current.c3,
                modifier = Modifier.size(18.dp),
            )
            Text("${state.tempC}°", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold)
            Box(Modifier.width(1.dp).height(15.dp).background(Color.White.copy(alpha = 0.24f)))
            Text(
                text = "${weatherLabel(state.code)} · ${state.city}",
                color = Color.White.copy(alpha = 0.86f),
                fontSize = 12.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        WeatherState.NeedsPermission -> Row(
            modifier = base
                .clickable(role = Role.Button) { onRequestLocation() }
                .padding(horizontal = 15.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(Icons.Rounded.LocationOn, contentDescription = null, tint = LocalZenStyle.current.c3, modifier = Modifier.size(18.dp))
            Text("Enable local weather", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            Text("Tap to allow", color = Color.White.copy(alpha = 0.58f), fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
        }

        WeatherState.Loading -> Row(
            modifier = base.padding(horizontal = 15.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            CircularProgressIndicator(
                modifier = Modifier.size(15.dp),
                strokeWidth = 2.dp,
                color = LocalZenStyle.current.c3,
            )
            Text("Checking the sky…", color = Color.White.copy(alpha = 0.82f), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }

        is WeatherState.Error -> Row(
            modifier = base
                .clickable(role = Role.Button) { vm.refreshWeather() }
                .padding(horizontal = 15.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(Icons.Rounded.Cloud, contentDescription = null, tint = LocalZenStyle.current.c3, modifier = Modifier.size(18.dp))
            Text("Weather offline · Tap to retry", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }

        WeatherState.Disabled -> Row(
            modifier = base
                .clickable(role = Role.Button) { vm.openSettings() }
                .padding(horizontal = 15.dp, vertical = 9.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Icon(Icons.Rounded.Cloud, contentDescription = null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(18.dp))
            Text("Weather off · Turn on in Settings", color = Color.White.copy(alpha = 0.82f), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun HomeLoading() {
    Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier
                .glass(RoundedCornerShape(28.dp))
                .padding(horizontal = 28.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            CircularProgressIndicator(modifier = Modifier.size(26.dp), strokeWidth = 2.5.dp, color = LocalZenStyle.current.c3)
            Text("Waking up your apps…", color = Color.White.copy(alpha = 0.82f), fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
        }
    }
}

@Composable
private fun EmptyHome(vm: LauncherViewModel) {
    Box(Modifier.fillMaxSize().padding(horizontal = 34.dp), contentAlignment = Alignment.Center) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .glass(RoundedCornerShape(30.dp))
                .padding(horizontal = 24.dp, vertical = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            Box(
                Modifier.size(52.dp).clip(RoundedCornerShape(18.dp)).background(LocalZenStyle.current.softAccentBrush),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Apps, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
            }
            Text("Your Home is clear", color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold)
            Text(
                "Every app is still safe in your App Library. Add apps back any time from there.",
                color = Color.White.copy(alpha = 0.68f),
                fontSize = 13.sp,
                textAlign = TextAlign.Center,
                lineHeight = 19.sp,
            )
            Spacer(Modifier.height(2.dp))
            GlassPillButton(text = "Open App Library", onClick = { vm.openLibrary() }, prominent = true)
        }
    }
}

@Composable
private fun HomePager(vm: LauncherViewModel, onParallaxChange: (Float) -> Unit) {
    val apps = vm.homeApps
    val columns = vm.prefs.gridColumns
    val shape = vm.prefs.iconShape
    val scale = vm.prefs.iconScale
    val showLabels = vm.prefs.showLabels

    BoxWithConstraints(Modifier.fillMaxSize()) {
        val cellHeight = if (showLabels) 86.dp else 72.dp
        val rows = ((maxHeight - 2.dp) / cellHeight).toInt().coerceIn(2, 6)
        val perPage = (columns * rows).coerceAtLeast(1)
        val pages = ceil(apps.size / perPage.toFloat()).toInt().coerceAtLeast(1)
        val pagerState = rememberPagerState(initialPage = 0, pageCount = { pages })

        LaunchedEffect(pages) {
            if (pagerState.currentPage >= pages) pagerState.scrollToPage(pages - 1)
        }
        LaunchedEffect(pagerState) {
            snapshotFlow { pagerState.currentPage + pagerState.currentPageOffsetFraction }
                .distinctUntilChanged()
                .collect { onParallaxChange(it) }
        }

        Column(Modifier.fillMaxSize()) {
            HorizontalPager(
                state = pagerState,
                modifier = Modifier.weight(1f).fillMaxWidth(),
                contentPadding = PaddingValues(horizontal = 12.dp),
                pageSpacing = 10.dp,
                beyondViewportPageCount = 1,
            ) { page ->
                val pageApps = apps.drop(page * perPage).take(perPage)
                Column(
                    modifier = Modifier.fillMaxSize().padding(horizontal = 4.dp),
                    verticalArrangement = Arrangement.Top,
                ) {
                    for (row in 0 until rows) {
                        Row(
                            modifier = Modifier.fillMaxWidth().height(cellHeight),
                            verticalAlignment = Alignment.Top,
                        ) {
                            for (col in 0 until columns) {
                                val app = pageApps.getOrNull(row * columns + col)
                                Box(
                                    modifier = Modifier.weight(1f).fillMaxHeight(),
                                    contentAlignment = Alignment.TopCenter,
                                ) {
                                    if (app != null) {
                                        HomeAppItem(
                                            vm = vm,
                                            app = app,
                                            iconShape = shape,
                                            iconScale = scale,
                                            showLabel = showLabels,
                                            iconSize = 54.dp,
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            PageDots(count = pages, current = pagerState.currentPage)
            Spacer(Modifier.height(8.dp))
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun HomeAppItem(
    vm: LauncherViewModel,
    app: AppEntry,
    iconShape: String,
    iconScale: Float,
    showLabel: Boolean,
    iconSize: Dp,
) {
    val haptics = LocalHapticFeedback.current
    val interaction = remember { MutableInteractionSource() }
    val pressed by interaction.collectIsPressedAsState()
    val scale by animateFloatAsState(if (pressed) 0.88f else 1f, spring(dampingRatio = 0.62f, stiffness = 620f), label = "appPress")
    val label = vm.labelFor(app)
    val iconUri = vm.customIconFor(app)

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .combinedClickable(
                interactionSource = interaction,
                indication = null,
                onClick = { vm.openApp(app) },
                onLongClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    vm.selectedApp = app
                },
            )
            .padding(top = 4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        AppIconView(
            app = app,
            iconUri = iconUri,
            iconShape = iconShape,
            size = (iconSize.value * iconScale).dp,
            modifier = Modifier.graphicsLayer {
                scaleX = scale
                scaleY = scale
            },
        )
        if (showLabel) {
            Spacer(Modifier.height(5.dp))
            Text(
                text = label,
                color = Color.White,
                fontSize = 11.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                textAlign = TextAlign.Center,
                style = TextStyle(
                    shadow = Shadow(
                        color = Color.Black.copy(alpha = 0.62f),
                        offset = androidx.compose.ui.geometry.Offset(0f, 1.5f),
                        blurRadius = 5f,
                    )
                ),
                modifier = Modifier.fillMaxWidth().padding(horizontal = 2.dp),
            )
        }
    }
}

@Composable
private fun PageDots(count: Int, current: Int) {
    Row(
        modifier = Modifier
            .padding(top = 2.dp)
            .glass(RoundedCornerShape(50), elevated = false)
            .padding(horizontal = 10.dp, vertical = 7.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(5.dp),
    ) {
        for (i in 0 until count.coerceAtMost(14)) {
            val active = i == current
            val width by animateDpAsState(if (active) 18.dp else 6.dp, spring(dampingRatio = 0.7f, stiffness = 500f), label = "dot")
            Box(
                Modifier
                    .size(width = width, height = 6.dp)
                    .clip(RoundedCornerShape(50))
                    .then(
                        if (active) Modifier.background(LocalZenStyle.current.accentBrush)
                        else Modifier.background(Color.White.copy(alpha = 0.36f))
                    )
            )
        }
    }
}

@Composable
private fun HomeBottomArea(vm: LauncherViewModel) {
    Column(
        modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(44.dp)
                .glass(RoundedCornerShape(50), elevated = false)
                .clickable(role = Role.Button) { vm.openSearch() }
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.Search, contentDescription = null, tint = Color.White.copy(alpha = 0.72f), modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(8.dp))
            Text("Search apps", color = Color.White.copy(alpha = 0.72f), fontSize = 13.sp, fontWeight = FontWeight.Medium)
            Spacer(Modifier.weight(1f))
            Text("Swipe down", color = Color.White.copy(alpha = 0.42f), fontSize = 10.5.sp, fontWeight = FontWeight.SemiBold)
        }
        Spacer(Modifier.height(10.dp))
        Dock(vm)
        Spacer(Modifier.height(4.dp))
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun Dock(vm: LauncherViewModel) {
    val dockApps = vm.dockApps
    val iconShape = vm.prefs.iconShape
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .glass(RoundedCornerShape(34.dp))
            .padding(horizontal = 10.dp, vertical = 11.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (dockApps.isEmpty()) {
            Text("Long-press apps to build your dock", color = Color.White.copy(alpha = 0.55f), fontSize = 12.sp, fontWeight = FontWeight.Medium)
        }
        dockApps.forEach { app ->
            val haptics = LocalHapticFeedback.current
            val interaction = remember(app.key) { MutableInteractionSource() }
            val pressed by interaction.collectIsPressedAsState()
            val scale by animateFloatAsState(if (pressed) 0.86f else 1f, spring(dampingRatio = 0.62f, stiffness = 640f), label = "dockPress")
            Box(
                modifier = Modifier
                    .weight(1f)
                    .combinedClickable(
                        interactionSource = interaction,
                        indication = null,
                        onClick = { vm.openApp(app) },
                        onLongClick = {
                            haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                            vm.selectedApp = app
                        },
                    ),
                contentAlignment = Alignment.Center,
            ) {
                AppIconView(
                    app = app,
                    iconUri = vm.customIconFor(app),
                    iconShape = iconShape,
                    size = 52.dp,
                    modifier = Modifier.graphicsLayer {
                        scaleX = scale
                        scaleY = scale
                    },
                )
            }
        }
        if (dockApps.isNotEmpty() && dockApps.size < 4) {
            repeat(4 - dockApps.size) { Spacer(Modifier.weight(1f)) }
        }
    }
}
