Saving the hourly signal can erase alarms that the app did not read

The watch sends the alarms in two packets: the first has alarm 1 and the hourly signal, the second has alarms 2 to 4 and the snooze alarm. If the watch returns an error for one packet, the values from the other packet stay editable. When you save, the app writes both packets. The unread packet contains default values, so those alarms change to 00:00 and off.

Steps (the second request fails):

1. Open the alarms screen. The alarms stay disabled, but the hourly signal switch works.
2. Change the hourly signal and save.
3. Alarms 2 to 4 and the snooze alarm are now 00:00 and off.

If the first request fails, a save of the snooze alarm erases alarm 1 and turns off the hourly signal in the same way.

Expected: the app writes only the packets that it read from the watch.

I found this in the code and reproduced it with the demo watch. It was not tested on a watch.
