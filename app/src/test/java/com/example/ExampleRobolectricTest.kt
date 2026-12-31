package com.example

import android.content.Context
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.assertIsEnabled
import androidx.compose.ui.test.assertIsNotEnabled
import androidx.compose.ui.test.assertTextEquals
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performScrollToKey
import androidx.compose.ui.test.performTextInput
import androidx.test.core.app.ApplicationProvider
import com.example.data.ActivityType
import com.example.data.DEFAULT_DAILY_GOAL_MINUTES
import com.example.data.SharedPreferencesCampusFitRepository
import com.example.ui.CampusFitApp
import com.example.ui.CampusFitTab
import com.example.ui.CampusFitViewModel
import com.example.ui.theme.CampusFitTheme
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import java.util.Calendar
import java.util.Locale
import java.util.TimeZone

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [36])
class ExampleRobolectricTest {

    @get:Rule
    val composeRule = createComposeRule()

    private lateinit var context: Context
    private val utc = TimeZone.getTimeZone("UTC")
    private val testPrefs = "campus_fit_test_prefs"

    @Before
    fun setUp() {
        context = ApplicationProvider.getApplicationContext()
        context.getSharedPreferences(testPrefs, Context.MODE_PRIVATE).edit().clear().commit()
    }

    private fun epochFor(year: Int, month: Int, day: Int, hour: Int = 10, minute: Int = 0): Long {
        return Calendar.getInstance(utc).apply {
            clear()
            set(year, month - 1, day, hour, minute, 0)
        }.timeInMillis
    }

    private fun newRepo() = SharedPreferencesCampusFitRepository(context, testPrefs)

    @Test
    fun `requested scenario walking 12 plus badminton 18 reaches 30 delete walk leaves 18 and water undo leaves 250`() {
        val fakeNow = epochFor(2026, 12, 31, 10, 0)
        val vm = CampusFitViewModel(
            repository = newRepo(),
            nowMillisProvider = { fakeNow },
            timeZoneProvider = { utc },
            localeProvider = { Locale.US }
        )

        // Starts empty with default 30-minute goal
        assertEquals(0, vm.uiState.value.todayActiveMinutes)
        assertEquals(DEFAULT_DAILY_GOAL_MINUTES, vm.uiState.value.dailyGoalMinutes)
        assertEquals(0, vm.uiState.value.todayWaterMl)
        assertTrue(vm.uiState.value.todayEntries.isEmpty())

        // 12 min walking + 18 min badminton = 30 min (100%)
        val walk = vm.logActivity(ActivityType.WALKING, 12)!!
        assertEquals(12, vm.uiState.value.todayActiveMinutes)
        val badminton = vm.logActivity(ActivityType.BADMINTON, 18)!!
        assertEquals(30, vm.uiState.value.todayActiveMinutes)
        assertEquals(1.0f, vm.uiState.value.todayRingProgress, 0.001f)
        assertEquals(100, vm.uiState.value.todayGoalPercent)

        // Delete walking leaves 18 min
        val deleted = vm.deleteActivity(walk.id)!!
        assertEquals(walk.id, deleted.id)
        assertEquals(18, vm.uiState.value.todayActiveMinutes)
        assertEquals(listOf(badminton.id), vm.uiState.value.todayEntries.map { it.id })

        // Undo restore brings total back to 30 min
        vm.restoreActivity(deleted)
        assertEquals(30, vm.uiState.value.todayActiveMinutes)

        // Two water taps = 500 mL, then Undo = 250 mL
        vm.addWater()
        vm.addWater()
        assertEquals(500, vm.uiState.value.todayWaterMl)
        assertEquals(2, vm.uiState.value.todayWaterCount)
        assertTrue(vm.uiState.value.canUndoWaterToday)

        vm.undoLastWaterToday()
        assertEquals(250, vm.uiState.value.todayWaterMl)
        assertEquals(1, vm.uiState.value.todayWaterCount)
    }

    @Test
    fun `ring caps at 100 percent while displaying actual total above goal`() {
        val fakeNow = epochFor(2026, 12, 31, 14, 0)
        val vm = CampusFitViewModel(
            repository = newRepo(),
            nowMillisProvider = { fakeNow },
            timeZoneProvider = { utc },
            localeProvider = { Locale.US }
        )

        vm.logActivity(ActivityType.GYM, 45)
        assertEquals(45, vm.uiState.value.todayActiveMinutes)
        assertEquals(30, vm.uiState.value.dailyGoalMinutes)
        assertEquals(1.0f, vm.uiState.value.todayRingProgress, 0.001f)
        assertEquals(100, vm.uiState.value.todayGoalPercent)
    }

    @Test
    fun `persists across relaunch and refreshes across midnight`() {
        var fakeNow = epochFor(2026, 12, 31, 23, 50)
        val firstVm = CampusFitViewModel(
            repository = newRepo(),
            nowMillisProvider = { fakeNow },
            timeZoneProvider = { utc },
            localeProvider = { Locale.US }
        )
        firstVm.updateDailyGoal(45)
        firstVm.logActivity(ActivityType.CYCLING, 20)
        firstVm.addWater()

        // Relaunch with brand new ViewModel instance
        val relaunchedVm = CampusFitViewModel(
            repository = newRepo(),
            nowMillisProvider = { fakeNow },
            timeZoneProvider = { utc },
            localeProvider = { Locale.US }
        )
        assertEquals(45, relaunchedVm.uiState.value.dailyGoalMinutes)
        assertEquals(20, relaunchedVm.uiState.value.todayActiveMinutes)
        assertEquals(250, relaunchedVm.uiState.value.todayWaterMl)

        // Advance past midnight to Jan 1, 2027
        fakeNow = epochFor(2027, 1, 1, 0, 5)
        relaunchedVm.refreshDate()
        assertEquals("2027-01-01", relaunchedVm.uiState.value.todayDay.toIsoString())
        assertEquals(0, relaunchedVm.uiState.value.todayActiveMinutes)
        assertEquals(0, relaunchedVm.uiState.value.todayWaterMl)
        assertFalse(relaunchedVm.uiState.value.canUndoWaterToday)
        assertEquals(20, relaunchedVm.uiState.value.weeklyTotalMinutes)

        // Previous day's entry and water remain inspectable in Week tab
        relaunchedVm.selectTab(CampusFitTab.WEEK)
        relaunchedVm.selectWeekDay("2026-12-31")
        val yesterday = relaunchedVm.uiState.value.selectedWeekDay!!
        assertEquals(20, yesterday.activeMinutes)
        assertEquals(250, yesterday.waterMl)
        assertEquals(1, yesterday.entries.size)

        // Clear all resets entries, water, and goal back to 30
        relaunchedVm.clearAll()
        assertEquals(30, relaunchedVm.uiState.value.dailyGoalMinutes)
        assertEquals(0, relaunchedVm.uiState.value.weeklyTotalMinutes)
        assertTrue(relaunchedVm.uiState.value.isWeekEmpty)
    }

    @Test
    fun `compose UI flow verifies logging deleting water undo validation and week tab`() {
        val fakeNow = epochFor(2026, 12, 31, 9, 0)
        val vm = CampusFitViewModel(
            repository = newRepo(),
            nowMillisProvider = { fakeNow },
            timeZoneProvider = { utc },
            localeProvider = { Locale.US }
        )

        composeRule.setContent {
            CampusFitTheme {
                CampusFitApp(viewModel = vm)
            }
        }
        composeRule.waitForIdle()

        // Starts empty
        composeRule.onNodeWithTag("today_active_minutes_value").assertTextEquals("0")
        composeRule.onNodeWithTag("today_screen").performScrollToKey("water_card")
        composeRule.onNodeWithTag("water_total_text").assertTextEquals("0 mL")
        composeRule.onNodeWithTag("undo_water_button").assertIsNotEnabled()

        // Invalid decimal rejected inline in Log activity sheet
        composeRule.onNodeWithTag("today_screen").performScrollToKey("log_activity_cta")
        composeRule.onNodeWithTag("log_activity_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("minutes_input").performScrollTo().performTextInput("12.5")
        composeRule.onNodeWithTag("save_activity_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("minutes_error_text", useUnmergedTree = true)
            .performScrollTo()
            .assertIsDisplayed()
        composeRule.onNodeWithTag("log_sheet_close_button").performScrollTo().performClick()
        composeRule.waitForIdle()

        // Log 12 minutes walking
        composeRule.onNodeWithTag("log_activity_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("activity_type_walking").performScrollTo().performClick()
        composeRule.onNodeWithTag("minutes_input").performScrollTo().performTextInput("12")
        composeRule.onNodeWithTag("save_activity_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("today_screen").performScrollToKey("active_minutes_card")
        composeRule.onNodeWithTag("today_active_minutes_value").assertTextEquals("12")

        // Log 18 minutes badminton -> 30 min goal reached
        composeRule.onNodeWithTag("today_screen").performScrollToKey("log_activity_cta")
        composeRule.onNodeWithTag("log_activity_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("activity_type_badminton").performScrollTo().performClick()
        composeRule.onNodeWithTag("minutes_input").performScrollTo().performTextInput("18")
        composeRule.onNodeWithTag("save_activity_button").performScrollTo().performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("today_screen").performScrollToKey("active_minutes_card")
        composeRule.onNodeWithTag("today_active_minutes_value").assertTextEquals("30")
        composeRule.onNodeWithTag("goal_status_text").assertTextEquals("Goal reached")

        // Delete walking entry -> 18 min remaining
        val walkEntry = vm.uiState.value.todayEntries.first { it.type == ActivityType.WALKING }
        composeRule.onNodeWithTag("today_screen").performScrollToKey("entries_content")
        composeRule.onNodeWithTag("today_entry_delete_${walkEntry.id}").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("today_screen").performScrollToKey("active_minutes_card")
        composeRule.onNodeWithTag("today_active_minutes_value").assertTextEquals("18")

        // Tap +250 mL twice -> 500 mL, then Undo -> 250 mL
        composeRule.onNodeWithTag("today_screen").performScrollToKey("water_card")
        composeRule.onNodeWithTag("add_water_button").performClick()
        composeRule.onNodeWithTag("add_water_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("water_total_text").assertTextEquals("500 mL")
        composeRule.onNodeWithTag("undo_water_button").assertIsEnabled()
        composeRule.onNodeWithTag("undo_water_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("water_total_text").assertTextEquals("250 mL")

        // Switch to Week tab and verify weekly total
        composeRule.onNodeWithTag("nav_week").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("weekly_total_value").assertTextEquals("18")
        composeRule.onNodeWithTag("week_screen").performScrollToKey("selected_day_detail")
        composeRule.onNodeWithTag("week_selected_water_total").assertTextEquals("250 mL water")

        // Confirmed clear all resets everything
        composeRule.onNodeWithTag("clear_all_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("clear_confirm_button").performClick()
        composeRule.waitForIdle()
        composeRule.onNodeWithTag("week_screen").performScrollToKey("week_chart_card")
        composeRule.onNodeWithTag("weekly_total_value").assertTextEquals("0")
        composeRule.onNodeWithTag("week_empty_banner").performScrollTo().assertIsDisplayed()
    }
}
