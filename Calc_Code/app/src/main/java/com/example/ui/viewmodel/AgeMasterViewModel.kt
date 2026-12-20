package com.example.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppDatabase
import com.example.data.BirthdayReminders
import com.example.data.ProfileEntity
import com.example.data.UserPreferences
import com.example.engine.AgeCalculatorEngine
import com.example.engine.AgeResult
import com.example.engine.DateDifferenceResult
import com.example.widget.NextBirthdayWidget
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.util.Calendar
import java.util.Date

class AgeMasterViewModel(application: Application) : AndroidViewModel(application) {
    private val database = AppDatabase.getDatabase(application)
    private val profileDao = database.profileDao()
    private val userPreferences = UserPreferences(application)

    val profiles: StateFlow<List<ProfileEntity>> = profileDao.getAllProfiles()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val darkMode: StateFlow<Boolean> = userPreferences.darkModeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val accentTheme: StateFlow<String> = userPreferences.accentThemeFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "Indigo")

    val timeFormat24: StateFlow<Boolean> = userPreferences.timeFormat24Flow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val notificationsEnabled: StateFlow<Boolean> = userPreferences.notificationsFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), true)

    val reminderHour: StateFlow<Int> = userPreferences.reminderHourFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 9)

    val reminderMinute: StateFlow<Int> = userPreferences.reminderMinuteFlow
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    // Home Calculator State
    private val _dob = MutableStateFlow(defaultDob())
    val dob: StateFlow<Date> = _dob.asStateFlow()

    private val _referenceDate = MutableStateFlow(Date())
    val referenceDate: StateFlow<Date> = _referenceDate.asStateFlow()

    private val _ageResult = MutableStateFlow<AgeResult>(AgeCalculatorEngine.calculateAge(defaultDob()))
    val ageResult: StateFlow<AgeResult> = _ageResult.asStateFlow()

    // Tools States
    private val _diffStart = MutableStateFlow(Date())
    private val _diffEnd = MutableStateFlow(Date())
    private val _diffResult = MutableStateFlow<DateDifferenceResult?>(null)
    val diffResult: StateFlow<DateDifferenceResult?> = _diffResult.asStateFlow()

    private val _compareDob1 = MutableStateFlow(defaultDob())
    private val _compareDob2 = MutableStateFlow(Date())
    val compareDob1 = _compareDob1.asStateFlow()
    val compareDob2 = _compareDob2.asStateFlow()

    private val _eligibilityDob = MutableStateFlow(defaultDob())
    private val _eligibilityTargetDate = MutableStateFlow(Date())
    private val _eligibilityMinYears = MutableStateFlow(18)
    val eligibilityDob = _eligibilityDob.asStateFlow()
    val eligibilityTargetDate = _eligibilityTargetDate.asStateFlow()
    val eligibilityMinYears = _eligibilityMinYears.asStateFlow()

    init {
        BirthdayReminders.ensureChannel(application)
        updateAgeCalculation()
        viewModelScope.launch {
            refreshAlarmsAndWidget()
        }
    }

    fun setDob(newDob: Date) {
        _dob.value = newDob
        updateAgeCalculation()
    }

    fun setReferenceDate(newRef: Date) {
        _referenceDate.value = newRef
        updateAgeCalculation()
    }

    private fun updateAgeCalculation() {
        _ageResult.value = AgeCalculatorEngine.calculateAge(_dob.value, _referenceDate.value)
    }

    private fun defaultDob(): Date {
        val cal = Calendar.getInstance()
        cal.add(Calendar.YEAR, -25)
        cal.set(Calendar.MONTH, Calendar.JANUARY)
        cal.set(Calendar.DAY_OF_MONTH, 1)
        return cal.time
    }

    // Tools calculations
    fun calculateDiff(start: Date, end: Date) {
        _diffStart.value = start
        _diffEnd.value = end
        _diffResult.value = AgeCalculatorEngine.calculateDateDifference(start, end)
    }

    fun setComparisonDob1(date: Date) { _compareDob1.value = date }
    fun setComparisonDob2(date: Date) { _compareDob2.value = date }

    fun setEligibilityParams(dob: Date, target: Date, minYears: Int) {
        _eligibilityDob.value = dob
        _eligibilityTargetDate.value = target
        _eligibilityMinYears.value = minYears
    }

    // Profile actions — every change re-schedules the alarms and the widget
    fun addProfile(profile: ProfileEntity) {
        viewModelScope.launch {
            val id = profileDao.insertProfile(profile)
            BirthdayReminders.schedule(
                getApplication<Application>(),
                profile.copy(id = id),
            )
            refreshAlarmsAndWidget()
        }
    }

    fun addProfiles(profiles: List<ProfileEntity>) {
        viewModelScope.launch {
            profiles.forEach { profileDao.insertProfile(it) }
            refreshAlarmsAndWidget()
        }
    }

    fun updateProfile(profile: ProfileEntity) {
        viewModelScope.launch {
            profileDao.updateProfile(profile)
            BirthdayReminders.schedule(getApplication<Application>(), profile)
            refreshAlarmsAndWidget()
        }
    }

    fun deleteProfile(profile: ProfileEntity) {
        viewModelScope.launch {
            profileDao.deleteProfile(profile)
            BirthdayReminders.cancel(getApplication<Application>(), profile.id)
            refreshAlarmsAndWidget()
        }
    }

    /** Puts a deleted profile back, with the same id, so its alarms come back with it. */
    fun restoreProfile(profile: ProfileEntity) {
        viewModelScope.launch {
            profileDao.insertProfile(profile)
            BirthdayReminders.schedule(getApplication<Application>(), profile)
            refreshAlarmsAndWidget()
        }
    }

    private suspend fun refreshAlarmsAndWidget() {
        val all = profileDao.getAllOnce()
        BirthdayReminders.scheduleAll(getApplication<Application>(), all)
        NextBirthdayWidget.save(getApplication<Application>(), all)
    }

    // Settings actions
    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { userPreferences.setDarkMode(enabled) }
    }

    fun setAccentTheme(theme: String) {
        viewModelScope.launch { userPreferences.setAccentTheme(theme) }
    }

    fun setTimeFormat24(enabled: Boolean) {
        viewModelScope.launch { userPreferences.setTimeFormat24(enabled) }
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        viewModelScope.launch { userPreferences.setNotificationsEnabled(enabled) }
    }

    fun setReminderTime(hour: Int, minute: Int) {
        viewModelScope.launch {
            userPreferences.setReminderTime(hour, minute)
            refreshAlarmsAndWidget()
        }
    }
}
