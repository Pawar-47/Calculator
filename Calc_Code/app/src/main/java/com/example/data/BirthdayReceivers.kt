package com.example.data

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.engine.BirthdayMath
import com.example.widget.NextBirthdayWidget
import java.util.Date
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch

/** The birthday alarm itself: the notification, with a snooze action. */
class BirthdayAlarmReceiver : BroadcastReceiver() {

    companion object {
        const val ACTION_REMIND = "com.example.action.BIRTHDAY_REMIND"
        const val ACTION_SNOOZE = "com.example.action.BIRTHDAY_SNOOZE"
    }

    override fun onReceive(context: Context, intent: Intent) {
        val name = intent.getStringExtra(BirthdayReminders.EXTRA_NAME) ?: return
        val dobMillis = intent.getLongExtra(BirthdayReminders.EXTRA_DOB, 0L)
        if (dobMillis == 0L) return

        val profile = ProfileEntity(
            id = intent.getLongExtra(BirthdayReminders.EXTRA_PROFILE_ID, 0L),
            name = name,
            dateOfBirthMillis = dobMillis,
            reminderHour = intent.getIntExtra(BirthdayReminders.EXTRA_HOUR, 9),
            reminderMinute = intent.getIntExtra(BirthdayReminders.EXTRA_MINUTE, 0),
        )

        if (intent.action == ACTION_SNOOZE) {
            BirthdayReminders.snooze(context, profile)
            return
        }

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS,
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        BirthdayReminders.ensureChannel(context)

        val turning = BirthdayMath.ageTurning(Date(dobMillis))
        val open = PendingIntent.getActivity(
            context,
            profile.id.toInt() + 20_000,
            Intent(context, MainActivity::class.java)
                .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )
        val snooze = PendingIntent.getBroadcast(
            context,
            profile.id.toInt() + 30_000,
            Intent(context, BirthdayAlarmReceiver::class.java)
                .setAction(ACTION_SNOOZE)
                .putExtra(BirthdayReminders.EXTRA_PROFILE_ID, profile.id)
                .putExtra(BirthdayReminders.EXTRA_NAME, name)
                .putExtra(BirthdayReminders.EXTRA_DOB, dobMillis)
                .putExtra(BirthdayReminders.EXTRA_HOUR, profile.reminderHour)
                .putExtra(BirthdayReminders.EXTRA_MINUTE, profile.reminderMinute),
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
        )

        val notification = NotificationCompat.Builder(context, BirthdayReminders.CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_birthday)
            .setContentTitle("$name's birthday")
            .setContentText("Turns $turning today — wish them well.")
            .setContentIntent(open)
            .setAutoCancel(true)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .addAction(0, "Snooze 1 day", snooze)
            .build()

        NotificationManagerCompat.from(context).notify(profile.id.toInt(), notification)
    }
}

/**
 * Puts every birthday alarm back after a restart, a time zone change or an update — Android drops
 * all alarms when the phone reboots.
 */
class BirthdayBootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val action = intent.action ?: return
        if (action != Intent.ACTION_BOOT_COMPLETED &&
            action != Intent.ACTION_TIMEZONE_CHANGED &&
            action != Intent.ACTION_TIME_CHANGED &&
            action != Intent.ACTION_MY_PACKAGE_REPLACED
        ) {
            return
        }
        val pending = goAsync()
        val app = context.applicationContext
        CoroutineScope(Dispatchers.IO).launch {
            try {
                BirthdayReminders.ensureChannel(app)
                val profiles = AppDatabase.getDatabase(app).profileDao().getAllOnce()
                BirthdayReminders.scheduleAll(app, profiles)
                NextBirthdayWidget.save(app, profiles)
            } finally {
                pending.finish()
            }
        }
    }
}
