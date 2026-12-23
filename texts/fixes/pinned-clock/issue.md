Screen readers do not say which clock is pinned

On the Timezones tab, the pinned clock differs from the other clocks only by a colored border. TalkBack reads all clocks the same way. To pin a different clock, you long press it, but the screen reader does not get a name for this action.

The cause is in `ClockCard`. The card has no state for `pinned`, and `CardView` sets `onLongClick` without `onLongClickLabel`.

Expected: the screen reader says that the pinned clock is pinned, and that a long press on a different clock pins it.

I found this in the code and in the semantics of the card in a test. I did not listen to it with TalkBack or VoiceOver.
