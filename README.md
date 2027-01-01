# Backrooms: Level 0

A Fabric mod adding `backrooms_level0:level_0`, "The Lobby": an endless one-storey maze of
damp carpet, yellow wallpaper and humming lights.

## Versions
Minecraft 26.4.1 · Fabric Loader 0.20.1+ · Fabric API 0.170.1+26.4.1 · Java 25 ·
Loom 1.20.2 · Gradle 9.9.4 (wrapper included). Official (unobfuscated) names, no mappings.

## Build
`./gradlew build` with JDK 25. The jar lands in `build/libs/`.

## Getting in and out
| Action | How |
| --- | --- |
| Test command | `/execute in backrooms_level0:level_0 run tp @s 4 33 4` |
| Noclip (wall) | `/setblock ~ ~1 ~ backrooms_level0:yellow_wallpaper` while standing outside Level 0 |
| Noclip (void) | Fall below the bottom of any other dimension (e.g. the End void) |
| Leave | Fall into a pitfall (dark room with floor holes; about 2% of rooms), or use `/execute in minecraft:overworld` |

## What generates
Rooms, 3-wide and 1-wide hallways, slanted corridors, pillar rooms and halls, stubs, pitfalls,
flickering-light zones, vents, and very rare red and "manila" rooms. The maze is seeded per world.
"Non-Euclidean" is only a feel: the geometry is ordinary and does not rearrange behind you.

## Items
Almond Water (bottle + sugar + wheat seeds) restores hunger, removes common harmful effects and
gives 30 s of night vision. Four scraps or fibers craft back a block. The Level 0 Compass spins
inside Level 0 and points to world spawn elsewhere.

## Textures and sound checklist
Simple generated placeholders are included. To replace them, keep the same names:
- [ ] `textures/block/` (16x16 PNG): `damp_carpet`, `yellow_wallpaper`, `yellow_wallpaper_alt`,
      `wallpaper_baseboard`, `drop_ceiling_tile`, `fluorescent_light`, `fluorescent_light_off`, `vent_grate`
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
   - [ ] both noclip triggers and the pitfall exit work
   - [ ] a flickering light blinks (`/gamerule random_tick_speed 100` speeds this up)
   - [ ] Almond Water drinks and leaves a bottle; the compass spins

## Contributing
Branch per feature, open a pull request, and merge once CI is green.

## Credits and license
Inspired by [Level 0](https://backrooms-wiki.wikidot.com/level-0) on the Backrooms Wikidot wiki,
whose text is under [CC BY-SA 3.0](https://creativecommons.org/licenses/by-sa/3.0/). Keep this
credit, and check that license's share-alike terms before picking a license for this repository.
The Gradle wrapper files come from FabricMC's example mod.

Not an official Minecraft product. Not approved by or associated with Mojang or Microsoft.
