package com.enternalrev.zenios.ui

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.ArrowForward
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Notifications
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.enternalrev.zenios.LauncherViewModel
import com.enternalrev.zenios.model.AppEntry
import kotlinx.coroutines.delay

private data class QuickAction(
    val icon: ImageVector,
    val title: String,
    val subtitle: String,
    val onClick: () -> Unit,
)

/**
 * Full-screen glass command palette. Opens from the search pill, the header search button,
 * a swipe-down gesture on Home, or the Volume Up key mapping.
 */
@Composable
fun SearchLayer(vm: LauncherViewModel) {
    val visible = vm.showSearch
    var query by remember { mutableStateOf("") }
    val focusRequester = remember { FocusRequester() }
    val keyboard = LocalSoftwareKeyboardController.current

    LaunchedEffect(visible) {
        if (visible) {
            query = ""
            delay(180)
            runCatching { focusRequester.requestFocus() }
            runCatching { keyboard?.show() }
        } else {
            keyboard?.hide()
        }
    }

    Box(Modifier.fillMaxSize()) {
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(160)),
            exit = fadeOut(tween(160)),
            modifier = Modifier.matchParentSize(),
        ) {
            Box(
                Modifier
                    .fillMaxSize()
                    .background(Color(0xFF05040B).copy(alpha = 0.80f))
                    .clickable(
                        interactionSource = remember { MutableInteractionSource() },
                        indication = null,
                    ) { vm.showSearch = false }
            )
        }
        AnimatedVisibility(
            visible = visible,
            enter = fadeIn(tween(180)) + slideInVertically(tween(220)) { -it / 18 },
            exit = fadeOut(tween(140)) + slideOutVertically(tween(160)) { -it / 24 },
            modifier = Modifier.matchParentSize(),
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding()
                    .imePadding()
                    .padding(horizontal = 18.dp),
            ) {
                Spacer(Modifier.height(10.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .height(54.dp)
                            .glass(RoundedCornerShape(28.dp))
                            .padding(horizontal = 16.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Rounded.Search, contentDescription = null, tint = Color.White.copy(alpha = 0.72f), modifier = Modifier.size(21.dp))
                        Spacer(Modifier.width(10.dp))
                        Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                            if (query.isEmpty()) {
                                Text("Search apps or actions", color = Color.White.copy(alpha = 0.46f), fontSize = 15.sp, fontWeight = FontWeight.Medium)
                            }
                            BasicTextField(
                                value = query,
                                onValueChange = { query = it },
                                singleLine = true,
                                textStyle = TextStyle(color = Color.White, fontSize = 15.5.sp, fontWeight = FontWeight.SemiBold, fontFamily = ZenFont),
                                cursorBrush = SolidColor(LocalZenStyle.current.c3),
                                keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                                keyboardActions = KeyboardActions(onSearch = {
                                    val first = vm.visibleApps
                                        .filter { matchesQuery(vm, it, query) }
                                        .sortedWith(compareBy<AppEntry> { if (vm.labelFor(it).lowercase().startsWith(query.trim().lowercase())) 0 else 1 }.thenBy { vm.labelFor(it).lowercase() })
                                        .firstOrNull()
                                    if (first != null) {
                                        keyboard?.hide()
                                        vm.showSearch = false
                                        vm.openApp(first)
                                    }
                                }),
                                modifier = Modifier.fillMaxWidth().focusRequester(focusRequester),
                            )
                        }
                        if (query.isNotEmpty()) {
                            Box(
                                Modifier
                                    .size(28.dp)
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.12f))
                                    .clickable(role = Role.Button) { query = "" },
                                contentAlignment = Alignment.Center,
                            ) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = Color.White.copy(alpha = 0.82f), modifier = Modifier.size(15.dp))
                            }
                        }
                    }
                    Spacer(Modifier.width(10.dp))
                    Text(
                        text = "Cancel",
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 13.5.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier
                            .clip(RoundedCornerShape(50))
                            .clickable(role = Role.Button) { vm.showSearch = false }
                            .padding(horizontal = 8.dp, vertical = 10.dp),
                    )
                }

                SearchContent(vm = vm, query = query, onClose = { vm.showSearch = false }, modifier = Modifier.weight(1f))
            }
        }
    }
}

private fun matchesQuery(vm: LauncherViewModel, app: AppEntry, query: String): Boolean {
    val q = query.trim().lowercase()
    if (q.isEmpty()) return false
    return vm.labelFor(app).lowercase().contains(q) ||
        app.packageName.lowercase().contains(q) ||
        app.category.title.lowercase().contains(q)
}

@Composable
private fun SearchContent(
    vm: LauncherViewModel,
    query: String,
    onClose: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val apps = vm.visibleApps
    val q = query.trim()
    val actions = listOf(
        QuickAction(Icons.Rounded.Tune, "Zen Center", "Volume, brightness, silent & torch") {
            onClose()
            vm.openZen()
        },
        QuickAction(Icons.Rounded.Apps, "App Library", "Smart folders and A–Z index") {
            onClose()
            vm.openLibrary()
        },
        QuickAction(Icons.Rounded.Notifications, "Ring / Silent", "Flip the ringer mode") {
            onClose()
            vm.toggleSilent()
        },
        QuickAction(Icons.Rounded.Settings, "Zenios Settings", "Themes, wallpapers, volume keys") {
            onClose()
            vm.openSettings()
        },
    ).filter { q.isEmpty() || it.title.lowercase().contains(q.lowercase()) || it.subtitle.lowercase().contains(q.lowercase()) }

    val results = if (q.isEmpty()) emptyList() else apps
        .filter { matchesQuery(vm, it, q) }
        .sortedWith(
            compareBy<AppEntry> { if (vm.labelFor(it).lowercase().startsWith(q.lowercase())) 0 else 1 }
                .thenBy(String.CASE_INSENSITIVE_ORDER) { vm.labelFor(it) }
        )

    if (q.isNotEmpty() && actions.isEmpty() && results.isEmpty()) {
        Box(modifier.fillMaxWidth(), contentAlignment = Alignment.TopCenter) {
            Column(
                modifier = Modifier.padding(top = 70.dp).padding(horizontal = 28.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(8.dp),
            ) {
                Box(
                    Modifier.size(56.dp).clip(RoundedCornerShape(19.dp)).background(LocalZenStyle.current.softAccentBrush),
                    contentAlignment = Alignment.Center,
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = Color.White, modifier = Modifier.size(26.dp))
                }
                Text("No matches for “$q”", color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
                Text(
                    "Check the spelling, try a shorter word, or look in Settings › Hidden apps.",
                    color = Color.White.copy(alpha = 0.60f),
                    fontSize = 13.sp,
                    textAlign = TextAlign.Center,
                    lineHeight = 19.sp,
                )
            }
        }
        return
    }

    LazyColumn(
        modifier = modifier.fillMaxWidth(),
        contentPadding = PaddingValues(top = 18.dp, bottom = 28.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp),
    ) {
        if (actions.isNotEmpty()) {
            item(key = "actions-title") {
                Text(
                    text = if (q.isEmpty()) "QUICK ACTIONS" else "ACTIONS",
                    color = Color.White.copy(alpha = 0.50f),
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.padding(start = 5.dp, bottom = 3.dp),
                )
            }
            items(actions, key = { "action-${it.title}" }) { action ->
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .glass(RoundedCornerShape(22.dp), elevated = false)
                        .clickable(role = Role.Button, onClick = action.onClick)
                        .padding(horizontal = 12.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Box(
                        Modifier.size(40.dp).clip(RoundedCornerShape(14.dp)).background(LocalZenStyle.current.softAccentBrush),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(action.icon, contentDescription = null, tint = Color.White, modifier = Modifier.size(21.dp))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(action.title, color = Color.White, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                        Text(action.subtitle, color = Color.White.copy(alpha = 0.54f), fontSize = 11.5.sp, fontWeight = FontWeight.Medium, maxLines = 1, overflow = TextOverflow.Ellipsis)
                    }
                    Icon(Icons.Rounded.ArrowForward, contentDescription = null, tint = Color.White.copy(alpha = 0.42f), modifier = Modifier.size(18.dp))
                }
            }
        }

        if (q.isNotEmpty() && results.isNotEmpty()) {
            item(key = "apps-title") {
                Text(
                    text = "${results.size} APP${if (results.size == 1) "" else "S"}",
                    color = Color.White.copy(alpha = 0.50f),
                    fontSize = 10.5.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = 1.2.sp,
                    modifier = Modifier.padding(start = 5.dp, top = if (actions.isNotEmpty()) 10.dp else 0.dp, bottom = 3.dp),
                )
            }
            items(results, key = { it.key }) { app ->
                SearchAppRow(vm, app) {
                    onClose()
                    vm.openApp(app)
                }
            }
        }

        if (q.isEmpty()) {
            item(key = "search-hint") {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp)
                        .clip(RoundedCornerShape(18.dp))
                        .background(Color.White.copy(alpha = 0.06f))
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    Icon(Icons.Rounded.Search, contentDescription = null, tint = LocalZenStyle.current.c3, modifier = Modifier.size(18.dp))
                    Text(
                        "Start typing to search across ${apps.size} apps. On Home, just swipe down.",
                        color = Color.White.copy(alpha = 0.62f),
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                        lineHeight = 17.sp,
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchAppRow(vm: LauncherViewModel, app: AppEntry, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .glass(RoundedCornerShape(22.dp), elevated = false, strength = 0.88f)
            .clickable(role = Role.Button, onClick = onClick)
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIconView(
            app = app,
            iconUri = vm.customIconFor(app),
            iconShape = vm.prefs.iconShape,
            size = 42.dp,
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                vm.labelFor(app),
                color = Color.White,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Text(
                app.category.title,
                color = Color.White.copy(alpha = 0.54f),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Medium,
            )
        }
        Icon(Icons.Rounded.ArrowForward, contentDescription = null, tint = Color.White.copy(alpha = 0.36f), modifier = Modifier.size(18.dp))
    }
}
