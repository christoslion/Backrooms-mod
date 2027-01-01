package io.github.backrooms.level0.world;

/** The only places where people still live. Exactly one of each in a world, see {@link Placement}. */
public enum Outpost {
    BASE_ALPHA(Sublevel.LEVEL_1, Feature.BASE_ALPHA, 1),
    TRADERS_VAULT(Sublevel.LEVEL_1, Feature.TRADERS_VAULT, 1),
    EL3A(Sublevel.LEVEL_2, Feature.EL3A, 4),
    OFFICE_MARKET(Sublevel.LEVEL_4, Feature.OFFICE_MARKET, 4);

    public final Sublevel level;
    public final Feature feature;
    /** Width and depth, in cells of its level. */
    public final int cells;

    Outpost(Sublevel level, Feature feature, int cells) {
        this.level = level;
        this.feature = feature;
        this.cells = cells;
    }
}
