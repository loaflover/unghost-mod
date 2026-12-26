# CurseForge page

## Summary (under 250 characters)

Fixes ghost blocks and ghost items by checking with the server again. Adds a refresh key, and a tooltip that says why two stacks of the same item will not merge.

## Description

You break a block and it is gone, but you cannot walk through the gap. You move a stack and it turns out it was never
there. Your game and the server disagree, and Unghost makes your game ask again.

**Ghost blocks.** Half a second after you break or place a block, Unghost checks that spot and the blocks touching it.

**Ghost items.** After you click, drop, swap or craft, Unghost waits until you leave the inventory alone for half a
second and then refreshes it. Fake items vanish and hidden ones come back. An open chest stays open and the stack on
your cursor stays there.

**Refresh key.** Press F9 to refresh your inventory and the blocks within 4 blocks of you. You can change the key.

**Why won't it stack?** Hold a stack over the same item. If they will not merge, a tooltip names the reason: custom
name, damage, enchantments, anvil repair cost, an empty data tag, or the exact piece of data that differs and the mod
it belongs to when the data says so.

Every feature has its own switch in `config/unghost.properties`.

**See it working.** Real ghosts are rare. In survival mode, `/unghost test` (operators, or single player with cheats)
shows you a sponge and a diamond that do not exist, so you can watch them disappear.

### Do I need it on the server?

- **Single player:** everything works.
- **You and the server have it:** everything works.
- **Only you have it:** the stack hint works, and the refresh key refreshes your inventory. Ghost blocks are not fixed,
  and ghost items are only fixed when you press the key.
- **Only the server has it:** nothing changes, and players without the mod can still join.

### Limits

- Ghost blocks need the mod on the server. A normal client has no way to ask about a block without using or hitting it,
  so Unghost leaves that part off.
- On servers without the mod, nothing is sent by itself. When you press the refresh key, Unghost sends one click outside
  the inventory window with an empty cursor, and the server answers with your real inventory. For this you need to stand
  still or have an inventory open.
- You can make that refresh automatic with `vanillaServerItemResync=true`. It is off because an anti-cheat could mistake
  an automatic click for a cheat. Unghost has not been tested with any anti-cheat.
- Blocks with no open side are never sent, so Unghost cannot be used to find ores. A ghost inside solid rock stays until
  you uncover it.
- It corrects what you see. It does not fix the mod or the lag that caused the ghost.
- Nothing is refreshed while the creative inventory is open.
- Both sides need the same loader and the same Minecraft version.

### For server owners

The server only answers for blocks within 12 blocks of the player in chunks that are already loaded, and each player has
a request limit. You can turn the answers off or lower the largest radius in the config file.

No data collection, and no connections other than to the server you are playing on. You may use it in any modpack.

## Pictures

In `screenshots`, best first:

| Picture | Title |
|---|---|
| `before_and_after.png` | Before and after the refresh key |
| `why_it_will_not_stack.png` | Why two stacks will not merge |
| `several_reasons.png` | Every reason is listed |
| `ghosts.png` | The sponge and the diamond are not really there |
| `after_refresh.png` | After pressing F9, both are gone |

## Suggested categories

Main: Utility & QoL. Also: Bug Fixes, Server Utility. (Check the names against the list on the upload page.)

## Files

| File | Game | Loader | Needs |
|---|---|---|---|
| `unghost-forge-1.20.1-1.1.0.jar` | 1.20.1 | Forge 47 or newer (built with 47.4.32) | nothing else |
| `unghost-fabric-1.20.1-1.1.0.jar` | 1.20.1 | Fabric Loader 0.15 or newer (built with 0.16.14) | Fabric API |
| `unghost-neoforge-1.21.1-1.1.0.jar` | 1.21.1 | NeoForge 21.1 (built with 21.1.268) | nothing else |

Environment: client and server. License: custom, see `LICENSE` inside each file.
