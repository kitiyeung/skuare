The calendar hides half of the days in landscape

Turn the phone sideways and pick a start date or an end date for a reminder. The calendar is taller than the dialog and does not scroll. With 18 June 2025 selected on an 800 x 360 dp screen, only the days 15 to 28 show in full. The dialog has no input mode, so you cannot type the date.

The cause is in `SingleDatePickerDialog`. The `DatePicker` has no scroll modifier.

Expected: you can scroll the calendar to each day.

I found this in a test. It was not tested on a device.
