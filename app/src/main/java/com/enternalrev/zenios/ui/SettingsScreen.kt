package com.enternalrev.zenios.ui

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.BugReport
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Code
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocationOn
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VolumeDown
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.enternalrev.zenios.LauncherViewModel
import com.enternalrev.zenios.VolumeSlot
import com.enternalrev.zenios.model.Accent
import com.enternalrev.zenios.model.VolumeAction
import com.enternalrev.zenios.model.WallpaperStyle
import com.enternalrev.zenios.model.ZenTheme
import com.enternalrev.zenios.util.DeviceControls
import kotlin.math.roundToInt

const val ZENIOS_REPO = "https://github.com/enternalrev/zenios"
const val ZENIOS_ISSUES = "https://github.com/enternalrev/zenios/issues"
const val ZENIOS_CREATOR = "https://github.com/enternalrev"
const val MRIOS_INSPIRATION = "https://github.com/Rakshittips/MRiOS-Launcher"
const val VOLUME_ISSUE = "https://github.com/anthropics/claude-code/issues/110748"

@Composable
fun SettingsScreen(
    vm: LauncherViewModel,
    onRequestLocation: () -> Unit,
    onPickWallpaper: () -> Unit,
    onSetDefault: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val context = LocalContext.current
    val prefs = vm.prefs
    vm.systemTick // re-read system grants whenever the launcher resumes

    BackHandler(enabled = true) { vm.goHome() }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF06050C).copy(alpha = 0.58f))
            .statusBarsPadding()
            .navigationBarsPadding(),
    ) {
        // Header
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GlassIconButton(Icons.Rounded.ArrowBack, "Back to Home", onClick = { vm.goHome() })
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Settings", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp)
                Text("Shape your Zenios", color = Color.White.copy(alpha = 0.58f), fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
            }
            ZenLogo(size = 38.dp)
        }

        LazyColumn(
            modifier = Modifier.fillMaxSize(),
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 6.dp, bottom = 36.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
        ) {
            // ---------------- Profile / Builder card ----------------
            item(key = "profile") { BuilderCard() }

            // ---------------- Appearance ----------------
            item(key = "appearance-head") { SectionHeader("Appearance", "Themes, colours and wallpaper") }
            item(key = "preview") { AppearancePreview(vm) }
            item(key = "theme") {
                SettingBlock {
                    SettingTitle("Glass theme")
                    Segmented(
                        options = ZenTheme.entries.map { it.title },
                        selected = ZenTheme.from(prefs.theme).ordinal,
                        onSelect = { vm.setTheme(ZenTheme.entries[it].id) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(14.dp))
                    SettingTitle("Accent glow")
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                    ) {
                        Accent.entries.forEach { accent ->
                            val active = prefs.accent == accent.id
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .clip(RoundedCornerShape(18.dp))
                                    .background(if (active) Color.White.copy(alpha = 0.09f) else Color.Transparent)
                                    .clickable(role = Role.RadioButton) { vm.setAccent(accent.id) }
                                    .padding(vertical = 8.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(6.dp),
                            ) {
                                Box(contentAlignment = Alignment.Center) {
                                    Box(
                                        Modifier
                                            .size(42.dp)
                                            .border(
                                                width = if (active) 2.dp else 1.dp,
                                                brush = if (active) Brush.linearGradient(listOf(Color.White, Color(accent.c3)))
                                                else Brush.linearGradient(listOf(Color.White.copy(alpha = 0.25f), Color.White.copy(alpha = 0.08f))),
                                                shape = CircleShape,
                                            )
                                            .padding(4.dp)
                                            .clip(CircleShape)
                                            .background(Brush.linearGradient(listOf(Color(accent.c1), Color(accent.c2))))
                                    )
                                    if (active) {
                                        Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = Color(0xFF1B1002), modifier = Modifier.size(17.dp))
                                    }
                                }
                                Text(
                                    text = accent.title,
                                    color = if (active) Color.White else Color.White.copy(alpha = 0.62f),
                                    fontSize = 11.5.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                )
                            }
                        }
                    }
                }
            }
            item(key = "wallpaper") {
                SettingBlock {
                    SettingTitle("Wallpaper")
                    Spacer(Modifier.height(10.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        items(WallpaperStyle.entries.toList(), key = { it.id }) { style ->
                            val active = prefs.wallpaper == style.id
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Box {
                                    WallpaperThumb(
                                        style = style,
                                        custom = vm.customWallpaper,
                                        modifier = Modifier
                                            .size(width = 88.dp, height = 132.dp)
                                            .border(
                                                width = if (active) 2.dp else 1.dp,
                                                color = if (active) LocalZenStyle.current.c3 else Color.White.copy(alpha = 0.14f),
                                                shape = RoundedCornerShape(22.dp),
                                            )
                                            .clip(RoundedCornerShape(22.dp))
                                            .clickable(role = Role.RadioButton) { vm.setWallpaper(style.id) },
                                    )
                                    if (active) {
                                        Box(
                                            Modifier
                                                .align(Alignment.TopEnd)
                                                .padding(6.dp)
                                                .size(22.dp)
                                                .clip(CircleShape)
                                                .background(LocalZenStyle.current.accentBrush),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            Icon(Icons.Rounded.Check, contentDescription = "Selected", tint = Color(0xFF1B1002), modifier = Modifier.size(14.dp))
                                        }
                                    }
                                }
                                Spacer(Modifier.height(6.dp))
                                Text(
                                    text = style.title,
                                    color = if (active) Color.White else Color.White.copy(alpha = 0.62f),
                                    fontSize = 11.5.sp,
                                    fontWeight = if (active) FontWeight.Bold else FontWeight.Medium,
                                )
                            }
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        GlassChip(
                            text = if (prefs.customWallpaper == null) "Use your own photo" else "Change your photo",
                            selected = prefs.wallpaper == WallpaperStyle.CUSTOM.id,
                            icon = Icons.Rounded.Image,
                            onClick = onPickWallpaper,
                        )
                        if (prefs.wallpaper == WallpaperStyle.CUSTOM.id) {
                            Box(
                                Modifier
                                    .size(34.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.08f))
                                    .clickable(role = Role.Button) { vm.setWallpaper(WallpaperStyle.AURORA.id) },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.RestartAlt, contentDescription = "Back to Aurora", tint = Color.White.copy(alpha = 0.75f), modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                    if (prefs.customWallpaper != null) {
                        Spacer(Modifier.height(6.dp))
                        Text(
                            "Your photo gets a soft dark veil so icons and glass stay readable.",
                            color = Color.White.copy(alpha = 0.46f),
                            fontSize = 11.5.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                }
            }
            item(key = "icons") {
                SettingBlock {
                    SettingTitle("Icon shape")
                    Segmented(
                        options = listOf("Squircle", "Circle", "Rounded"),
                        selected = when (prefs.iconShape) {
                            "circle" -> 1
                            "rounded" -> 2
                            else -> 0
                        },
                        onSelect = { vm.setIconShape(listOf("squircle", "circle", "rounded")[it]) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(14.dp))
                    SettingTitle("Icon size  ·  ${(prefs.iconScale * 100).roundToInt()}%")
                    Spacer(Modifier.height(8.dp))
                    ZenSlider(
                        value = ((prefs.iconScale - 0.85f) / 0.30f).coerceIn(0f, 1f),
                        onValueChange = { vm.setIconScale(0.85f + it * 0.30f) },
                        onValueChangeFinished = { },
                        icon = Icons.Rounded.Apps,
                        trailingText = "${(prefs.iconScale * 100).roundToInt()}%",
                    )
                    Spacer(Modifier.height(14.dp))
                    SettingTitle("Home grid")
                    Segmented(
                        options = listOf("4 columns", "5 columns"),
                        selected = if (prefs.gridColumns == 5) 1 else 0,
                        onSelect = { vm.setGridColumns(if (it == 0) 4 else 5) },
                        modifier = Modifier.fillMaxWidth(),
                    )
                    Spacer(Modifier.height(14.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("App labels", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text("Show names under Home icons", color = Color.White.copy(alpha = 0.52f), fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
                        }
                        ZenToggle(checked = prefs.showLabels, onCheckedChange = { vm.setShowLabels(it) })
                    }
                }
            }

            // ---------------- Volume keys ----------------
            item(key = "volume-head") { SectionHeader("Volume buttons", "Inspired by a community feature request for volume-key actions") }
            item(key = "volume") { VolumeKeysCard(vm) }

            // ---------------- Zen Center & permissions ----------------
            item(key = "zen-head") { SectionHeader("Zen Center & access", "Small permissions that unlock quick controls") }
            item(key = "zen") {
                SettingBlock {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Weather on Home", color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
                            Text("Local conditions from Open-Meteo. No key, no tracking.", color = Color.White.copy(alpha = 0.52f), fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
                        }
                        ZenToggle(checked = prefs.weatherEnabled, onCheckedChange = { vm.setWeatherEnabled(it) })
                    }
                    if (prefs.weatherEnabled && !DeviceControls.hasLocationPermission(context)) {
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                            GlassChip(text = "Allow location", selected = false, icon = Icons.Rounded.LocationOn, onClick = onRequestLocation)
                            Text("Used only to look up your local forecast.", color = Color.White.copy(alpha = 0.46f), fontSize = 11.sp, fontWeight = FontWeight.Medium, modifier = Modifier.weight(1f))
                        }
                    }
                    Spacer(Modifier.height(12.dp))
                    PermissionRow(
                        icon = Icons.Rounded.Notifications,
                        title = "Do Not Disturb access",
                        subtitle = "Lets Zenios flip Ring / Silent and lets the key shortcut work.",
                        granted = DeviceControls.canToggleSilent(context),
                        actionLabel = "Allow",
                        onAction = { DeviceControls.openSilentAccess(context) },
                    )
                    Spacer(Modifier.height(8.dp))
                    PermissionRow(
                        icon = Icons.Rounded.WbSunny,
                        title = "Modify system settings",
                        subtitle = "Saves brightness from Zen Center to the whole system.",
                        granted = DeviceControls.canWriteSettings(context),
                        actionLabel = "Allow",
                        onAction = { vm.openWriteSettings() },
                    )
                    Spacer(Modifier.height(8.dp))
                    PermissionRow(
                        icon = Icons.Rounded.Home,
                        title = "Default Home app",
                        subtitle = "Press Home to always land on Zenios.",
                        granted = vm.isDefaultLauncher,
                        actionLabel = "Set default",
                        onAction = onSetDefault,
                    )
                }
            }

            // ---------------- Apps ----------------
            item(key = "apps-head") { SectionHeader("Your apps", "Dock, hidden apps and resets") }
            item(key = "hidden") {
                var expanded by remember { mutableStateOf(false) }
                val hidden = vm.hiddenApps
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .glass(RoundedCornerShape(26.dp))
                        .padding(14.dp),
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable(role = Role.Button) { expanded = !expanded }
                            .padding(vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            Modifier.size(38.dp).clip(RoundedCornerShape(13.dp)).background(LocalZenStyle.current.softAccentBrush),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(Icons.Rounded.Lock, contentDescription = null, tint = Color.White, modifier = Modifier.size(19.dp))
                        }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Hidden apps", color = Color.White, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold)
                            Text(
                                if (hidden.isEmpty()) "Nothing hidden right now" else "${hidden.size} app${if (hidden.size == 1) "" else "s"} tucked away",
                                color = Color.White.copy(alpha = 0.54f),
                                fontSize = 11.5.sp,
                                fontWeight = FontWeight.Medium,
                            )
                        }
                        Icon(
                            if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                            contentDescription = if (expanded) "Collapse" else "Expand",
                            tint = Color.White.copy(alpha = 0.6f),
                            modifier = Modifier.size(22.dp),
                        )
                    }
                    AnimatedVisibility(visible = expanded) {
                        Column(Modifier.padding(top = 10.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                            if (hidden.isEmpty()) {
                                Text(
                                    "Long-press any app on Home or in the Library, then tap “Hide app”. It stays here until you unhide it.",
                                    color = Color.White.copy(alpha = 0.54f),
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Medium,
                                    lineHeight = 18.sp,
                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 4.dp),
                                )
                            } else {
                                hidden.forEach { app ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(18.dp))
                                            .background(Color.White.copy(alpha = 0.055f))
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        AppIconView(
                                            app = app,
                                            iconUri = vm.customIconFor(app),
                                            iconShape = "rounded",
                                            size = 36.dp,
                                        )
                                        Spacer(Modifier.width(10.dp))
                                        Text(
                                            vm.labelFor(app),
                                            color = Color.White,
                                            fontSize = 13.5.sp,
                                            fontWeight = FontWeight.SemiBold,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis,
                                            modifier = Modifier.weight(1f),
                                        )
                                        GlassChip(
                                            text = "Unhide",
                                            selected = false,
                                            icon = Icons.Rounded.Visibility,
                                            onClick = { vm.unhideApp(app) },
                                        )
                                    }
                                }
                            }
                        }
                    }
                }
            }
            item(key = "app-actions") {
                SettingBlock(padding = 8.dp) {
                    ActionRow(Icons.Rounded.Home, "Restore all apps to Home", "Bring back apps kept in Library only") { vm.restoreAllToHome() }
                    ActionRow(Icons.Rounded.RestartAlt, "Reset dock", "Go back to Zenios' suggested dock") { vm.resetDock() }
                    ActionRow(Icons.Rounded.Palette, "Reset names & icons", "Restore every original app name and icon") { vm.clearCustomizations() }
                }
            }

            // ---------------- About ----------------
            item(key = "about-head") { SectionHeader("About Zenios", "Version, source and the people behind it") }
            item(key = "about") {
                SettingBlock {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ZenLogo(size = 46.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Zenios", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.ExtraBold)
                            Text("Liquid Glass launcher · v1.0.0", color = Color.White.copy(alpha = 0.56f), fontSize = 12.sp, fontWeight = FontWeight.Medium)
                        }
                        Row(
                            modifier = Modifier
                                .clip(RoundedCornerShape(50))
                                .background(Color.White.copy(alpha = 0.08f))
                                .padding(horizontal = 10.dp, vertical = 6.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(5.dp),
                        ) {
                            Icon(Icons.Rounded.Shield, contentDescription = null, tint = LocalZenStyle.current.c3, modifier = Modifier.size(14.dp))
                            Text("No ads", color = Color.White.copy(alpha = 0.86f), fontSize = 11.sp, fontWeight = FontWeight.Bold)
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    Text(
                        "No advertising SDKs, no analytics, no accounts and no payment walls. Your preferences never leave this device.",
                        color = Color.White.copy(alpha = 0.58f),
                        fontSize = 12.5.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 18.sp,
                    )
                    Spacer(Modifier.height(6.dp))
                    AboutLinkRow("Source code on GitHub", "enternalrev/zenios") { DeviceControls.openUrl(context, ZENIOS_REPO) }
                    AboutLinkRow("Report an idea or bug", "GitHub Issues") { DeviceControls.openUrl(context, ZENIOS_ISSUES) }
                    AboutLinkRow("Volume-key actions request", "Community issue #110748") { DeviceControls.openUrl(context, VOLUME_ISSUE) }
                    AboutLinkRow("Inspired by", "MRiOS Launcher by Rakshittips") { DeviceControls.openUrl(context, MRIOS_INSPIRATION) }
                }
            }
            item(key = "footer") {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(4.dp),
                ) {
                    Text("Crafted with care by enternalrev", color = Color.White.copy(alpha = 0.52f), fontSize = 12.sp, fontWeight = FontWeight.SemiBold)
                    Text(
                        "Weather by Open-Meteo  ·  Typeface Plus Jakarta Sans (OFL)",
                        color = Color.White.copy(alpha = 0.34f),
                        fontSize = 10.5.sp,
                        fontWeight = FontWeight.Medium,
                        textAlign = TextAlign.Center,
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------
// Building blocks
// ---------------------------------------------------------------------------

@Composable
private fun SectionHeader(title: String, subtitle: String) {
    Column(Modifier.padding(start = 6.dp, top = 14.dp, bottom = 2.dp)) {
        Text(title, color = Color.White, fontSize = 18.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.2).sp)
        Text(subtitle, color = Color.White.copy(alpha = 0.52f), fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
    }
}

@Composable
private fun SettingBlock(
    padding: androidx.compose.ui.unit.Dp = 16.dp,
    content: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .glass(RoundedCornerShape(28.dp))
            .padding(padding),
        content = content,
    )
}

@Composable
private fun SettingTitle(text: String) {
    Text(
        text = text,
        color = Color.White.copy(alpha = 0.60f),
        fontSize = 11.5.sp,
        fontWeight = FontWeight.Bold,
        letterSpacing = 0.3.sp,
        modifier = Modifier.padding(start = 2.dp, bottom = 8.dp),
    )
}

@Composable
private fun BuilderCard() {
    val context = LocalContext.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .glass(RoundedCornerShape(28.dp), accentTint = true)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        CreatorAvatar(size = 48.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text("enternalrev", color = Color.White, fontSize = 16.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text("Independent builder · Zenios", color = Color.White.copy(alpha = 0.60f), fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
        }
        Box(
            modifier = Modifier
                .size(40.dp)
                .glass(CircleShape, elevated = false)
                .clickable(role = Role.Button) { DeviceControls.openUrl(context, ZENIOS_CREATOR) },
            contentAlignment = Alignment.Center,
        ) {
            Icon(Icons.Rounded.Code, contentDescription = "enternalrev on GitHub", tint = Color.White, modifier = Modifier.size(19.dp))
        }
    }
}

@Composable
private fun AppearancePreview(vm: LauncherViewModel) {
    val prefs = vm.prefs
    val style = LocalZenStyle.current
    val shape = RoundedCornerShape(28.dp)
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(174.dp)
            .shadowCompat(shape)
            .clip(shape)
            .border(
                1.dp,
                Brush.verticalGradient(listOf(Color.White.copy(alpha = 0.40f), Color.White.copy(alpha = 0.08f))),
                shape,
            ),
    ) {
        ZenWallpaper(
            styleId = prefs.wallpaper,
            custom = vm.customWallpaper,
            modifier = Modifier.matchParentSize(),
        )
        Column(
            modifier = Modifier.fillMaxSize().padding(horizontal = 18.dp, vertical = 14.dp),
            verticalArrangement = Arrangement.SpaceBetween,
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(Modifier.weight(1f)) {
                    Text("9:41", color = Color.White, fontSize = 34.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-1.2).sp)
                    Text(
                        "Preview · ${ZenTheme.from(prefs.theme).title} · ${Accent.from(prefs.accent).title}",
                        color = Color.White.copy(alpha = 0.72f),
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold,
                    )
                }
                Row(
                    modifier = Modifier
                        .glass(RoundedCornerShape(50), elevated = false)
                        .padding(start = 6.dp, end = 11.dp, top = 5.dp, bottom = 5.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    ZenLogo(size = 22.dp)
                    Text("Zenios", color = Color.White, fontSize = 12.sp, fontWeight = FontWeight.Bold)
                }
            }
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                repeat(4) { index ->
                    val tint = when (index) {
                        0 -> style.c1
                        1 -> style.c2
                        2 -> Color.White.copy(alpha = 0.22f)
                        else -> style.c3
                    }
                    Box(
                        modifier = Modifier
                            .size(42.dp)
                            .clip(iconShapeFor(prefs.iconShape))
                            .background(
                                Brush.linearGradient(
                                    listOf(tint.copy(alpha = 0.92f), tint.copy(alpha = 0.50f))
                                )
                            )
                            .border(1.dp, Color.White.copy(alpha = 0.36f), iconShapeFor(prefs.iconShape)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(
                            Modifier
                                .size(16.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color.White.copy(alpha = 0.72f))
                        )
                    }
                }
                Spacer(Modifier.weight(1f))
                Row(
                    modifier = Modifier
                        .glass(RoundedCornerShape(50), elevated = false)
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                ) {
                    Icon(Icons.Rounded.VolumeUp, contentDescription = null, tint = style.c3, modifier = Modifier.size(16.dp))
                    Text("Vol keys", color = Color.White.copy(alpha = 0.86f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
    }
}

@Composable
private fun Modifier.shadowCompat(shape: androidx.compose.ui.graphics.Shape): Modifier =
    this.then(Modifier.shadow(12.dp, shape, clip = false, ambientColor = Color.Black.copy(alpha = 0.3f), spotColor = Color.Black.copy(alpha = 0.24f)))

@Composable
private fun ActionRow(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.08f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = Color.White.copy(alpha = 0.86f), modifier = Modifier.size(19.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 14.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Color.White.copy(alpha = 0.52f), fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
        }
    }
}

@Composable
private fun PermissionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    granted: Boolean,
    actionLabel: String,
    onAction: () -> Unit,
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .background(Color.White.copy(alpha = 0.055f))
            .padding(horizontal = 11.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(36.dp).clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.08f)),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = Color.White.copy(alpha = 0.86f), modifier = Modifier.size(19.dp))
        }
        Spacer(Modifier.width(11.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold)
            Text(subtitle, color = Color.White.copy(alpha = 0.50f), fontSize = 11.sp, fontWeight = FontWeight.Medium, lineHeight = 15.5.sp)
        }
        Spacer(Modifier.width(8.dp))
        if (granted) {
            Row(
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(LocalZenStyle.current.softAccentBrush)
                    .padding(horizontal = 10.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp),
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(13.dp))
                Text("On", color = Color.White, fontSize = 11.sp, fontWeight = FontWeight.Bold)
            }
        } else {
            GlassChip(text = actionLabel, selected = false, onClick = onAction)
        }
    }
}

@Composable
private fun AboutLinkRow(title: String, trailing: String, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 6.dp, vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(title, color = Color.White, fontSize = 13.5.sp, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
        Text(trailing, color = Color.White.copy(alpha = 0.54f), fontSize = 11.5.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        Spacer(Modifier.width(6.dp))
        Icon(Icons.Rounded.OpenInNew, contentDescription = null, tint = Color.White.copy(alpha = 0.5f), modifier = Modifier.size(15.dp))
    }
}

@Composable
private fun VolumeKeysCard(vm: LauncherViewModel) {
    val prefs = vm.prefs
    var expandedSlot by remember { mutableStateOf<VolumeSlot?>(null) }
    val context = LocalContext.current

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .glass(RoundedCornerShape(28.dp))
            .padding(14.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(
                Modifier.size(40.dp).clip(RoundedCornerShape(14.dp)).background(LocalZenStyle.current.softAccentBrush),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Tune, contentDescription = null, tint = Color.White, modifier = Modifier.size(21.dp))
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text("Volume-key shortcuts", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
                Text(
                    if (prefs.volumeShortcuts) "On · active on Home when no panel is open" else "Off · volume keys keep their normal job",
                    color = Color.White.copy(alpha = 0.56f),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
            ZenToggle(checked = prefs.volumeShortcuts, onCheckedChange = { vm.setVolumeShortcuts(it) })
        }

        AnimatedVisibility(visible = prefs.volumeShortcuts) {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    "Tap, or hold for about half a second. Both keys are remappable, and mapping a slot to “Nothing” leaves that press alone.",
                    color = Color.White.copy(alpha = 0.52f),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    lineHeight = 16.sp,
                    modifier = Modifier.padding(start = 3.dp, end = 3.dp, top = 2.dp),
                )
                VolumeSlot.entries.forEach { slot ->
                    val action = vm.volumeAction(slot)
                    val open = expandedSlot == slot
                    val isUp = slot == VolumeSlot.UP_SHORT || slot == VolumeSlot.UP_LONG
                    val long = slot == VolumeSlot.UP_LONG || slot == VolumeSlot.DOWN_LONG
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(20.dp))
                            .background(Color.White.copy(alpha = if (open) 0.09f else 0.055f)),
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable(role = Role.Button) { expandedSlot = if (open) null else slot },
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Row(
                                modifier = Modifier.padding(start = 12.dp, top = 11.dp, bottom = 11.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(
                                    imageVector = if (isUp) Icons.Rounded.VolumeUp else Icons.Rounded.VolumeDown,
                                    contentDescription = null,
                                    tint = Color.White.copy(alpha = 0.86f),
                                    modifier = Modifier.size(19.dp),
                                )
                                Spacer(Modifier.width(9.dp))
                                Column {
                                    Text(
                                        text = if (isUp) "Volume Up" else "Volume Down",
                                        color = Color.White.copy(alpha = 0.56f),
                                        fontSize = 10.5.sp,
                                        fontWeight = FontWeight.Bold,
                                        letterSpacing = 0.5.sp,
                                    )
                                    Text(
                                        text = if (long) "Long-press" else "Single press",
                                        color = Color.White,
                                        fontSize = 13.5.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                }
                            }
                            Spacer(Modifier.weight(1f))
                            Row(
                                modifier = Modifier
                                    .padding(end = 12.dp)
                                    .clip(RoundedCornerShape(50))
                                    .background(LocalZenStyle.current.softAccentBrush)
                                    .padding(horizontal = 11.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(5.dp),
                            ) {
                                Text(action.title, color = Color.White, fontSize = 11.5.sp, fontWeight = FontWeight.Bold, maxLines = 1)
                                Icon(
                                    if (open) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                    contentDescription = if (open) "Close options" else "Change action",
                                    tint = Color.White.copy(alpha = 0.8f),
                                    modifier = Modifier.size(16.dp),
                                )
                            }
                        }
                        AnimatedVisibility(visible = open) {
                            Column(Modifier.padding(start = 10.dp, end = 10.dp, bottom = 8.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                                VolumeAction.options.forEach { option ->
                                    val selected = option == action
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clip(RoundedCornerShape(14.dp))
                                            .background(if (selected) Color.White.copy(alpha = 0.10f) else Color.Transparent)
                                            .clickable(role = Role.RadioButton) {
                                                vm.setVolumeAction(slot, option)
                                                expandedSlot = null
                                            }
                                            .padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically,
                                    ) {
                                        Box(
                                            Modifier
                                                .size(18.dp)
                                                .clip(CircleShape)
                                                .border(1.5.dp, if (selected) LocalZenStyle.current.c3 else Color.White.copy(alpha = 0.3f), CircleShape),
                                            contentAlignment = Alignment.Center,
                                        ) {
                                            if (selected) {
                                                Box(Modifier.size(9.dp).clip(CircleShape).background(LocalZenStyle.current.c3))
                                            }
                                        }
                                        Spacer(Modifier.width(10.dp))
                                        Column(Modifier.weight(1f)) {
                                            Text(option.title, color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
                                            Text(option.blurb, color = Color.White.copy(alpha = 0.50f), fontSize = 11.sp, fontWeight = FontWeight.Medium)
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    GlassChip(
                        text = "Reset to defaults",
                        selected = false,
                        icon = Icons.Rounded.RestartAlt,
                        onClick = {
                            vm.setVolumeAction(VolumeSlot.UP_SHORT, VolumeAction.LIBRARY)
                            vm.setVolumeAction(VolumeSlot.UP_LONG, VolumeAction.SEARCH)
                            vm.setVolumeAction(VolumeSlot.DOWN_SHORT, VolumeAction.ZEN)
                            vm.setVolumeAction(VolumeSlot.DOWN_LONG, VolumeAction.SILENT)
                            expandedSlot = null
                        },
                    )
                    Spacer(Modifier.weight(1f))
                    Box(
                        modifier = Modifier
                            .size(36.dp)
                            .clip(CircleShape)
                            .background(Color.White.copy(alpha = 0.07f))
                            .clickable(role = Role.Button) { DeviceControls.openUrl(context, VOLUME_ISSUE) },
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.BugReport, contentDescription = "Feature request inspiration", tint = Color.White.copy(alpha = 0.65f), modifier = Modifier.size(18.dp))
                    }
                }
            }
        }
    }
}
