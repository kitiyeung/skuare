package xyz.d1n0

import android.app.Application
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performKeyInput
import androidx.compose.ui.input.key.Key
import androidx.compose.ui.test.pressKey
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import org.jetbrains.compose.resources.stringResource
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import xyz.d1n0.lib.constant.HandGroup
import xyz.d1n0.lib.constant.WeekdayLanguage
import xyz.d1n0.lib.model.DstSettings
import xyz.d1n0.lib.model.Reminder
import xyz.d1n0.lib.model.ReminderConfig
import xyz.d1n0.lib.model.ReminderTitle
import xyz.d1n0.lib.model.WorldClock
import xyz.d1n0.resources.Res
import xyz.d1n0.resources.common_save
import xyz.d1n0.ui.component.ClockCard
import xyz.d1n0.ui.component.EnumDropdown
import xyz.d1n0.ui.component.HandAdjustDialog
import xyz.d1n0.ui.component.HandAdjustUiState
import xyz.d1n0.ui.component.HandGroupDialog
import xyz.d1n0.ui.component.ReminderCard
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotEquals
import kotlin.test.assertNotNull

/** Temporary probes, each test named bug_ is expected to fail on upstream main 0499c82. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class, sdk = [35])
class BugProbe2UiTest {
	@get:Rule
	val compose = createComposeRule()

	@Test
	fun control_theGroupChoiceNamesTheHands() {
		compose.setContent { HandGroupDialog(onSelect = {}, onDismiss = {}) }
		compose.onNodeWithText("Clock hands").assertIsDisplayed()
	}

	private fun showHandAdjust() = compose.setContent {
		HandAdjustDialog(
			state = HandAdjustUiState(group = HandGroup.CLOCK, isReady = true, isMoving = false),
			onStepsChange = {}, onStepAnticlockwise = {}, onStepClockwise = {}, onSet = {}, onFinish = {},
		)
	}

	@Test
	fun bug_theAdjustDialogNamesTheHands() {
		showHandAdjust()
		compose.onNodeWithText("Clock hands").assertIsDisplayed()
	}

	@Test
	@Config(qualifiers = "de")
	fun bug_theAdjustDialogNamesTheHandsInGerman() {
		showHandAdjust()
		compose.onNodeWithText("Uhrzeiger").assertIsDisplayed()
	}

	@Test
	fun bug_enterDoesNotPutALineBreakInAReminderTitle() {
		var title by mutableStateOf("Tea")
		compose.setContent {
			ReminderCard(
				reminder = Reminder(ReminderTitle(title), ReminderConfig.fromBytes("052503252503252200".hexToByteArray())),
				onTitleChange = { title = it },
				toggleChange = {}, recurrenceChange = {}, startDateChange = {}, endDateChange = {}, daysOfWeekChange = {},
			)
		}
		val field = compose.onNode(hasSetTextAction() and hasText("Tea"))
		field.performClick()
		field.performKeyInput { pressKey(Key.Enter) }
		compose.waitForIdle()
		assertFalse('\n' in title, "Title is now ${title.replace("\n", "\\n")}")
	}


	@Test
	fun bug_aScreenReaderCanTellThePinnedClock() {
		var pinned by mutableStateOf(true)
		compose.setContent {
			ClockCard(clock = WorldClock.fromTimeZoneId(122, DstSettings(false, false)), pinned = pinned, onClick = {}, onPin = {})
		}
		fun dump(): String = compose.onAllNodes(hasClickAction()).fetchSemanticsNodes().joinToString { it.config.toString() }.replace(Regex("lambda[^,)]*|@[0-9a-f]+"), "")
		val whenPinned = dump()
		pinned = false
		compose.waitForIdle()
		assertNotEquals(whenPinned, dump())
	}

	@Test
	fun bug_aScreenReaderHearsWhatHoldingAClockDoes() {
		compose.setContent {
			ClockCard(clock = WorldClock.fromTimeZoneId(122, DstSettings(false, false)), onClick = {}, onPin = {})
		}
		val node = compose.onAllNodes(hasClickAction()).fetchSemanticsNodes().first { it.config.getOrNull(SemanticsActions.OnLongClick) != null }
		assertNotNull(node.config[SemanticsActions.OnLongClick].label)
	}

	@Test
	fun bug_aScreenReaderHearsWhichMenuOptionIsSelected() {
		compose.setContent {
			EnumDropdown(
				selectedOption = WeekdayLanguage.EN,
				options = WeekdayLanguage.values().toSet(),
				optionLabel = { it.name },
				onOptionSelected = {},
				label = "Language",
			)
		}
		compose.onNodeWithText("Language").performClick()
		compose.waitForIdle()
		val option = compose.onAllNodesWithText("EN").fetchSemanticsNodes().last { it.config.getOrNull(SemanticsActions.SetText) == null }
		assertEquals(true, option.config.getOrNull(SemanticsProperties.Selected), "${option.config}")
	}

	private fun assertSave(expected: String) {
		var text = ""
		compose.setContent { text = stringResource(Res.string.common_save) }
		compose.waitForIdle()
		assertEquals(expected, text)
	}

	@Test @Config(qualifiers = "b+zh+Hans+CN")
	fun control_chineseInChina() = assertSave("保存")

	@Test @Config(qualifiers = "b+zh+Hans+AU")
	fun bug_simplifiedChineseInAustralia() = assertSave("保存")

	@Test @Config(qualifiers = "b+zh+Hans+SG")
	fun bug_simplifiedChineseInSingapore() = assertSave("保存")

	@Test @Config(qualifiers = "pt-rPT")
	fun bug_portugueseInPortugal() = assertNotSaveEnglish()

	private fun assertNotSaveEnglish() {
		var text = ""
		compose.setContent { text = stringResource(Res.string.common_save) }
		compose.waitForIdle()
		assertNotEquals("Save", text)
	}
}
