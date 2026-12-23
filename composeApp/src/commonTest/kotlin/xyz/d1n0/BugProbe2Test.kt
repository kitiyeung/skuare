package xyz.d1n0

import xyz.d1n0.lib.model.ReminderTitle
import xyz.d1n0.lib.model.WatchName
import kotlin.test.Test
import kotlin.test.assertEquals

/** Temporary probes, each test named bug_ is expected to fail on upstream main 0499c82. */
class BugProbe2Test {
	private fun titleOnWatch(title: String) = ReminderTitle.fromBytes(ReminderTitle(title).bytes).value

	@Test
	fun control_aPlainTitleReadsBackTheSame() = assertEquals("Tea 4pm", titleOnWatch("Tea 4pm"))

	@Test
	fun bug_aTitleWithAnAccentReadsBackTheSame() = assertEquals("Café", titleOnWatch("Café"))

	@Test
	fun bug_aCyrillicTitleReadsBackTheSame() = assertEquals("Чай", titleOnWatch("Чай"))

	@Test
	fun bug_aFullWidthKatakanaTitleReadsBackTheSame() = assertEquals("カイギ", titleOnWatch("カイギ"))

	@Test
	fun bug_aCurlyApostropheReadsBackTheSame() = assertEquals("Mum’s", titleOnWatch("Mum’s"))

	@Test
	fun bug_aLineBreakIsNotStoredInTheWatchName() =
		assertEquals("My watch", WatchName.fromPacket(WatchName("My\nwatch").packet).value)
}
