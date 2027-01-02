package io.github.backrooms.level0.world;

import java.util.ArrayList;
import java.util.List;

import io.github.backrooms.level0.block.SearchableBlock;
import io.github.backrooms.level0.entity.BackroomsMonster;
import io.github.backrooms.level0.entity.Survivor;
import io.github.backrooms.level0.registry.ModEntities;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;

/** Looks after the four outposts: people move in once, supplies come once a day, and creatures are kept out. */
public final class Outposts {
    private static final int INTERVAL = 40, NEAR = 24, DAY = 24000;
    /** Containers that are filled again each day. */
    private static final int DELIVERY = 10;

    public static void register() {
        ServerTickEvents.END_LEVEL_TICK.register(level -> {
            if (level.getGameTime() % INTERVAL != 0 || level.players().isEmpty()) return;
            if (!(level.getChunkSource().getGenerator() instanceof SublevelChunkGenerator generator)) return;
            for (Outpost outpost : Outpost.values()) {
                if (outpost.level == generator.sublevel && generator.features().contains(outpost.feature)) tick(level, generator.layout(), outpost);
            }
        });
    }

    private static void tick(ServerLevel level, LevelLayout layout, Outpost outpost) {
        int[] area = layout.outpostArea(outpost);
        AABB box = new AABB(area[0], BackroomsChunkGenerator.FLOOR_Y, area[1], area[2], BackroomsChunkGenerator.FLOOR_Y + 9, area[3]);
        if (level.players().stream().noneMatch(player -> box.inflate(NEAR).contains(player.position()))) return;
        for (BackroomsMonster monster : level.getEntitiesOfClass(BackroomsMonster.class, box)) monster.discard();

        WorldRecords records = WorldRecords.of(level.getServer());
        long day = level.getGameTime() / DAY, last = records.lastRestock(outpost);
        if (last == day) return;
        for (int x = area[0]; x < area[2]; x += 16) {
            for (int z = area[1]; z < area[3]; z += 16) {
                if (!level.hasChunkAt(new BlockPos(x, 0, z))) return;
            }
        }
        if (!level.hasChunkAt(new BlockPos(area[2] - 1, 0, area[3] - 1))) return;
        if (last < 0) moveIn(level, layout, outpost, area);
        else restock(level, area, box);
        records.restock(outpost, day);
    }

    private static void moveIn(ServerLevel level, LevelLayout layout, Outpost outpost, int[] area) {
        for (int x = area[0]; x < area[2]; x++) {
            for (int z = area[1]; z < area[3]; z++) {
                int role = layout.resident(x, z);
                if (role == 0) continue;
                Survivor survivor = (role == 3 ? ModEntities.GUARD : ModEntities.SURVIVOR).create(level, EntitySpawnReason.EVENT);
                if (survivor == null) continue;
                BlockPos pos = new BlockPos(x, BackroomsChunkGenerator.FLOOR_Y + 1, z);
                survivor.snapTo(x + 0.5, pos.getY(), z + 0.5, level.getRandom().nextFloat() * 360.0F, 0.0F);
                // Something else may have been built here, if the area is older than the outposts.
                if (!level.noCollision(survivor)) continue;
                survivor.moveIn(outpost, Survivor.Role.values()[role - 1], pos);
                level.addFreshEntity(survivor);
            }
        }
    }

    private static void restock(ServerLevel level, int[] area, AABB box) {
        for (Survivor survivor : level.getEntitiesOfClass(Survivor.class, box.inflate(4.0))) survivor.restock();
        List<BlockPos> empty = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(area[0], BackroomsChunkGenerator.FLOOR_Y + 1, area[1],
                area[2] - 1, BackroomsChunkGenerator.FLOOR_Y + 1, area[3] - 1)) {
            BlockState state = level.getBlockState(pos);
            if (state.getBlock() instanceof SearchableBlock && state.getValue(SearchableBlock.SEARCHED)) empty.add(pos.immutable());
        }
        for (int i = 0; i < DELIVERY && !empty.isEmpty(); i++) {
            BlockPos pos = empty.remove(level.getRandom().nextInt(empty.size()));
            level.setBlock(pos, level.getBlockState(pos).setValue(SearchableBlock.SEARCHED, false), Block.UPDATE_ALL);
        }
    }

    private Outposts() {}
}
