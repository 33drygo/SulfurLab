![Header](https://assets.drygo.dev/uploads/sulfurlab/modrinth/og.png)

[![Source Code in GitHub](https://assets.drygo.dev/uploads/sulfurlab/modrinth/badge-github.png)](https://github.com/33drygo/sulfurlab)
[![Available for Jitpack](https://assets.drygo.dev/uploads/sulfurlab/modrinth/badge-jitpack.png)](http://wiki.drygo.dev/sulfurlab/en/api/sulfurlab-api)

# SulfurLab 🧪

**SulfurLab** is a Sulfur Cube laboratory for Paper & Spigot servers — spawn, tune, and manage Sulfur Cubes with fully custom physics: bounciness, friction, air drag, and the very block they show off.

> Built for **Minecraft 26.2+** (the *Chaos Cubed* update) on Paper/Spigot. Requires **Java 25** (same as the server).

---

## Features 💫

- **Custom physics per cube** — set **bounciness**, **friction**, and **air drag** individually, validated to the ranges Minecraft actually accepts (no silent clamping).
- **Pick the displayed block** — choose any block the cube "wears" and bounces around with.
- **Named cubes with JSON persistence** — every cube is saved to `sulfurs.json`, survives restarts, re-binds to its entity, and re-applies its physics on load.
- **Powerful commands with full tab-completion** — complete cube names, the `@all` selector, flags, block IDs, and even value hints (**default / min / max**) for each property.
- **Clickable cube list** — `/sulfurlab list` shows every cube; click an entry to teleport straight to it.
- **Smart teleporting** — jump to a cube or bring it to you; `tp` even falls back to a cube's last known location if its chunk isn't loaded.
- **Auto-naming** — run `/sulfurlab new` with no name and SulfurLab generates one for you.
- **Create effects** — a configurable note-block chime and geyser particles when a cube is born.
- **Fully configurable messages** — restyle every line the plugin sends in `messages.yml`, with hex color support.
- **Developer API** — spawn pre-configured cubes from your own plugin with a fluent builder and ready-made physics presets.
- **Glow, rename, info & more** — a full toolkit of quality-of-life commands for building and debugging cubes.
- **Update checker** — get notified of new Modrinth releases.

## Commands 💻

Everything lives under `/sulfurlab` (alias `/slab`):

```
/sulfurlab new [name] [-b/-f/-a value] [-i block]   Create a cube (auto-named if omitted)
/sulfurlab set <name> <property> <value>            bounciness | friction | airdrag
/sulfurlab unset <name> <property>                  Reset a property to its default
/sulfurlab block <name> <id>                        Set the block the cube shows
/sulfurlab list                                     List all cubes (click to teleport)
/sulfurlab info <name>                              Inspect a single cube
/sulfurlab rename <name> <new>                       Rename a cube
/sulfurlab tp <name> | tphere <name>                Teleport to a cube / bring it to you
/sulfurlab glow <name> [seconds]                    Make it glow (0 = off)
/sulfurlab kill <name|@all>                         Remove a cube — or all of them
/sulfurlab reload                                   Reload config & messages
```

## For Developers 🔬

Spawn fully configured Sulfur Cubes from your own plugin — no Bukkit boilerplate. Use the fluent `SulfurCubeBuilder` or the ready-made presets in `SulfurCubes` (`bouncy`, `slippery`, `floaty`, `heavy`):

```java
SulfurCube cube = SulfurCubes.bouncy()
        .block(Material.SLIME_BLOCK)
        .spawn(location);
```

Add SulfurLab as a `compileOnly` dependency and `softdepend` it in your `plugin.yml`.

## Links 🔗

- **[Wiki Documentation](https://wiki.drygo.dev/sulfurlab)** — guides for commands, permissions, config, and the API.
- **[GitHub Repository](https://github.com/33drygo/sulfurlab)** — source code and dev builds.

## Support ❓

Found a bug or have a feature request? Open an **Issue** on [GitHub](https://github.com/33drygo/sulfurlab/issues) so it can be tracked and resolved. For setup help, check the [wiki](https://wiki.drygo.dev/sulfurlab) first.

---

*SulfurLab — your personal lab for crafting Sulfur Cubes with custom physics.*
