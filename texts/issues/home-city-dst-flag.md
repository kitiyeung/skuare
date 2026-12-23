Some home cities get the daylight saving flag when they have no daylight saving

Select Urumqi as the home city. The app shows `+6:00`, but it sets the daylight saving (DST) flag on the watch. The Casio table has `+8` for Urumqi, with 1 hour of DST, so the values on the watch mean UTC+9.

The cause is `Timezone.isExpectedDst`. It reads each difference between the current offset and the table offset as DST, also when "table offset + DST" does not agree.

| Home city | Table offset + DST | Offset now | When the flag is wrong |
|---|---|---|---|
| Juba | +3 +1 | +2 | all year |
| Kashgar | +8 +1 | +6 | all year |
| Urumqi | +8 +1 | +6 | all year |
| Vostok | +6 +1 | +5 | all year |
| Samoa (`Pacific/Samoa`) | +13 +1 | -11 | all year |
| Scoresbysund | -1 +1 | -2 | northern winter |
| Macquarie | +11 +1 | +10 | April to October |

**A unit test shows (main at 0499c82, run on 2026-12-23):** auto DST sets the flag for the first six cities, and "table offset + DST" is not their current offset.

**Found with a second check, not with the unit test:** Macquarie. I compared the home table with time zone data 2026f for December and July.

**From the code only:** the home time is correct, because the app calculates it from the time zone rules of the phone. The offset and the DST flag that the watch holds do not agree with that time.

A possible fix: set DST on only if the current offset is equal to the table offset plus the DST difference. Do not change the Casio table. This removes the wrong flag, but the table offset of these cities stays different from the real offset.

**To check on a watch:** select Urumqi as the home city and sync. See if the watch shows the DST mark, and if the world times are correct.

I did not test this on a watch.
