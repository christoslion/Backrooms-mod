package io.github.backrooms.level0.world;

/** What stands in one column of a level, between the floor and the ceiling. */
public enum Tile {
    FLOOR, WALL, WINDOW, BROKEN_WALL, FRAME, THRESHOLD, STAIRS_DOWN,
    DOOR_NORTH_SOUTH, DOOR_EAST_WEST, PLATE,
    BARREL, BED_FOOT_WEST, BED_HEAD_WEST, BED_FOOT_EAST, BED_HEAD_EAST,
    COUNTER, STOVE, SINK, TOILET, BARS, HAY, CROP, WATER, RUBBLE, COBWEB, LUMBER,
    LADDER, LADDER_POST, ICE, SNOW, MUSHROOM;

    /** Whether a player can walk through the column. */
    public boolean walkable() {
        return switch (this) {
            case FLOOR, DOOR_NORTH_SOUTH, DOOR_EAST_WEST, PLATE, SNOW, MUSHROOM -> true;
            default -> false;
        };
    }
}
