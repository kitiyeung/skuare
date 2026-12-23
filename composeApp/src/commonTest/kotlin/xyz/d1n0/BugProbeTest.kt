package xyz.d1n0

import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.cancel
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.koin.core.context.startKoin
import org.koin.core.context.stopKoin
import org.koin.dsl.module
import xyz.d1n0.lib.constant.HomeTimezoneData
import xyz.d1n0.lib.constant.OpCode
import xyz.d1n0.lib.model.Clock
import xyz.d1n0.lib.model.DemoWatch
import xyz.d1n0.lib.model.DstSettings
import xyz.d1n0.lib.model.Watch
import xyz.d1n0.lib.model.WatchName
import xyz.d1n0.lib.model.adjustTime
import xyz.d1n0.lib.model.readClocks
import xyz.d1n0.lib.model.requestAlarms
import xyz.d1n0.lib.model.requestReminderConfigs
import xyz.d1n0.lib.model.requestReminderTitles
import xyz.d1n0.lib.model.writeClocksTimezones
import xyz.d1n0.ui.screen.alarms.AlarmsScreenViewModel
import xyz.d1n0.ui.screen.alarms.AlarmsUiEvent
import xyz.d1n0.ui.screen.reminders.RemindersScreenViewModel
import xyz.d1n0.ui.screen.reminders.RemindersUiEvent
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.test.AfterTest
import kotlin.test.BeforeTest
import kotlin.test.Test
import kotlin.test.assertContentEquals
import kotlin.test.assertEquals
import kotlin.test.assertNotNull
import kotlin.test.assertTrue

/** Temporary probes, each test named bug_ is expected to fail on upstream main 0499c82. */
@OptIn(ExperimentalCoroutinesApi::class)
class BugProbeTest {
	@BeforeTest
	fun setUp() {
		Dispatchers.setMain(UnconfinedTestDispatcher())
		startKoin { modules(module { single { Log } }) }
	}

	@AfterTest
	fun tearDown() {
		stopKoin()
		Dispatchers.resetMain()
	}

	/** Checks the hour and minute of the last time packet written against what [clock] shows now. */
	private suspend fun assertTimeSentFor(clock: Clock, demo: DemoWatch) {
		val packet = assertNotNull(demo.reply(OpCode.CURRENT_TIME, position = null, clockCount = 6))
		val sent = packet[5] * 60 + packet[6]
		val now = clock.getCurrentDateTime()
		val expected = now.hour * 60 + now.minute
		val apart = abs(sent - expected).let { minOf(it, 24 * 60 - it) }
		assertTrue(apart <= 1, "Sent ${packet.toHexString()}, $apart minutes off ${clock.timeZone.timeZone}, $now")
	}

	@Test
	fun control_aSyncSendsThePinnedClocksTime() = runTest {
		val demo = DemoWatch()
		val watch = Watch.demo(demo).also { it.connect() }
		val clocks = watch.readClocks().getOrThrow()

		watch.adjustTime().getOrThrow()

		assertTimeSentFor(assertNotNull(clocks.pinnedClock), demo)
	}

	@Test
	fun bug_savingANewPinnedClockSendsThatClocksTime() = runTest {
		val demo = DemoWatch()
		val watch = Watch.demo(demo).also { it.connect() }
		val swapped = watch.readClocks().getOrThrow().pin(1)

		watch.writeClocksTimezones(swapped).getOrThrow()

		assertTimeSentFor(assertNotNull(swapped.pinnedClock), demo)
	}

	@Test
	fun bug_aNameWithAnAccentReadsBackTheSame() {
		assertEquals("Zoë", WatchName.fromPacket(WatchName("Zoë").packet).value)
	}

	@Test
	fun bug_aNameInAnotherScriptReadsBackTheSame() {
		assertEquals("腕時計", WatchName.fromPacket(WatchName("腕時計").packet).value)
	}

	@Test
	fun bug_autoDstNeverPutsAWatchOffTheCitysTime() {
		val off = HomeTimezoneData.values.filter { zone ->
			val dst = DstSettings(enable = false, auto = false).autoFor(zone)
			val onWatch = ((zone.offset + if (dst.enable) zone.dstDiff else 0.0) * 60).roundToInt()
			dst.enable && onWatch != zone.currentOffsetMinutes()
		}
		assertEquals(emptyList(), off.map { "${it.cityName} ${it.offset}+${it.dstDiff} now ${it.currentOffsetMinutes() / 60.0}" })
	}

	@Test
	fun bug_aTitleErrorBlocksSaving() = runTest {
		val watch = Watch.demo().also { it.connect() }
		val viewModel = RemindersScreenViewModel(watch)
		watch.requestReminderTitles()
		watch.requestReminderConfigs()

		viewModel.onEvent(RemindersUiEvent.ReminderTitleChange(index = 0, title = "123456789012345678"))
		viewModel.onEvent(RemindersUiEvent.ReminderTitleChange(index = 0, title = "1234567890123456789"))

		val state = viewModel.saveState.value
		viewModel.viewModelScope.cancel()
		assertNotNull(viewModel.uiState.value.pendingTitleErrors[0])
		assertTrue(state.hasErrors)
	}

	@Test
	fun bug_savingTheHourlySignalKeepsAlarmsThatWereNotRead() = runTest {
		val demo = DemoWatch().apply { erroredRequests = setOf(OpCode.ALARM_B) }
		val watch = Watch.demo(demo).also { it.connect() }
		val viewModel = AlarmsScreenViewModel(watch)
		watch.requestAlarms()
		val state = viewModel.uiState.value
		// the screen enables the hourly signal on this alone
		assertTrue(state.isHourlySignalInitialized && !state.isLoading)
		assertTrue(!state.isAlarmsInitialized)
		demo.erroredRequests = emptySet()
		val before = assertNotNull(demo.reply(OpCode.ALARM_B, position = null, clockCount = 6))

		viewModel.onEvent(AlarmsUiEvent.HourlySignalToggle(enable = !state.savedHourlySignal.enable))
		viewModel.save()

		val after = assertNotNull(demo.reply(OpCode.ALARM_B, position = null, clockCount = 6))
		viewModel.viewModelScope.cancel()
		assertContentEquals(before, after, "Was ${before.toHexString()}, now ${after.toHexString()}")
	}
}
