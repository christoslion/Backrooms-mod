package io.github.backrooms.level0.world;

import java.util.List;

import io.github.backrooms.level0.block.RoadMarkingBlock;
import io.github.backrooms.level0.registry.ModBlocks;
import io.github.backrooms.level0.registry.ModSounds;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.protocol.game.ClientboundSoundPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkGenerator;
import org.jspecify.annotations.Nullable;

/** Small signs that a way to the next level is close, and the record of which rare ways have been found. */
public final class ExitClues {
    /** Worn arrows are found this far from a main exit, in blocks. A draft can be heard from a little closer. */
    private static final int ARROWS = 56, DRAFT = 48;
    /** Standing this close to a way to a sub-level counts as having found it. */
    private static final int NOTICED = 32;

    /** An arrow on the floor: an index into {@link LevelLayout#SIDES}. */
    public record Mark(int side) {}

    /** At most one per cell, next to its centre, pointing roughly the right way. */
    static @Nullable Mark mark(@Nullable Sites sites, int x, int z, int size) {
        if (sites == null || Math.floorMod(x, size) != size / 2 || Math.floorMod(z, size) != size / 2 + 1) return null;
        int cx = Math.floorDiv(x, size), cz = Math.floorDiv(z, size);
        int[] exit = sites.nearestMain(cx, cz);
        if (exit == null) return null;
        int dx = (exit[0] - cx) * size, dz = (exit[1] - cz) * size;
        if (dx == 0 && dz == 0 || Math.hypot(dx, dz) > ARROWS || (cx * 31 + cz * 17 & 3) == 0) return null;
        return new Mark(LevelLayout.side(dx, dz));
    }

    static BlockState state(Mark mark, boolean outpost) {
        return ModBlocks.ROAD_MARKING.defaultBlockState()
                .setValue(RoadMarkingBlock.KIND, outpost ? RoadMarkingBlock.Kind.BLUE_ARROW : RoadMarkingBlock.Kind.WORN_ARROW)
                .setValue(RoadMarkingBlock.FACING, LevelBuilder.SIDES[mark.side]);
    }

    public static void register() {
        ServerTickEvents.END_SERVER_TICK.register(server -> WorldRecords.of(server).update(server));
        ServerTickEvents.END_LEVEL_TICK.register(level -> {
            if (level.getGameTime() % 40 != 0 || level.players().isEmpty()) return;
            ChunkGenerator generator = level.getChunkSource().getGenerator();
            if (generator instanceof Level0ChunkGenerator lobby) look(level, lobby.layout().sites(), Level0Layout.CELL);
            else if (generator instanceof SublevelChunkGenerator sub && sub.sublevel.hasLayout()) {
                look(level, sub.layout().sites(), sub.layout().size);
            } else if (generator instanceof SublevelChunkGenerator sub && sub.sublevel.hasRealm()) {
                look(level, sub.realm().sites(), Realm.SITE);
            }
        });
    }

    private static void look(ServerLevel level, @Nullable Sites sites, int size) {
        if (sites == null) return;
        WorldRecords records = WorldRecords.of(level.getServer());
        for (ServerPlayer player : List.copyOf(level.players())) {
            int cx = Math.floorDiv(player.getBlockX(), size), cz = Math.floorDiv(player.getBlockZ(), size);
            int reach = NOTICED / size + (size > NOTICED ? 0 : 1);
            for (int dx = -reach; dx <= reach; dx++) {
                for (int dz = -reach; dz <= reach; dz++) {
                    Sites.Exit exit = sites.at(cx + dx, cz + dz);
                    if (exit != null && exit.kind() == Sites.Kind.RARE && exit.target() != null) records.find(exit.target().feature);
                }
            }
            int[] main = sites.nearestMain(cx, cz);
            if (main == null || player.getRandom().nextInt(3) != 0) continue;
            BlockPos door = level.getChunkSource().getGenerator() instanceof SublevelChunkGenerator sub && sub.sublevel.hasRealm()
                    ? Realm.at(Realm.before(sub.realm().doorAt(main[0], main[1]))) : new BlockPos(main[0] * size + size - 4, BackroomsChunkGenerator.FLOOR_Y + 2, main[1] * size + size - 4);
            double distance = Math.sqrt(door.distSqr(player.blockPosition()));
            if (distance > DRAFT) continue;
            // Loud enough to carry, and only for this player.
            player.connection.send(new ClientboundSoundPacket(BuiltInRegistries.SOUND_EVENT.wrapAsHolder(ModSounds.AMBIENT_DRAFT),
                    SoundSource.AMBIENT, door.getX(), door.getY(), door.getZ(), DRAFT / 16.0F, 1.0F, player.getRandom().nextLong()));
        }
    }

    private ExitClues() {}
}
