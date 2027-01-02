package io.github.backrooms.level0.player;

import java.util.ArrayList;
import java.util.List;

import io.github.backrooms.level0.world.Feature;

/**
 * What there is to know about each place: where its square sits in the Field Journal, how dangerous
 * it is, and which creatures and hazards can be recorded there. No Minecraft imports. Names and
 * descriptions are in the language file, under "journal.backrooms_level0.(place)".
 */
public enum Guide {
    //                        x   y   tier               creatures                                   hazards
    LEVEL_0(Feature.LEVEL_0, 0, 0, Tier.UNSAFE, "", "pitfall"),
    MANILA_ROOM(Feature.MANILA_ROOM, 0, -2, Tier.SAFE, "", ""),
    RED_ROOMS(Feature.RED_ROOMS, -2, -2, Tier.DEADLY, "", "loop"),
    ZENITH_STATION(Feature.ZENITH_STATION, -2, 0, Tier.UNSAFE, "automaton", "heat,cold"),
    REMODELED_MESS(Feature.REMODELED_MESS, 2, -2, Tier.DEADLY, "", "collapse"),
    ICY_ROOMS(Feature.ICY_ROOMS, 4, -2, Tier.UNSAFE, "", "cold"),
    INFIRMARY(Feature.INFIRMARY, -2, 2, Tier.DANGEROUS, "the_drowned", "bad_water"),
    REMINISCENCE(Feature.REMINISCENCE, 2, 0, Tier.SAFE, "", ""),
    HUB(Feature.HUB, 0, 2, Tier.UNSAFE, "", "blackout"),
    LEVEL_1(Feature.LEVEL_1, 4, 2, Tier.UNSAFE, "smiler,hound,skin_stealer", "blackout"),
    CORRUPTED_CORRIDOR(Feature.CORRUPTED_CORRIDOR, 6, 0, Tier.DANGEROUS, "smiler,hound,skin_stealer", "blackout,pitfall"),
    CONCRETE_GARDEN(Feature.CONCRETE_GARDEN, 4, 0, Tier.UNSAFE, "", "pollen"),
    MALIGNANCE(Feature.MALIGNANCE, 8, 0, Tier.DANGEROUS, "", "decay"),
    INVERTED(Feature.INVERTED, 8, 2, Tier.DEADLY, "window", "mother"),
    LEVEL_2(Feature.LEVEL_2, 4, 4, Tier.DANGEROUS, "smiler,hound,clump,deathmoth,wretch", "steam,blackout"),
    LOCKED(Feature.LOCKED, 2, 4, Tier.DANGEROUS, "hound,smiler,deathmoth,wretch", "steam,blackout"),
    LEVEL_3(Feature.LEVEL_3, 4, 6, Tier.DEADLY, "smiler,hound,clump,deathmoth,skin_stealer,wretch", "steam,shock,sludge,blackout"),
    ELECTROPOLIS(Feature.ELECTROPOLIS, 6, 6, Tier.DEADLY, "window", "lightning"),
    LEVEL_4(Feature.LEVEL_4, 0, 6, Tier.DANGEROUS, "hound,duller,window", "blackout,fog"),
    LEVEL_5(Feature.LEVEL_5, 0, 10, Tier.DANGEROUS, "bellhop,deathmoth,hound", "steam,faces"),
    CASINO(Feature.CASINO, -2, 10, Tier.UNSAFE, "croupier", "curse"),
    SCENIC_VIEWS(Feature.SCENIC_VIEWS, -2, 12, Tier.DANGEROUS, "faceling,deathmoth", "fall"),
    LIBRARY(Feature.LIBRARY, 2, 10, Tier.DANGEROUS, "archivist", "falling_books,forgetting"),
    MONASTERIES(Feature.MONASTERIES, 2, 12, Tier.UNSAFE, "argos_sentinel", "restless_dead"),
    LEVEL_6(Feature.LEVEL_6, 0, 14, Tier.DEADLY, "mimicry", "lights_out"),
    SNACKROOMS(Feature.SNACKROOMS, 2, 14, Tier.SAFE, "faceling", ""),
    NEON_MAZE(Feature.NEON_MAZE, -2, 14, Tier.DEADLY, "neon_lady", "red_light"),
    VANTABLACK(Feature.VANTABLACK, -2, 16, Tier.DEADLY, "hollow", "voices,the_rot"),
    PIERCE_THE_VEIL(Feature.PIERCE_THE_VEIL, -4, 16, Tier.DANGEROUS, "veiled", ""),
    LEVEL_7(Feature.LEVEL_7, 0, 18, Tier.DEADLY, "tiny,the_thing", "pressure"),
    EVACUATION(Feature.EVACUATION, 2, 16, Tier.DANGEROUS, "", "avalanche,foul_bilge"),
    FORSAKEN_DEBRIS(Feature.FORSAKEN_DEBRIS, 4, 18, Tier.UNSAFE, "", "gusts"),
    IMPALED_OCEAN(Feature.IMPALED_OCEAN, 2, 18, Tier.UNSAFE, "seawalker", ""),
    HADAL_ZONE(Feature.HADAL_ZONE, -2, 18, Tier.DEADLY, "trench_stalker", "pressure,burning_lungs"),
    TARTAREAL_ZONE(Feature.TARTAREAL_ZONE, -4, 18, Tier.DEADLY, "trench_stalker,the_thing", "pressure,burning_lungs"),
    LEVEL_8(Feature.LEVEL_8, 0, 22, Tier.DEADLY, "lurker,brood,deathmoth,smiler", "egg_sacs"),
    DEAD_CAVERNS(Feature.DEAD_CAVERNS, -2, 22, Tier.DEADLY, "brood", "egg_sacs,low_frequencies"),
    SANCTUM(Feature.SANCTUM, 2, 22, Tier.DANGEROUS, "sanctum_guardian", "trespassing"),
    LEVEL_9(Feature.LEVEL_9, 0, 26, Tier.DANGEROUS, "prowler,hound,skin_stealer,deathmoth", ""),
    BLACK_MARKET(Feature.BLACK_MARKET, -2, 26, Tier.UNSAFE, "dealer,hound,skin_stealer", ""),
    LEVEL_10(Feature.LEVEL_10, 0, 30, Tier.SAFE, "", "worms"),
    HAY_BALE_HEAVEN(Feature.HAY_BALE_HEAVEN, -2, 30, Tier.UNSAFE, "hayruler,dealer", "moved_bale,flower_fumes"),
    LEVEL_11(Feature.LEVEL_11, 0, 34, Tier.UNSAFE, "commuter,faceling,lucky_crane,dealer,hound", "in_the_way"),
    REFUGE(Feature.REFUGE, 2, 34, Tier.UNSAFE, "", "bitter_cold,the_runner"),
    BASE_ALPHA(Feature.BASE_ALPHA, 8, 4, Tier.SAFE, "", ""),
    TRADERS_VAULT(Feature.TRADERS_VAULT, 6, 4, Tier.SAFE, "", ""),
    EL3A(Feature.EL3A, 8, 6, Tier.SAFE, "", ""),
    OFFICE_MARKET(Feature.OFFICE_MARKET, 0, 8, Tier.SAFE, "", "");

    /** How likely it is that somebody who stays will regret it. Colours are RGB. */
    public enum Tier {
        SAFE(0x6FA868), UNSAFE(0xC9A840), DANGEROUS(0xC8702C), DEADLY(0xB02A22);

        public final int colour;

        Tier(int colour) {
            this.colour = colour;
        }
    }

    public final Feature place;
    public final int x, y;
    public final Tier tier;
    /** Everything that can be recorded here apart from loot, as note ids. */
    public final List<String> notes;

    Guide(Feature place, int x, int y, Tier tier, String creatures, String hazards) {
        this.place = place;
        this.x = x;
        this.y = y;
        this.tier = tier;
        List<String> notes = new ArrayList<>();
        add(notes, "entity.", creatures);
        add(notes, "hazard.", hazards);
        this.notes = List.copyOf(notes);
    }

    private static void add(List<String> notes, String prefix, String ids) {
        for (String id : ids.split(",")) {
            if (!id.isEmpty()) notes.add(prefix + id);
        }
    }

    public static Guide of(Feature place) {
        for (Guide guide : values()) {
            if (guide.place == place) return guide;
        }
        throw new IllegalArgumentException("Not in the guide: " + place);
    }

    public boolean isComplete(JournalData journal) {
        return !notes.isEmpty() && journal.notesAbout(place.id).containsAll(notes);
    }
}
