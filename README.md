# DK Next Room

If you alternate between the Standard and Slayer rooms at Dagannoth Kings, this plugin shows which one to pick next.

Click Standard on the Kings' ladder and a small label says "Next Slayer". Click Slayer and it says "Next Standard". Nothing shows until your first pick. Choosing Private, hopping worlds, logging out or turning the plugin off clears it.

The label starts above the right side of the chatbox. Hold Alt and drag to move it.

The plugin goes by the option you clicked. It doesn't check that you made it down the ladder, so if you click and then walk away, the label has already changed. Clicking the same option again won't flip it.

It only reads the menu option you click and the login state. The plugin doesn't click anything or store anything, and makes no network requests. RuneLite remembers the label's position, as it does for any overlay.

## Development

Needs JDK 11 or newer and Gradle.

- `gradle check` runs the checks
- `gradle overlayPreview` shows both labels without starting the game
- `gradle runClient` starts RuneLite with the plugin loaded

Licensed under BSD 2-Clause.
