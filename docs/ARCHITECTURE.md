# Design notes for Levels 1 to 4

## Levels

| Place | Kind | Walls, floor and light | Threats |
| --- | --- | --- | --- |
| **1 Habitable Zone** | Dimension `level_1` | Concrete with rebar, puddles, fog, hanging tubes | Smiler, Hound, Skin-Stealer. Power cuts, slippery floor |
| **1.1 Corrupted Corridor** | Dimension `level_1_1` | White cinder block, blue tile, four sectors | Smiler, Hound, Skin-Stealer. Power cuts |
| **1.2 Concrete Garden** | Region of Level 1 | Grass, flowers, vines, ruined walls | Pollen. No creatures |
| **1.3 Malignance** | Dimension `level_1_3` | White tile, black decay, recessed tubes | Overhealing in the Decay. No creatures |
| **1.5 Inverted** | Dimension `level_1_5` | Ceiling tiles underfoot, carpet overhead, bright | Windows. The pressure in the dark parts |
| **2 Abandoned Utility Halls** | Dimension `level_2` | Brown concrete, pipes, machines, few lights | Smiler, Hound, Clump, Deathmoth, Wretch. Steam, power cuts |
| **2.1 Locked** | Region of Level 2 | White brick, lockers, lounges | Hound, Smiler, Deathmoth, Wretch. Steam, power cuts |
| **3 Electrical Station** | Dimension `level_3` | Brick, cables, panels, very dark | All of Level 2's, plus Skin-Stealer. Shocks, sludge, steam, power cuts |
| **3.5 Electropolis** | Dimension `level_3_5`, 128 high | Bare concrete towers, floodlights | Lightning outdoors, Windows |
| **4 Abandoned Office** | Dimension `level_4` | Plain walls, carpet, drop ceiling | Hound, Duller, Windows. Power cuts |

**Why a region or a dimension:** 1.2 and 2.1 follow the same rules as the level around them and are entered on foot, so
they are regions. The others differ in size, light or rules.

**Left out on purpose:** Base Alpha, Trader's Vault, the Office Market and EL3A, because they are settlements.

**Solid geometry:** every cell is connected through a maze with a guarantee, and nothing loops or moves players. The loop in
the Red Rooms belongs to Level 0 and stays. The unit tests flood-fill every level from its arrival point.

## Assumptions where the wiki is vague

- **2.1** has a single stairwell on the wiki. Here its edge is open.
- **1.5's "Mother"** is described as a feeling, so it is a hazard without a body.
- **Wretches** are only named on the level pages. Slow, half blind and tough is this mod's reading.
- **Dullers** drag people through walls. That would be a teleport, so they take an item instead.
- **Male and female Deathmoths** differ in colour, so that players can tell them apart.
- **Level 0.1's automatons** and **0.5's Drowned** replace the copper golems and Drowned of earlier versions.

## How the parts talk to each other

| | |
| --- | --- |
| **Travel** | Every doorway, key and noclip ends in `NoclipHandler.send`, which calls `Journal.arrive`. Walking into another region is noticed twice a second |
| **Saved data** | `PlayerData` holds three Fabric data attachments: sanity (reset by death), the journal (kept), and whether you are lost (not saved) |
| **Sync** | The attachments are sent by Fabric API, only to the player they belong to, whenever a value is set. The mod has no packets of its own |
| **Rumours** | `Journal.rumour(player)` picks a real way the player has not taken. Call it from anything that should hint |
| **Advancements** | Trigger `backrooms_level0:event` with an event name, fired by `ModTriggers.fire(player, "name")` |
| **Creatures** | `EntitySpawner` is the only source. It also refuses every vanilla mob that is not a pet or summoned |
| **Hub doors** | One line each in `HubLayout.Door`. Real iron doors, opened by a button for 3.5 seconds |
| **Searching** | `SearchableBlock` uses the loot table `search/(block)/(dimension)`, or `search/(block)` |

## Testing by hand

1. **Unlock squares:** enter Level 0, open the journal, then `/give @s backrooms_level0:level_key_1` and use it. Level 1 appears with a `→`.
2. **`→` to `↔`:** use `/give @s backrooms_level0:level_key_0`. The arrow gets its second head.
3. **Rumours:** use a Torn Schematic. A dashed arrow appears, with a `?` if you have not been there.
4. **Saving:** leave the world and come back, then die. The journal stays, sanity starts over.
5. **Advancements:** `/advancement grant @s only backrooms_level0:root`, or drink Almond Water for a real one.
6. **Creatures:** `/summon backrooms_level0:hound`, then look at it without moving.
7. **Vanilla mobs:** wait in the dark anywhere. Nothing vanilla should appear.
8. **Two players:** each has a journal of their own, and only one of them hears the steps.
