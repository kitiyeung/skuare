package xyz.d1n0.ui.text

import kotlinx.datetime.DayOfWeek
import kotlinx.datetime.LocalDateTime
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNotEquals
import kotlin.test.assertTrue

// Runs in the simulator's locale, so nothing here expects one language's text
class IosLocaleFormatterTest {
	private val formatter = IosLocaleFormatter()

	@Test
	fun theDayIsNotShiftedByTheTimeZone() {
		listOf(LocalDateTime(2026, 10, 8, 0, 0), LocalDateTime(2026, 10, 8, 23, 59)).forEach {
			assertEquals("8", formatter.format(it, "d").filter(Char::isDigit), "$it")
		}
	}

	@Test
	fun weekdayNamesAreThoseOfTheirDates() {
		// 5 October 2026 is a Monday
		DayOfWeek.entries.forEachIndexed { index, day ->
			val date = LocalDateTime(2026, 10, 5 + index, 12, 0)
			assertEquals(formatter.format(date, "ccc"), formatter.shortWeekdayName(day))
		}
		assertNotEquals(formatter.shortWeekdayName(DayOfWeek.MONDAY), formatter.shortWeekdayName(DayOfWeek.SUNDAY))
	}

	@Test
	fun dateAndTimeAreBothShown() {
		val text = formatter.format(LocalDateTime(2026, 10, 8, 14, 5), "yMMMdjmm")
		println("IosLocaleFormatter: $text")
		assertTrue("2026" in text && "05" in text, text)
	}
}
