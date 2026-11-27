# Dungeon Map documentation

Dungeon Map is a full-screen world map. It runs on the client on its own; with it on the server too, players get
shared positions, teleport rules, slime-chunk answers and the server's style sheet. It needs Dungeon Config.

## Keys

| Key | What it does |
|---|---|
| <kbd>M</kbd> | Open the map (moves to N or , when another key already uses M) |
| <kbd>B</kbd> | Drop a quick waypoint where you stand (moves to . when B is taken) |
| <kbd>F7</kbd> | Light levels on or off (moves to F6 when F7 is taken) |
| unbound | New waypoint in the editor, waypoint icons in the world on or off, slime chunks on or off |

Keys can be bound to chords such as Alt + K in the Controls screen: hold the keys, then let go.

On the map:

| Input | What it does |
|---|---|
| Left drag, arrow keys | Pan (middle drag pans in Claim Mode) |
| Scroll | Zoom towards the pointer |
| <kbd>+</kbd> / <kbd>-</kbd> | Zoom in or out on the middle of the screen |
| <kbd>Space</kbd> | Recentre on yourself |
| Left click | Select a waypoint, a player or a spot |
| Right click | Menu: add a waypoint, teleport here, share this spot, copy coordinates, claim or forget the chunk |
| Middle click | New waypoint at that spot |
| <kbd>Enter</kbd> | Add a waypoint at the selected spot, or edit the selected waypoint |
| <kbd>Delete</kbd> | Remove the selected waypoint |
| <kbd>T</kbd> | Teleport to the selection |
| <kbd>W</kbd> | Waypoint list (search, show and hide, edit, remove) |
| <kbd>N</kbd> | New waypoint |
| <kbd>L</kbd> | Surface or caves; <kbd>PageUp</kbd> / <kbd>PageDown</kbd> change the cave layer |
| <kbd>G</kbd> | Grid: off, chunks or regions |
| <kbd>Q</kbd> / <kbd>E</kbd> | Previous or next page of the top bar (Map, Party, Claims) |
| <kbd>Z</kbd> / <kbd>X</kbd> | Previous or next dimension |
| <kbd>C</kbd> | Claim Mode, with Dungeon Claims installed |
| <kbd>O</kbd> | Settings |

## Commands

Client side. These only touch your own map, so they need no permission.

| Command | What it does |
|---|---|
| `/dmap` or `/dmap open [x z]` | Open the map, optionally centred on a spot |
| `/dmap waypoint here [name]` | Add a waypoint where you stand |
| `/dmap waypoint add <x> <y> <z> <dimension> <color> <name>` | Add a waypoint; the colour is hex like `F2C744` |
| `/dmap waypoint remove <name>` | Remove a waypoint |
| `/dmap waypoint share <name>` | Share a waypoint in chat as a clickable link |
| `/dmap waypoint tp <name>` | Teleport to a waypoint, if the server allows it |
| `/dmap waypoint list` | List your waypoints |
| `/dmap waypoint cleardeaths` | Remove all death points |
| `/dmap style color` / `dungeons` | Switch the map style |
| `/dmap light`, `/dmap slime` | Light levels or slime chunks on or off |
| `/dmap icons` | Waypoint icons in the world on or off |
| `/dmap forget <radius>` | Forget mapped chunks around you so they're mapped again |
| `/dmap import ftbchunks [folder]` | Bring over FTB Chunks waypoints from `local/ftbchunks/data/<server>` |
| `/dmap import xaero [folder]` | Bring over Xaero's Minimap waypoints from `XaeroWaypoints/<world>` |

With one world folder you can leave the folder name off; with several, the command lists them and tab-completes the
names. Imported waypoints you already have are skipped, death points are left out, and the rest go into a group
named after the mod they came from. The other mod's files are never changed.

Server side:

| Command | Permission | What it does |
|---|---|---|
| `/dungeonmap rules` | `dungeonmap.command` (level 2) | Show the server's rules |
| `/dungeonmap worldid` | `dungeonmap.command` (level 2) | Show this world's map id |
| `/dungeonmap reload` | `dungeonmap.command.reload` (level 3) | Reload the config |

## Permissions

| Node | Default | What it allows |
|---|---|---|
| `dungeonmap.command` | level 2 | `/dungeonmap` |
| `dungeonmap.command.reload` | level 3 | `/dungeonmap reload` |
| `dungeonmap.teleport` | level 2 | Map teleports when the `teleport` rule is Operators |
| `dungeonmap.teleport.unlimited` | level 2 | Teleports without cooldown, range or dimension limits |

LuckPerms and any other mod that uses NeoForge's permission API or fabric-permissions-api can set them. Without one,
each node falls back to the vanilla permission level shown.

## Waypoints

- Waypoints have a name, a symbol, a colour, a group, a position and a dimension. Temporary waypoints clear once you're
  within `arrivalRadius` blocks. Hidden waypoints stay in the list but don't show anywhere else.
- In the world they show as icons with their name and distance and a soft beam, fading with distance. Names can show
  only while you look towards them (`namesWhenLooking`).
- Death points are added where you die; `deathPointsKept` sets how many stay.
- Nether waypoints can show in the Overworld at 8x scale, and Overworld waypoints in the Nether at 1/8, on the map,
  the minimap and in the world. Each direction has its own toggle on the waypoint list.
- `/dmap waypoint share` posts a waypoint in chat. Players with Dungeon Map can click it to add it; players without it
  still see the coordinates.

## Servers

- **Shared positions.** `playerTracking` decides whose positions the server sends beyond render distance: nobody,
  allies or everyone. Allies are scoreboard teammates, Dungeon Party members and allied parties, and Dungeon Claims
  party members. Sneaking and invisible players stay hidden when `hideSneakingPlayers` is on.
- **Teleporting.** `teleport` sets who may teleport (nobody, operators or everyone), with a cooldown and a
  cross-dimension switch for players who aren't operators. A safe place to stand is searched for near the target.
  On servers without Dungeon Map, operators teleport through `/tp`.
- **Slime chunks.** With `shareSlimeChunks` on, the server tells players which chunks are slime chunks. Only those
  yes or no answers are sent, never the seed.
- **Server networks.** With `separateServerWorlds`, each world of a network gets its own map.

Settings marked "(server)" below are rules: players use the server's value while connected to it.

## Settings

`config/dungeonmap/dungeonmap.json5`, or the in-game settings screen (O on the map, or the Dungeon Configs page).

| Setting | Default | What it does |
|---|---|---|
| `style` | `"DUNGEONS"` | Color paints terrain in its real colours like most map mods. Dungeons paints it on parchment like Minecraft Dungeons II. |
| `heightShadingPercent` | `60` | How strongly slopes are shaded |
| `contourLines` | `true` | Thin lines where the ground steps up or down (Dungeons style) |
| `waterDepth` | `true` | Deeper water is drawn darker |
| `fogClouds` | `true` | Drifting fog over the parchment (Dungeons style) |
| `areaLabels` | `"BIOMES"` | Names written across the map |
| `grid` | `"OFF"` | Grid drawn over the map |
| `screenScalePercent` | `100` | Size of the map screen's panels and text, relative to the normal GUI scale |
| `openOnPlayer` | `true` | Open the map on your position; off remembers where you left it |
| `defaultZoom` | `2.0` | Screen pixels per block when the map opens |
| `smoothZoom` | `true` | Glide between zoom levels |
| `showPlayers` | `true` | Show other players on the map |
| `dimensionButtons` | `true` | Show the dimension buttons under the menu bar |
| `areaPanel` | `true` | Show the panel with the area, position and details at the top right |
| `keyPrompts` | `true` | Show the key prompts along the bottom |
| `barCoordinates` | `true` | Show your coordinates in the menu bar |
| `mobNames` | `"NAMED"` | Names under mob icons: none, only mobs with a name tag, or every mob |
| `playerNames` | `false` | Always write other players' names under them, not just on hover |
| `mobIcons` | `true` | Show nearby mobs as face icons |
| `mobIconsHostile` | `true` | Include hostile mobs |
| `mobIconsNeutral` | `true` | Include neutral mobs, like wolves and endermen |
| `mobIconsPassive` | `true` | Include passive mobs, like animals and villagers |
| `mobIconRange` | `64` | Farthest mobs are shown from you |
| `mobIconLimit` | `80` | Most mob icons drawn at once, nearest first |
| `showCursorInfo` | `true` | Show the position, height and biome under the cursor |
| `pauseSingleplayer` | `false` | Pause a singleplayer world while the map is open |
| `lightLevels` | `false` | Mark where monsters can spawn: red at any time, yellow only at night |
| `lightLevelRange` | `48` | How far around you light levels are checked |
| `slimeChunks` | `false` | Tint slime chunks green (needs singleplayer or a server with Dungeon Map that shares them) |
| `waypointIcons` | `true` | Show waypoints in the world as icons with their name and distance |
| `waypointBeams` | `true` | Draw a soft light beam above waypoints |
| `waypointRange` | `0` | Hide world icons of waypoints farther than this (0 shows all) |
| `waypointIconScalePercent` | `100` | Size of waypoint icons in the world |
| `namesWhenLooking` | `true` | Only show a waypoint's name while you look towards it |
| `deathPoints` | `true` | Mark the spot where you die |
| `deathPointsKept` | `3` | How many death points are kept per world |
| `arrivalRadius` | `4` | Temporary waypoints disappear once you get this close |
| `netherWaypointsInOverworld` | `true` | Show Nether waypoints in the Overworld at 8x scale (on the map, the minimap and in the world) |
| `overworldWaypointsInNether` | `true` | Show Overworld waypoints in the Nether at 1/8 scale (on the map, the minimap and in the world) |
| `chatLinks` | `true` | Turn shared waypoints in chat into clickable links |
| `questMarkers` | `true` | Show the places tracked Trailmark quests send you to |
| `scanBudgetMs` | `1.5` | Time per tick spent reading chunks; lower keeps frames smoother, higher maps faster |
| `regionCache` | `32` | How many map regions (512x512 blocks) stay in memory |
| `detailTextures` | `48` | How many full-detail region textures stay on the GPU (1 MB each) |
| `caveMapping` | `"AUTO"` | Map caves while you're underground. Auto switches when there's rock above you. |
| `styleSource` | `"LOCAL_FIRST"` | Which style sheet wins when a server sends one: yours (config/dungeonmap/style.css) or the server's. Local Only ignores the server's. |
| `separateServerWorlds` | `true` | Keep separate maps for the worlds of a server network when the server tells them apart |
| `allowCaveMaps` | `true` | Players may map caves (server) |
| `teleport` | `"OPERATORS"` | Who may teleport to waypoints and map spots (server) |
| `teleportCooldownSeconds` | `30` | Wait between teleports for players who aren't operators (server) |
| `teleportAcrossDimensions` | `false` | Non-operators may teleport to waypoints in another dimension (server) |
| `playerTracking` | `"ALLIES"` | Whose positions the server shares beyond render distance. Allies are teammates, party members and allied parties. (server) |
| `trackingRange` | `4096` | Farthest distance a tracked player is shared from (server) |
| `hideSneakingPlayers` | `true` | Players who sneak or are invisible aren't shared (server) |
| `allowWaypointSharing` | `true` | Players may share waypoints in chat (server) |
| `shareSlimeChunks` | `true` | Tell players with Dungeon Map which chunks are slime chunks (worked out from the seed, which isn't sent) (server) |
| `allowDeathPoints` | `true` | Death points are allowed (server) |
| `shareStyle` | `false` | Send this server's config/dungeonmap/style.css to players, who choose whether it or their own wins |
| `allowPlayerIcons` | `true` | Other players may be shown on maps at all (server) |
| `menuBackground` | `""` | Picture, animated GIF or video behind this settings menu: a file in config/dungeonmap/bg, a link, a link to a .txt list of links, or empty for a random one from that folder (none turns it off) |
| `menuBackgroundBlurPercent` | `0` | How strongly the menu background is blurred, 0 for sharp |
| `menuBackgroundDimPercent` | `55` | How much the menu background picture is darkened |
| `menuBackgroundFps` | `30` | Frame rate for video and animated GIF menu backgrounds |
| `menuMusic` | `""` | Music while this settings menu is open: a file in config/dungeonmap/bgmusic, a link, or empty for random tracks from that folder (none turns it off) |
| `menuMusicVolumePercent` | `30` | Volume of the settings menu music |

## Styling

Everything the map draws comes from `config/dungeonmap/style.css`: colours, sizes, fonts and shapes, down to the
player marker. It reloads while the game runs.

- `presets/dungeons.css` lists every element with its defaults.
- `@import "presets/vanilla.css";` gives the screens a vanilla look.
- A server with `shareStyle` on sends its sheet to players; each player's `styleSource` decides whether their own
  sheet or the server's wins, or whether only their own is used.
- Fonts can be swapped in `config/dungeonmap/fonts`.
- Resource packs can give any mob a hand-made map face at
  `assets/<namespace>/textures/dungeonmap/mob_faces/<entity>.png`.

## Data

- Singleplayer: `saves/<world>/dungeonmap/` (regions, biome list, `waypoints.json`).
- Multiplayer: `config/dungeonmap/serverdata/<server>/[<world id>/]`.
- Settings: `config/dungeonmap/dungeonmap.json5`.

## Other mods

| Mod | What happens |
|---|---|
| Dungeon Minimap | Shares waypoints, markers, players and the parchment look |
| Dungeon Party | Party page in the top bar, party members on the map |
| Dungeon Claims | Claims layer, claim and release from the right-click menu, Claim Mode |
| Open Parties and Claims | OPAC land in OPAC's colours, with the owner on hover |
| Trailmark | Tracked quest objectives as pins on the map and in the world |

## For mod developers

Server: `com.frikinjay.dungeonmap.api.DungeonMapApi`. Client: `com.frikinjay.dungeonmap.api.client.DungeonMapClientApi`.

```java
DungeonMapApi.addAllies((a, b) -> MyParties.sameParty(a.getUUID(), b.getUUID()));

DungeonMapClientApi.waypoints().add(Waypoint.create("Home", pos, Level.OVERWORLD));
DungeonMapClientApi.addMarkers("mymod:camps", (dim, out) -> out.accept(MapMarker.of("c1", x, y, z, MapMarker.Icon.FLAG, 0xF2994A, name)));
DungeonMapClientApi.addLayer("mymod:zones", (graphics, view) -> { /* draw with view.toScreenX/Y */ });
DungeonMapClientApi.addAction(new MapAction() { ... });   // right-click menu entries
DungeonMapClientApi.addMenuTab(new MenuTab(...));         // your own page in the top bar
DungeonMapClientApi.addTool(new MapTool() { ... });       // a mode with its own key, like Claim Mode
DungeonMapClientApi.addMobFace(entityId, texture, u, v, w, h, texW, texH);
DungeonMapClientApi.surfaceColor(dim, x, z);              // mapped terrain, never touches the disk
```

Keep those calls in a class that only loads when Dungeon Map is installed.

The API's source is in [src/main/java/com/frikinjay/dungeonmap/api](src/main/java/com/frikinjay/dungeonmap/api).
