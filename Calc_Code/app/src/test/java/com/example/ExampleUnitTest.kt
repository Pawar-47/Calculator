package com.example

import com.example.engine.AgeCalculatorEngine
import org.junit.Assert.*
import org.junit.Test
import java.util.Calendar

class ExampleUnitTest {
    @Test
    fun mainActivity_isInManifestExpectedPackage() {
        assertEquals("com.example.MainActivity", MainActivity::class.java.name)
    }

    @Test
    fun ageCalculation_exactAndLeapYear() {
        val dob = Calendar.getInstance().apply { set(2000, Calendar.FEBRUARY, 29) }.time
        val ref = Calendar.getInstance().apply { set(2025, Calendar.MARCH, 1) }.time

        val res = AgeCalculatorEngine.calculateAge(dob, ref)
        assertEquals(25, res.years)
        assertEquals(0, res.months)
        assertTrue(res.totalDays > 9100)
        assertEquals("Pisces", res.zodiacSign)
        assertEquals("Dragon", res.chineseZodiac)
    }

    @Test
    fun dateDifference_andWorkingDays_areAccurate() {
        val start = Calendar.getInstance().apply { set(2025, Calendar.JANUARY, 1) }.time
        val end = Calendar.getInstance().apply { set(2026, Calendar.JANUARY, 1) }.time

        val diff = AgeCalculatorEngine.calculateDateDifference(start, end)
        assertEquals(1, diff.years)
        assertEquals(0, diff.months)
        assertEquals(0, diff.days)
        assertEquals(365L, diff.totalDays)

        val workDays = AgeCalculatorEngine.calculateWorkingDays(start, end, includeWeekends = false)
        assertTrue(workDays in 260..263)
    }

    @Test
    fun planetaryAges_andMilestones_returnValidData() {
        val dob = Calendar.getInstance().apply { set(2000, Calendar.JANUARY, 1) }.time
        val ref = Calendar.getInstance().apply { set(2025, Calendar.JANUARY, 1) }.time

        val planets = AgeCalculatorEngine.calculatePlanetaryAges(dob, ref)
        assertEquals(8, planets.size)
        assertEquals("Earth", planets[2].planet)

        val milestones = AgeCalculatorEngine.calculateMilestones(dob)
        assertTrue(milestones.isNotEmpty())

        val stats = AgeCalculatorEngine.calculateLifeStats(dob, ref)
        assertTrue(stats.heartbeats > 0)
    }
}
