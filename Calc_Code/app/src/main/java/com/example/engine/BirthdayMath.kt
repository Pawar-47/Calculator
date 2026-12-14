package com.example.engine

import java.util.Calendar
import java.util.Date
import java.util.concurrent.TimeUnit

/**
 * The date maths the birthday alarm and the birthday calendar need: when the next birthday falls,
 * how many days away it is, which age it turns, and the calendar facts around a year.
 */
object BirthdayMath {

    fun isLeapYear(year: Int): Boolean =
        (year % 4 == 0 && year % 100 != 0) || year % 400 == 0

    fun daysInYear(year: Int): Int = if (isLeapYear(year)) 366 else 365

    fun daysInFebruary(year: Int): Int = if (isLeapYear(year)) 29 else 28

    /** The next birthday at the given time of day; today counts once the time has passed. */
    fun nextBirthday(dob: Date, hour: Int, minute: Int, now: Date = Date()): Date {
        val birth = Calendar.getInstance().apply { time = dob }
        val month = birth.get(Calendar.MONTH)
        val day = birth.get(Calendar.DAY_OF_MONTH)
        val today = Calendar.getInstance().apply { time = now }

        fun at(year: Int): Date = Calendar.getInstance().apply {
            clear()
            set(year, month, 1)
            set(Calendar.DAY_OF_MONTH, minOf(day, getActualMaximum(Calendar.DAY_OF_MONTH)))
            set(Calendar.HOUR_OF_DAY, hour)
            set(Calendar.MINUTE, minute)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }.time

        val thisYear = at(today.get(Calendar.YEAR))
        return if (thisYear.after(now)) thisYear else at(today.get(Calendar.YEAR) + 1)
    }

    /** Days from today to the next birthday, both counted at midnight. */
    fun daysUntil(dob: Date, now: Date = Date()): Long {
        val next = nextBirthday(dob, 0, 0, now)
        val a = Calendar.getInstance().apply {
            time = next
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val b = Calendar.getInstance().apply {
            time = now
            set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0)
            set(Calendar.MILLISECOND, 0)
        }
        val days = TimeUnit.MILLISECONDS.toDays(a.timeInMillis - b.timeInMillis)
        return if (days < 0) 0 else days
    }

    /** The age the person turns on their next birthday. */
    fun ageTurning(dob: Date, now: Date = Date()): Int {
        val next = nextBirthday(dob, 0, 0, now)
        val birth = Calendar.getInstance().apply { time = dob }
        val on = Calendar.getInstance().apply { time = next }
        return on.get(Calendar.YEAR) - birth.get(Calendar.YEAR)
    }

    fun weekdayName(date: Date): String {
        val index = Calendar.getInstance().apply { time = date }.get(Calendar.DAY_OF_WEEK) - 1
        return AgeCalculatorEngine.WEEKDAYS.getOrElse(index) { "Unknown" }
    }

    /** The day of the year, 0-based, so 0 is 1 January. */
    fun dayOfYear(date: Date): Int =
        Calendar.getInstance().apply { time = date }.get(Calendar.DAY_OF_YEAR) - 1

    /** Every saved birthday that falls on one of the days of the month being shown. */
    fun birthdayDaysInMonth(month: Int, dates: List<Date>): Set<Int> =
        dates.mapNotNull { date ->
            val cal = Calendar.getInstance().apply { time = date }
            if (cal.get(Calendar.MONTH) == month) cal.get(Calendar.DAY_OF_MONTH) else null
        }.toSet()
}
