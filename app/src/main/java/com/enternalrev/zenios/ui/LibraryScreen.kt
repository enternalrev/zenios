package com.enternalrev.zenios.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.Apps
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Build
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Flight
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.PlayCircle
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.SportsEsports
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.hapticfeedback.HapticFeedbackType
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.platform.LocalHapticFeedback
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
import com.enternalrev.zenios.model.AppCategory
import com.enternalrev.zenios.model.AppEntry
import com.enternalrev.zenios.model.LibraryMode
import kotlinx.coroutines.launch

@Composable
fun LibraryScreen(vm: LauncherViewModel, modifier: Modifier = Modifier) {
    var query by remember { mutableStateOf("") }
    val visible = vm.visibleApps
    val mode = vm.libraryMode

    BackHandler(enabled = query.isNotEmpty() || vm.libraryCategory != null) {
        if (query.isNotEmpty()) query = "" else vm.libraryCategory = null
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Color(0xFF06050D).copy(alpha = 0.32f))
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
                Text("App Library", color = Color.White, fontSize = 23.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.4).sp)
                Text(
                    "${visible.size} apps · sorted by Zenios",
                    color = Color.White.copy(alpha = 0.58f),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
            GlassIconButton(Icons.Rounded.Settings, "Settings", onClick = { vm.openSettings() })
        }

        // Search field
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp)
                .height(48.dp)
                .glass(RoundedCornerShape(50), elevated = false)
                .padding(horizontal = 15.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Rounded.Search, contentDescription = null, tint = Color.White.copy(alpha = 0.7f), modifier = Modifier.size(19.dp))
            Spacer(Modifier.width(10.dp))
            Box(Modifier.weight(1f), contentAlignment = Alignment.CenterStart) {
                if (query.isEmpty()) {
                    Text("Search apps, games, tools…", color = Color.White.copy(alpha = 0.46f), fontSize = 14.sp, fontWeight = FontWeight.Medium)
                }
                val focus = LocalFocusManager.current
                val keyboard = LocalSoftwareKeyboardController.current
                val firstMatch = remember(query, visible) {
                    filterApps(vm, visible, query).firstOrNull()
                }
                BasicTextField(
                    value = query,
                    onValueChange = { query = it },
                    singleLine = true,
                    textStyle = TextStyle(color = Color.White, fontSize = 14.5.sp, fontWeight = FontWeight.SemiBold, fontFamily = ZenFont),
                    cursorBrush = SolidColor(LocalZenStyle.current.c3),
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = {
                        focus.clearFocus()
                        keyboard?.hide()
                        if (firstMatch != null) vm.openApp(firstMatch)
                    }),
                    modifier = Modifier.fillMaxWidth(),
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
                    Icon(Icons.Rounded.Close, contentDescription = "Clear search", tint = Color.White.copy(alpha = 0.8f), modifier = Modifier.size(15.dp))
                }
            }
        }

        if (query.isBlank()) {
            Spacer(Modifier.height(12.dp))
            Segmented(
                options = listOf("Smart folders", "A – Z"),
                selected = if (mode == LibraryMode.CATEGORIES) 0 else 1,
                onSelect = {
                    vm.libraryMode = if (it == 0) LibraryMode.CATEGORIES else LibraryMode.ALPHABETICAL
                    vm.libraryCategory = null
                },
                modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp),
            )
        }

        Box(Modifier.weight(1f).fillMaxWidth()) {
            when {
                query.isNotBlank() -> SearchResults(vm, visible, query)
                mode == LibraryMode.CATEGORIES && vm.libraryCategory == null -> SmartFolders(vm, visible)
                mode == LibraryMode.CATEGORIES -> CategoryApps(vm, visible, vm.libraryCategory ?: "")
                else -> AlphabeticalApps(vm, visible)
            }
        }
    }
}

private fun filterApps(vm: LauncherViewModel, apps: List<AppEntry>, query: String): List<AppEntry> {
    val q = query.trim().lowercase()
    if (q.isEmpty()) return emptyList()
    return apps.filter { app ->
        vm.labelFor(app).lowercase().contains(q) || app.label.lowercase().contains(q) || app.packageName.lowercase().contains(q) || app.category.title.lowercase().contains(q)
    }.sortedWith(
        compareBy<AppEntry> { if (vm.labelFor(it).lowercase().startsWith(q)) 0 else 1 }
            .thenBy(String.CASE_INSENSITIVE_ORDER) { vm.labelFor(it) }
    )
}

private fun categoryIcon(category: AppCategory): ImageVector = when (category) {
    AppCategory.Social -> Icons.Rounded.People
    AppCategory.Games -> Icons.Rounded.SportsEsports
    AppCategory.Entertainment -> Icons.Rounded.PlayCircle
    AppCategory.Productivity -> Icons.Rounded.CheckCircle
    AppCategory.Finance -> Icons.Rounded.AccountBalance
    AppCategory.Shopping -> Icons.Rounded.ShoppingBag
    AppCategory.Travel -> Icons.Rounded.Flight
    AppCategory.Wellness -> Icons.Rounded.Favorite
    AppCategory.Learning -> Icons.Rounded.School
    AppCategory.Utilities -> Icons.Rounded.Build
    AppCategory.Other -> Icons.Rounded.Apps
}

@Composable
private fun SmartFolders(vm: LauncherViewModel, apps: List<AppEntry>) {
    val grouped = remember(apps) {
        apps.groupBy { it.category }
            .toList()
            .sortedWith(compareByDescending<Pair<AppCategory, List<AppEntry>>> { it.second.size }.thenBy { it.first.ordinal })
    }
    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text("Smart folders", color = Color.White, fontSize = 15.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.weight(1f))
            Text("${grouped.size} groups · ${apps.size} apps", color = Color.White.copy(alpha = 0.52f), fontSize = 11.5.sp, fontWeight = FontWeight.SemiBold)
        }
        if (grouped.isEmpty()) {
            EmptyLibraryState("No apps to sort yet", "Install an app and it will appear here automatically.")
        } else {
            LazyVerticalGrid(
                columns = GridCells.Fixed(2),
                contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 2.dp, bottom = 28.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                modifier = Modifier.fillMaxSize(),
            ) {
                items(grouped, key = { it.first.title }) { (category, categoryApps) ->
                    SmartFolderCard(vm, category, categoryApps) { vm.libraryCategory = category.title }
                }
            }
        }
    }
}

@Composable
private fun SmartFolderCard(vm: LauncherViewModel, category: AppCategory, apps: List<AppEntry>, onClick: () -> Unit) {
    val style = LocalZenStyle.current
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .height(154.dp)
            .glass(RoundedCornerShape(28.dp))
            .clickable(role = Role.Button, onClick = onClick)
            .padding(14.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(13.dp))
                    .background(style.softAccentBrush),
                contentAlignment = Alignment.Center,
            ) {
                Icon(categoryIcon(category), contentDescription = null, tint = Color.White, modifier = Modifier.size(20.dp))
            }
            Spacer(Modifier.weight(1f))
            Text(
                text = "${apps.size}",
                color = Color.White.copy(alpha = 0.66f),
                fontSize = 11.5.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .clip(RoundedCornerShape(50))
                    .background(Color.White.copy(alpha = 0.09f))
                    .padding(horizontal = 9.dp, vertical = 4.dp),
            )
        }
        Spacer(Modifier.weight(1f))
        Row(horizontalArrangement = Arrangement.spacedBy(5.dp)) {
            apps.take(4).forEach { app ->
                AppIconView(
                    app = app,
                    iconUri = vm.customIconFor(app),
                    iconShape = "rounded",
                    size = 30.dp,
                )
            }
        }
        Spacer(Modifier.height(9.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = category.title,
                color = Color.White,
                fontSize = 15.sp,
                fontWeight = FontWeight.Bold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.weight(1f),
            )
            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Color.White.copy(alpha = 0.5f), modifier = Modifier.size(20.dp))
        }
    }
}

@Composable
private fun CategoryApps(vm: LauncherViewModel, apps: List<AppEntry>, categoryTitle: String) {
    val filtered = remember(apps, categoryTitle) {
        apps.filter { it.category.title == categoryTitle }.sortedBy { vm.labelFor(it).lowercase() }
    }
    Column(Modifier.fillMaxSize()) {
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 18.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            GlassChip(text = "All folders", selected = false, onClick = { vm.libraryCategory = null }, icon = Icons.Rounded.ArrowBack)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text(categoryTitle, color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold, maxLines = 1, overflow = TextOverflow.Ellipsis)
                Text("${filtered.size} apps", color = Color.White.copy(alpha = 0.55f), fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
            }
        }
        LazyColumn(
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, bottom = 28.dp, top = 2.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            items(filtered, key = { it.key }) { app -> LibraryAppRow(vm, app) }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun AlphabeticalApps(vm: LauncherViewModel, apps: List<AppEntry>) {
    val sections = remember(apps) {
        val sorted = apps.sortedBy { vm.labelFor(it).lowercase() }
        val grouped = sorted.groupBy { firstLetter(vm.labelFor(it)) }
        grouped.toList().sortedWith(compareBy({ if (it.first == "#") 1 else 0 }, { it.first }))
    }
    val listState = rememberLazyListState()
    val scope = rememberCoroutineScope()
    val letterIndex = remember(sections) {
        buildMap {
            var index = 0
            sections.forEach { (letter, list) ->
                put(letter, index)
                index += 1 + list.size
            }
        }
    }
    val allLetters = remember { ('A'..'Z').map { it.toString() } + "#" }

    Box(Modifier.fillMaxSize()) {
        LazyColumn(
            state = listState,
            contentPadding = PaddingValues(start = 18.dp, end = 40.dp, top = 4.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            sections.forEach { (letter, list) ->
                stickyHeader(key = "header-$letter") {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Color(0xFF0B0915).copy(alpha = 0.82f), RoundedCornerShape(12.dp))
                            .padding(horizontal = 8.dp, vertical = 5.dp),
                    ) {
                        Text(letter, color = LocalZenStyle.current.c3, fontSize = 12.5.sp, fontWeight = FontWeight.ExtraBold, letterSpacing = 1.sp)
                    }
                }
                items(list, key = { it.key }) { app -> LibraryAppRow(vm, app) }
            }
        }
        // Alphabet rail
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 3.dp, top = 4.dp, bottom = 4.dp)
                .clip(RoundedCornerShape(50))
                .background(Color(0xFF0A0814).copy(alpha = 0.44f))
                .padding(horizontal = 3.dp, vertical = 4.dp),
            verticalArrangement = Arrangement.spacedBy(0.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            allLetters.forEach { letter ->
                val available = letterIndex.containsKey(letter)
                Box(
                    modifier = Modifier
                        .size(width = 22.dp, height = 15.dp)
                        .clickable(enabled = available, role = Role.Button) {
                            letterIndex[letter]?.let { target ->
                                scope.launch { listState.scrollToItem(target) }
                            }
                        },
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = letter,
                        color = if (available) Color.White.copy(alpha = 0.82f) else Color.White.copy(alpha = 0.24f),
                        fontSize = 9.sp,
                        fontWeight = if (available) FontWeight.Bold else FontWeight.Medium,
                        lineHeight = 10.sp,
                    )
                }
            }
        }
    }
}

private fun firstLetter(label: String): String {
    val c = label.trim().firstOrNull() ?: return "#"
    return if (c.isLetter()) c.uppercaseChar().toString() else "#"
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun LibraryAppRow(vm: LauncherViewModel, app: AppEntry) {
    val haptics = LocalHapticFeedback.current
    val interaction = remember(app.key) { MutableInteractionSource() }
    val label = vm.labelFor(app)
    val customized = vm.prefs.labels.containsKey(app.key) || vm.prefs.icons.containsKey(app.key)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .glass(RoundedCornerShape(22.dp), elevated = false, strength = 0.88f)
            .combinedClickable(
                interactionSource = interaction,
                indication = null,
                onClick = { vm.openApp(app) },
                onLongClick = {
                    haptics.performHapticFeedback(HapticFeedbackType.LongPress)
                    vm.selectedApp = app
                },
            )
            .padding(horizontal = 12.dp, vertical = 9.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        AppIconView(
            app = app,
            iconUri = vm.customIconFor(app),
            iconShape = vm.prefs.iconShape,
            size = 44.dp,
        )
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(
                text = label,
                color = Color.White,
                fontSize = 14.5.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(app.category.title, color = Color.White.copy(alpha = 0.55f), fontSize = 11.5.sp, fontWeight = FontWeight.Medium)
                if (customized) {
                    Text("  ·  Custom", color = LocalZenStyle.current.c3.copy(alpha = 0.9f), fontSize = 11.sp, fontWeight = FontWeight.SemiBold)
                }
            }
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = Color.White.copy(alpha = 0.34f), modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun SearchResults(vm: LauncherViewModel, apps: List<AppEntry>, query: String) {
    val results = remember(query, apps, vm.prefs.labels) { filterApps(vm, apps, query) }
    if (results.isEmpty()) {
        EmptyLibraryState("No apps found", "Try a shorter name, or check hidden apps in Settings.")
    } else {
        LazyColumn(
            contentPadding = PaddingValues(start = 18.dp, end = 18.dp, top = 14.dp, bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.fillMaxSize(),
        ) {
            item {
                Text(
                    text = "${results.size} result${if (results.size == 1) "" else "s"} for “${query.trim()}”",
                    color = Color.White.copy(alpha = 0.58f),
                    fontSize = 11.5.sp,
                    fontWeight = FontWeight.SemiBold,
                    modifier = Modifier.padding(start = 4.dp, bottom = 4.dp),
                )
            }
            items(results, key = { it.key }) { app -> LibraryAppRow(vm, app) }
        }
    }
}

@Composable
private fun EmptyLibraryState(title: String, message: String) {
    Box(Modifier.fillMaxSize().padding(horizontal = 36.dp), contentAlignment = Alignment.Center) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(8.dp),
        ) {
            Box(
                Modifier.size(54.dp).clip(RoundedCornerShape(18.dp)).background(LocalZenStyle.current.softAccentBrush),
                contentAlignment = Alignment.Center,
            ) {
                Icon(Icons.Rounded.Search, contentDescription = null, tint = Color.White, modifier = Modifier.size(25.dp))
            }
            Text(title, color = Color.White, fontSize = 17.sp, fontWeight = FontWeight.Bold, textAlign = TextAlign.Center)
            Text(message, color = Color.White.copy(alpha = 0.62f), fontSize = 13.sp, textAlign = TextAlign.Center, lineHeight = 19.sp)
        }
    }
}
