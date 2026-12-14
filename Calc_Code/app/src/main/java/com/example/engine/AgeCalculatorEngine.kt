package com.example.engine

import java.util.Calendar
import java.util.Date
import java.util.concurrent.TimeUnit
import kotlin.math.abs

data class AgeResult(
    val years: Int,
    val months: Int,
    val days: Int,
    val totalMonths: Long,
    val totalWeeks: Long,
    val totalDays: Long,
    val totalHours: Long,
    val totalMinutes: Long,
    val totalSeconds: Long,
    val birthWeekday: String,
    val nextBirthdayDays: Long,
    val nextBirthdayWeekday: String,
    val zodiacSign: String,
    val chineseZodiac: String,
    val birthstone: String,
    val birthFlower: String,
    val birthSeason: String,
    val generation: String
)

data class DateDifferenceResult(
    val years: Int,
    val months: Int,
    val weeks: Int,
    val days: Int,
    val totalDays: Long,
    val totalHours: Long,
    val totalMinutes: Long
)

data class PlanetaryAge(
    val planet: String,
    val age: Double,
    val orbitalPeriodDays: Double,
    val iconName: String
)

data class LifeStats(
    val heartbeats: Long,
    val breaths: Long,
    val sleepHours: Long,
    val weekends: Long,
    val fullMoons: Long,
    val distanceKm: Long
)

data class Milestone(
    val title: String,
    val description: String,
    val targetDate: Date,
    val isAchieved: Boolean,
    val daysRemaining: Long
)

object AgeCalculatorEngine {

    val WEEKDAYS = listOf("Sunday", "Monday", "Tuesday", "Wednesday", "Thursday", "Friday", "Saturday")
    val MONTH_NAMES = listOf("January", "February", "March", "April", "May", "June", "July", "August", "September", "October", "November", "December")

    private fun toUtcMidnightCalendar(date: Date): Calendar {
        val local = Calendar.getInstance().apply { time = date }
        return Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
            clear()
            set(local.get(Calendar.YEAR), local.get(Calendar.MONTH), local.get(Calendar.DAY_OF_MONTH), 0, 0, 0)
        }
    }

    fun calculateAge(dob: Date, referenceDate: Date = Date()): AgeResult {
        val calDob = toUtcMidnightCalendar(dob)
        val calRef = toUtcMidnightCalendar(referenceDate)

        val dobYear = calDob.get(Calendar.YEAR)
        val dobMonth = calDob.get(Calendar.MONTH)
        val dobDay = calDob.get(Calendar.DAY_OF_MONTH)

        val refYear = calRef.get(Calendar.YEAR)
        val refMonth = calRef.get(Calendar.MONTH)
        val refDay = calRef.get(Calendar.DAY_OF_MONTH)

        var years = refYear - dobYear
        var months = refMonth - dobMonth
        var days = refDay - dobDay

        if (days < 0) {
            months--
            val prevMonthCal = calRef.clone() as Calendar
            prevMonthCal.add(Calendar.MONTH, -1)
            days += prevMonthCal.getActualMaximum(Calendar.DAY_OF_MONTH)
        }
        if (months < 0) {
            years--
            months += 12
        }

        if (years < 0) {
            years = 0
            months = 0
            days = 0
        }

        val diffMillis = calRef.timeInMillis - calDob.timeInMillis
        val totalDays = if (diffMillis > 0) TimeUnit.MILLISECONDS.toDays(diffMillis) else 0L
        val totalMonths = (years * 12L) + months
        val totalWeeks = totalDays / 7L
        val totalHours = totalDays * 24L
        val totalMinutes = totalHours * 60L
        val totalSeconds = totalMinutes * 60L

        val birthWeekdayIndex = calDob.get(Calendar.DAY_OF_WEEK) - 1
        val birthWeekday = WEEKDAYS.getOrElse(birthWeekdayIndex) { "Unknown" }

        // Next birthday calculation
        val nextBday = calDob.clone() as Calendar
        nextBday.set(Calendar.YEAR, refYear)
        if (!nextBday.after(calRef)) {
            nextBday.set(Calendar.YEAR, refYear + 1)
        }
        val nextBdayDiff = nextBday.timeInMillis - calRef.timeInMillis
        val nextBdayDays = if (nextBdayDiff > 0) TimeUnit.MILLISECONDS.toDays(nextBdayDiff) else 0L
        val nextBdayWeekdayIndex = nextBday.get(Calendar.DAY_OF_WEEK) - 1
        val nextBdayWeekday = WEEKDAYS.getOrElse(nextBdayWeekdayIndex) { "Unknown" }

        val zodiac = getZodiacSign(dobMonth + 1, dobDay)
        val chineseZodiac = getChineseZodiac(dobYear)
        val birthstone = getBirthstone(dobMonth + 1)
        val birthFlower = getBirthFlower(dobMonth + 1)
        val birthSeason = getBirthSeason(dobMonth + 1, dobDay)
        val generation = getGeneration(dobYear)

        return AgeResult(
            years = years,
            months = months,
            days = days,
            totalMonths = totalMonths,
            totalWeeks = totalWeeks,
            totalDays = totalDays,
            totalHours = totalHours,
            totalMinutes = totalMinutes,
            totalSeconds = totalSeconds,
            birthWeekday = birthWeekday,
            nextBirthdayDays = nextBdayDays,
            nextBirthdayWeekday = nextBdayWeekday,
            zodiacSign = zodiac,
            chineseZodiac = chineseZodiac,
            birthstone = birthstone,
            birthFlower = birthFlower,
            birthSeason = birthSeason,
            generation = generation
        )
    }

    fun calculateDateDifference(startDate: Date, endDate: Date): DateDifferenceResult {
        val calStart = toUtcMidnightCalendar(startDate)
        val calEnd = toUtcMidnightCalendar(endDate)

        if (calEnd.before(calStart)) {
            return DateDifferenceResult(0, 0, 0, 0, 0, 0, 0)
        }

        val sYear = calStart.get(Calendar.YEAR)
        val sMonth = calStart.get(Calendar.MONTH)
        val sDay = calStart.get(Calendar.DAY_OF_MONTH)

        val eYear = calEnd.get(Calendar.YEAR)
        val eMonth = calEnd.get(Calendar.MONTH)
        val eDay = calEnd.get(Calendar.DAY_OF_MONTH)

        var years = eYear - sYear
        var months = eMonth - sMonth
        var days = eDay - sDay

        if (days < 0) {
            months--
            val prev = calEnd.clone() as Calendar
            prev.add(Calendar.MONTH, -1)
            days += prev.getActualMaximum(Calendar.DAY_OF_MONTH)
        }
        if (months < 0) {
            years--
            months += 12
        }

        val diffMillis = calEnd.timeInMillis - calStart.timeInMillis
        val totalDays = TimeUnit.MILLISECONDS.toDays(diffMillis)
        val totalWeeks = totalDays / 7L
        val totalHours = totalDays * 24L
        val totalMinutes = totalHours * 60L

        return DateDifferenceResult(
            years = years,
            months = months,
            weeks = totalWeeks.toInt(),
            days = days,
            totalDays = totalDays,
            totalHours = totalHours,
            totalMinutes = totalMinutes
        )
    }

    fun addSubtractDate(baseDate: Date, years: Int, months: Int, weeks: Int, days: Int, isAdd: Boolean): Date {
        val cal = Calendar.getInstance().apply { time = baseDate }
        val factor = if (isAdd) 1 else -1
        if (years != 0) cal.add(Calendar.YEAR, years * factor)
        if (months != 0) cal.add(Calendar.MONTH, months * factor)
        if (weeks != 0) cal.add(Calendar.WEEK_OF_YEAR, weeks * factor)
        if (days != 0) cal.add(Calendar.DAY_OF_YEAR, days * factor)
        return cal.time
    }

    fun calculateWorkingDays(startDate: Date, endDate: Date, includeWeekends: Boolean = false): Int {
        val calStart = Calendar.getInstance().apply { time = startDate }
        val calEnd = Calendar.getInstance().apply { time = endDate }
        if (calEnd.before(calStart)) return 0

        var workingDays = 0
        val current = calStart.clone() as Calendar
        while (!current.time.after(calEnd.time)) {
            val dayOfWeek = current.get(Calendar.DAY_OF_WEEK)
            val isWeekend = (dayOfWeek == Calendar.SATURDAY || dayOfWeek == Calendar.SUNDAY)
            if (includeWeekends || !isWeekend) {
                workingDays++
            }
            current.add(Calendar.DAY_OF_MONTH, 1)
        }
        return workingDays
    }

    fun calculatePlanetaryAges(dob: Date, referenceDate: Date = Date()): List<PlanetaryAge> {
        val diffMillis = referenceDate.time - dob.time
        val earthYears = if (diffMillis > 0) diffMillis.toDouble() / (365.25 * 24 * 3600 * 1000) else 0.0

        // Orbital periods in Earth days
        val planets = listOf(
            Triple("Mercury", 87.97, "ic_planet_mercury"),
            Triple("Venus", 224.7, "ic_planet_venus"),
            Triple("Earth", 365.25, "ic_planet_earth"),
            Triple("Mars", 686.98, "ic_planet_mars"),
            Triple("Jupiter", 4332.59, "ic_planet_jupiter"),
            Triple("Saturn", 10759.22, "ic_planet_saturn"),
            Triple("Uranus", 30685.4, "ic_planet_uranus"),
            Triple("Neptune", 60189.0, "ic_planet_neptune")
        )

        return planets.map { (name, orbitalDays, icon) ->
            val planetAge = (earthYears * 365.25) / orbitalDays
            PlanetaryAge(planet = name, age = kotlin.math.round(planetAge * 100.0) / 100.0, orbitalPeriodDays = orbitalDays, iconName = icon)
        }
    }

    fun calculateLifeStats(dob: Date, referenceDate: Date = Date()): LifeStats {
        val diffMillis = referenceDate.time - dob.time
        val totalDays = if (diffMillis > 0) TimeUnit.MILLISECONDS.toDays(diffMillis) else 0L
        val totalHours = totalDays * 24L

        // Averages: 72 heartbeats/min, 16 breaths/min, 8 hours sleep/day, 2/7 weekends, full moon ~ every 29.53 days, orbit ~ 940M km/year
        val heartbeats = totalMinutes(totalDays) * 72L
        val breaths = totalMinutes(totalDays) * 16L
        val sleepHours = totalDays * 8L
        val weekends = (totalDays / 7L) * 2L
        val fullMoons = (totalDays.toDouble() / 29.53).toLong()
        val years = totalDays.toDouble() / 365.25
        val distanceKm = (years * 940_000_000.0).toLong()

        return LifeStats(
            heartbeats = heartbeats,
            breaths = breaths,
            sleepHours = sleepHours,
            weekends = weekends,
            fullMoons = fullMoons,
            distanceKm = distanceKm
        )
    }

    private fun totalMinutes(totalDays: Long): Long = totalDays * 24L * 60L

    fun calculateMilestones(dob: Date): List<Milestone> {
        val calDob = Calendar.getInstance().apply { time = dob }
        val now = Date()
        val list = mutableListOf<Milestone>()

        // 1,000 days
        list.add(createMilestone("1,000th Day Alive", "A milestone of 1,000 days of life", dob, 1000, Calendar.DAY_OF_YEAR, now))
        // 5,000 days
        list.add(createMilestone("5,000th Day Alive", "5,000 days of memories", dob, 5000, Calendar.DAY_OF_YEAR, now))
        // 10,000 days (~27.4 years)
        list.add(createMilestone("10,000th Day Alive", "The 10,000 days celebration", dob, 10000, Calendar.DAY_OF_YEAR, now))
        // 20,000 days (~54.7 years)
        list.add(createMilestone("20,000th Day Alive", "A magnificent 20,000 days", dob, 20000, Calendar.DAY_OF_YEAR, now))
        // 100,000 hours (~11.4 years)
        list.add(createMilestone("100,000th Hour Alive", "100,000 hours lived", dob, 100000L, Calendar.HOUR_OF_DAY, now))
        // 1 Million minutes (~1.9 years)
        list.add(createMilestone("1 Million Minutes", "One million minutes of existence", dob, 1_000_000L, Calendar.MINUTE, now))
        // 1 Billion seconds (~31.7 years)
        list.add(createMilestone("1 Billion Seconds", "The billionaire of seconds club", dob, 1_000_000_000L, Calendar.SECOND, now))

        return list.sortedBy { it.targetDate }
    }

    private fun createMilestone(title: String, desc: String, dob: Date, amount: Long, calendarField: Int, now: Date): Milestone {
        val targetCal = Calendar.getInstance().apply {
            time = dob
            when (calendarField) {
                Calendar.DAY_OF_YEAR -> add(Calendar.DAY_OF_YEAR, amount.toInt())
                Calendar.HOUR_OF_DAY -> add(Calendar.HOUR_OF_DAY, amount.toInt())
                Calendar.MINUTE -> add(Calendar.MINUTE, amount.toInt())
                Calendar.SECOND -> add(Calendar.SECOND, amount.toInt())
            }
        }
        val diffMillis = targetCal.timeInMillis - now.time
        val daysRemaining = if (diffMillis > 0) TimeUnit.MILLISECONDS.toDays(diffMillis) else 0L
        val isAchieved = targetCal.time.before(now) || targetCal.time == now
        return Milestone(title, desc, targetCal.time, isAchieved, daysRemaining)
    }

    private fun getZodiacSign(month: Int, day: Int): String {
        return when (month) {
            1 -> if (day <= 19) "Capricorn" else "Aquarius"
            2 -> if (day <= 18) "Aquarius" else "Pisces"
            3 -> if (day <= 20) "Pisces" else "Aries"
            4 -> if (day <= 19) "Aries" else "Taurus"
            5 -> if (day <= 20) "Taurus" else "Gemini"
            6 -> if (day <= 20) "Gemini" else "Cancer"
            7 -> if (day <= 22) "Cancer" else "Leo"
            8 -> if (day <= 22) "Leo" else "Virgo"
            9 -> if (day <= 22) "Virgo" else "Libra"
            10 -> if (day <= 22) "Libra" else "Scorpio"
            11 -> if (day <= 21) "Scorpio" else "Sagittarius"
            12 -> if (day <= 21) "Sagittarius" else "Capricorn"
            else -> "Unknown"
        }
    }

    private fun getChineseZodiac(year: Int): String {
        val animals = listOf("Monkey", "Rooster", "Dog", "Pig", "Rat", "Ox", "Tiger", "Rabbit", "Dragon", "Snake", "Horse", "Goat")
        return animals[year % 12]
    }

    private fun getBirthstone(month: Int): String {
        return when (month) {
            1 -> "Garnet"
            2 -> "Amethyst"
            3 -> "Aquamarine"
            4 -> "Diamond"
            5 -> "Emerald"
            6 -> "Pearl / Alexandrite"
            7 -> "Ruby"
            8 -> "Peridot"
            9 -> "Sapphire"
            10 -> "Opal / Tourmaline"
            11 -> "Topaz / Citrine"
            12 -> "Turquoise / Tanzanite"
            else -> "Gemstone"
        }
    }

    private fun getBirthFlower(month: Int): String {
        return when (month) {
            1 -> "Carnation / Snowdrop"
            2 -> "Violet / Primrose"
            3 -> "Daffodil"
            4 -> "Daisy / Sweet Pea"
            5 -> "Lily of the Valley"
            6 -> "Rose / Honeysuckle"
            7 -> "Larkspur / Water Lily"
            8 -> "Gladiolus / Poppy"
            9 -> "Aster / Morning Glory"
            10 -> "Marigold"
            11 -> "Chrysanthemum"
            12 -> "Narcissus / Holly"
            else -> "Flower"
        }
    }

    private fun getBirthSeason(month: Int, day: Int): String {
        return when (month) {
            3 -> if (day >= 20) "Spring" else "Winter"
            4, 5 -> "Spring"
            6 -> if (day >= 21) "Summer" else "Spring"
            7, 8 -> "Summer"
            9 -> if (day >= 22) "Autumn" else "Summer"
            10, 11 -> "Autumn"
            12 -> if (day >= 21) "Winter" else "Autumn"
            1, 2 -> "Winter"
            else -> "Unknown"
        }
    }

    private fun getGeneration(year: Int): String {
        return when {
            year >= 2013 -> "Generation Alpha"
            year >= 1997 -> "Generation Z"
            year >= 1981 -> "Millennial (Gen Y)"
            year >= 1965 -> "Generation X"
            year >= 1946 -> "Baby Boomer"
            else -> "Silent Generation / Greatest"
        }
    }
}
