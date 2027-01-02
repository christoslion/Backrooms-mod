package io.github.backrooms.level0.world;

import static io.github.backrooms.level0.registry.Act2Blocks.*;
import static io.github.backrooms.level0.world.Furniture.*;

import java.util.Set;

import io.github.backrooms.level0.block.SearchableBlock;
import io.github.backrooms.level0.registry.ModBlocks;
import net.minecraft.core.Direction;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import org.jspecify.annotations.Nullable;

/**
 * Level 7, Thalassophobia: an ocean a hundred and forty blocks deep. The way on is in a cave near the top of an
 * underwater mountain. Everything else worth finding floats, or has sunk.
 */
final class Ocean extends Sea {
    static final int SURFACE = 150;
    private static final int PEAK = 112, CAVE = 97;
    /** The house: half its width, the height of its walls, half its depth, and how far it is from lying on its side, in radians. */
    private static final int WIDE = 11, HIGH = 14, DEEP = 13;
    private static final double TILT = 0.19;
    /** From the middle of the house to the water, and from there to the floor of the entrance room. */
    private static final int ALOFT = 17, ROOM = 8;
    private final int houseX, houseZ;

    Ocean(long seed, Set<Feature> features, Placement placement) {
        super(Sublevel.LEVEL_7, seed, features, placement, SURFACE);
        int[] house = placement.unique("level_7_house", new int[] {Realms.home(placement) + of(1, 1, 583) % 80 - 40, of(1, 2, 583) % 80 - 40});
        houseX = house[0];
        houseZ = house[1];
        // The only way back up there is, and all there is above the water that was ever a house.
        sites().pin(Math.floorDiv(houseX, SITE), Math.floorDiv(houseZ, SITE), Sites.Kind.RETURN, Sublevel.LEVEL_6);
        sites().onlyPins(Sites.Kind.RETURN);
    }

    @Override
    BlockState frame() {
        return state(COLD_CONCRETE);
    }

    @Override
    int reach() {
        return 40;
    }

    @Override
    int biome(int x, int y, int z) {
        return y < 78 ? 1 : 0;
    }

    @Override
    int clearance() {
        return 105;
    }

    @Override
    boolean isSite(int cx, int cz) {
        return !isNearHouse(cx * SITE + 8, cz * SITE + 8, 44);
    }

    private boolean isNearHouse(int x, int z, int reach) {
        return Math.abs(x - houseX) < reach && Math.abs(z - houseZ) < reach;
    }

    /** The shelf that Level 7.8 stands on goes on for a while under the water. */
    private int shelf(int x, int z, int y) {
        Zone zone = zoneNear(x, z, 110);
        return zone == null ? y : Math.max(y, SURFACE - 15 + (int) (zone.depth(x, z) * 1.1 + Noise.rough(this, x, z, 15, 584) * 7.0));
    }

    @Override
    void over(BlockState[] column, int x, int z, Zone zone) {
        sky(column, x, z, SURFACE + 44, 0);
    }

    private int plain(int x, int z) {
        double deep = Noise.smooth(this, x, z, 110, 570);
        // Flat in the shallows of the deep, steep where it drops into the abyss.
        return 12 + (int) Math.round(deep * deep * 56.0 + Noise.rough(this, x, z, 21, 571) * 9.0);
    }

    @Override
    int seabed(int x, int z) {
        int y = shelf(x, z, plain(x, z));
        int[] main = mainNear(Math.floorDiv(x, SITE), Math.floorDiv(z, SITE));
        if (main == null) return y;
        int mx = main[0] * SITE + SITE / 2, mz = main[1] * SITE + SITE / 2;
        double d = Math.hypot(x - mx, z - mz);
        if (d > 90.0) return y;
        double slope = PEAK - d * 1.15 + (Noise.rough(this, x, z, 13, 572) - 0.5) * Math.min(18.0, d * 0.6);
        return Math.max(y, (int) Math.round(slope));
    }

    @Override
    void paint(BlockState[] column, int x, int z) {
        column[0] = BEDROCK;
        int bed = seabed(x, z);
        boolean tar = bed < 24;
        fill(column, 1, bed + 1, state(tar ? TAR : bed > 70 ? Blocks.DEEPSLATE : Blocks.STONE));
        column[bed] = state(tar ? TAR : bed > 70 ? of(x, z, 573) % 3 == 0 ? Blocks.TUFF : Blocks.DEEPSLATE : of(x, z, 573) % 4 == 0 ? Blocks.GRAVEL : Blocks.SAND);
        fill(column, bed + 1, SURFACE + 1, WATER);
        sky(column, x, z, SURFACE + 44, 9);
        skeleton(column, x, z, 72, 574, false);
        if (!tar && bed < 80 && of(x, z, 575) % 160 == 0) fill(column, bed + 1, bed + 2, wet(Blocks.DEAD_TUBE_CORAL_FAN));
        island(column, x, z);
        for (Door door : doorsAround(Math.floorDiv(x, SITE), Math.floorDiv(z, SITE))) {
            if (door.exit() == null) continue;
            if (door.exit().kind() == Sites.Kind.MAIN) {
                cave(column, x, z, door);
            } else if (door.exit().target() == Sublevel.HADAL_ZONE) {
                bell(column, x, z, door);
            } else if (door.exit().kind() == Sites.Kind.RARE) {
                debris(column, x, z, door);
            }
        }
        if (isNearHouse(x, z, 30)) house(column, x, z);
    }

    /** A piece of something larger, with a doorway on it: of a ship, or of whatever a lighthouse stands on. */
    private void debris(BlockState[] column, int x, int z, Door door) {
        int out = out(door, x, z), across = across(door, x, z), y = door.y();
        if (out < -2 || out > 5 || Math.abs(across) > 3 || Math.abs(across) == 3 && (out == 5 || out == -2)) return;
        boolean ship = door.exit() != null && door.exit().target() == Sublevel.EVACUATION;
        column[y - 1] = state((out + across) % 3 == 0 ? Blocks.SPRUCE_PLANKS : WET_PLANKS);
        column[y - 2] = state(ship ? RUSTED_HULL : Blocks.STRIPPED_SPRUCE_LOG);
        fill(column, y, y + 4, AIR);
        if (ship && out == -2) fill(column, y - 4, y + 3 + Math.floorMod(across * 7, 5), state(RUSTED_HULL));
        else if (!ship && out == -2 && Math.abs(across) <= 2) fill(column, y - 1, y + 2 + Math.floorMod(across * 5, 3), state(Blocks.TUFF));
        else if (!ship && out == 4 && across == 2) {
            fill(column, y, y + 3, state(Blocks.DYED_TERRACOTTA.red()));
            column[y + 3] = state(Blocks.SEA_LANTERN);
        }
    }

    // ------------------------------------------------------------------ the house

    /**
     * Somebody's house, twice as large as it should be. It hangs above the water, and lies on its side: what was up is
     * now to the east. People walk on its western wall, among windows.
     */
    private void house(BlockState[] column, int x, int z) {
        double sin = Math.sin(TILT), cos = Math.cos(TILT);
        int dx = x - houseX + 12, dz = z - houseZ;
        for (int y = SURFACE + 2; y < SURFACE + ALOFT + 20 && y < column.length - 1; y++) {
            int dy = y - SURFACE - ALOFT;
            // How high up in the house this is, and how far from its middle, as its builders would have said.
            double up = dx * cos + dy * sin, side = dy * cos - dx * sin;
            BlockState block = part(side, up, dz, x, y, z);
            if (block != null) column[y] = block;
        }
        Door door = doorAt(Math.floorDiv(houseX, SITE), Math.floorDiv(houseZ, SITE));
        int out = out(door, x, z), across = across(door, x, z), y = door.y();
        if (out >= -1 && out <= 5 && Math.abs(across) <= 3) {
            // The entrance room is the only part that is the right way up. Its carpet has been under water.
            column[y - 1] = state(ModBlocks.DAMP_CARPET);
            fill(column, y, y + 4, AIR);
            furnish(column, x, z, door);
        }
        // A rope would do. Somebody has gone to more trouble than that.
        int lx = door.x() + 1, lz = door.z() + 9;
        if (z == lz && x == lx) {
            fill(column, SURFACE - 3, y, state(Blocks.STRIPPED_SPRUCE_LOG));
        } else if (z == lz && x == lx - 1) {
            for (int h = SURFACE - 2; h < y + 1; h++) column[h] = h <= SURFACE ? wet(Blocks.LADDER).setValue(BlockStateProperties.HORIZONTAL_FACING, Direction.WEST) : facing(Blocks.LADDER, Direction.WEST);
            fill(column, y + 1, y + 3, AIR);
        } else if (z == lz && x == lx - 2) {
            fill(column, SURFACE + 1, y + 3, AIR);
        }
    }

    /** One block of the house, or null for what is not a part of it. side: from its middle, up: from its floor, dz: from its middle. */
    private @Nullable BlockState part(double side, double up, int dz, int x, int y, int z) {
        double flat = Math.abs(side);
        int deep = Math.abs(dz);
        if (up < 0.0 || deep > DEEP) return null;
        if (up > HIGH) {
            double wide = WIDE + 1.5 - (up - HIGH) * 0.95;
            if (wide < 0.0 || flat > wide) return null;
            if (flat > wide - 1.5) return state(GREY_SHINGLES);
            if (deep == DEEP) return deep == DEEP && flat < 2.0 && up < HIGH + 6 && up > HIGH + 2 ? state(Blocks.GLASS) : state(WHITE_SIDING);
            if (up < HIGH + 1.3) return side < -WIDE + 6.0 && dz > 2 && dz < 7 ? AIR : state(Blocks.OAK_PLANKS);
            return AIR;
        }
        if (flat > WIDE) return null;
        boolean wall = flat > WIDE - 1.1, end = deep == DEEP;
        if (wall || end) {
            double along = wall ? dz : side;
            double storey = up % 7.0;
            boolean window = storey > 2.3 && storey < 5.4 && Math.floorMod((int) Math.round(along) + 1, 6) < 3 && !(wall && end);
            // The front door, up there in the wall.
            if (end && dz < 0 && flat < 1.8 && up > 1.2 && up < 5.0) return AIR;
            return state(window ? Blocks.GLASS : wall && end ? Blocks.STRIPPED_OAK_LOG : WHITE_SIDING);
        }
        if (up < 1.2) return state(Blocks.OAK_PLANKS);
        boolean stairs = side < -WIDE + 6.0 && dz > 2 && dz < 7;
        if (up > 7.0 && up < 8.2) return stairs ? AIR : state(Math.floorMod(dz, 6) == 0 && Math.abs(side) % 5.0 < 1.0 ? ModBlocks.FLUORESCENT_LIGHT : Blocks.OAK_PLANKS);
        double floor = up > 8.0 ? up - 7.0 : up;
        // Furniture that has stayed where it was, which is now halfway up a wall.
        if (floor < 2.2 && flat < 3.6 && deep < 5) return state(up > 8.0 ? Blocks.WOOL.cyan() : Blocks.WOOL.red());
        if (floor < 4.3 && flat < 1.3 && Math.abs(dz + 1) < 2) return state(floor > 3.3 ? Blocks.SPRUCE_PLANKS : Blocks.STRIPPED_SPRUCE_LOG);
        if (floor < 3.4 && side > 2.0 && side < 4.5 && Math.abs(dz - 8) < 3) return state(up > 8.0 ? Blocks.WOOL.white() : Blocks.WOOL.brown());
        if (side > WIDE - 2.6 && floor < 6.0 && dz < -4 && dz > -11) return state(Blocks.BOOKSHELF);
        if (flat < 0.8 && dz == 1 && floor > 5.3) return state(Blocks.GLOWSTONE);
        return AIR;
    }

    /** Somebody used to live in the entrance rooms. The carpet has been under water. */
    private void furnish(BlockState[] column, int x, int z, Door door) {
        int out = out(door, x, z), across = across(door, x, z), y = door.y();
        if (across == -3 && out >= 0 && out <= 4) column[y] = column[y + 1] = facing(DUSTY_BOOKCASE, door.side().getClockWise().getOpposite()).setValue(SearchableBlock.SEARCHED, out % 2 == 0);
        else if (across == 2 && out == 4) column[y] = state(ModBlocks.LONG_TABLE);
        else if (across == 3 && out == 4) column[y] = facing(VELVET_ARMCHAIR, door.side().getClockWise());
        else if (across == 2 && out == 1) column[y] = state(ModBlocks.PUDDLE);
    }

    /** A tunnel leads from the slope to a hole in the floor of a cave that has kept its air. */
    private void cave(BlockState[] column, int x, int z, Door door) {
        int out = out(door, x, z), across = across(door, x, z), y = door.y(), bed = seabed(x, z);
        double d = Math.hypot(out - 3, across);
        if (d < 6.0 + Noise.smooth(this, x, z, 4, 576)) {
            int high = 3 + (int) Math.round((6.5 - d) * 0.5);
            fill(column, y, y + high, AIR);
            column[y - 1] = state(Blocks.DEEPSLATE);
            if (d > 5.0 && Math.floorMod(out * 3 + across, 4) == 0) column[y] = state(Blocks.SEA_LANTERN);
            if (out == 2 && across == 4) column[y] = facing(ModBlocks.SUPPLY_CRATE, door.side()).setValue(SearchableBlock.SEARCHED, false);
        }
        if (out >= 5 && out <= 6 && Math.abs(across) <= 1) column[y - 1] = WATER;
        if (out >= 5 && out <= 60 && Math.abs(across) <= 1 && bed >= y - 5) {
            fill(column, y - 5, y - 1, WATER);
            if (bed < y - 1) return;
            if (out % 8 == 5 && across == 0) column[y - 6] = state(Blocks.SEA_LANTERN);
        }
        // Two lights at the mouth, for anyone who swims past.
        if (out > 6 && Math.abs(across) == 2 && bed >= y - 6 && seabed(x + door.side().getStepX() * 2, z + door.side().getStepZ() * 2) < y - 5) column[y - 3] = state(Blocks.SEA_LANTERN);
    }

    /** Rafts, and now and then an island of furniture that somebody has tarred together. */
    private void island(BlockState[] column, int x, int z) {
        if (isNearHouse(x, z, 32)) return;
        int cx = Math.floorDiv(x, SITE), cz = Math.floorDiv(z, SITE), dx = Math.floorMod(x, SITE) - 8, dz = Math.floorMod(z, SITE) - 8;
        if (isRaft(cx, cz) && Math.abs(dx) <= 2 && Math.abs(dz) <= 2) {
            column[SURFACE] = state((dx + dz) % 2 == 0 ? WET_PLANKS : Blocks.SPRUCE_PLANKS);
            if (dx == 2 && dz == 2) column[SURFACE + 1] = facing(ModBlocks.SUPPLY_CRATE, Direction.NORTH).setValue(SearchableBlock.SEARCHED, of(cx, cz, 578) % 3 == 0);
            if (dx == -2 && dz == -2) column[SURFACE + 1] = state(Blocks.LANTERN);
            return;
        }
        if (zoneNear(x, z, 40) != null) return;
        int tx = Math.floorDiv(x, 320), tz = Math.floorDiv(z, 320), h = of(tx, tz, 579);
        if (h % 100 > 62) return;
        int ix = tx * 320 + 160 + h / 100 % 80 - 40, iz = tz * 320 + 160 + h / 8000 % 80 - 40;
        double d = Math.hypot(x - ix, z - iz) + (Noise.rough(this, x, z, 9, 580) - 0.5) * 9.0;
        if (d > 19.0) return;
        int high = Math.max(0, (int) Math.round((17.0 - d) * 0.35));
        int roll = of(x, z, 581) % 100;
        fill(column, SURFACE - 6 + (int) (d / 4.0), SURFACE + 1, state(TAR));
        fill(column, SURFACE + 1, SURFACE + 1 + high, state(roll < 45 ? TAR : roll < 70 ? WET_PLANKS : Blocks.SPRUCE_PLANKS));
        int top = SURFACE + 1 + high;
        if (d > 14.0 && d < 16.0 && roll < 55) column[top] = facing(ModBlocks.SCRAP_BARRICADE, towards(x - ix, z - iz));
        else if (d < 13.0 && roll > 95) column[top] = facing(roll == 96 ? WARDROBE : ModBlocks.SUPPLY_CRATE, SIDES[roll % 4]).setValue(SearchableBlock.SEARCHED, roll == 99);
        else if (d < 13.0 && roll == 90) column[top] = state(ModBlocks.FIRE_BARREL);
    }

    private boolean isRaft(int cx, int cz) {
        return of(cx, cz, 577) % 100 < 9 && !isNearHouse(cx * SITE + 8, cz * SITE + 8, 44) && sites().at(cx, cz) == null;
    }

    @Override
    Door door(int cx, int cz, Sites.@Nullable Exit exit) {
        int x = cx * SITE + SITE / 2, z = cz * SITE + SITE / 2;
        Direction side = SIDES[of(cx, cz, 582) % 4];
        if (exit != null && exit.kind() == Sites.Kind.RETURN) return new Door(houseX - 5, SURFACE + ALOFT - ROOM, houseZ - 4, Direction.SOUTH, exit);
        int y = exit != null && exit.kind() == Sites.Kind.MAIN ? CAVE : exit != null && exit.target() == Sublevel.HADAL_ZONE ? seabed(x, z) + 7 : SURFACE + 1;
        return new Door(x, y, z, side, exit);
    }

    @Override
    @Nullable Spot stand(int cx, int cz) {
        return isRaft(cx, cz) ? new Spot(cx * SITE + 8, SURFACE + 1, cz * SITE + 8) : null;
    }
}
