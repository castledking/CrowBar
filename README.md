[![CrowBar](https://repository-images.githubusercontent.com/1249648986/542059ea-789c-4ee7-a7b5-349840df05ee)](https://github.com/castledking/CrowBar)

<p align="center">
  <a href="https://discord.com/invite/pCKdCX6nYr"><img alt="Discord" src="https://img.shields.io/badge/Discord-Community-5865F2?style=for-the-badge&logo=discord&logoColor=white"></a>
  <a href="https://github.com/castledking/CrowBar/issues"><img alt="GitHub Issues" src="https://img.shields.io/badge/GitHub-Issues-181717?style=for-the-badge&logo=github"></a>
  <a href="https://github.com/castledking/CrowBar/wiki"><img alt="Wiki" src="https://img.shields.io/badge/GitHub-Wiki-181717?style=for-the-badge&logo=github"></a>
  <a href="https://castled.codes"><img alt="CASTLED CODEX" src="https://castled.codes/assets/logo-banner.png" width="140" height="35"></a>
</p>

CrowBar is a client mod for Minecraft 1.21–1.21.11 and 26.1–26.4.1 that extends the locator bar with readable player name tags, skin markers, distance text, team-colored dots, and a self-view capture mode. On 1.21-1.21.5, which have no locator bar, it draws the same markers over the experience bar. One **CrowBar.jar** works on Fabric and NeoForge clients and as a Bukkit server plugin.

## Features

- Renders player names above locator bar markers.
- Can replace locator dots with player skin faces.
- Shows optional distance text next to player names.
- Preserves team colors when a team color is available.
- Adds a self-view mode for clean locator bar screenshots.
- Hides hearts, hunger, armor, and the vanilla locator bar while self-view mode is active.
- Brings player markers to Minecraft 1.21-1.21.5 by drawing them over the experience bar.
- Settings screen on the `\` key, in Mod Menu on Fabric, and in the mod list on NeoForge.
- Every feature key can toggle or work only while held.
- Optional appearance settings: label backgrounds, a HUD that lifts out of the labels' way, overlap hiding, team-colored skin frames, dot colors, and distance fading.
- Works as a client-side mod: neither the server nor other players need to install CrowBar.
- The same JAR doubles as an optional Paper, Spigot and Folia plugin that sends CrowBar players' positions and GriefPrevention claim markers. See [Server Plugin](#server-plugin).

## Minecraft 1.21-1.21.5

Minecraft added the locator bar in 1.21.6. On 1.21-1.21.5 CrowBar draws its markers over the experience bar instead, with the same names, faces, distances, colors and settings. In creative, where there is no experience bar, it draws a thin track for the markers to sit on.

Only you need CrowBar. Nobody else on the server has to install it, and neither does the server. What changes is where the player positions come from, since these versions have no locator bar for the server to fill:

- **Singleplayer and LAN hosts:** every player in your world, at any distance.
- **Servers running the [CrowBar plugin](#server-plugin) or [Allium](#allium-servers):** every player the server shares, at any distance.
- **Any other server:** only the players your client already has loaded. That ends at the server's player tracking range, 48 blocks by default on Paper and Spigot, so farther players do not appear.

Players hide from the bar the same way they do from vanilla's locator bar on 1.21.6 and later: by sneaking, being invisible, wearing a carved pumpkin or mob head, or spectating.

## Server Plugin

Put `CrowBar.jar` in the `plugins/` folder on Spigot, Paper, Purpur or Folia. Restart the server to generate `plugins/CrowBar/config.yml`.

The plugin is optional, and players without CrowBar are unaffected by it. It has two parts.

**Player locator.** Sends CrowBar players the positions of everyone in their world, so the bar shows players far beyond the server's tracking range. That matters most on 1.21-1.21.5, where CrowBar otherwise only sees nearby players. Hidden players are left out of the data entirely, so their position never reaches anyone's client. It brings over the server settings from [Player Locator Plus](https://github.com/timas130/PlayerLocatorPlus):

| Setting | Default | What it does |
| --- | --- | --- |
| `player-locator.update-interval-ticks` | `2` | Ticks between updates. |
| `player-locator.max-distance` | `0` | Farthest a player can be and still appear. `0` is unlimited. |
| `hide-when.sneaking` / `invisible` / `spectating` / `vanished` | `true` | Who stays off the bar, matching vanilla's locator bar. |
| `hide-when.head-items` | pumpkin and mob heads | Head items that hide whoever wears them. |
| `precision.direction-steps` | `0` | Rounds directions so players cannot be triangulated. Player Locator Plus uses `300`. |
| `precision.send-distance` | `true` | When off, CrowBar shows only which way players are, with `?m` for the distance. |
| `precision.round-distance-beyond` / `round-distance-to` | `200` / `0` | Rounds far distances to a multiple. |
| `colors.mode` | `team` | `team`, `unique`, `constant`, or `custom` (players pick with `/crowbar color`). |
| `colors.players` | none | Fixed colors by player name, like Allium's `player-colors`. |

**Claim waypoints.** With GriefPrevention or GriefPrevention3D installed, claims appear on the locator bar as bowtie markers to their owner and anyone trusted on them, the same markers GPExpansion publishes. CrowBar players see every claim they have access to at any distance. On Paper 1.21.6 and newer, players without CrowBar get the markers on their vanilla locator bar too, within `claim-waypoints.vanilla-marker-range` (1000 blocks by default). Subdivisions and admin claims are off by default.

If Allium or GPExpansion is installed, the matching part steps aside so nothing is sent twice. GPExpansion's claim markers add custom names, colors, claim spawns and published claims; this plugin names claims after their owner and anchors them at their center.

**Private fake players.** Operators can use `/crowbar fake [1-50]` for screenshot markers and `/crowbar fake clear` to remove them. They are visible only to you and disappear when you leave the world or disconnect. Fake markers also work alongside Allium with `player-locator.defer-to-allium: true`, as long as `player-locator.enabled` stays `true`; that needs CrowBar 2.0.1 or newer on both the server and your client.

| Permission | Default | |
| --- | --- | --- |
| `crowbar.locator` | everyone | Receive other players' positions. |
| `crowbar.locator.see-hidden` | op | See players who are sneaking, invisible, spectating or wearing a hiding head item. The equivalent of Allium's `allium.crowbar`. Vanished players stay hidden from anyone their vanish plugin hides them from. |
| `crowbar.locator.hidden` | nobody | Never appear on anyone's bar. |
| `crowbar.color` / `crowbar.color.others` | everyone / op | `/crowbar color <#RRGGBB\|reset> [player]` |
| `crowbar.claims` | everyone | `/crowbar claims <own\|trusted\|off>`: which claims show on your vanilla bar. |
| `crowbar.claims.admin` | op | See admin claims when `claim-waypoints.admin-claims` is on. |
| `crowbar.fake` | op | Add or clear private fake player markers. Also needs `crowbar.locator`. |
| `crowbar.reload` | op | `/crowbar reload` |

The plugin supports Minecraft 1.21 through 26.4.1. Vanilla claim markers need Paper on 1.21.6 or newer; elsewhere only CrowBar players see claims.

## Allium Servers

Allium Essentials is an optional Paper server plugin that can send CrowBar a dedicated locator payload. When Allium is installed, CrowBar does not have to rely on vanilla locator waypoints: the server can send the player UUID, position, team color, and visibility state needed for the custom locator bar.

That lets CrowBar keep rendering players who are hidden, sneaking, invisible, or otherwise missing from vanilla waypoint data. It also lets the server keep NPC waypoint transmit range at zero while still giving CrowBar the real player data it needs.

Without Allium, CrowBar falls back to normal client-visible players, including LAN and integrated-server sessions.

<p>
  <a href="https://modrinth.com/plugin/allium-essentials#download"><img alt="Download Allium on Modrinth" src="https://img.shields.io/badge/Download%20Allium-Modrinth-00AF5C?style=for-the-badge&logo=modrinth&logoColor=white"></a>
</p>

## GPX-CrowBar

When [GPExpansion](https://github.com/castledking/GPExpansion) is installed on the server, claim waypoints display the claim name and a bowtie marker on the locator bar to the claim owner and trusted players. CrowBar reads the same locator data and renders the name tag above the waypoint, giving you readable claim labels right on the locator bar.

The claim waypoint key and GPExpansion's `/claim bar` change the same setting. Each press of `Z` moves to the next of `/claim bar`'s modes (owned, owned + trusted, owned + trusted + published, off), takes effect immediately, and is saved on the server; setting a mode with `/claim bar` moves the key along with it. Older CrowBar or GPExpansion versions, and servers without GPExpansion, keep the key's own cycle of off, owned and owned + trusted.

![GPX-CrowBar](https://castled.codes/assets/gpx-crowbar.png)

## Requirements

Use Java 21 on Minecraft 1.21.x and Java 25 on 26.x. **Fabric clients require Fabric API.** NeoForge clients and Bukkit servers need only the universal JAR and their matching loader or server software.

| Minecraft | Fabric Loader minimum | Fabric API minimum | NeoForge |
| --- | --- | --- | --- |
| 1.21–1.21.1 | 0.18.4 | 0.100.1 | 21.0–21.1 |
| 1.21.2–1.21.5 | 0.18.4 | 0.102.2 | 21.3–21.5 (use Fabric on 1.21.2) |
| 1.21.6–1.21.8 | 0.18.4 | 0.125.0 | 21.6–21.8 |
| 1.21.9–1.21.11 | 0.18.4 | 0.134.0 | 21.9–21.11 |
| 26.1–26.1.2 | 0.19.2 | 0.145.1 | 26.1 |
| 26.2 | 0.19.3 | 0.152.2 | 26.2 |
| 26.3 | 0.19.5 | 0.160.7 | 26.3 |
| 26.4–26.4.1 | 0.20.1 | 0.169.3 | 26.4 |

Mod Menu is optional on Fabric. Open settings with `\` on either loader or use the Config button in NeoForge's mod list.

## Controls

Default keybinds:

- `N`: Toggle locator name tags
- `B`: Toggle locator skins
- `Z`: Cycle claim waypoints (on GPExpansion servers, the same modes as `/claim bar`)
- `X`: Show distance
- `\`: Open CrowBar settings
- View self: unbound

Keybinds can be changed from Minecraft's controls menu under the CrowBar category, or from the Key Binds button on the settings screen's Controls tab.

Each feature key (name tags, skins, distance, view self) can be set to **Toggle** or **Hold** on the Controls tab. Toggle flips the feature with each press and remembers the choice. Hold shows the feature only while the key is down, for example holding `X` to check distances.

## Settings

The settings screen has three tabs. The defaults keep CrowBar's original look, so every appearance setting is opt-in.

**General:** name tags, skins, distance, view self, and height arrows.

**Appearance:**

| Setting | Default | What it does |
| --- | --- | --- |
| Label background | Off | Draws a dark plate behind each label so it stays readable over bright terrain. |
| Raise HUD | Off | Smoothly lifts hearts, hunger, the experience level and chat above the labels while any label is showing. |
| Dim other labels | On | Draws every label except the one nearest your crosshair at reduced opacity. |
| Hide overlapping labels | Off | Skips labels that would overlap one nearer your crosshair. |
| Skin frame | Off | Draws faces inside a frame in the player's dot color, so team colors stay visible with skins on. |
| Fade distant markers | Off | Fades markers out between 100 and 1000 blocks. |
| Dot colors | Team | Team color or a color unique to each player, a color per player ignoring teams, or one single color for everyone. |
| Single color | White | The color used by the Single color mode. |
| Your dot color | Automatic | Your own marker's color in view-self mode. Other players' screens are not affected. |

**Controls:** Toggle or Hold for each feature key, and a shortcut to Minecraft's key binds.

Settings are saved to `config/crowbar.json`. A few values only live in the file: `fadeStart`, `fadeEnd` and `fadeEndOpacity` set the fade range, and `customDotColor` and `selfDotColor` accept any `#RRGGBB` color, not just the colors the screen cycles through.

On servers without Allium, Minecraft 1.21.6 and later draw the locator bar dots themselves. CrowBar still applies dot colors there by repainting vanilla's dots, but those dots cannot fade, so only faces and labels fade, and vanilla's own height arrows always show.

## Installation

1. Download [CrowBar.jar](https://github.com/castledking/CrowBar/releases/latest/download/CrowBar.jar) and remove older CrowBar JARs. Keep your configuration.
2. On a **Fabric or NeoForge client**, put the file in `mods/`. Fabric users also install [Fabric API](https://modrinth.com/mod/fabric-api) for their Minecraft version.
3. For the **optional server plugin**, place the same file in `plugins/` on Spigot, Paper, Purpur or Folia.
4. Restart the client or server.

## Building

Run `./gradlew build` with JDK 25. The release file is **`universal/build/libs/CrowBar.jar`**. The build checks the three platform manifests, adapter selection, bytecode and shared assets.

| Directory | Minecraft | Loaders |
| --- | --- | --- |
| `version21_0` | 1.21 – 1.21.1       | Fabric, NeoForge  |
| `version21_2` | 1.21.2 – 1.21.5 (NeoForge 1.21.3 – 1.21.5) | Fabric, NeoForge  |
| `version21_6` | 1.21.6 – 1.21.8     | Fabric, NeoForge  |
| `version21_9` | 1.21.9 – 1.21.11 (NeoForge through 1.21.10) | Fabric, NeoForge  |
| `version21`   | 1.21.11              | NeoForge          |
| `version26_1` | 26.1.x               | Fabric, NeoForge  |
| `version26_2` | 26.2.x               | Fabric, NeoForge  |
| `version26_3` | 26.3.x               | Fabric, NeoForge  |
| `version26_4` | 26.4–26.4.1 | Fabric, NeoForge |

The loader projects build individual adapters. `universal/` packages them alongside `common/`, the `bukkit/` plugin and `bootstrap/`. The bootstrap selects the matching adapter and its mixins at startup. All classes target Java 21 so older loaders can scan the file. Minecraft 26.x still requires Java 25.

## Links

- Website: https://castled.codes
- Issues: https://github.com/castledking/CrowBar/issues
- Upstream inspiration: https://github.com/MCRcortex/headlocatorbar
- Experience bar markers, label plates, HUD lift and distance fading were inspired by Player Locator Plus: https://github.com/timas130/PlayerLocatorPlus
