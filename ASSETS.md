# Pictures a person could add

The mod works without any of these. It has no textures, models or sounds of its own.

| What | File | Size | Notes |
|---|---|---|---|
| CurseForge project logo | uploaded on the site | 400 x 400 PNG | The site asks for one when you create the project. |
| Icon in the mod list, Forge | `forge-1.20.1/src/main/resources/unghost.png` | 128 x 128 PNG | Then add `logoFile="unghost.png"` under `[[mods]]` in `mods.toml`. |
| Icon in the mod list, NeoForge | `neoforge-1.21.1/src/main/resources/unghost.png` | 128 x 128 PNG | Same line in `neoforge.mods.toml`. |
| Icon in the mod list, Fabric | `fabric-1.20.1/src/main/resources/assets/unghost/icon.png` | 128 x 128 PNG | Then add `"icon": "assets/unghost/icon.png"` to `fabric.mod.json`. |
| Screenshot: stack hint | uploaded on the site | 1920 x 1080 PNG | Hold a stack over a renamed one of the same item. |
| Before and after clip | uploaded on the site | 1280 x 720 GIF or video | A ghost block, then F9. |

Idea for the logo: a see-through dirt block next to a solid one. Draw it yourself; do not use Mojang's textures.

Other languages: copy `common/src/main/resources/assets/unghost/lang/en_us.json` to, for example, `de_de.json`.
