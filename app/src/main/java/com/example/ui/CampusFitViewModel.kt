package com.example.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import com.example.data.ActivityEntry
import com.example.data.ActivityType
import com.example.data.CalendarDay
import com.example.data.CampusFitData
import com.example.data.CampusFitRepository
import com.example.data.DEFAULT_DAILY_GOAL_MINUTES
import com.example.data.MAX_ACTIVITY_MINUTES
import com.example.data.MIN_ACTIVITY_MINUTES
import com.example.data.WATER_STEP_ML
import com.example.data.WaterEntry
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import java.util.Locale
import java.util.TimeZone
import java.util.UUID

enum class CampusFitTab {
    TODAY,
    WEEK
}

data class WeekDaySummary(
    val day: CalendarDay,
    val activeMinutes: Int,
    val waterMl: Int,
    val entries: List<ActivityEntry>,
    val isToday: Boolean
) {
    val dateIso: String get() = day.toIsoString()
}

data class CampusFitUiState(
    val selectedTab: CampusFitTab = CampusFitTab.TODAY,
    val todayDay: CalendarDay = CalendarDay.fromEpochMillis(System.currentTimeMillis()),
    val todayDisplayDate: String = "",
    val dailyGoalMinutes: Int = DEFAULT_DAILY_GOAL_MINUTES,
    val todayActiveMinutes: Int = 0,
    val todayRingProgress: Float = 0f,
    val todayGoalPercent: Int = 0,
    val todayEntries: List<ActivityEntry> = emptyList(),
    val todayWaterMl: Int = 0,
    val todayWaterCount: Int = 0,
    val canUndoWaterToday: Boolean = false,
    val weekDays: List<WeekDaySummary> = emptyList(),
    val weeklyTotalMinutes: Int = 0,
    val weeklyAverageMinutes: Int = 0,
    val selectedWeekDayIso: String = "",
    val isWeekEmpty: Boolean = true
) {
    val selectedWeekDay: WeekDaySummary?
        get() = weekDays.firstOrNull { it.dateIso == selectedWeekDayIso } ?: weekDays.lastOrNull()
}

class CampusFitViewModel(
    private val repository: CampusFitRepository,
    private val nowMillisProvider: () -> Long = { System.currentTimeMillis() },
    private val timeZoneProvider: () -> TimeZone = { TimeZone.getDefault() },
    private val localeProvider: () -> Locale = { Locale.getDefault() }
) : ViewModel() {

    private var storedData: CampusFitData = repository.load()
    private var currentDay: CalendarDay = computeToday()
    private var selectedTab: CampusFitTab = CampusFitTab.TODAY
    private var selectedWeekDayIso: String = currentDay.toIsoString()

    // Monotonic tie-breaker so entries added in the same millisecond preserve exact order
    private var lastGeneratedTimestamp: Long = 0L

    private val _uiState = MutableStateFlow(
        buildUiState(
            data = storedData,
            today = currentDay,
            tab = selectedTab,
            selectedIso = selectedWeekDayIso,
            timeZone = timeZoneProvider(),
            locale = localeProvider()
        )
    )
    val uiState: StateFlow<CampusFitUiState> = _uiState

    private fun computeToday(): CalendarDay =
        CalendarDay.fromEpochMillis(nowMillisProvider(), timeZoneProvider())

    private fun nextTimestamp(): Long {
        val now = nowMillisProvider()
        val next = if (now <= lastGeneratedTimestamp) lastGeneratedTimestamp + 1L else now
        lastGeneratedTimestamp = next
        return next
    }

    private fun emitState() {
        _uiState.value = buildUiState(
            data = storedData,
            today = currentDay,
            tab = selectedTab,
            selectedIso = selectedWeekDayIso,
            timeZone = timeZoneProvider(),
            locale = localeProvider()
        )
    }

    private fun updateAndPersist(transform: (CampusFitData) -> CampusFitData) {
        val updated = transform(storedData)
        storedData = updated
        repository.save(updated)
        emitState()
    }

    fun refreshDate() {
        val latestToday = computeToday()
        val previousTodayIso = currentDay.toIsoString()
        val latestTodayIso = latestToday.toIsoString()
        if (latestTodayIso != previousTodayIso) {
            currentDay = latestToday
            val validWindow = CalendarDay.lastSevenDays(latestToday, timeZoneProvider())
                .map { it.toIsoString() }
                .toSet()
            if (selectedWeekDayIso == previousTodayIso ||
                selectedWeekDayIso !in validWindow
            ) {
                selectedWeekDayIso = latestTodayIso
            }
            emitState()
        }
    }

    fun millisUntilNextMidnight(): Long =
        CalendarDay.millisUntilNextMidnight(nowMillisProvider(), timeZoneProvider())

    fun selectTab(tab: CampusFitTab) {
        refreshDate()
        selectedTab = tab
        emitState()
    }

    fun selectWeekDay(dateIso: String) {
        selectedWeekDayIso = dateIso
        emitState()
    }

    fun logActivity(type: ActivityType, minutes: Int): ActivityEntry? {
        if (minutes !in MIN_ACTIVITY_MINUTES..MAX_ACTIVITY_MINUTES) return null
        refreshDate()
        val entry = ActivityEntry(
            id = UUID.randomUUID().toString(),
            dateIso = currentDay.toIsoString(),
            type = type,
            minutes = minutes,
            createdAtMillis = nextTimestamp()
        )
        updateAndPersist { current ->
            current.copy(activityEntries = current.activityEntries + entry)
        }
        return entry
    }

    fun deleteActivity(entryId: String): ActivityEntry? {
        refreshDate()
        val target = storedData.activityEntries.firstOrNull { it.id == entryId }
            ?: return null
        updateAndPersist { current ->
            current.copy(
                activityEntries = current.activityEntries.filterNot { it.id == entryId }
            )
        }
        return target
    }

    fun restoreActivity(entry: ActivityEntry) {
        if (storedData.activityEntries.any { it.id == entry.id }) return
        updateAndPersist { current ->
            current.copy(activityEntries = current.activityEntries + entry)
        }
    }

    fun addWater(): WaterEntry {
        refreshDate()
        val entry = WaterEntry(
            id = UUID.randomUUID().toString(),
            dateIso = currentDay.toIsoString(),
            amountMl = WATER_STEP_ML,
            createdAtMillis = nextTimestamp()
        )
        updateAndPersist { current ->
            current.copy(waterEntries = current.waterEntries + entry)
        }
        return entry
    }

    fun undoLastWaterToday(): WaterEntry? {
        refreshDate()
        val todayIso = currentDay.toIsoString()
        val lastToday = storedData.waterEntries
            .filter { it.dateIso == todayIso }
            .maxByOrNull { it.createdAtMillis }
            ?: return null
        updateAndPersist { current ->
            current.copy(
                waterEntries = current.waterEntries.filterNot { it.id == lastToday.id }
            )
        }
        return lastToday
    }

    fun updateDailyGoal(minutes: Int): Boolean {
        if (minutes !in MIN_ACTIVITY_MINUTES..MAX_ACTIVITY_MINUTES) return false
        updateAndPersist { current ->
            current.copy(dailyGoalMinutes = minutes)
        }
        return true
    }

    fun clearAll() {
        refreshDate()
        val cleared = CampusFitData(
            dailyGoalMinutes = DEFAULT_DAILY_GOAL_MINUTES,
            activityEntries = emptyList(),
            waterEntries = emptyList()
        )
        storedData = cleared
        repository.save(cleared)
        selectedWeekDayIso = currentDay.toIsoString()
        emitState()
    }

    private fun buildUiState(
        data: CampusFitData,
        today: CalendarDay,
        tab: CampusFitTab,
        selectedIso: String,
        timeZone: TimeZone,
        locale: Locale
    ): CampusFitUiState {
        val todayIso = today.toIsoString()
        val safeGoal = data.dailyGoalMinutes.coerceIn(MIN_ACTIVITY_MINUTES, MAX_ACTIVITY_MINUTES)

        val entriesByDate = data.activityEntries.groupBy { it.dateIso }
        val waterByDate = data.waterEntries.groupBy { it.dateIso }

        val todayEntries = entriesByDate[todayIso]
            .orEmpty()
            .sortedByDescending { it.createdAtMillis }
        val todayActiveMinutes = todayEntries.sumOf { it.minutes }
        val rawFraction = todayActiveMinutes.toFloat() / safeGoal.toFloat()
        val cappedProgress = rawFraction.coerceIn(0f, 1f)
        val cappedPercent = (cappedProgress * 100f).toInt()

        val todayWaterEntries = waterByDate[todayIso].orEmpty()
        val todayWaterMl = todayWaterEntries.sumOf { it.amountMl }

        val weekCalendarDays = CalendarDay.lastSevenDays(today, timeZone)
        val weekSummaries = weekCalendarDays.map { day ->
            val iso = day.toIsoString()
            val dayEntries = entriesByDate[iso]
                .orEmpty()
                .sortedByDescending { it.createdAtMillis }
            val dayWaterMl = waterByDate[iso].orEmpty().sumOf { it.amountMl }
            WeekDaySummary(
                day = day,
                activeMinutes = dayEntries.sumOf { it.minutes },
                waterMl = dayWaterMl,
                entries = dayEntries,
                isToday = iso == todayIso
            )
        }

        val weeklyTotal = weekSummaries.sumOf { it.activeMinutes }
        val weeklyAverage = kotlin.math.round(weeklyTotal / 7f).toInt()
        val resolvedSelectedIso =
            if (weekSummaries.any { it.dateIso == selectedIso }) selectedIso else todayIso

        return CampusFitUiState(
            selectedTab = tab,
            todayDay = today,
            todayDisplayDate = today.fullDisplayDate(locale, timeZone),
            dailyGoalMinutes = safeGoal,
            todayActiveMinutes = todayActiveMinutes,
            todayRingProgress = cappedProgress,
            todayGoalPercent = cappedPercent,
            todayEntries = todayEntries,
            todayWaterMl = todayWaterMl,
            todayWaterCount = todayWaterEntries.size,
            canUndoWaterToday = todayWaterEntries.isNotEmpty(),
            weekDays = weekSummaries,
            weeklyTotalMinutes = weeklyTotal,
            weeklyAverageMinutes = weeklyAverage,
            selectedWeekDayIso = resolvedSelectedIso,
            isWeekEmpty = weeklyTotal == 0 && weekSummaries.all { it.entries.isEmpty() }
        )
    }

    class Factory(
        private val repository: CampusFitRepository
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            if (modelClass.isAssignableFrom(CampusFitViewModel::class.java)) {
                return CampusFitViewModel(repository) as T
            }
            throw IllegalArgumentException("Unknown ViewModel class: ${modelClass.name}")
        }
    }
}
