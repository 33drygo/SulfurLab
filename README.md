![Header](https://assets.drygo.dev/uploads/sulfurlab/modrinth/og.png)

<div align="center">

[![Available in Modrinth](https://assets.drygo.dev/uploads/sulfurlab/modrinth/badge-modrinth.png)](https://modrinth.com/plugin/sulfurlab)
[![Available for Jitpack](https://assets.drygo.dev/uploads/sulfurlab/modrinth/badge-jitpack.png)](http://wiki.drygo.dev/sulfurlab/en/api/sulfurlab-api)
<br/>
![Requires Java 25](https://assets.drygo.dev/uploads/sulfurlab/modrinth/badge-java-2.png)
![Requires Minecraft 26.2+](https://assets.drygo.dev/uploads/sulfurlab/modrinth/badge-mc-3.png)

</div>

# SulfurLab 🧪

A Sulfur Cube laboratory for **Paper / Spigot** servers. Spawn, tune, and manage
Sulfur Cubes with fully custom physics — **bounciness**, **friction**, **air drag**
— and pick the block each cube shows off. Cubes are named, persisted to JSON, and
survive restarts.

> **Requires Minecraft 26.2+** (the *Chaos Cubed* update) and **Java 25** — the
> `SulfurCube` entity and its physics attributes only exist in 26.2+.

---

## Features

- **Per-cube physics** — bounciness, friction and air drag, each validated to the
  range Minecraft actually accepts (no silent clamping).
- **Custom displayed block** — set the block a cube "wears" (its `sulfur_cube_content`).
- **JSON persistence** — cubes are saved to `sulfurs.json`, re-bound to their entity
  and re-applied on startup.
- **Full tab-completion** — cube names, the `@all` selector, flags, block IDs and
  per-property value hints (default / min / max).
- **Clickable `/list`** — click an entry to teleport to that cube.
- **Quality-of-life** — auto-generated names, `info`, `rename`, smart `tp`
  (falls back to a cube's last known location), timed `glow`, and create effects.
- **Configurable** — restyle every message in `messages.yml`; toggle sound/particles
  and the update checker in `config.yml`.
- **Developer API** — spawn pre-configured cubes from your own plugin.

## Installation

1. Download `SulfurLab-x.y.z.jar` (from releases or build it yourself).
2. Drop it into your server's `plugins/` folder.
3. Start the server on **Paper 26.2+** running **Java 25**.

## Commands

Everything lives under `/sulfurlab` (alias `/slab`).

| Command | Description |
| --- | --- |
| `/sulfurlab new [name] [-b/-f/-a value] [-i block]` | Create a cube (auto-named if omitted) |
| `/sulfurlab set <name> <property> <value>` | Set `bounciness` / `friction` / `airdrag` |
| `/sulfurlab unset <name> <property>` | Reset a property to its default |
| `/sulfurlab block <name> <id>` | Set the block the cube shows |
| `/sulfurlab list` | List all cubes (click to teleport) |
| `/sulfurlab info <name>` | Inspect a single cube |
| `/sulfurlab rename <name> <new>` | Rename a cube |
| `/sulfurlab tp <name>` | Teleport to a cube |
| `/sulfurlab tphere <name>` | Bring a cube to you |
| `/sulfurlab glow <name> [seconds]` | Make it glow (`0` = off) |
| `/sulfurlab kill <name\|@all>` | Remove a cube — or all of them |
| `/sulfurlab editor <name>` | Cube editor *(coming soon)* |
| `/sulfurlab help` | Show the command list |
| `/sulfurlab reload` | Reload config & messages |

**Properties & ranges:** `bounciness` `0–1`, `friction` `0–10`, `airdrag` `0–100`.

## Permissions

| Permission | Default | Grants |
| --- | --- | --- |
| `sulfurlab.admin` | `op` | Everything (inherits the nodes below) |
| `sulfurlab.sulfur` | `op` | Create and manage cubes |
| `sulfurlab.reload` | `op` | `/sulfurlab reload` |

## Configuration

`config.yml`:

```yaml
# Audio/visual feedback played when a cube is created.
effects:
  sounds: true
  particles: true

# Modrinth update checker (runs once on startup, async).
update-checker:
  enabled: true
  notify-ops: true
```

Every player-facing line lives in `messages.yml`, grouped by area
(`sulfur.create.*`, `sulfur.property.*`, `sulfur.teleport.*`, …) and supports
`#RRGGBB` hex plus legacy `&` color codes.

## Developer API

Spawn fully configured Sulfur Cubes from your own plugin — no Bukkit boilerplate.
Use the fluent `SulfurCubeBuilder`, or the ready-made presets in `SulfurCubes`
(`bouncy`, `slippery`, `floaty`, `heavy`):

```java
import dev.drygo.sulfurlab.api.SulfurCubeBuilder;
import dev.drygo.sulfurlab.api.SulfurCubes;

// Fluent builder
SulfurCube cube = SulfurCubeBuilder.create()
        .bounciness(1.0)
        .friction(0.5)
        .airDrag(0.2)
        .block(Material.SLIME_BLOCK)
        .glowing(true)
        .spawn(location);

// Preset, then tweak and spawn
SulfurCubes.bouncy().block(Material.SULFUR).spawn(location);

// Reconfigure an existing cube
SulfurCubeBuilder.create().bounciness(0.0).apply(existingCube);
```

Add SulfurLab as a `compileOnly` dependency and `softdepend` it in your `plugin.yml`:

```gradle
dependencies {
    compileOnly files("libs/SulfurLab-x.y.z.jar")
    // or, once published on JitPack:
    // compileOnly "com.github.33drygo:sulfurlab:x.y.z"
}
```

> The API is creation-only — it spawns/configures cubes and does **not** touch the
> plugin's own registry or persistence.

## Building

Requires a **JDK 25** toolchain.

```bash
./gradlew build
```

The shaded jar (ACF relocated) is written to `build/libs/SulfurLab-<version>.jar`.

## License

_Add your license of choice (e.g. MIT) as a `LICENSE` file and reference it here._

---

*SulfurLab — your personal lab for crafting Sulfur Cubes with custom physics.*
