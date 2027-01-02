package io.github.backrooms.level0.world;

import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.backrooms.level0.BackroomsMod;
import io.github.backrooms.level0.registry.ModGameRules;
import net.minecraft.server.MinecraftServer;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;

/**
 * What the world remembers about its rare places, saved with the world and shared by all dimensions.
 * Chunks are generated on other threads, so everything in here has to be safe to use from them.
 */
public final class WorldRecords extends SavedData implements Placement {
    private static final Codec<Set<String>> NAMES = Codec.STRING.listOf().xmap(list -> {
        Set<String> set = ConcurrentHashMap.newKeySet();
        set.addAll(list);
        return set;
    }, List::copyOf);

    private static final Codec<WorldRecords> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.unboundedMap(Codec.STRING, Codec.BOOL).optionalFieldOf("spots", Map.of()).forGetter(records -> records.spots),
            NAMES.optionalFieldOf("found", Set.of()).forGetter(records -> records.found),
            Codec.unboundedMap(Codec.STRING, Codec.INT.listOf()).optionalFieldOf("outposts", Map.of()).forGetter(records -> records.outposts),
            Codec.unboundedMap(Codec.STRING, Codec.LONG).optionalFieldOf("restocked", Map.of()).forGetter(records -> records.restocked),
            Codec.unboundedMap(Codec.STRING, Codec.INT.listOf()).optionalFieldOf("unique", Map.of()).forGetter(records -> records.unique),
            Codec.BOOL.optionalFieldOf("new", false).forGetter(records -> !records.old),
            Codec.unboundedMap(Codec.STRING, Codec.INT).optionalFieldOf("tallies", Map.of()).forGetter(records -> records.tallies))
            .apply(instance, WorldRecords::new));

    private static final SavedDataType<WorldRecords> TYPE = new SavedDataType<>(BackroomsMod.id("records"),
            () -> new WorldRecords(Map.of(), Set.of(), Map.of(), Map.of(), Map.of(), true, Map.of()), CODEC, DataFixTypes.SAVED_DATA_COMMAND_STORAGE);

    /** Every answer ever given by {@link #exists}, as "(place)/(tile x)/(tile z)". */
    private final Map<String, Boolean> spots;
    /** Ids of the places that somebody has been to, or has stood near a way to. */
    private final Set<String> found;
    /** The cell of each outpost. An outpost that is in here is never placed again. */
    private final Map<String, List<Integer>> outposts;
    /** The day on which people last moved in or brought supplies. Missing if nobody lives there yet. */
    private final Map<String, Long> restocked;
    /** The middle of everything else there is only one of. */
    private final Map<String, List<Integer>> unique;
    /** From before 0.9.3. */
    private final boolean old;
    /** Anything that only has to be counted, such as what each person has spent at each outpost. */
    private final Map<String, Integer> tallies;
    private volatile int exitWindow = DEFAULT_EXIT_WINDOW;

    private WorldRecords(Map<String, Boolean> spots, Set<String> found, Map<String, List<Integer>> outposts, Map<String, Long> restocked,
            Map<String, List<Integer>> unique, boolean isNew, Map<String, Integer> tallies) {
        this.spots = new ConcurrentHashMap<>(spots);
        this.found = ConcurrentHashMap.newKeySet();
        this.found.addAll(found);
        this.outposts = new ConcurrentHashMap<>(outposts);
        this.restocked = new ConcurrentHashMap<>(restocked);
        this.unique = new ConcurrentHashMap<>(unique);
        this.old = !isNew;
        this.tallies = new ConcurrentHashMap<>(tallies);
    }

    /** Only on the server thread. */
    public static WorldRecords of(MinecraftServer server) {
        return server.getDataStorage().computeIfAbsent(TYPE);
    }

    /** Called once per tick, because game rules cannot be read from other threads. */
    void update(MinecraftServer server) {
        exitWindow = server.overworld().getGameRules().get(ModGameRules.EXIT_WINDOW);
    }

    @Override
    public boolean exists(Feature what, int tileX, int tileZ, int roll, double distance) {
        return spots.computeIfAbsent(what.id + "/" + tileX + "/" + tileZ, key -> {
            setDirty();
            return roll < Placement.chance(distance, found.contains(what.id));
        });
    }

    @Override
    public boolean wouldExist(Feature what, int tileX, int tileZ, int roll, double distance) {
        Boolean known = spots.get(what.id + "/" + tileX + "/" + tileZ);
        return known != null ? known : roll < Placement.chance(distance, found.contains(what.id));
    }

    @Override
    public int[] outpost(Outpost outpost, int[] suggested) {
        List<Integer> cell = outposts.computeIfAbsent(outpost.feature.id, key -> {
            setDirty();
            return List.of(suggested[0], suggested[1]);
        });
        return new int[] {cell.get(0), cell.get(1)};
    }

    @Override
    public int[] unique(String id, int[] suggested) {
        List<Integer> middle = unique.computeIfAbsent(id, key -> {
            setDirty();
            return List.of(suggested[0], suggested[1]);
        });
        return new int[] {middle.get(0), middle.get(1)};
    }

    @Override
    public boolean isOld() {
        return old;
    }

    public int tally(String what) {
        return tallies.getOrDefault(what, 0);
    }

    /** Returns the new total. */
    public int tally(String what, int more) {
        setDirty();
        return tallies.merge(what, more, Integer::sum);
    }

    @Override
    public int exitWindow() {
        return exitWindow;
    }

    public boolean isFound(Feature place) {
        return found.contains(place.id);
    }

    /** From now on there are hardly any new ways to this place. */
    public void find(Feature place) {
        if (found.add(place.id)) setDirty();
    }

    /** The day of the last delivery, or -1 if nobody has ever come near. */
    long lastRestock(Outpost outpost) {
        return restocked.getOrDefault(outpost.feature.id, -1L);
    }

    void restock(Outpost outpost, long day) {
        restocked.put(outpost.feature.id, day);
        setDirty();
    }
}
