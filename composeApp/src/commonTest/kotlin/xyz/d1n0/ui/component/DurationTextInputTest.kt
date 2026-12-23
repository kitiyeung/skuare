package xyz.d1n0.ui.component

import xyz.d1n0.lib.helper.fromHHMMSS
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes

class DurationTextInputTest {

	@Test
	fun typedDigitsStayWhenSecondsPass59() {
		var text = durationDigits("")
		"600".forEach { digit ->
			text = durationDigits(text + digit)
			// the duration comes back to the field after each digit
			text = durationFieldText(text, Duration.fromHHMMSS(text))
		}

		assertEquals("000600", text)
		assertEquals(6.minutes, Duration.fromHHMMSS(text))
	}

	@Test
	fun anotherDurationReplacesTheText() {
		assertEquals("001000", durationFieldText("000060", 10.minutes))
	}
}
