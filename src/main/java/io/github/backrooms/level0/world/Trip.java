package io.github.backrooms.level0.world;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

/**
 * Where somebody was, and where they were going, when something came in between. Saved with the world.
 *
 * @param target  the id of a place, or empty
 * @param revival whether they have died there, as far as anybody could tell
 */
public record Trip(String dimension, int x, int y, int z, String target, boolean revival) {
    static final Codec<Trip> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.STRING.fieldOf("dimension").forGetter(Trip::dimension), Codec.INT.fieldOf("x").forGetter(Trip::x), Codec.INT.fieldOf("y").forGetter(Trip::y),
            Codec.INT.fieldOf("z").forGetter(Trip::z), Codec.STRING.optionalFieldOf("target", "").forGetter(Trip::target),
            Codec.BOOL.optionalFieldOf("revival", false).forGetter(Trip::revival)).apply(instance, Trip::new));
}
