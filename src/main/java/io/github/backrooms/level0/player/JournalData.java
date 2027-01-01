package io.github.backrooms.level0.player;

import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.backrooms.level0.world.Feature;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

/**
 * Everything one player has found out. Immutable: every change makes a new one, which is what tells
 * the attachment API to save and send it. Places are {@link Feature} ids and edges are "from>to".
 *
 * @param nodes    places the player has been to
 * @param edges    ways they have taken, each in one direction
 * @param rumours  ways they have only read about, drawn faintly
 * @param notes    observations per place, such as "entity.hound", "hazard.steam" or "loot.(item id)"
 * @param received whether they have been given their journal
 */
public record JournalData(Set<String> nodes, Set<String> edges, Set<String> rumours, Map<String, Set<String>> notes, boolean received) {
    public static final JournalData EMPTY =
            new JournalData(Set.of(Feature.LEVEL_0.id), Set.of(), Set.of(), Map.of(), false);

    private static final Codec<Set<String>> STRINGS = Codec.STRING.listOf().xmap(LinkedHashSet::new, List::copyOf);

    public static final Codec<JournalData> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            STRINGS.optionalFieldOf("nodes", EMPTY.nodes).forGetter(JournalData::nodes),
            STRINGS.optionalFieldOf("edges", Set.of()).forGetter(JournalData::edges),
            STRINGS.optionalFieldOf("rumours", Set.of()).forGetter(JournalData::rumours),
            Codec.unboundedMap(Codec.STRING, STRINGS).optionalFieldOf("notes", Map.of()).forGetter(JournalData::notes),
            Codec.BOOL.optionalFieldOf("received", false).forGetter(JournalData::received))
            .apply(instance, JournalData::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, JournalData> STREAM_CODEC =
            ByteBufCodecs.fromCodecWithRegistries(CODEC);

    public static String edge(String from, String to) {
        return from + ">" + to;
    }

    /** Has the player gone from one place to the other, in that direction? */
    public boolean knows(String from, String to) {
        return edges.contains(edge(from, to));
    }

    public Set<String> notesAbout(String place) {
        return notes.getOrDefault(place, Set.of());
    }

    public JournalData withNode(String node) {
        return nodes.contains(node) ? this : new JournalData(plus(nodes, node), edges, rumours, notes, received);
    }

    public JournalData withEdge(String from, String to) {
        String edge = edge(from, to);
        if (edges.contains(edge)) return this;
        // A rumour that turns out to be true stops being one.
        Set<String> doubtful = new LinkedHashSet<>(rumours);
        doubtful.remove(edge);
        return new JournalData(nodes, plus(edges, edge), doubtful, notes, received);
    }

    public JournalData withRumour(String from, String to) {
        String edge = edge(from, to);
        return edges.contains(edge) || rumours.contains(edge) ? this : new JournalData(nodes, edges, plus(rumours, edge), notes, received);
    }

    public JournalData withNote(String place, String note) {
        if (notesAbout(place).contains(note)) return this;
        Map<String, Set<String>> changed = new LinkedHashMap<>(notes);
        changed.put(place, plus(notesAbout(place), note));
        return new JournalData(nodes, edges, rumours, changed, received);
    }

    public JournalData asReceived() {
        return new JournalData(nodes, edges, rumours, notes, true);
    }

    /** How many connections are known in both directions. */
    public int twoWayEdges() {
        int count = 0;
        for (String edge : edges) {
            String[] ends = edge.split(">");
            if (ends.length == 2 && ends[0].compareTo(ends[1]) < 0 && knows(ends[1], ends[0])) count++;
        }
        return count;
    }

    public int noteCount() {
        return notes.values().stream().mapToInt(Collection::size).sum();
    }

    private static Set<String> plus(Set<String> set, String value) {
        Set<String> changed = new LinkedHashSet<>(set);
        changed.add(value);
        return changed;
    }
}
