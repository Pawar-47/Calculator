package com.example.widget

import android.app.PendingIntent
import android.appwidget.AppWidgetManager
import android.appwidget.AppWidgetProvider
import android.content.ComponentName
import android.content.Context
import android.content.Intent
import android.widget.RemoteViews
import com.example.MainActivity
import com.example.R
import com.example.data.ProfileEntity
import com.example.engine.BirthdayMath
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

/**
 * The home-screen widget: whose birthday comes next, in how many days, and on which date. The app
 * writes the summary whenever a profile changes, so the widget never touches the database.
 */
class NextBirthdayWidget : AppWidgetProvider() {

    override fun onUpdate(
        context: Context,
        appWidgetManager: AppWidgetManager,
        appWidgetIds: IntArray,
    ) {
        appWidgetIds.forEach { id -> appWidgetManager.updateAppWidget(id, views(context)) }
    }

    companion object {
        private const val PREFS = "next_birthday_widget"
        private const val KEY_NAME = "name"
        private const val KEY_DAYS = "days"
        private const val KEY_DATE = "date"

        fun views(context: Context): RemoteViews {
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val name = prefs.getString(KEY_NAME, null)
            val days = prefs.getString(KEY_DAYS, null)
            val date = prefs.getString(KEY_DATE, null)

            val views = RemoteViews(context.packageName, R.layout.widget_next_birthday)
            views.setTextViewText(
                R.id.widget_name,
                name ?: "No birthdays yet",
            )
            views.setTextViewText(
                R.id.widget_days,
                when {
                    name == null -> "Add a profile to see it here"
                    days == "0" -> "Today"
                    days == "1" -> "Tomorrow"
                    days != null -> "In $days days"
                    else -> ""
                },
            )
            views.setTextViewText(R.id.widget_date, date ?: "")

            val open = PendingIntent.getActivity(
                context,
                0,
                Intent(context, MainActivity::class.java),
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE,
            )
            views.setOnClickPendingIntent(R.id.widget_root, open)
            return views
        }

        /** The profile whose birthday comes first, as the widget shows it. */
        fun save(context: Context, profiles: List<ProfileEntity>) {
            val upcoming = profiles
                .filter { it.reminderEnabled }
                .minByOrNull { BirthdayMath.daysUntil(Date(it.dateOfBirthMillis)) }
                ?: profiles.minByOrNull { BirthdayMath.daysUntil(Date(it.dateOfBirthMillis)) }

            val editor = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE).edit()
            if (upcoming == null) {
                editor.clear()
            } else {
                val dob = Date(upcoming.dateOfBirthMillis)
                val next = BirthdayMath.nextBirthday(dob, 0, 0)
                editor.putString(KEY_NAME, upcoming.name)
                editor.putString(KEY_DAYS, BirthdayMath.daysUntil(dob).toString())
                editor.putString(
                    KEY_DATE,
                    SimpleDateFormat("dd MMM yyyy", Locale.getDefault()).format(next),
                )
            }
            editor.apply()
            update(context)
        }

        fun update(context: Context) {
            val manager = AppWidgetManager.getInstance(context) ?: return
            val ids = manager.getAppWidgetIds(ComponentName(context, NextBirthdayWidget::class.java))
            if (ids.isEmpty()) return
            ids.forEach { id -> manager.updateAppWidget(id, views(context)) }
        }
    }
}
