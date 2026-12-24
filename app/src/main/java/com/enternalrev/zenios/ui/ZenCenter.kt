package com.enternalrev.zenios.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Bluetooth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.FlashlightOff
import androidx.compose.material.icons.rounded.FlashlightOn
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.NotificationsOff
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.VolumeDown
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material.icons.rounded.Wallpaper
import androidx.compose.material.icons.rounded.WbSunny
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.enternalrev.zenios.LauncherViewModel
import com.enternalrev.zenios.util.DeviceControls
import com.enternalrev.zenios.util.findActivity
import kotlin.math.roundToInt

/**
 * Quick control sheet, also the default Volume Down shortcut.
 * Ring/Silent, torch, connectivity, brightness and media volume in one glass panel.
 */
@Composable
fun ZenCenterLayer(vm: LauncherViewModel) {
    val visible = vm.showZen
    val context = LocalContext.current
    val activity = remember(context) { context.findActivity() }

    Box(Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(160)),
            modifier = Modifier.matchParentSize(),
        ) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFF04030A).copy(alpha = 0.55f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = { vm.showZen = false },
                    )
            )
        }
        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically(spring(dampingRatio = 0.86f, stiffness = 420f)) { it / 2 } + fadeIn(tween(160)),
            exit = slideOutVertically(tween(210)) { it / 2 } + fadeOut(tween(160)),
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            val sheetShape = RoundedCornerShape(topStart = 36.dp, topEnd = 36.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(sheetShape)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF171326).copy(alpha = 0.94f), Color(0xFF0B0914).copy(alpha = 0.97f))
                        )
                    )
                    .glass(sheetShape, strength = 0.9f, elevated = true)
                    .navigationBarsPadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 18.dp)
                    .padding(top = 10.dp, bottom = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
            ) {
                // drag handle
                Box(
                    Modifier
                        .align(Alignment.CenterHorizontally)
                        .size(width = 42.dp, height = 4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.30f))
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Zen Center", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp)
                        Text(
                            "Quiet control, one tap away",
                            color = Color.White.copy(alpha = 0.58f),
                            fontSize = 12.sp,
                            fontWeight = FontWeight.Medium,
                        )
                    }
                    GlassIconButton(Icons.Rounded.Close, "Close Zen Center", onClick = { vm.showZen = false }, size = 38.dp, iconSize = 18.dp)
                }

                // Quick tiles
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    ZenTile(
                        title = if (vm.isSilent) "Silent" else "Ring",
                        subtitle = if (vm.isSilent) "Tap to ring" else "Tap to silence",
                        icon = if (vm.isSilent) Icons.Rounded.NotificationsOff else Icons.Rounded.Notifications,
                        active = vm.isSilent,
                        onClick = { vm.toggleSilent() },
                        modifier = Modifier.weight(1f),
                    )
                    ZenTile(
                        title = "Flashlight",
                        subtitle = if (vm.torchOn) "On · tap to turn off" else "Off · tap to turn on",
                        icon = if (vm.torchOn) Icons.Rounded.FlashlightOn else Icons.Rounded.FlashlightOff,
                        active = vm.torchOn,
                        onClick = { vm.toggleTorch() },
                        modifier = Modifier.weight(1f),
                    )
                }
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.fillMaxWidth()) {
                    ZenTile(
                        title = "Wi-Fi",
                        subtitle = "Network panel",
                        icon = Icons.Rounded.Wifi,
                        active = false,
                        onClick = { DeviceControls.openWifi(context) },
                        modifier = Modifier.weight(1f),
                    )
                    ZenTile(
                        title = "Bluetooth",
                        subtitle = "Devices & pairing",
                        icon = Icons.Rounded.Bluetooth,
                        active = false,
                        onClick = { DeviceControls.openBluetooth(context) },
                        modifier = Modifier.weight(1f),
                    )
                }

                // Sliders
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text("BRIGHTNESS", color = Color.White.copy(alpha = 0.52f), fontSize = 10.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, modifier = Modifier.padding(start = 4.dp))
                    ZenSlider(
                        value = vm.brightness,
                        onValueChange = { value ->
                            vm.onBrightnessChanging(value)
                            activity?.window?.let { window ->
                                val attrs = window.attributes
                                attrs.screenBrightness = value.coerceIn(0.02f, 1f)
                                window.attributes = attrs
                            }
                        },
                        onValueChangeFinished = { vm.onBrightnessChangeFinished() },
                        icon = Icons.Rounded.WbSunny,
                        trailingText = "${(vm.brightness * 100).roundToInt()}%",
                    )
                }
                Column(verticalArrangement = Arrangement.spacedBy(7.dp)) {
                    Text("MEDIA VOLUME", color = Color.White.copy(alpha = 0.52f), fontSize = 10.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, modifier = Modifier.padding(start = 4.dp))
                    ZenSlider(
                        value = vm.mediaVolumeFraction(),
                        onValueChange = { vm.onMediaVolumeChange(it) },
                        onValueChangeFinished = { },
                        icon = if (vm.mediaVolume == 0) Icons.Rounded.VolumeDown else Icons.Rounded.VolumeUp,
                        trailingText = "${vm.mediaVolume}/${vm.maxMediaVolume}",
                    )
                }

                // Shortcuts
                val shortcuts = remember {
                    listOf(
                        ZenShortcut(Icons.Rounded.Search, "Search"),
                        ZenShortcut(Icons.Rounded.Wallpaper, "Appearance"),
                        ZenShortcut(Icons.Rounded.Settings, "All settings"),
                    )
                }
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    items(shortcuts) { shortcut ->
                        GlassChip(
                            text = shortcut.label,
                            selected = false,
                            icon = shortcut.icon,
                            onClick = {
                                when (shortcut.label) {
                                    "Search" -> vm.openSearch()
                                    else -> { vm.showZen = false; vm.openSettings() }
                                }
                            },
                        )
                    }
                }

                // Volume key hint
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White.copy(alpha = 0.07f))
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(9.dp),
                ) {
                    Box(
                        Modifier.size(28.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.10f)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(Icons.Rounded.VolumeDown, contentDescription = null, tint = LocalZenStyle.current.c3, modifier = Modifier.size(17.dp))
                    }
                    Text(
                        "Long-press Volume Down on Home to flip Ring / Silent. Remap both keys in Settings.",
                        color = Color.White.copy(alpha = 0.64f),
                        fontSize = 11.5.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 16.sp,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        }
    }
}

private data class ZenShortcut(val icon: ImageVector, val label: String)

@Composable
private fun ZenTile(
    title: String,
    subtitle: String,
    icon: ImageVector,
    active: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val style = LocalZenStyle.current
    val shape = RoundedCornerShape(24.dp)
    val base = if (active) {
        Modifier
            .glass(shape, elevated = false, accentTint = true, strength = 1.5f)
            .background(style.accentBrush)
    } else {
        Modifier.glass(shape, elevated = false)
    }
    Column(
        modifier = modifier
            .height(104.dp)
            .then(base)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(14.dp),
        verticalArrangement = Arrangement.SpaceBetween,
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(36.dp)
                    .clip(CircleShape)
                    .background(if (active) Color(0xFF1B1002).copy(alpha = 0.16f) else Color.White.copy(alpha = 0.10f)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(icon, contentDescription = null, tint = if (active) Color(0xFF1B1002) else Color.White, modifier = Modifier.size(19.dp))
            }
            Spacer(Modifier.weight(1f))
            Box(
                Modifier
                    .size(7.dp)
                    .clip(CircleShape)
                    .background(if (active) Color(0xFF1B1002).copy(alpha = 0.72f) else Color.White.copy(alpha = 0.28f))
            )
        }
        Column {
            Text(
                text = title,
                color = if (active) Color(0xFF1B1002) else Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                text = subtitle,
                color = if (active) Color(0xFF1B1002).copy(alpha = 0.72f) else Color.White.copy(alpha = 0.56f),
                fontSize = 11.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }
    }
}
