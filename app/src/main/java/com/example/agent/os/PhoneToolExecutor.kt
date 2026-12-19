package com.example.agent.os

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationManager
import android.content.ClipData
import android.content.ClipboardManager
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.PackageManager
import android.hardware.camera2.CameraCharacteristics
import android.hardware.camera2.CameraManager
import android.location.LocationManager
import android.media.AudioManager
import android.net.ConnectivityManager
import android.net.NetworkCapabilities
import android.net.Uri
import android.os.BatteryManager
import android.os.Build
import android.os.Environment
import android.os.StatFs
import android.provider.AlarmClock
import android.provider.CalendarContract
import android.provider.Settings
import android.view.KeyEvent
import androidx.core.content.ContextCompat
import org.json.JSONObject

data class ToolExecutionResult(
    val success: Boolean,
    val summary: String,
    val detail: String = "",
    val reversible: Boolean = false,
)

/**
 * Executes real Android OS actions (alarms, timers, flashlight, audio/media,
 * maps, calendar events, mail/SMS/dialer, app launching, clipboard, device health).
 * Uses safe, Play-compliant Android Intents and system APIs.
 */
class PhoneToolExecutor(private val context: Context) {

    @Volatile
    var isFlashlightOn: Boolean = false
        private set

    fun execute(toolName: String, argsJson: String): ToolExecutionResult {
        val args = runCatching { JSONObject(argsJson) }.getOrDefault(JSONObject())
        return runCatching {
            when (toolName) {
                "set_alarm" -> setAlarm(
                    hour = args.optInt("hour", 8).coerceIn(0, 23),
                    minute = args.optInt("minute", 0).coerceIn(0, 59),
                    label = args.optString("label", "Claude Duet alarm"),
                )
                "set_timer" -> setTimer(
                    seconds = args.optInt("seconds", 300).coerceIn(1, 86400),
                    label = args.optString("label", "Claude Duet timer"),
                )
                "toggle_flashlight" -> toggleFlashlight(
                    enabled = if (args.has("enabled")) args.optBoolean("enabled") else !isFlashlightOn,
                )
                "set_volume" -> setVolume(
                    levelPercent = args.optInt("level", 50).coerceIn(0, 100),
                    stream = args.optString("stream", "media"),
                )
                "media_control" -> mediaControl(args.optString("action", "play_pause"))
                "open_dnd_settings" -> openDndSettings()
                "open_app" -> openPopularApp(args.optString("app", ""))
                "open_maps" -> openMaps(args.optString("query", "coffee"))
                "draft_email", "send_email" -> composeEmail(
                    to = args.optString("to", ""),
                    subject = args.optString("subject", ""),
                    body = args.optString("body", ""),
                )
                "draft_sms", "send_sms" -> composeSms(
                    phone = args.optString("phone", ""),
                    body = args.optString("body", ""),
                )
                "place_call" -> openDialer(args.optString("phone", ""))
                "create_calendar_event" -> insertCalendarEvent(
                    title = args.optString("title", "Meeting"),
                    location = args.optString("location", ""),
                    description = args.optString("description", ""),
                    durationMinutes = args.optInt("durationMinutes", 30).coerceIn(5, 480),
                )
                "copy_to_clipboard" -> copyToClipboard(args.optString("text", ""))
                "read_clipboard" -> readClipboard()
                "share_text" -> shareText(args.optString("text", ""), args.optString("title", "Share"))
                "open_url" -> openUrl(args.optString("url", ""))
                "get_device_status" -> ToolExecutionResult(true, getDeviceStatusSummary())
                "get_location_summary" -> getLocationSummary()
                "inspect_screen" -> inspectActiveScreen()
                "screen_pilot_tap" -> executeScreenTap(args.optString("target", ""))
                "screen_pilot_type" -> executeScreenType(args.optString("target", ""), args.optString("text", ""))
                else -> ToolExecutionResult(false, "Unsupported phone tool: $toolName")
            }
        }.getOrElse { e ->
            ToolExecutionResult(false, "Action failed: ${e.localizedMessage ?: e.javaClass.simpleName}")
        }
    }

    fun setAlarm(hour: Int, minute: Int, label: String): ToolExecutionResult {
        val intent = Intent(AlarmClock.ACTION_SET_ALARM).apply {
            putExtra(AlarmClock.EXTRA_HOUR, hour)
            putExtra(AlarmClock.EXTRA_MINUTES, minute)
            putExtra(AlarmClock.EXTRA_MESSAGE, label)
            putExtra(AlarmClock.EXTRA_SKIP_UI, false)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return launchIntent(
            intent,
            successMsg = "Opened Clock to set ${"%02d:%02d".format(hour, minute)} · $label",
            fallbackMsg = "No Clock app available to handle alarms.",
        )
    }

    fun setTimer(seconds: Int, label: String): ToolExecutionResult {
        val intent = Intent(AlarmClock.ACTION_SET_TIMER).apply {
            putExtra(AlarmClock.EXTRA_LENGTH, seconds)
            putExtra(AlarmClock.EXTRA_MESSAGE, label)
            putExtra(AlarmClock.EXTRA_SKIP_UI, false)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return launchIntent(
            intent,
            successMsg = "Started ${seconds / 60}m ${seconds % 60}s timer · $label",
            fallbackMsg = "No Clock app available to start timers.",
        )
    }

    fun toggleFlashlight(enabled: Boolean): ToolExecutionResult {
        val cm = context.getSystemService(Context.CAMERA_SERVICE) as? CameraManager
            ?: return ToolExecutionResult(false, "Camera service unavailable.")
        val camId = cm.cameraIdList.firstOrNull { id ->
            val chars = cm.getCameraCharacteristics(id)
            chars.get(CameraCharacteristics.FLASH_INFO_AVAILABLE) == true
        } ?: return ToolExecutionResult(false, "No flashlight hardware found on this device.")
        cm.setTorchMode(camId, enabled)
        isFlashlightOn = enabled
        return ToolExecutionResult(
            success = true,
            summary = if (enabled) "Flashlight turned ON" else "Flashlight turned OFF",
            reversible = true,
        )
    }

    fun setVolume(levelPercent: Int, stream: String): ToolExecutionResult {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            ?: return ToolExecutionResult(false, "Audio service unavailable.")
        val streamType = when (stream.lowercase()) {
            "ring", "ringer" -> AudioManager.STREAM_RING
            "alarm" -> AudioManager.STREAM_ALARM
            "notification" -> AudioManager.STREAM_NOTIFICATION
            else -> AudioManager.STREAM_MUSIC
        }
        val max = am.getStreamMaxVolume(streamType)
        val target = ((levelPercent / 100f) * max).toInt().coerceIn(0, max)
        am.setStreamVolume(streamType, target, AudioManager.FLAG_SHOW_UI)
        return ToolExecutionResult(true, "Set $stream volume to $levelPercent%", reversible = true)
    }

    fun mediaControl(action: String): ToolExecutionResult {
        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
            ?: return ToolExecutionResult(false, "Audio service unavailable.")
        val keyCode = when (action.lowercase()) {
            "next" -> KeyEvent.KEYCODE_MEDIA_NEXT
            "previous", "prev" -> KeyEvent.KEYCODE_MEDIA_PREVIOUS
            "pause" -> KeyEvent.KEYCODE_MEDIA_PAUSE
            "play" -> KeyEvent.KEYCODE_MEDIA_PLAY
            else -> KeyEvent.KEYCODE_MEDIA_PLAY_PAUSE
        }
        am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_DOWN, keyCode))
        am.dispatchMediaKeyEvent(KeyEvent(KeyEvent.ACTION_UP, keyCode))
        return ToolExecutionResult(true, "Sent media command: $action")
    }

    fun openDndSettings(): ToolExecutionResult {
        val intent = Intent(Settings.ACTION_SOUND_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return launchIntent(intent, "Opened Sound & Do Not Disturb settings", "Settings unavailable.")
    }

    fun openPopularApp(appName: String): ToolExecutionResult {
        val key = appName.lowercase().trim()
        val packageMap = mapOf(
            "gmail" to "com.google.android.gm",
            "mail" to "com.google.android.gm",
            "drive" to "com.google.android.apps.docs",
            "google drive" to "com.google.android.apps.docs",
            "calendar" to "com.google.android.calendar",
            "maps" to "com.google.android.apps.maps",
            "whatsapp" to "com.whatsapp",
            "telegram" to "org.telegram.messenger",
            "slack" to "com.slack",
            "notion" to "notion.id",
            "spotify" to "com.spotify.music",
            "youtube" to "com.google.android.youtube",
            "github" to "com.github.android",
            "uber" to "com.ubercab",
        )
        val pkg = packageMap[key] ?: packageMap.entries.firstOrNull { key.contains(it.key) }?.value
        if (pkg != null) {
            val launch = context.packageManager.getLaunchIntentForPackage(pkg)
            if (launch != null) {
                launch.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                context.startActivity(launch)
                return ToolExecutionResult(true, "Opened $appName")
            }
            val webFallback = when (pkg) {
                "com.google.android.gm" -> "https://mail.google.com"
                "com.google.android.apps.docs" -> "https://drive.google.com"
                "com.google.android.calendar" -> "https://calendar.google.com"
                "com.slack" -> "https://app.slack.com"
                "notion.id" -> "https://www.notion.so"
                "com.github.android" -> "https://github.com"
                else -> null
            }
            if (webFallback != null) {
                openUrl(webFallback)
                return ToolExecutionResult(true, "$appName app not installed — opened in browser")
            }
        }
        return ToolExecutionResult(false, "App \"$appName\" is not installed on this device.")
    }

    fun openMaps(query: String): ToolExecutionResult {
        val encoded = Uri.encode(query.ifBlank { "coffee shop" })
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse("geo:0,0?q=$encoded")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return launchIntent(intent, "Opened Maps for \"$query\"", "No Maps app found.")
    }

    fun composeEmail(to: String, subject: String, body: String): ToolExecutionResult {
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:${Uri.encode(to)}")).apply {
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, body)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return launchIntent(intent, "Opened email composer for ${to.ifBlank { "recipient" }}", "No email app installed.")
    }

    fun composeSms(phone: String, body: String): ToolExecutionResult {
        val intent = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:${Uri.encode(phone)}")).apply {
            putExtra("sms_body", body)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return launchIntent(intent, "Opened SMS draft for ${phone.ifBlank { "contact" }}", "No SMS app available.")
    }

    fun openDialer(phone: String): ToolExecutionResult {
        val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:${Uri.encode(phone)}")).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return launchIntent(intent, "Opened dialer with ${phone.ifBlank { "empty number" }}", "No dialer available.")
    }

    fun insertCalendarEvent(
        title: String,
        location: String,
        description: String,
        durationMinutes: Int,
    ): ToolExecutionResult {
        val startMs = System.currentTimeMillis() + 3_600_000L
        val endMs = startMs + durationMinutes * 60_000L
        val intent = Intent(Intent.ACTION_INSERT).apply {
            data = CalendarContract.Events.CONTENT_URI
            putExtra(CalendarContract.Events.TITLE, title)
            putExtra(CalendarContract.Events.EVENT_LOCATION, location)
            putExtra(CalendarContract.Events.DESCRIPTION, description)
            putExtra(CalendarContract.EXTRA_EVENT_BEGIN_TIME, startMs)
            putExtra(CalendarContract.EXTRA_EVENT_END_TIME, endMs)
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return launchIntent(intent, "Opened Calendar to create \"$title\"", "No Calendar app available.")
    }

    fun copyToClipboard(text: String): ToolExecutionResult {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            ?: return ToolExecutionResult(false, "Clipboard unavailable.")
        cm.setPrimaryClip(ClipData.newPlainText("Claude Duet", text))
        return ToolExecutionResult(true, "Copied to clipboard (${text.length} chars)", reversible = true)
    }

    fun readClipboard(): ToolExecutionResult {
        val cm = context.getSystemService(Context.CLIPBOARD_SERVICE) as? ClipboardManager
            ?: return ToolExecutionResult(false, "Clipboard unavailable.")
        val clip = cm.primaryClip?.getItemAt(0)?.coerceToText(context)?.toString().orEmpty()
        return if (clip.isBlank()) {
            ToolExecutionResult(true, "Clipboard is empty.")
        } else {
            ToolExecutionResult(true, "Read clipboard (${clip.length} chars)", detail = clip.take(600))
        }
    }

    fun shareText(text: String, title: String): ToolExecutionResult {
        val send = Intent(Intent.ACTION_SEND).apply {
            type = "text/plain"
            putExtra(Intent.EXTRA_TEXT, text)
        }
        val chooser = Intent.createChooser(send, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return launchIntent(chooser, "Opened share sheet", "Could not open share sheet.")
    }

    fun openUrl(url: String): ToolExecutionResult {
        val normalized = if (url.startsWith("http://") || url.startsWith("https://")) url else "https://$url"
        val intent = Intent(Intent.ACTION_VIEW, Uri.parse(normalized)).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return launchIntent(intent, "Opened $normalized", "No browser available.")
    }

    fun getDeviceStatusSummary(): String {
        val batteryIntent = context.registerReceiver(null, IntentFilter(Intent.ACTION_BATTERY_CHANGED))
        val level = batteryIntent?.getIntExtra(BatteryManager.EXTRA_LEVEL, -1) ?: -1
        val scale = batteryIntent?.getIntExtra(BatteryManager.EXTRA_SCALE, 100) ?: 100
        val batteryPct = if (level >= 0 && scale > 0) (level * 100) / scale else -1
        val charging = batteryIntent?.getIntExtra(BatteryManager.EXTRA_STATUS, -1) == BatteryManager.BATTERY_STATUS_CHARGING

        val am = context.getSystemService(Context.AUDIO_SERVICE) as? AudioManager
        val ringer = when (am?.ringerMode) {
            AudioManager.RINGER_MODE_SILENT -> "Silent"
            AudioManager.RINGER_MODE_VIBRATE -> "Vibrate"
            else -> "Normal"
        }

        val cm = context.getSystemService(Context.CONNECTIVITY_SERVICE) as? ConnectivityManager
        val caps = cm?.getNetworkCapabilities(cm.activeNetwork)
        val network = when {
            caps?.hasTransport(NetworkCapabilities.TRANSPORT_WIFI) == true -> "Wi-Fi"
            caps?.hasTransport(NetworkCapabilities.TRANSPORT_CELLULAR) == true -> "Cellular"
            else -> "Offline"
        }

        val freeGb = runCatching {
            val stat = StatFs(Environment.getDataDirectory().path)
            (stat.availableBytes / (1024L * 1024L * 1024L))
        }.getOrDefault(-1L)

        val notifEnabled = isNotificationListenerEnabled()
        val accessEnabled = isAccessibilityEnabled()

        return buildString {
            append("Battery: ${if (batteryPct >= 0) "$batteryPct%" else "N/A"}${if (charging) " (charging)" else ""}")
            append(" · Network: $network")
            append(" · Ringer: $ringer")
            if (freeGb >= 0) append(" · Storage free: ${freeGb}GB")
            append(" · Notif Access: ${if (notifEnabled) "ON" else "OFF"}")
            append(" · Screen Pilot: ${if (accessEnabled) "ON" else "OFF"}")
        }
    }

    @SuppressLint("MissingPermission")
    fun getLocationSummary(): ToolExecutionResult {
        val granted = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION,
        ) == PackageManager.PERMISSION_GRANTED
        if (!granted) {
            return ToolExecutionResult(false, "Coarse location permission not granted yet.")
        }
        val lm = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return ToolExecutionResult(false, "Location manager unavailable.")
        val loc = lm.getLastKnownLocation(LocationManager.NETWORK_PROVIDER)
            ?: lm.getLastKnownLocation(LocationManager.GPS_PROVIDER)
        return if (loc != null) {
            ToolExecutionResult(true, "Approx location: ${"%.3f".format(loc.latitude)}, ${"%.3f".format(loc.longitude)}")
        } else {
            ToolExecutionResult(false, "No recent cached location available.")
        }
    }

    fun inspectActiveScreen(): ToolExecutionResult {
        val service = DuetAccessibilityService.instance
            ?: return ToolExecutionResult(false, "Screen Pilot is off. Enable it in Android Accessibility Settings to read active screens.")
        val summary = service.captureScreenSummary()
        return ToolExecutionResult(true, "Read active screen from ${summary.first}", detail = summary.second)
    }

    fun executeScreenTap(target: String): ToolExecutionResult {
        val service = DuetAccessibilityService.instance
            ?: return ToolExecutionResult(false, "Screen Pilot is off.")
        val ok = service.performClickByLabel(target)
        return ToolExecutionResult(ok, if (ok) "Tapped \"$target\"" else "Could not find clickable \"$target\" on screen.")
    }

    fun executeScreenType(target: String, text: String): ToolExecutionResult {
        val service = DuetAccessibilityService.instance
            ?: return ToolExecutionResult(false, "Screen Pilot is off.")
        val ok = service.performTypeText(target, text)
        return ToolExecutionResult(ok, if (ok) "Entered text into \"$target\"" else "Could not find text field \"$target\".")
    }

    fun isNotificationListenerEnabled(): Boolean {
        val cn = ComponentName(context, DuetNotificationListenerService::class.java)
        val flat = Settings.Secure.getString(context.contentResolver, "enabled_notification_listeners") ?: return false
        return flat.split(":").any { it == cn.flattenToString() }
    }

    fun isAccessibilityEnabled(): Boolean {
        return DuetAccessibilityService.instance != null
    }

    fun openNotificationListenerSettings() {
        val intent = Intent(Settings.ACTION_NOTIFICATION_LISTENER_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    fun openAccessibilitySettings() {
        val intent = Intent(Settings.ACTION_ACCESSIBILITY_SETTINGS).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        runCatching { context.startActivity(intent) }
    }

    private fun launchIntent(intent: Intent, successMsg: String, fallbackMsg: String): ToolExecutionResult {
        return runCatching {
            context.startActivity(intent)
            ToolExecutionResult(true, successMsg)
        }.getOrElse {
            ToolExecutionResult(false, fallbackMsg)
        }
    }
}
