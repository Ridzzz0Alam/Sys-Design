package com.sysdesign.app.notify

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.sysdesign.app.MainActivity
import com.sysdesign.app.R
import com.sysdesign.app.container
import com.sysdesign.app.data.model.Settings
import com.sysdesign.app.domain.Days
import com.sysdesign.app.domain.DailyPicker
import com.sysdesign.app.domain.stats
import java.time.DayOfWeek
import java.time.LocalDateTime
import java.time.ZoneId
import java.time.temporal.TemporalAdjusters

enum class ReminderKind(val requestCode: Int) { DAILY(100), EVENING(101), WEEKLY(102) }

object Routes {
    const val EXTRA_ROUTE = "route"
}

object Notifications {
    const val CH_DAILY = "daily_question"
    const val CH_STREAK = "streak"
    const val CH_WEEKLY = "weekly_summary"

    fun createChannels(context: Context) {
        val nm = context.getSystemService(NotificationManager::class.java)
        nm.createNotificationChannel(NotificationChannel(CH_DAILY, "Daily question", NotificationManager.IMPORTANCE_DEFAULT).apply {
            description = "Your question of the day"
        })
        nm.createNotificationChannel(NotificationChannel(CH_STREAK, "Streak reminders", NotificationManager.IMPORTANCE_HIGH).apply {
            description = "Evening reminder when your streak is at risk"
        })
        nm.createNotificationChannel(NotificationChannel(CH_WEEKLY, "Weekly summary", NotificationManager.IMPORTANCE_LOW).apply {
            description = "Sunday recap of your week"
        })
    }

    fun canPost(context: Context): Boolean =
        Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED

    fun show(context: Context, id: Int, channel: String, title: String, text: String, route: String) {
        if (!canPost(context)) return
        val open = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_SINGLE_TOP
            putExtra(Routes.EXTRA_ROUTE, route)
        }
        val pi = PendingIntent.getActivity(
            context, id, open, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val notification = NotificationCompat.Builder(context, channel)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setColor(0xFF2EC5D3.toInt())
            .setContentTitle(title)
            .setContentText(text)
            .setStyle(NotificationCompat.BigTextStyle().bigText(text))
            .setContentIntent(pi)
            .setAutoCancel(true)
            .build()
        try {
            NotificationManagerCompat.from(context).notify(id, notification)
        } catch (_: SecurityException) {
            // Permission revoked between the check and the call.
        }
    }
}

object ReminderScheduler {

    fun scheduleAll(context: Context, settings: Settings) {
        schedule(context, ReminderKind.DAILY, nextDaily(settings.reminderHour, settings.reminderMinute))
        if (settings.eveningReminder) schedule(context, ReminderKind.EVENING, nextDaily(20, 0)) else cancel(context, ReminderKind.EVENING)
        if (settings.weeklySummary) schedule(context, ReminderKind.WEEKLY, nextSunday()) else cancel(context, ReminderKind.WEEKLY)
    }

    fun scheduleNext(context: Context, kind: ReminderKind) {
        val settings = context.container.store.state.value.settings
        when (kind) {
            ReminderKind.DAILY -> schedule(context, kind, nextDaily(settings.reminderHour, settings.reminderMinute))
            ReminderKind.EVENING -> if (settings.eveningReminder) schedule(context, kind, nextDaily(20, 0))
            ReminderKind.WEEKLY -> if (settings.weeklySummary) schedule(context, kind, nextSunday())
        }
    }

    private fun pendingIntent(context: Context, kind: ReminderKind): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).putExtra(ReminderReceiver.EXTRA_KIND, kind.name)
        return PendingIntent.getBroadcast(
            context, kind.requestCode, intent, PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
    }

    private fun schedule(context: Context, kind: ReminderKind, atMillis: Long) {
        val am = context.getSystemService(AlarmManager::class.java)
        val pi = pendingIntent(context, kind)
        val exactAllowed = Build.VERSION.SDK_INT < Build.VERSION_CODES.S || am.canScheduleExactAlarms()
        if (exactAllowed) {
            am.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pi)
        } else {
            // Inexact but battery friendly: fires within a few minutes of the chosen time.
            am.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, atMillis, pi)
        }
    }

    private fun cancel(context: Context, kind: ReminderKind) {
        context.getSystemService(AlarmManager::class.java).cancel(pendingIntent(context, kind))
    }

    private fun nextDaily(hour: Int, minute: Int): Long {
        val now = LocalDateTime.now()
        var at = now.withHour(hour).withMinute(minute).withSecond(0).withNano(0)
        if (!at.isAfter(now)) at = at.plusDays(1)
        return at.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }

    private fun nextSunday(): Long {
        val now = LocalDateTime.now()
        var at = now.with(TemporalAdjusters.nextOrSame(DayOfWeek.SUNDAY)).withHour(18).withMinute(0).withSecond(0).withNano(0)
        if (!at.isAfter(now)) at = at.plusWeeks(1)
        return at.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }
}

class ReminderReceiver : BroadcastReceiver() {
    companion object {
        const val EXTRA_KIND = "kind"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val kind = intent.getStringExtra(EXTRA_KIND)?.let { runCatching { ReminderKind.valueOf(it) }.getOrNull() } ?: return
        val state = context.container.store.state.value
        val today = Days.today()
        val stats = state.stats(today)
        when (kind) {
            ReminderKind.DAILY -> if (!stats.answeredToday) {
                val q = DailyPicker.questionFor(state, today)
                Notifications.show(
                    context, 1, Notifications.CH_DAILY,
                    "Today's ${q.topic.label} question is ready",
                    q.prompt.take(110) + if (q.prompt.length > 110) "…" else "",
                    "question",
                )
            }
            ReminderKind.EVENING -> if (today !in state.activeDays && stats.streak > 0) {
                Notifications.show(
                    context, 2, Notifications.CH_STREAK,
                    "🔥 Your ${stats.streak}-day streak is at risk",
                    "One quick question keeps it alive. It takes under a minute.",
                    "question",
                )
            }
            ReminderKind.WEEKLY -> {
                val weekStart = Days.weekStart(today)
                val days = state.activeDays.count { it >= weekStart }
                Notifications.show(
                    context, 3, Notifications.CH_WEEKLY,
                    "Your week in system design",
                    "${stats.thisWeekXp} XP · active $days/7 days · level ${stats.level} · streak ${stats.streak}",
                    "progress",
                )
            }
        }
        ReminderScheduler.scheduleNext(context, kind)
    }
}

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val state = context.container.store.state.value
        if (state.onboarded) ReminderScheduler.scheduleAll(context, state.settings)
    }
}
