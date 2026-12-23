The hand adjustment dialog shows CLOCK or MODE as its title

On a watch with hands, or on the demo watch, select Adjust Hands. Then select the clock hands or the mode hand.

The title of the dialog is `CLOCK` or `MODE`, in all languages.

Expected: the title is the same translated text as in the list before it, for example "Clock hands" or "Uhrzeiger".

The cause is in `HandAdjustDialog`. The title is `state.group.toString()`, which gives the name of the enum value. The translated text is in `HandGroup.label`.

I found this with a UI test that is not part of the project. It was not tested on a device.
