package com.enternalrev.zenios.ui

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.PushPin
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.enternalrev.zenios.LauncherViewModel
import com.enternalrev.zenios.model.AppEntry

@Composable
private fun SheetLayer(
    visible: Boolean,
    onDismiss: () -> Unit,
    content: @Composable () -> Unit,
) {
    Box(Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(180)),
            exit = fadeOut(tween(160)),
            modifier = Modifier.matchParentSize(),
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color(0xFF04030A).copy(alpha = 0.58f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                        onClick = onDismiss,
                    )
            )
        }
        AnimatedVisibility(
            visible = visible,
            enter = slideInVertically(spring(dampingRatio = 0.86f, stiffness = 420f)) { it } + fadeIn(tween(150)),
            exit = slideOutVertically(tween(210)) { it } + fadeOut(tween(150)),
            modifier = Modifier.align(Alignment.BottomCenter),
        ) {
            val shape = RoundedCornerShape(topStart = 34.dp, topEnd = 34.dp)
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(shape)
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF1A1529).copy(alpha = 0.96f), Color(0xFF0B0914).copy(alpha = 0.985f))
                        )
                    )
                    .glass(shape, strength = 0.92f)
                    .navigationBarsPadding()
                    .imePadding()
                    .verticalScroll(rememberScrollState())
                    .padding(horizontal = 20.dp)
                    .padding(top = 10.dp, bottom = 20.dp),
            ) {
                Box(
                    Modifier
                        .align(Alignment.CenterHorizontally)
                        .size(width = 42.dp, height = 4.dp)
                        .clip(RoundedCornerShape(50))
                        .background(Color.White.copy(alpha = 0.30f))
                )
                Spacer(Modifier.height(14.dp))
                content()
            }
        }
    }
}

@Composable
private fun SheetActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    danger: Boolean = false,
    trailing: (@Composable () -> Unit)? = null,
) {
    val style = LocalZenStyle.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .glass(RoundedCornerShape(20.dp), elevated = false, strength = 0.82f)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier
                .size(38.dp)
                .clip(RoundedCornerShape(13.dp))
                .background(if (danger) Brush.linearGradient(listOf(Color(0xFFFF6B6B).copy(alpha = 0.24f), Color(0xFFFF6B6B).copy(alpha = 0.08f))) else style.softAccentBrush),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = if (danger) Color(0xFFFF9B9B) else Color.White, modifier = Modifier.size(20.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
            Text(subtitle, color = Color.White.copy(alpha = 0.56f), fontSize = 11.5.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        trailing?.invoke()
    }
}

// ---------------------------------------------------------------------------
// Long-press app actions
// ---------------------------------------------------------------------------

@Composable
fun AppActionSheet(vm: LauncherViewModel) {
    val app = vm.selectedApp
    var lastApp by remember { mutableStateOf<AppEntry?>(null) }
    SideEffect { if (app != null) lastApp = app }
    val current = app ?: lastApp

    SheetLayer(visible = app != null, onDismiss = { vm.selectedApp = null }) block@{
        val target = current ?: return@block
        val label = vm.labelFor(target)
        val inDock = vm.isInDock(target)
        val offHome = vm.isOffHome(target)
        Row(verticalAlignment = Alignment.CenterVertically) {
            AppIconView(
                app = target,
                iconUri = vm.customIconFor(target),
                iconShape = vm.prefs.iconShape,
                size = 58.dp,
            )
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text(label, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text(
                    "${target.category.title} · ${target.packageName}",
                    color = Color.White.copy(alpha = 0.54f),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                )
            }
        }
        Spacer(Modifier.height(16.dp))
        GlassPillButton(
            text = "Open $label",
            onClick = { vm.openApp(target) },
            prominent = true,
            modifier = Modifier.fillMaxWidth(),
            icon = Icons.Rounded.OpenInNew,
        )
        Spacer(Modifier.height(10.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            SheetActionRow(
                icon = Icons.Rounded.Edit,
                title = "Rename & icon",
                subtitle = "Make it yours with a new name or picture",
                onClick = { vm.openCustomize(target) },
            )
            SheetActionRow(
                icon = Icons.Rounded.PushPin,
                title = if (inDock) "Unpin from dock" else "Pin to dock",
                subtitle = if (inDock) "Free a spot in the bottom dock" else "Keep it one thumb-reach away",
                onClick = { vm.toggleDock(target) },
            )
            SheetActionRow(
                icon = if (offHome) Icons.Rounded.Home else Icons.Rounded.VisibilityOff,
                title = if (offHome) "Add back to Home" else "Keep in Library only",
                subtitle = if (offHome) "Show it on the Home grid again" else "Declutter Home, keep the app in Library",
                onClick = { vm.toggleOffHome(target) },
            )
            SheetActionRow(
                icon = Icons.Rounded.Info,
                title = "App info",
                subtitle = "Open Android's app details page",
                onClick = { vm.openAppInfo(target) },
            )
            SheetActionRow(
                icon = Icons.Rounded.VisibilityOff,
                title = "Hide app",
                subtitle = "Remove from Home and Library until you unhide it",
                onClick = { vm.toggleHidden(target) },
                danger = true,
            )
        }
    }
}

// ---------------------------------------------------------------------------
// Rename + custom icon
// ---------------------------------------------------------------------------

@Composable
fun CustomizeSheet(vm: LauncherViewModel, onPickIcon: () -> Unit) {
    val app = vm.customizeApp
    var lastApp by remember { mutableStateOf<AppEntry?>(null) }
    SideEffect { if (app != null) lastApp = app }
    val current = app ?: lastApp
    var label by remember(app?.key) { mutableStateOf(app?.let { vm.labelFor(it) } ?: "") }
    val keyboard = LocalSoftwareKeyboardController.current

    SheetLayer(visible = app != null, onDismiss = { vm.cancelCustomize() }) block@{
        val target = current ?: return@block
        Text("Make it yours", color = Color.White, fontSize = 22.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp)
        Text(
            "Pick a name that feels like yours and an icon picture you love.",
            color = Color.White.copy(alpha = 0.58f),
            fontSize = 12.5.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(top = 4.dp, bottom = 16.dp),
        )

        Row(verticalAlignment = Alignment.CenterVertically) {
            val pending = vm.pendingIconUri
            if (!pending.isNullOrBlank()) {
                val bmp = vm.pendingIconBitmap
                Box(
                    modifier = Modifier
                        .size(74.dp)
                        .clip(RoundedCornerShape(24.dp))
                        .background(Color.White.copy(alpha = 0.10f)),
                    contentAlignment = Alignment.Center,
                ) {
                    if (bmp != null) {
                        Image(
                            bitmap = bmp,
                            contentDescription = "New icon preview",
                            contentScale = ContentScale.Crop,
                            modifier = Modifier.matchParentSize(),
                        )
                    } else {
                        Icon(Icons.Rounded.Image, contentDescription = null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(28.dp))
                    }
                }
            } else {
                AppIconView(
                    app = target,
                    iconUri = vm.customIconFor(target),
                    iconShape = vm.prefs.iconShape,
                    size = 74.dp,
                )
            }
            Spacer(Modifier.width(16.dp))
            Column(Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GlassChip(
                        text = if (vm.pendingIconUri != null) "Change picture" else "Choose picture",
                        selected = false,
                        icon = Icons.Rounded.Image,
                        onClick = { keyboard?.hide(); onPickIcon() },
                    )
                }
                val hasCustom = vm.prefs.icons.containsKey(target.key) || vm.pendingIconUri == ""
                if (hasCustom) {
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GlassChip(
                            text = "Reset icon",
                            selected = false,
                            icon = Icons.Rounded.Visibility,
                            onClick = { vm.clearPendingIcon() },
                        )
                    }
                }
            }
        }

        Spacer(Modifier.height(18.dp))
        Text("APP NAME", color = Color.White.copy(alpha = 0.52f), fontSize = 10.5.sp, fontWeight = FontWeight.Bold, letterSpacing = 1.2.sp, modifier = Modifier.padding(start = 4.dp, bottom = 7.dp))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp)
                .glass(RoundedCornerShape(20.dp), elevated = false)
                .padding(horizontal = 16.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (label.isEmpty()) {
                    Text("App name (leave empty for default)", color = Color.White.copy(alpha = 0.40f), fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }
                BasicTextField(
                    value = label,
                    onValueChange = { if (it.length <= 28) label = it },
                    singleLine = true,
                    textStyle = TextStyle(color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.SemiBold, fontFamily = ZenFont),
                    cursorBrush = SolidColor(LocalZenStyle.current.c3),
                    modifier = Modifier.fillMaxWidth(),
                )
            }
            if (label.isNotEmpty()) {
                Box(
                    Modifier
                        .size(26.dp)
                        .clip(CircleShape)
                        .background(Color.White.copy(alpha = 0.12f))
                        .clickable(role = Role.Button) { label = "" },
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Close, contentDescription = "Clear name", tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(14.dp))
                }
            }
        }
        Spacer(Modifier.height(6.dp))
        Text(
            "Tip: leave the name empty to go back to “${target.label}”.",
            color = Color.White.copy(alpha = 0.46f),
            fontSize = 11.5.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.padding(start = 4.dp),
        )

        Spacer(Modifier.height(20.dp))
        Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
            GlassPillButton(
                text = "Cancel",
                onClick = { vm.cancelCustomize() },
                modifier = Modifier.weight(1f),
            )
            GlassPillButton(
                text = "Save",
                icon = Icons.Rounded.Check,
                prominent = true,
                onClick = {
                    keyboard?.hide()
                    vm.saveCustomization(target, label)
                },
                modifier = Modifier.weight(1f),
            )
        }
    }
}

// ---------------------------------------------------------------------------
// First-run welcome
// ---------------------------------------------------------------------------

@Composable
private fun WelcomeFeature(icon: ImageVector, title: String, text: String) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .glass(RoundedCornerShape(22.dp), elevated = false, strength = 0.85f)
            .padding(horizontal = 12.dp, vertical = 11.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            Modifier.size(40.dp).clip(RoundedCornerShape(14.dp)).background(LocalZenStyle.current.softAccentBrush),
            contentAlignment = Alignment.Center,
        ) {
            Icon(icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(21.dp))
        }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = Color.White, fontSize = 14.5.sp, fontWeight = FontWeight.Bold)
            Text(text, color = Color.White.copy(alpha = 0.60f), fontSize = 12.sp, fontWeight = FontWeight.Medium, lineHeight = 17.sp)
        }
    }
}

@Composable
fun OnboardingLayer(vm: LauncherViewModel, onSetDefault: () -> Unit) {
    SheetLayer(visible = vm.showOnboarding, onDismiss = { vm.dismissOnboarding() }) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ZenLogo(size = 52.dp)
            Spacer(Modifier.width(14.dp))
            Column(Modifier.weight(1f)) {
                Text("Welcome to Zenios", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = (-0.5).sp)
                Text("A calmer, clearer Home for your phone.", color = Color.White.copy(alpha = 0.62f), fontSize = 12.5.sp, fontWeight = FontWeight.Medium)
            }
        }
        Spacer(Modifier.height(16.dp))
        Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
            WelcomeFeature(
                icon = Icons.Rounded.AutoAwesome,
                title = "Liquid Glass Home",
                text = "Translucent surfaces, smart folders and a dock that adapts to you.",
            )
            WelcomeFeature(
                icon = Icons.Rounded.VolumeUp,
                title = "Volume keys that do more",
                text = "Tap Volume Up for your library, hold Volume Down for Ring / Silent.",
            )
            WelcomeFeature(
                icon = Icons.Rounded.Home,
                title = "No ads. No accounts. No tracking.",
                text = "Just your apps, your wallpaper and your rules.",
            )
        }
        Spacer(Modifier.height(14.dp))
        if (vm.isDefaultLauncher) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .background(LocalZenStyle.current.softAccentBrush)
                    .padding(horizontal = 14.dp, vertical = 12.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp),
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
                Text("Zenios is already your default Home app.", color = Color.White, fontSize = 13.sp, fontWeight = FontWeight.SemiBold)
            }
        } else {
            GlassPillButton(
                text = "Set Zenios as default Home",
                icon = Icons.Rounded.PhoneAndroid,
                prominent = true,
                onClick = onSetDefault,
                modifier = Modifier.fillMaxWidth(),
            )
            Spacer(Modifier.height(9.dp))
        }
        GlassPillButton(
            text = if (vm.isDefaultLauncher) "Start using Zenios" else "Maybe later",
            onClick = { vm.dismissOnboarding() },
            modifier = Modifier.fillMaxWidth(),
            icon = if (vm.isDefaultLauncher) Icons.Rounded.Check else null,
        )
    }
}
