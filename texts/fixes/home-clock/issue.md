The watch gets the old city's time after you save a new home clock

On the time zone screen, select a different home city, or pin a different clock, and tap Save. The watch gets the time of the previous home clock. The time stays wrong until the next sync. The same occurs when you set DST manually on the home clock.

The cause is in `writeClocksTimezones`. It calls `writeTime()` before `readClocks()`, so `writeTime()` uses the clock that was pinned before the save. The function comment gives the opposite order.

Expected: the watch gets the time of the new home clock.

I found this in the code and reproduced it with a test on the demo watch. It was not tested on a real watch.
