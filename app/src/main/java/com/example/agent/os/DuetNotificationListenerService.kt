package com.example.agent.os

import android.app.Notification
import android.app.PendingIntent
import android.app.RemoteInput
import android.content.Intent
import android.os.Bundle
import android.service.notification.NotificationListenerService
import android.service.notification.StatusBarNotification
import com.example.model.CapturedNotificationItem
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale
import java.util.concurrent.ConcurrentHashMap

/**
 * Opt-in Notification Reader & Quick-Reply Service.
 * Only receives notifications after the user explicitly enables Notification Access
 * in Android Settings. Stores recent alerts purely in memory for digest & reply staging.
 */
class DuetNotificationListenerService : NotificationListenerService() {

    override fun onListenerConnected() {
        super.onListenerConnected()
        _isConnected.value = true
    }

    override fun onListenerDisconnected() {
        super.onListenerDisconnected()
        _isConnected.value = false
    }

    override fun onNotificationPosted(sbn: StatusBarNotification?) {
        sbn ?: return
        if (sbn.packageName == packageName || sbn.isOngoing) return
        val extras = sbn.notification.extras ?: return
        val title = extras.getCharSequence(Notification.EXTRA_TITLE)?.toString().orEmpty().trim()
        val body = extras.getCharSequence(Notification.EXTRA_TEXT)?.toString().orEmpty().trim()
        if (title.isBlank() && body.isBlank()) return

        val appName = runCatching {
            val ai = packageManager.getApplicationInfo(sbn.packageName, 0)
            packageManager.getApplicationLabel(ai).toString()
        }.getOrDefault(sbn.packageName.substringAfterLast('.'))

        val priority = when {
            sbn.notification.category == Notification.CATEGORY_CALL -> "Urgent"
            sbn.notification.category == Notification.CATEGORY_MESSAGE -> "Message"
            sbn.notification.category == Notification.CATEGORY_EMAIL -> "Email"
            else -> "Normal"
        }

        val timeFmt = SimpleDateFormat("h:mm a", Locale.getDefault()).format(Date(sbn.postTime))
        val id = "${sbn.key}_${sbn.postTime}"
        val item = CapturedNotificationItem(
            id = id,
            appName = appName,
            packageName = sbn.packageName,
            title = title.ifBlank { appName },
            body = body.take(280),
            timestampLabel = timeFmt,
            priority = priority,
        )

        replyActions[id] = findReplyAction(sbn.notification)
        _notifications.value = (listOf(item) + _notifications.value.filterNot { it.id == id }).take(30)
    }

    private fun findReplyAction(notification: Notification): ReplyHandle? {
        val actions = notification.actions ?: return null
        for (action in actions) {
            val inputs = action.remoteInputs ?: continue
            val first = inputs.firstOrNull() ?: continue
            val pi = action.actionIntent ?: continue
            return ReplyHandle(pi, first)
        }
        return null
    }

    private data class ReplyHandle(val pendingIntent: PendingIntent, val remoteInput: RemoteInput)

    companion object {
        private val _isConnected = MutableStateFlow(false)
        val isConnected: StateFlow<Boolean> = _isConnected.asStateFlow()

        private val _notifications = MutableStateFlow<List<CapturedNotificationItem>>(emptyList())
        val notifications: StateFlow<List<CapturedNotificationItem>> = _notifications.asStateFlow()

        private val replyActions = ConcurrentHashMap<String, ReplyHandle?>()

        fun dismiss(id: String) {
            _notifications.value = _notifications.value.filterNot { it.id == id }
            replyActions.remove(id)
        }

        fun sendQuickReply(context: android.content.Context, id: String, replyText: String): Boolean {
            val handle = replyActions[id] ?: return false
            return runCatching {
                val intent = Intent()
                val bundle = Bundle().apply {
                    putCharSequence(handle.remoteInput.resultKey, replyText)
                }
                RemoteInput.addResultsToIntent(arrayOf(handle.remoteInput), intent, bundle)
                handle.pendingIntent.send(context, 0, intent)
                true
            }.getOrDefault(false)
        }
    }
}
