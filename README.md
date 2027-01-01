# Backrooms: Level 0

A Fabric mod adding `backrooms_level0:level_0`, "The Lobby": an endless one-storey maze of
damp carpet, yellow wallpaper and humming lights, with the Manila Room, the Red Rooms and
Level 0's sublevels hidden inside it.

## Versions
Minecraft 26.4.1 · Fabric Loader 0.20.1+ · Fabric API 0.170.1+26.4.1 · Java 25 ·
Loom 1.20.2 · Gradle 9.9.4 (wrapper included). Official (unobfuscated) names, no mappings.

## Build
`./gradlew build` with JDK 25. The jar lands in `build/libs/`.

## Getting in and out
| Action | How |
| --- | --- |
| Test command | `/execute in backrooms_level0:level_0 run tp @s 4 33 4` |
| Noclip (bad luck) | Suffocate in any block in the Overworld, e.g. under sand: 1 in 5 chance per second |
| Noclip (wall) | Get Yellow Wallpaper into your head, e.g. with a piston. Always works |
| Noclip (void) | Fall below the bottom of any dimension outside the Backrooms (e.g. the End void) |
| Leave | Fall into a pitfall (dark room with floor holes; about 2% of rooms), or take the grate staircase in Level 0.5 |

## Special rooms in Level 0
| Room | How often | What it does |
| --- | --- | --- |
| Manila Room | 1 chunk in 200 | An 8x8 room with four wooden doors, an octagonal table, food, a book that explains the way out, and quiet music instead of the hum |
| Red room | 1 room in 250 | Peeling wallpaper, red underneath. Walking into the middle traps you in the Red Rooms |
| Odd rooms | 1 in 333 each | Decorated like a sublevel, with a dark doorway in the south-east corner that leads there |

With cheats on, `/locate biome backrooms_level0:manila_room` and `.../red_threshold` find the first two.

## Sublevels
| Dimension | Entrance | What to expect | Way back |
| --- | --- | --- | --- |
| `red_rooms` | Red room | Five rooms in an endless loop | Keep walking: 1 in 6 chance each time the loop closes |
| `level_0_1` Zenith Station | Metal room | Bedrooms, kitchens, gyms, greenhouses, glass halls, copper golems. Some zones burn or freeze you | Yellow doorway |
| `level_0_2` Remodeled Mess | White room, dry red carpet | Calm for 20 seconds, then it falls apart into an unfinished basement (ladders lead up). Good as new on every visit | Yellow doorway |
| `level_0_3` The Icy Rooms | Frosted room | Huge ice cubes. Standing next to one freezes you; any leather armour prevents it | Yellow doorway |
| `level_0_5` Aquaclaustrophobic Infirmary | Pale room with a blue light, in a blackout zone | Flooded passages with foul water, a rotting hospital, and the Drowned, which dissolve in the water | Yellow doorway, or the grate staircase out |
| `level_0_7` The Reminiscence District | Faded room | Past versions of the Backrooms, stitched together | No doors: walk 24+ blocks away, then return to the black square you arrived on |

You always arrive next to a way back. The dimensions all start with `backrooms_level0:`.

Where the wiki says there is no exit, or leads to a level this mod does not have, the mod bends
the rules so that survival players are never stuck. The wiki's article on Level 0.7 does not
describe what it looks like, so its appearance is this mod's own interpretation.

## What generates
Rooms, 3-wide and 1-wide hallways, slanted corridors, pillar rooms and halls, stubs, pitfalls,
flickering-light zones, blackout zones, vents, and the rooms above. Mazes are seeded per world.
"Non-Euclidean" is only a feel: the geometry is ordinary and does not rearrange behind you.

## Items
Every item can be crafted starting from vanilla materials, and every block drops when mined with a
pickaxe (wallpaper and carpet from Level 0 need Silk Touch, or craft them back from four scraps).

Almond Water (bottle + sugar + wheat seeds) restores hunger, removes common harmful effects and
gives 30 s of night vision. The Level 0 Compass (compass + 4 scraps) spins in the Backrooms and
points to world spawn elsewhere.

| Item | Recipe |
| --- | --- |
| 4 Wallpaper Scrap | 2 paper + yellow dye + wheat seeds |
| 4 Soggy Carpet Fiber | yellow wool + brown dye |
| Wallpaper Baseboard | Yellow Wallpaper above an oak slab |
| 4 Drop Ceiling Tile | 8 paper around a clay ball |
| 2 Fluorescent Light | 3 iron nuggets over glass, glowstone dust, glass |
| Flickering Fluorescent Light | Fluorescent Light + redstone |
| 2 Vent Grate | iron nuggets in the corners and centre, iron bars between |
| Manila Wallpaper | Yellow Wallpaper + white dye |
| 8 Crimson / Painted / Frozen / Waterlogged / Faded wall | 8 Yellow Wallpaper around red dye / white dye / snowball / kelp / bone meal |
| 8 Dry Red / Frosted / Faded carpet | 8 Damp Carpet around red dye / snowball / bone meal |
| Tallied Crimson Wallpaper | Crimson Wallpaper + charcoal |
| Sticky Red Carpet | Damp Carpet + red dye + honey bottle |
| Darkroom Light | Fluorescent Light + red dye |
| Blue Fluorescent Light | Flickering Fluorescent Light + blue dye |
| 8 Station Panel | 2 iron ingots and 2 glass, diagonally |
| 4 Station Floor | 4 Station Panels |
| Station Light | Station Panel + glowstone dust |
| Exposed Wiring | Station Panel + redstone + copper ingot |
| Rusty Vent | Vent Grate + snowball |
| 8 Rotten Wall | 4 stripped dark oak logs |

## Textures and sound checklist
Simple generated placeholders are included. To replace them, keep the same names:
- [ ] `textures/block/` (16x16 PNG): `damp_carpet`, `yellow_wallpaper`, `yellow_wallpaper_alt`,
      `wallpaper_baseboard`, `drop_ceiling_tile`, `fluorescent_light`, `fluorescent_light_off`, `vent_grate`,
      `manila_wallpaper`, `crimson_wallpaper`, `tallied_crimson_wallpaper`, `sticky_red_carpet`, `darkroom_light`,
      `station_panel`, `station_floor`, `station_light`, `exposed_wiring`, `painted_wall`, `dry_red_carpet`,
      `frozen_wallpaper`, `frosted_carpet`, `rusty_vent`, `waterlogged_wallpaper`, `rotten_wall`,
      `blue_fluorescent_light`, `blue_fluorescent_light_off`, `faded_wallpaper`, `faded_carpet`, `threshold`
- [ ] `textures/item/`: `almond_water`, `wallpaper_scrap`, `carpet_fiber`
- [ ] `sounds/ambient/level0_buzz.ogg`: OGG Vorbis, mono, seamless loop
- [ ] Record the author and license of anything you did not make

## Testing the CI jar
1. GitHub → Actions → latest **build** run → download `backrooms_level0-jar` and unzip it.
2. Install Fabric Loader for 26.4.1 with the installer from https://fabricmc.net/use/
3. Put the mod jar and the Fabric API jar for 26.4.1 in the instance's `mods` folder.
4. Create a new Creative world with cheats, run the test command, and check:
   - [ ] the game starts and `logs/latest.log` has no errors mentioning `backrooms_level0`
   - [ ] yellow fog, lit ceiling, audible buzz, wet footsteps
   - [ ] doorways are walkable across chunk borders
   - [ ] all noclip triggers and the pitfall exit work
   - [ ] the Manila Room is quiet, then plays music; its doors open
   - [ ] each sublevel has its own fog and sound, and its doorway back works
   - [ ] the Red Rooms repeat without a visible jump
   - [ ] a flickering light blinks (`/gamerule random_tick_speed 100` speeds this up)
   - [ ] Almond Water drinks and leaves a bottle; the compass spins

## Contributing
Branch per feature, open a pull request, and merge once CI is green.

## Credits and license
Inspired by [Level 0](https://backrooms-wiki.wikidot.com/level-0) and its sublevels
[0.1](https://backrooms-wiki.wikidot.com/level-0-1), [0.2](https://backrooms-wiki.wikidot.com/level-0-2),
[0.3](https://backrooms-wiki.wikidot.com/level-0-3), [0.5](https://backrooms-wiki.wikidot.com/level-0-5),
[0.7](https://backrooms-wiki.wikidot.com/level-0-7), the [Manila Room](https://backrooms-wiki.wikidot.com/manila-room)
and the [Red Rooms](https://backrooms-wiki.wikidot.com/red-rooms) on the Backrooms Wikidot wiki,
whose text is under [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/). Keep this
credit, and check that license's share-alike terms before picking a license for this repository.
The Gradle wrapper files come from FabricMC's example mod.

Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft.
