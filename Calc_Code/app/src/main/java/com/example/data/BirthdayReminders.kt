package com.example.data

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.engine.BirthdayMath
import java.util.Calendar
import java.util.Date

/**
 * The birthday alarm: one exact alarm per profile, at the profile's own time of day, set as many
 * days ahead as its lead days say. Android 12 and later may refuse an exact alarm; then it is set
 * inexactly rather than not at all.
 */
object BirthdayReminders {
    const val CHANNEL_ID = "birthdays"
    const val EXTRA_PROFILE_ID = "profileId"
    const val EXTRA_NAME = "name"
    const val EXTRA_DOB = "dobMillis"
    const val EXTRA_HOUR = "hour"
    const val EXTRA_MINUTE = "minute"

    private const val BASE_REQUEST = 10_000
    private const val SNOOZE_REQUEST = 500_000

    fun ensureChannel(context: Context) {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) return
        val manager = context.getSystemService(NotificationManager::class.java) ?: return
        val channel = NotificationChannel(
            CHANNEL_ID,
            "Birthday alarm",
            NotificationManager.IMPORTANCE_HIGH,
        ).apply {
            description = "A reminder on the birthday of a saved profile"
        }
        manager.createNotificationChannel(channel)
    }

    fun requestCode(profileId: Long): Int =
        BASE_REQUEST + (profileId % 100_000L).toInt()

    /** When the alarm should ring, counting back the profile's lead days. */
    fun alarmAt(dob: Date, hour: Int, minute: Int, leadDays: Int, now: Date = Date()): Date {
        val birthday = BirthdayMath.nextBirthday(dob, hour, minute, now)
        val offset = Calendar.getInstance().apply {
            time = birthday
            add(Calendar.DAY_OF_MONTH, -leadDays)
        }.time
        if (offset.after(now)) return offset
        val following = BirthdayMath.nextBirthday(dob, hour, minute, birthday)
        return Calendar.getInstance().apply {
            time = following
            add(Calendar.DAY_OF_MONTH, -leadDays)
        }.time
    }

    private fun intent(context: Context, profile: ProfileEntity): Intent =
        Intent(context, BirthdayAlarmReceiver::class.java)
            .setAction(BirthdayAlarmReceiver.ACTION_REMIND)
            .putExtra(EXTRA_PROFILE_ID, profile.id)
            .putExtra(EXTRA_NAME, profile.name)
            .putExtra(EXTRA_DOB, profile.dateOfBirthMillis)
            .putExtra(EXTRA_HOUR, profile.reminderHour)
            .putExtra(EXTRA_MINUTE, profile.reminderMinute)

    private fun pending(context: Context, profile: ProfileEntity, requestCode: Int): PendingIntent =
        PendingIntent.getBroadcast(
            context,
            requestCode,
            intent(context, profile),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

    fun schedule(context: Context, profile: ProfileEntity, now: Date = Date()) {
        val alarms = context.getSystemService(AlarmManager::class.java) ?: return
        val pending = pending(context, profile, requestCode(profile.id))
        if (!profile.reminderEnabled) {
            alarms.cancel(pending)
            return
        }
        val at = alarmAt(
            dob = Date(profile.dateOfBirthMillis),
            hour = profile.reminderHour,
            minute = profile.reminderMinute,
            leadDays = profile.reminderLeadDays,
            now = now,
        )
        set(alarms, at.time, pending)
    }

    fun cancel(context: Context, profileId: Long) {
        val alarms = context.getSystemService(AlarmManager::class.java) ?: return
        alarms.cancel(
            PendingIntent.getBroadcast(
                context,
                requestCode(profileId),
                Intent(context, BirthdayAlarmReceiver::class.java)
                    .setAction(BirthdayAlarmReceiver.ACTION_REMIND),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            ),
        )
    }

    fun scheduleAll(context: Context, profiles: List<ProfileEntity>, now: Date = Date()) {
        profiles.forEach { schedule(context, it, now) }
    }

    /** The notification's "Snooze 1 day": the same reminder, once more tomorrow. */
    fun snooze(context: Context, profile: ProfileEntity) {
        val alarms = context.getSystemService(AlarmManager::class.java) ?: return
        val tomorrow = Date(System.currentTimeMillis() + 24L * 60L * 60L * 1000L)
        set(alarms, tomorrow.time, pending(context, profile, SNOOZE_REQUEST + requestCode(profile.id)))
    }

    private fun set(alarms: AlarmManager, triggerAt: Long, pending: PendingIntent) {
        val exact = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            alarms.canScheduleExactAlarms()
        } else {
            true
        }
        try {
            if (exact) {
                alarms.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
            } else {
                alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
            }
        } catch (error: SecurityException) {
            alarms.setAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, triggerAt, pending)
        }
    }
}
