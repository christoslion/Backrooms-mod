# Design notes for Levels 1 to 4

## Levels

| Place | Kind | Walls, floor and light | Threats |
| --- | --- | --- | --- |
| **1 Habitable Zone** | Dimension `level_1` | Parking garage, five floors, ramps, cars, puddles, fog | Smiler, Hound, Skin-Stealer. Power cuts, slippery floor |
| **1.1 Corrupted Corridor** | Dimension `level_1_1` | White cinder block, blue tile, five sectors that fall apart | Smiler, Hound, Skin-Stealer. Power cuts, gaps, faster loss of sanity |
| **1.2 Concrete Garden** | Region of Level 1 | Meadow, ruined walls, open up to a bright fog | Pollen. No creatures |
| **1.3 Malignance** | Dimension `level_1_3` | White tile, black decay, recessed tubes | Overhealing in the Decay. No creatures |
| **1.5 Inverted** | Dimension `level_1_5` | Ceiling tiles underfoot, carpet overhead, bright | Windows. The pressure in the dark parts |
| **2 Abandoned Utility Halls** | Dimension `level_2` | Brown concrete, pipes, machines, few lights | Smiler, Hound, Clump, Deathmoth, Wretch. Steam, power cuts |
| **2.1 Locked** | Region of Level 2 | White brick, lockers, lounges | Hound, Smiler, Deathmoth, Wretch. Steam, power cuts |
| **3 Electrical Station** | Dimension `level_3` | Brick, cables, panels, very dark | All of Level 2's, plus Skin-Stealer. Shocks, sludge, steam, power cuts |
| **3.5 Electropolis** | Dimension `level_3_5`, 128 high | Bare concrete towers, floodlights | Lightning outdoors, Windows |
| **4 Abandoned Office** | Dimension `level_4` | Room types by department, wells of fog behind windows | Hound, Duller, Window figures. Power cuts |

**Why a region or a dimension:** 1.2 and 2.1 follow the same rules as the level around them and are entered on foot, so
they are regions. The others differ in size, light or rules.

**Outposts:** Base Alpha and the Traders' Vault (Level 1), EL3A (Level 2) and the Office Market (Level 4). One of each.

**Solid geometry:** every cell is connected through a maze with a guarantee, and nothing loops or moves players. The loop in
the Red Rooms belongs to Level 0 and stays. The unit tests flood-fill every level from its arrival point.

## Where things are

`Sites` divides a level into tiles. Each kind of doorway has at most one spot per tile.

| Kind | Tile | Rule |
| --- | --- | --- |
| **Main**, to the next level | Half of `main_exit_distance` | Always. Any square as wide as the full distance holds a whole tile, and so an exit |
| **Return** | 192 blocks | Always. Arrivals are next to one |
| **Rare**, to a sub-level | 320 blocks | 5% at the origin, growing to 60% at 6000 blocks. 1.5% once found |
| **Regions** 1.2 and 2.1 | 640 blocks | As rare doorways. The zones of Level 0 follow the same rule in their own tiles |

"Found" means that somebody has been there or has stood within 32 blocks of a doorway to it. Only the main exits of Level 0 can be
further apart than a *reduced* distance, because a Red Rooms zone can cover a whole tile then.

**`WorldRecords`** is the `SavedData` behind this, in `data/backrooms_level0/records.dat`. It keeps every answer it has ever given, so that
finding a sub-level never moves a doorway in a half-generated area. It also keeps the position of each outpost, which is why there can
only be one, and the day of its last delivery. It is read from world generation threads and therefore uses concurrent maps.

**Layouts are cached** in their chunk generator and rebuilt when a game rule changes.

**`/locate structure`** works because each outpost and kind of doorway is registered as a structure. `PlaceStructure` never places anything:
`Landmarks` answers from the layout. It looks without storing anything in `WorldRecords` except for the doorway it returns.

## Level 1

`GarageLayout` is made of modules of 48 by 48 blocks. Aisles and a lane are always free, so each floor is connected. Every module has a
ramp up from every second floor and its neighbours have the others, so the floors are too. A ramp climbs a quarter of a block per block.
A car is 2 by 4 blocks: the roof belongs to the model of the block below it, and each part has one simple collision box.

## Outposts

`OutpostPlans` holds four floor plans drawn by hand, one character per block. `OutpostPlan` reads them, `OutpostBuilder` builds them, and
`Outposts` moves in residents, traders, guards and shoppers where the plan says. `SecurityGateBlock` is only solid for creatures.

## Wounds and guns

`Injuries` listens to damage: creatures that implement `Cuts` can cause Bleeding, and a hard fall a Fracture. `GunItem` traces each pellet,
adds up what hits the same victim and hurts it once. A shot is announced to every `BackroomsMonster`
within 40 blocks through `hear`, and within 72 blocks if there is a free line between them. A flare uses `distract` instead, which also makes them let go of a target.

## Act 2

Every level from 5 on is a `Realm`: one class that fills columns of blocks and says where doorways and people go. `Roads` says how they are
connected, and `Realms` which class builds which. Doorways follow the same rules as in Levels 1 to 4, because they use the same `Sites`.

**Buildings** are `Indoor` realms. `FloorPlan` cuts each tile into unequal rooms, again and again, with a corridor now and then, and gives
every cut at least one door. That is why everything is connected although no two rooms are alike. Rooms can lie higher than their
neighbours, with steps in front of the door. Stairwells join the storeys.

**Zones.** A level can contain others: `Sublevel.host` says where, and `Realms.zones` at which spot. A `Zone` is a circle or a square with a `Realm` of its own,
which is lifted so that its floor fits. Everything that asks about a place (blocks, biome, creatures, journal, arrival) goes through `Realm.zoneAt` or
`innermost`, so a zone keeps its square in the journal and its game rule. The dimension of a level that has moved still exists, and is
never led to any more.

**Places that exist once.** Zones, and the buildings that fill a level by themselves (`Interior`, `Evacuation`, `Debris`, the house in `Ocean`), ask `Placement.unique`
for their spot. `WorldRecords` keeps the first answer for good. It also knows whether a world is older than 0.9.3 (`isOld`), and then everything is placed
further out, away from what people have explored.

**Joints** is the last step of both chunk generators: fences, walls, railings and gates look at their neighbours, and shelves turn to the open side.

**Level 6** has no light at all. `Blindness` puts out whatever glows near a player, and sends the sounds to go by: echoes that depend on the space around,
clicks for walls and creatures, pipes, and waves.

**Jobs and friends.** A `Jobs.Slip` only says which outpost, day and number it is, and the rest follows from that. `Regulars` adds up what somebody has spent at an
outpost. Both use the tallies in `WorldRecords`.

**Act 2 begins** when the journal of a player first contains Level 5, see `SecondAct`. Nothing else is saved.

**Acts.** Nobody keeps a list of what belongs where. `Act` takes Levels 0 to 4 and 5 to 11 as fixed points and measures how many doorways every other place is away from
them, in the graph of `Connections`. Ties go to the place that leads there first. `Act.TAGGED` is for the two places without any ways, 974 and Level !. `JournalData.isApart` keeps them free of arrows. The journal, the headings
of the game rules and a test of the advancements all ask `Act.of`. `Guide` finds a square in the journal for a new place by itself, next to its parent. So a new level needs an entry
in `Feature`, `Sublevel`, `Roads`, `Realms` and `Guide`, its files, and nothing else.

**Level 974** has no doorway. `Detour.divert` is asked before every journey, and writes down what it has interrupted as a `Trip` in `WorldRecords`. `Detour.release` carries on
from there, with the position that the journey started at.

**Level !** is `Run`. No doorway leads there. Whoever would die in the Backrooms for the first time is healed in `ALLOW_DEATH`, and sent off when the tick is over. The pursuit is a number, the block it has reached:
the three creatures are only put where it is. Nobody dies in the corridor. They are sent back first, and then die where their things can be found.

**Patches** is placed by `Keepsake` when somebody is in the house, not by the generator, and `WorldRecords` remembers it. So there is never a second one.

**The fold** of the Crimson Forest is a modifier on the gravity attribute that makes it negative. The game does the rest, on both sides.

**Pools.** What a room is comes from `suggest`, and where its water is from `depth`, which only knows straight edges. `PatternGuard` looks at every layout before it is used: one that
contains a bent cross of any size, stretched, mirrored or inside out, becomes a plain pool. The walls are checked for the same thing in a test. Channels go on through a wall if there is another one
behind it (`gate`). `dive` picks two rooms of each tile for a way under water, and `under` digs it.

**Earmuffs** only work on the client. Two mixins turn down the loop of a biome and the sounds that it adds. Everything that is sent by the server is left alone, because it means something.

**Slides** are traced block by block when somebody sits down. The rider sits on an invisible display entity, which is moved along that path.

**The casino** never trusts the screen. A click sends a button number, `GameMenu` decides, and numbers go back. The dealer's hidden card is
not sent until the round is over.

| Level | Assumption |
| --- | --- |
| **5** | The Bellhop is this mod's own. The wiki's entities for the hotel are mostly those of other levels |
| **5.1** | Two kinds of chips instead of five. The Beast of Level 5 is not there. It may be watching |
| **5.2** | The buildings are 84 blocks high instead of endless, and the gap is 36 blocks wide, with a few rope bridges |
| **5.3** | The Library Mind is the falling books and the forgetting. The Archivist gives it hands |
| **5.5** | The plain goes on for ever |
| **6** | Lights that are carried go out within a second, and placed ones break. The sounds to find a way by are this mod's own. The tripwire to 6.1 is an ordinary rare doorway |
| **6.1** | Machines hold four snacks and get one back about every seven minutes. They take the caps from Act 1, so there is one currency for food and one for games |
| **6.2** | The red light rule is this mod's own. On the wiki she is only a voice |
| **6.3** | Without any marks nobody could find a way, so the paint has worn off where people walk |
| **7** | 140 blocks deep, not kilometres. The four zones are two biomes. The Fort is not there |
| **7.7** | One lighthouse in the whole level, as on the wiki. It stands in the middle |
| **Hadal, Tartareal** | The bottom is at y 4. Doorways are in diving bells, because a doorway under water would drown whoever arrives |
| **Sublimity** | Two storeys, 20 blocks apart, without an end. Mostly corridors. Every pool has a dry rim, so nobody has to swim |
| **Level Fun** | 200 blocks wide. Partygoers wait while they are watched, so that there is something to do about them |
| **Crimson Forest** | The source is the Backrooms Freewriting wiki. What is taken from it: the Perfected, the fold, the forest in the sky, the cabins of Rosewood at Bigrock Lake, and the cold. The rest is filled in |
| **974** | Kitty never speaks. The computer does it for her, and knows where its reader was going |
| **!** | Much shorter for the legs than it looks: Speed IV, no hunger. The pursuit gets faster, but is never more than 72 blocks away |
| **8** | Ordinary gravity, and no flooding. The 9th Road is a row of lamps. Wranglers would be too large |
| **8.1** | The collapse the page describes has not happened yet, so there are ways in and out |
| **The Sanctum** | One in total, inside Level 8. The Blood Gate stays shut |
| **9** | The signs that lead to Level 11 for a hundred miles are a rare doorway |
| **9.2** | Chosen over 9.3, 9.5 and 9.9 because it gives stamped caps a use this far down |
| **10** | Crops are blocks that do not grow, because there is no sun to grow them |
| **10.2** | It is always day. The Hayruler only minds what happens within 40 blocks |
| **11** | Not endless, but a city of 15 by 15 blocks inside Level 10, with a road that leads to it. About a third of the buildings is sealed. The other large groups of the wiki are not there |
| **11.2** | Snow does not fall, it lies. The barrier around the Banner Building is its walls |

**A claimed home.** `EntitySpawner.isClaimed` looks for a Calming Lamp within 20 blocks of a spot before anything appears there, and
`Sanity.isNearLamp` within 8 blocks of a player. Both are plain scans, done once per attempt and once per second.

## TH3 SH4DY GR3Y

`ShadyGrey` holds everything that its parts share, and `PARTS` says which these are. So far: Level 0Zero (`GreyJungle`, dimension `level_0zero`).

- **Bounds:** `GreyJungle.paint` returns nothing beyond a radius of 108. The last four blocks are `static`, unbreakable, from the bottom to the build height. Whoever gets past it is sent back once a second.
- **Clock:** the world clock and the timeline `shady_grey` are data. Every track is `ease: constant` with two values, so the sky has no dusk. The game rule changes the rate of the clock, not the timeline. It is paused while nobody is there, and the game saves and syncs it.
- **No colour:** the post effect `shady_grey`, switched on for each player by the server. No mixin. It does not reach the inventory or the hotbar.
- **Bottles:** Liquid Pain with the component `turned` was Almond Water, and will be again.
- **The ground** ends in two layers of `threshold` ten blocks down, everywhere. The pentagram only removes what is above them, and puts it back after 45 seconds.
- **Hub:** `HubLayout.SECRET` doors look sealed until `visited/<id>` is counted in `WorldRecords`.
- **For the next parts:** add them to `PARTS`, to `SECRET`, give their dimension types the same clock and timeline, and point the threshold in `GreyJungle.paint` at the next one.

## Assumptions where the wiki is vague

- **2.1** has a single stairwell on the wiki. Here its edge is open.
- **1.5's "Mother"** is described as a feeling, so it is a hazard without a body.
- **Wretches** are only named on the level pages. Slow, half blind and tough is this mod's reading.
- **Dullers** drag people through walls. That would be a teleport, so they take an item instead.
- **Male and female Deathmoths** differ in colour, so that players can tell them apart.
- **Level 0.1's automatons** and **0.5's Drowned** replace the copper golems and Drowned of earlier versions.

- **The Window in Level 4** is not fair without signs, so it has three: clear glass, knocking, and the figure itself.
- **Trading** uses stamped bottle caps. The wiki does not give prices. Raw caps can be made, so the stamp is what makes them money:
  `CapPressBlock` only works inside an outpost.

## How the parts talk to each other

| | |
| --- | --- |
| **Travel** | Every doorway, key and noclip ends in `NoclipHandler.send`, which calls `Journal.arrive`. Walking into another region is noticed twice a second |
| **Saved data** | `PlayerData` holds three Fabric data attachments: sanity (reset by death), the journal (kept), and whether you are lost (not saved) |
| **Sync** | The attachments are sent by Fabric API, only to the player they belong to, whenever a value is set. The mod has no packets of its own |
| **Rumours** | `Journal.rumour(player)` picks a real way the player has not taken. Call it from anything that should hint |
| **Advancements** | Trigger `backrooms_level0:event` with an event name, fired by `ModTriggers.fire(player, "name")` |
| **Spawn eggs, creative tabs** | `ModSpawnEggs` makes one egg for everything in `ModEntities.CREATURES`. `ModTabs` sorts all items into ten tabs. A new item has to be added to one of them, by hand or by lying inside one of its ranges |
| **Creatures** | `EntitySpawner` is the only source. How often and how many follows the tier of the place in `Guide`, see `Pace`. It also refuses every vanilla mob that is not a pet or summoned |
| **Hub doors** | `HubLayout` gives every `Sublevel` without a host a door, except 974 and Level !. New ones are added at the eastern end, where sealed doors wait. `HubDoors` opens them in worlds that already have a Hub, and follows the game rules |
| **Models** | Every face has to stay inside its texture (0 to 16). A see-through face outside of it makes the game refuse the whole model. `SurvivalTest` checks this |
| **Silence** | `Sanity` sets a synced flag while a creature is within 20 blocks. `LoopSoundInstanceMixin` fades the ambient loop on the client |
| **Outposts** | `Outposts` moves people in when a player first comes near, and restocks once per day |
| **Skirting** | `TrimmedBlock` has a `trim` of none, base, crown or both, from the floor and ceiling next to it. `Joints` sets it at the end of every chunk, neighbours keep it up to date |
| **Variants** | Floors and walls have up to six weighted models per state (`name`, `name_v1`, and so on). Floors without a pattern are also turned. Only the client picks one, so nothing is saved |
| **Wood** | `Woods.Family` registers a whole set. Rosewood has logs, signs and boats too. `FireBlockInvoker` makes it burn |
| **Glow** | Lamps, signs and screens use `light_emission` in their models. Panels have a thin second face with only their lamps. Creatures have a `_glow` texture |
| **Joints of creatures** | `CreatureModel` bends `fore_*` and `shin_*` below the arms and legs, if a shape has them |
| **Searching** | `SearchableBlock` uses the loot table `search/(block)/(place)`, then `search/(block)/(dimension)`, or `search/(block)` |

## Testing by hand

1. **Unlock squares:** enter Level 0, open the journal, then `/give @s backrooms_level0:level_key_1` and use it. Level 1 appears with a `→`.
2. **`→` to `↔`:** use `/give @s backrooms_level0:level_key_0`. The arrow gets its second head.
3. **Rumours:** use a Torn Schematic. A dashed arrow appears, with a `?` if you have not been there.
4. **Saving:** leave the world and come back, then die. The journal stays, sanity starts over.
5. **Advancements:** `/advancement grant @s only backrooms_level0:root`, or drink Almond Water for a real one.
6. **Creatures:** `/summon backrooms_level0:hound`, then look at it without moving.
7. **Vanilla mobs:** wait in the dark anywhere. Nothing vanilla should appear.
8. **Two players:** each has a journal of their own, and only one of them hears the steps.
9. **Exits:** `/gamerule backrooms_level0:main_exit_distance 200`, then explore a new part of a level and follow the yellow arrows.
10. **Windows:** in Level 4, find clear glass without glare. Stay five blocks away and listen, then go closer.
11. **Outposts:** in Level 1, `/locate structure backrooms_level0:base_alpha`.
