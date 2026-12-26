# Unghost

Sometimes the game shows you a block or an item that the server does not think is there. Unghost asks the server
again and corrects your view. It also tells you why two stacks of the same item will not merge.

Versions: Forge 1.20.1, Fabric 1.20.1 (needs Fabric API), NeoForge 1.21.1.

## What it does

- **Ghost blocks.** Half a second after you break or place a block, that spot and the blocks touching it are checked.
- **Ghost items.** After you click, drop, swap or craft, and then leave the inventory alone for half a second, it is refreshed.
- **Refresh key.** Press **F9** (change it in Options > Controls) to refresh your inventory and the blocks within 4 blocks of you.
- **Stack hint.** Hold a stack over the same item. If the two will not merge, a tooltip says what differs.

## Seeing it work

Real ghosts are rare. `/unghost test` (operators, or single player with cheats, in survival mode) shows you a sponge and a
diamond that do not exist. Break or right-click the sponge, and move any other item in your inventory: each ghost is gone about half a second
later. The refresh key removes both at once.

Stand on a full block for this. On a dirt path or farmland the command thinks that the space in front of you is taken.

![Before and after](screenshots/before_and_after.png)

## Where to install it

| | Ghost blocks | Ghost items | Refresh key | Stack hint |
|---|---|---|---|---|
| Single player | yes | yes | yes | yes |
| You and the server | yes | yes | yes | yes |
| Only you | no | only with the key* | inventory only | yes |
| Only the server | no | no | no | no |

\* On a server without Unghost nothing is sent by itself, because an anti-cheat could mistake an automatic click for a
cheat. Press the key when something looks wrong. You can turn the automatic refresh on with `vanillaServerItemResync`.

You can join servers that do not have it, and players without it can join a server that does.

## Settings

`config/unghost.properties` is created on first start and explains every line: a switch for each feature, the two
delays, the refresh radius, and limits for server owners. Restart after changing it.

## Building

Needs Java 21; Java 17 is downloaded automatically for Forge.

- Everything: `./gradlew build` (on Windows: `gradlew.bat build`)
- One version: `./gradlew :fabric-1.20.1:build`
- Finished files: `<version>/build/libs/`
