Enter puts a line break in a reminder title or the watch name

Press Enter while you type a reminder title. The field gets a second line. After Save, the watch shows `■` at that position. The watch name field has the same problem, and the line break is saved as part of the name.

The cause is that the two text fields do not have `singleLine = true`.

Expected: the two fields stay on one line.

I found this in the code. A test with the reminder card shows the problem. It was not tested on a device or a watch.
