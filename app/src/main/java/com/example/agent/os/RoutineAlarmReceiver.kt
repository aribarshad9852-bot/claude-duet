package com.example.agent.os

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.os.Build
import androidx.core.app.NotificationCompat
import com.example.MainActivity
import com.example.R

/**
 * Fires scheduled routine reminders using inexact repeating AlarmManager
 * (battery-friendly and Play-compliant).
 */
class RoutineAlarmReceiver : BroadcastReceiver() {

    override fun onReceive(context: Context, intent: Intent) {
        val name = intent.getStringExtra(EXTRA_NAME) ?: "Scheduled routine"
        val prompt = intent.getStringExtra(EXTRA_PROMPT) ?: "Open Claude Duet to run your routine."

        ensureChannel(context)
        val launchIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(EXTRA_LAUNCH_PROMPT, prompt)
        }
        val pi = PendingIntent.getActivity(
            context,
            name.hashCode(),
            launchIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notif = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.mipmap.ic_launcher)
            .setContentTitle(name)
            .setContentText(prompt.take(120))
            .setAutoCancel(true)
            .setContentIntent(pi)
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .build()

        val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
        nm?.notify(name.hashCode(), notif)
    }

    companion object {
        private const val CHANNEL_ID = "duet_routines"
        private const val EXTRA_NAME = "routine_name"
        private const val EXTRA_PROMPT = "routine_prompt"
        const val EXTRA_LAUNCH_PROMPT = "launch_routine_prompt"

        fun scheduleRoutine(
            context: Context,
            routineId: String,
            name: String,
            prompt: String,
            intervalMinutes: Int,
            enabled: Boolean,
        ) {
            val am = context.getSystemService(Context.ALARM_SERVICE) as? AlarmManager ?: return
            val intent = Intent(context, RoutineAlarmReceiver::class.java).apply {
                putExtra(EXTRA_NAME, name)
                putExtra(EXTRA_PROMPT, prompt)
            }
            val pi = PendingIntent.getBroadcast(
                context,
                routineId.hashCode(),
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            if (!enabled || intervalMinutes <= 0) {
                am.cancel(pi)
                return
            }
            val intervalMs = intervalMinutes.toLong() * 60_000L
            am.setInexactRepeating(
                AlarmManager.RTC_WAKEUP,
                System.currentTimeMillis() + intervalMs,
                intervalMs,
                pi,
            )
        }

        private fun ensureChannel(context: Context) {
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val nm = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager ?: return
                val ch = NotificationChannel(
                    CHANNEL_ID,
                    "Agent Routines",
                    NotificationManager.IMPORTANCE_DEFAULT,
                ).apply {
                    description = "Reminders and scheduled workflows from Claude Duet."
                }
                nm.createNotificationChannel(ch)
            }
        }
    }
}
