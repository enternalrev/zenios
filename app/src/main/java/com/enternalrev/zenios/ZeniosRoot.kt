package com.enternalrev.zenios

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.enternalrev.zenios.model.Accent
import com.enternalrev.zenios.model.LauncherScreen
import com.enternalrev.zenios.model.Notice
import com.enternalrev.zenios.model.ZenTheme
import com.enternalrev.zenios.ui.AppActionSheet
import com.enternalrev.zenios.ui.CustomizeSheet
import com.enternalrev.zenios.ui.HomeScreen
import com.enternalrev.zenios.ui.LibraryScreen
import com.enternalrev.zenios.ui.LocalZenStyle
import com.enternalrev.zenios.ui.OnboardingLayer
import com.enternalrev.zenios.ui.SearchLayer
import com.enternalrev.zenios.ui.SettingsScreen
import com.enternalrev.zenios.ui.ZenCenterLayer
import com.enternalrev.zenios.ui.ZenStyle
import com.enternalrev.zenios.ui.ZenWallpaper
import com.enternalrev.zenios.ui.ZeniosTheme
import com.enternalrev.zenios.ui.glass

@Composable
fun ZeniosRoot(
    vm: LauncherViewModel,
    onRequestLocation: () -> Unit,
    onPickWallpaper: () -> Unit,
    onPickIcon: () -> Unit,
    onSetDefault: () -> Unit,
) {
    val zenTheme = ZenTheme.from(vm.prefs.theme)
    val accent = Accent.from(vm.prefs.accent)
    val style = remember(zenTheme, accent) { ZenStyle(zenTheme, accent) }
    var parallax by remember { mutableFloatStateOf(0f) }

    LaunchedEffect(Unit) {
        vm.onResume()
        vm.maybeShowOnboarding()
    }

    BackHandler(enabled = vm.canHandleBack) {
        vm.handleBack()
    }

    ZeniosTheme(style) {
        Box(
            modifier = Modifier
                .fillMaxSize()
                .background(Color(0xFF06050C)),
        ) {
            // Wallpaper + procedural aurora light
            ZenWallpaper(
                styleId = vm.prefs.wallpaper,
                custom = vm.customWallpaper,
                parallax = parallax,
                modifier = Modifier.fillMaxSize(),
            )

            // Active screen
            AnimatedContent(
                targetState = vm.screen,
                transitionSpec = { fadeIn(tween(220)) togetherWith fadeOut(tween(150)) },
                label = "launcherScreen",
                modifier = Modifier.fillMaxSize(),
            ) { screen ->
                when (screen) {
                    LauncherScreen.HOME -> HomeScreen(
                        vm = vm,
                        onRequestLocation = onRequestLocation,
                        onParallaxChange = { parallax = it },
                        modifier = Modifier.fillMaxSize(),
                    )
                    LauncherScreen.LIBRARY -> LibraryScreen(vm, modifier = Modifier.fillMaxSize())
                    LauncherScreen.SETTINGS -> SettingsScreen(
                        vm = vm,
                        onRequestLocation = onRequestLocation,
                        onPickWallpaper = onPickWallpaper,
                        onSetDefault = onSetDefault,
                        modifier = Modifier.fillMaxSize(),
                    )
                }
            }

            // Layers, bottom to top
            AppActionSheet(vm)
            CustomizeSheet(vm, onPickIcon = onPickIcon)
            ZenCenterLayer(vm)
            SearchLayer(vm)
            OnboardingLayer(vm, onSetDefault = onSetDefault)
            NoticeBar(vm)
        }
    }
}

@Composable
private fun NoticeBar(vm: LauncherViewModel) {
    val notice = vm.notice
    var lastNotice by remember { mutableStateOf<Notice?>(null) }
    SideEffect { if (notice != null) lastNotice = notice }
    val shown = notice ?: lastNotice
    val style = LocalZenStyle.current

    Box(
        modifier = Modifier
            .fillMaxSize()
            .navigationBarsPadding()
            .padding(horizontal = 24.dp, vertical = 104.dp),
        contentAlignment = Alignment.BottomCenter,
    ) {
        AnimatedVisibility(
            visible = notice != null,
            enter = slideInVertically(tween(220)) { it / 2 } + fadeIn(tween(180)),
            exit = slideOutVertically(tween(180)) { it / 2 } + fadeOut(tween(140)),
        ) {
            Row(
                modifier = Modifier
                    .glass(RoundedCornerShape(50), elevated = true, strength = 1.15f)
                    .padding(horizontal = 16.dp, vertical = 11.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(
                    Modifier
                        .size(7.dp)
                        .clip(CircleShape)
                        .background(style.c3)
                )
                Text(
                    text = shown?.text.orEmpty(),
                    color = Color.White,
                    fontSize = 12.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(start = 9.dp, end = 2.dp),
                )
            }
        }
    }
}
