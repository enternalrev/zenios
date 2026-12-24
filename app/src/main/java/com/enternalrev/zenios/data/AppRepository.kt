package com.enternalrev.zenios.data

import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Canvas
import android.graphics.ImageDecoder
import android.graphics.drawable.Drawable
import android.net.Uri
import android.os.Build
import android.provider.Settings
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import com.enternalrev.zenios.model.AppCategory
import com.enternalrev.zenios.model.AppEntry
import java.util.concurrent.ConcurrentHashMap

class AppRepository(private val context: Context) {
    private val pm: PackageManager = context.packageManager
    private val iconCache = ConcurrentHashMap<String, ImageBitmap>()
    private val uriCache = ConcurrentHashMap<String, ImageBitmap>()
    private val failedUris = ConcurrentHashMap.newKeySet<String>()

    fun loadApps(): List<AppEntry> {
        val intent = Intent(Intent.ACTION_MAIN, null).addCategory(Intent.CATEGORY_LAUNCHER)
        val resolved = runCatching { pm.queryIntentActivities(intent, 0) }.getOrDefault(emptyList())
        val out = LinkedHashMap<String, AppEntry>()
        for (ri in resolved) {
            val ai = ri.activityInfo ?: continue
            val pkg = ai.packageName ?: continue
            if (pkg == context.packageName) continue
            val activity = ai.name ?: continue
            val key = "$pkg|$activity"
            if (out.containsKey(key)) continue
            val label = runCatching { ri.loadLabel(pm).toString().trim() }.getOrNull().orEmpty()
            if (label.isBlank()) continue
            val appInfo = ai.applicationInfo ?: continue
            out[key] = AppEntry(
                key = key,
                packageName = pkg,
                activityName = activity,
                label = label,
                category = categorize(label, pkg, appInfo),
                stamp = runCatching { pm.getPackageInfo(pkg, 0).lastUpdateTime }.getOrDefault(0L),
            )
        }
        return out.values.sortedWith(compareBy(String.CASE_INSENSITIVE_ORDER) { it.label })
    }

    private fun categorize(label: String, pkg: String, appInfo: ApplicationInfo): AppCategory {
        val hay = (label + " " + pkg).lowercase()
        fun has(vararg words: String) = words.any { hay.contains(it) }

        // High-confidence keyword rules first (package names beat display names).
        if (has(
                "bank", "paytm", "phonepe", "paisa", "googlepay", "gpay", "cred", "zerodha", "groww",
                "paypal", "stripe", "hdfc", "icici", "axisbank", "kotak", "sbi", "bhim", "upi",
                "wallet", "finance", "capital", "moneycontrol", "etmoney", "cleartax", "indmoney",
            )
        ) return AppCategory.Finance

        if (has(
                "game", "gaming", "pubg", "bgmi", "freefire", "clash", "candycrush", "ludo", "chess",
                "minecraft", "roblox", "genshin", "pokemon", "subwaysurf", "temple", "hillclimb",
                "amongus", "carrom", "rummy", "solitaire", "brawlstars", "efootball", "fifa",
                "asphalt", "stardew", "terraria", "dreamleague", "valorant", "gameloft", "supercell",
                "riotgames", "ea.games", "rockstargames", "miniclip", "playrix",
            )
        ) return AppCategory.Games

        if (has(
                "amazon", "flipkart", "myntra", "meesho", "snapdeal", "ajio", "nykaa", "olx", "ebay",
                "tatacliq", "lenskart", "decathlon", "ikea", "blinkit", "zepto", "instamart",
                "bigbasket", "dmart", "shopping", "shopify", "alibaba", "aliexpress", "temu",
            )
        ) return AppCategory.Shopping

        if (has(
                "uber", "olaa", "olacabs", "rapido", "irctc", "redbus", "makemytrip", "goibibo",
                "yatra", "ixigo", "indigo", "airindia", "flight", "airbnb", "booking.com", "agoda",
                "hotel", "trainman", "confirms", "waze", "maps", "mapmyindia", "here.we", "travel",
            )
        ) return AppCategory.Travel

        if (has(
                "youtube", "netflix", "primevideo", "hotstar", "disney", "spotify", "gaana",
                "jiosaavn", "soundcloud", "vlc", "mxplayer", "music", "video", "cinema",
                "bookmyshow", "pvrcinemas", "sonyliv", "zee5", "paramount", "hulu", "twitch",
                "podcast", "radio", "audible", "kindle", "ebook", "comic", "pocketcasts",
            )
        ) return AppCategory.Entertainment

        if (has(
                "health", "fitbit", "googlefit", "step", "workout", "meditation", "calm", "headspace",
                "practo", "apollo", "pharmeasy", "1mg", "tata1mg", "cultfit", "cult.fit", "strava",
                "myfitnesspal", "sleep", "period", "yoga", "therapy", "wellness", "nike", "adidas",
            )
        ) return AppCategory.Wellness

        if (has(
                "duolingo", "byjus", "byju", "unacademy", "coursera", "udemy", "physicswallah",
                "classroom", "school", "college", "studocu", "chegg", "toppr", "vedantu", "aakash",
                "brainly", "khanacademy", "learning", "dictionary", "quizlet", "edx", "skillshare",
            )
        ) return AppCategory.Learning

        if (has(
                "whatsapp", "instagram", "facebook", "messenger", "telegram", "snapchat", "twitter",
                "threads", "discord", "linkedin", "reddit", "signal", "sharechat", "moj", "josh",
                "hike", "wechat", "line.", "tumblr", "pinterest", "quora", "clubhouse", "bereal",
                "mastodon", "bluesky", "tiktok", "mx.takatak", "lemon8",
            )
        ) return AppCategory.Social

        if (has(
                "gmail", "outlook", "calendar", "googledrive", "docs", "sheets", "slides", "keep",
                "notion", "slack", "teams", "zoom", "meet", "word", "excel", "powerpoint", "office",
                "todoist", "ticktick", "trello", "asana", "jira", "github", "gitlab", "camscanner",
                "adobe", "canva", "figma", "pdf", "scanner", "recorder", "notes", "mail", "evernote",
                "obsidian", "todo", "clickup", "miro", "dropbox", "box.android", "onedrive",
            )
        ) return AppCategory.Productivity

        if (has(
                "browser", "chrome", "firefox", "opera", "edge", "brave", "vivaldi", "duckduckgo",
                "samsunginternet", "ucmobile", "dialer", "phone", "messages", "messaging", "mms",
                "sms", "contacts", "camera", "calculator", "deskclock", "clock", "alarm", "weather",
                "files", "filemanager", "documentsui", "compass", "flashlight", "vpn", "authy",
                "authenticator", "keyboard", "launcher", "settings", "vending", "playstore",
                "myjio", "airtel", "truecaller", "callrecorder", "battery", "cleaner", "boost",
                "translate", "googlequicksearchbox", "assistant", "gemini", "chatgpt", "perplexity",
            )
        ) return AppCategory.Utilities

        return when (appInfo.category) {
            ApplicationInfo.CATEGORY_GAME -> AppCategory.Games
            ApplicationInfo.CATEGORY_SOCIAL -> AppCategory.Social
            ApplicationInfo.CATEGORY_VIDEO, ApplicationInfo.CATEGORY_AUDIO,
            ApplicationInfo.CATEGORY_IMAGE -> AppCategory.Entertainment
            ApplicationInfo.CATEGORY_PRODUCTIVITY, ApplicationInfo.CATEGORY_NEWS -> AppCategory.Productivity
            ApplicationInfo.CATEGORY_MAPS -> AppCategory.Travel
            ApplicationInfo.CATEGORY_UNDEFINED -> AppCategory.Other
            else -> AppCategory.Utilities
        }
    }

    fun nativeIcon(app: AppEntry, px: Int = 192): ImageBitmap? {
        val cacheKey = "${app.key}@$px#${app.stamp}"
        iconCache[cacheKey]?.let { return it }
        val drawable: Drawable = runCatching {
            pm.getActivityIcon(ComponentName(app.packageName, app.activityName))
        }.getOrElse { pm.defaultActivityIcon }
        val bitmap = runCatching { drawable.toBitmap(px) }.getOrNull() ?: return null
        val image = bitmap.asImageBitmap()
        iconCache[cacheKey] = image
        return image
    }

    fun iconFor(app: AppEntry, customUri: String?, px: Int = 192): ImageBitmap? {
        if (!customUri.isNullOrBlank()) {
            loadUriBitmap(customUri, 256)?.let { return it }
        }
        return nativeIcon(app, px)
    }

    /** Decode an image URI to a software bitmap capped at [maxDim] on its longer edge. */
    fun loadUriBitmap(uri: String, maxDim: Int): ImageBitmap? {
        if (uri.isBlank() || failedUris.contains(uri)) return null
        val cacheKey = "$uri@$maxDim"
        uriCache[cacheKey]?.let { return it }
        val image = runCatching { decodeUri(uri, maxDim) }.getOrNull()
        if (image == null) {
            failedUris.add(uri)
            return null
        }
        uriCache[cacheKey] = image
        return image
    }

    private fun decodeUri(uri: String, maxDim: Int): ImageBitmap? {
        val parsed = Uri.parse(uri)
        val bitmap: Bitmap? = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            val source = ImageDecoder.createSource(context.contentResolver, parsed)
            ImageDecoder.decodeBitmap(source) { decoder, info, _ ->
                decoder.allocator = ImageDecoder.ALLOCATOR_SOFTWARE
                val longest = maxOf(info.size.width, info.size.height)
                if (longest > maxDim && longest > 0) {
                    val scale = maxDim.toFloat() / longest
                    decoder.setTargetSize(
                        (info.size.width * scale).toInt().coerceAtLeast(1),
                        (info.size.height * scale).toInt().coerceAtLeast(1),
                    )
                }
            }
        } else {
            val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
            context.contentResolver.openInputStream(parsed)?.use { BitmapFactory.decodeStream(it, null, bounds) }
            var sample = 1
            val longest = maxOf(bounds.outWidth, bounds.outHeight)
            while (longest / (sample * 2) >= maxDim) sample *= 2
            val opts = BitmapFactory.Options().apply { inSampleSize = sample }
            context.contentResolver.openInputStream(parsed)?.use { BitmapFactory.decodeStream(it, null, opts) }
        }
        return bitmap?.asImageBitmap()
    }

    fun launch(app: AppEntry): Boolean {
        val intent = Intent(Intent.ACTION_MAIN)
            .addCategory(Intent.CATEGORY_LAUNCHER)
            .setComponent(ComponentName(app.packageName, app.activityName))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_RESET_TASK_IF_NEEDED)
        return runCatching { context.startActivity(intent) }.isSuccess
    }

    fun openAppInfo(app: AppEntry): Boolean {
        val intent = Intent(Settings.ACTION_APPLICATION_DETAILS_SETTINGS)
            .setData(Uri.parse("package:${app.packageName}"))
            .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return runCatching { context.startActivity(intent) }.isSuccess
    }
}

private fun Drawable.toBitmap(size: Int): Bitmap {
    val out = Bitmap.createBitmap(size, size, Bitmap.Config.ARGB_8888)
    val canvas = Canvas(out)
    setBounds(0, 0, size, size)
    draw(canvas)
    return out
}

private var sharedRepo: AppRepository? = null

fun sharedAppRepository(context: Context): AppRepository {
    return sharedRepo ?: synchronized(AppRepository::class.java) {
        sharedRepo ?: AppRepository(context.applicationContext).also { sharedRepo = it }
    }
}
