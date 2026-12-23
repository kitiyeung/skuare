package xyz.d1n0

import android.app.Application
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.padding
import androidx.compose.runtime.Composable
import androidx.compose.runtime.currentComposer
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.semantics.SemanticsNode
import androidx.compose.ui.semantics.SemanticsProperties
import androidx.compose.ui.semantics.getOrNull
import androidx.compose.ui.test.hasClickAction
import androidx.compose.ui.test.hasScrollAction
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.unit.Density
import androidx.compose.ui.unit.dp
import kotlinx.datetime.LocalDate
import org.junit.Rule
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config
import org.robolectric.annotation.GraphicsMode
import xyz.d1n0.lib.model.Reminder
import xyz.d1n0.lib.model.ReminderConfig
import xyz.d1n0.lib.model.ReminderTitle
import xyz.d1n0.lib.model.WatchErrorPacket
import xyz.d1n0.ui.component.ReminderCard
import xyz.d1n0.ui.component.SingleDatePickerDialog
import xyz.d1n0.ui.component.SliderField
import xyz.d1n0.ui.component.WatchErrorDialog
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

/** Temporary probes for text and buttons that are cut off, bug_ tests fail on upstream main 0499c82. */
@RunWith(RobolectricTestRunner::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
@Config(application = Application::class, sdk = [35])
class BugProbe2LayoutTest {
	@get:Rule
	val compose = createComposeRule()

	private fun show(qualifiers: String, fontScale: Float = 1f, content: @Composable () -> Unit) {
		RuntimeEnvironment.setQualifiers(qualifiers)
		RuntimeEnvironment.setFontScale(fontScale)
		compose.setContent(content)
		compose.waitForIdle()
	}

	private fun SemanticsNode.textLayout(): TextLayoutResult =
		mutableListOf<TextLayoutResult>().also { config[SemanticsActions.GetTextLayoutResult].action!!(it) }.first()

	private fun slider(fontScale: Float): Int {
		show("w360dp-h740dp-xhdpi", fontScale) {
			// the margins and the card's padding on the settings screen
			Box(Modifier.padding(24.dp)) {
				SliderField(label = "Minutes past the hour", value = 30, range = 0..59, onValueChange = {}, error = null)
			}
		}
		return compose.onNode(hasSetTextAction()).fetchSemanticsNode().textLayout().lineCount
	}

	@Test
	fun control_theMinutesAreOnOneLineAtNormalText() = assertEquals(1, slider(1f))

	@Test
	fun bug_theMinutesAreOnOneLineAtLargeText() = assertEquals(1, slider(1.3f))

	/** How many dp the recurrence text is wider than the room it has, the padding and the arrow taken off. */
	private fun assertRecurrenceFits(qualifiers: String, recurrence: String, packet: String) {
		show("$qualifiers-h740dp-xhdpi") {
			ReminderCard(
				reminder = Reminder(ReminderTitle("Tea"), ReminderConfig.fromBytes(packet.hexToByteArray())),
				onTitleChange = {}, toggleChange = {}, recurrenceChange = {}, startDateChange = {}, endDateChange = {},
				daysOfWeekChange = {},
			)
		}
		val node = compose.onNode(hasText(recurrence)).fetchSemanticsNode()
		val density: Density = node.layoutInfo.density
		val text = node.textLayout().multiParagraph.maxIntrinsicWidth / density.density
		val room = node.size.width / density.density - 16 - 48
		assertTrue(text <= room, "\"$recurrence\" needs $text dp and has $room dp")
	}

	@Test
	fun control_onceFitsInEnglish() = assertRecurrenceFits("en-w411dp", "Once", "012503252503252200")

	@Test
	fun bug_monthlyFitsInEnglish() = assertRecurrenceFits("en-w360dp", "Monthly", "112503252503252200")

	@Test
	fun bug_weeklyFitsInGerman() = assertRecurrenceFits("de-w411dp", "Wöchentlich", "052503252503252200")

	/** The text needs no more height than it got, and nothing clips it. */
	private fun assertTextShown(node: SemanticsNode) {
		val needed = node.textLayout().multiParagraph.height
		val shown = minOf(node.size.height.toFloat(), node.boundsInRoot.height)
		assertTrue(needed <= shown + 1, "Cut off: shown $shown of $needed px")
	}

	private fun showWatchError(qualifiers: String, fontScale: Float) = show(qualifiers, fontScale) {
		WatchErrorDialog(
			error = WatchErrorPacket("FF811D".hexToByteArray()), onAdjustFeatures = {}, onDisconnect = {}, onDismiss = {},
		)
	}

	private fun assertAdjustFeaturesReachable() {
		assertEquals(0, compose.onAllNodes(hasScrollAction()).fetchSemanticsNodes().size)
		assertTextShown(compose.onNodeWithText("Adjust features", useUnmergedTree = true).fetchSemanticsNode())
	}

	@Test
	fun control_theErrorDialogShowsAdjustFeatures() {
		showWatchError("en-w411dp-h891dp-xhdpi", 1f)
		assertAdjustFeaturesReachable()
	}

	@Test
	fun bug_theErrorDialogShowsAdjustFeaturesAtTheLargestText() {
		showWatchError("en-w360dp-h740dp-xhdpi", 2f)
		assertAdjustFeaturesReachable()
	}

	@Test
	fun bug_theErrorDialogShowsAdjustFeaturesInLandscape() {
		showWatchError("en-w800dp-h360dp-land-xhdpi", 1f)
		assertAdjustFeaturesReachable()
	}

	/** Every day of June 2025 is on the screen: 48 dp cells, some hidden ones have empty bounds. */
	private fun assertAllDaysShown(qualifiers: String) {
		show(qualifiers) {
			SingleDatePickerDialog(date = LocalDate(2025, 6, 18), visible = true, onConfirm = {}, onDismiss = {})
		}
		val cells = compose.onAllNodes(hasClickAction()).fetchSemanticsNodes()
			.filter { it.size.width == 96 && it.size.height == 96 && it.config.getOrNull(SemanticsProperties.Selected) != null }
		val hidden = cells.count { it.boundsInRoot.height < 48 }
		assertTrue(cells.size >= 30, "Only ${cells.size} days found")
		assertEquals(0, hidden, "Days hidden of ${cells.size}")
	}

	@Test
	fun control_everyDayCanBePickedInPortrait() = assertAllDaysShown("en-w411dp-h891dp-xhdpi")

	@Test
	fun bug_everyDayCanBePickedInLandscape() = assertAllDaysShown("en-w800dp-h360dp-land-xhdpi")

	@Test
	fun bug_everyDayCanBePickedInLandscapeOnATallPhone() = assertAllDaysShown("en-w915dp-h411dp-land-xhdpi")

	@Test
	fun bug_theLocationDisclosureIsShownInFullAtLargeText() {
		val dialog = Class.forName("xyz.d1n0.ui.screen.appsettings.AppSettingsScreenKt").declaredMethods
			.first { it.name == "LocationDisclosureDialog" }.apply { isAccessible = true }
		show("de-w360dp-h740dp-xhdpi", 2f) { dialog.invoke(null, {}, {}, currentComposer, 0) }
		assertEquals(0, compose.onAllNodes(hasScrollAction()).fetchSemanticsNodes().size)
		assertTextShown(compose.onNode(hasText("Skuare ", substring = true)).fetchSemanticsNode())
	}
}
