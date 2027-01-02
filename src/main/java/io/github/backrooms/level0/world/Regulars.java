package io.github.backrooms.level0.world;

import io.github.backrooms.level0.BackroomsMod;
import io.github.backrooms.level0.registry.ModTriggers;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.RandomizableContainer;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import org.jspecify.annotations.Nullable;

/**
 * People remember who brings them money. After enough of it they show what is under the counter, and after more they
 * lower their prices, and say where somebody has hidden something.
 */
public final class Regulars {
    /** In stamped caps, at one outpost. */
    public static final int REGULAR = 40, FRIEND = 120;
    private static final int DAY = 24000, NEAR = 45, FAR = 110;

    private static String key(Outpost outpost, ServerPlayer player) {
        return "spent/" + outpost.feature.id + "/" + player.getUUID();
    }

    public static int spent(ServerLevel level, ServerPlayer player, Outpost outpost) {
        return WorldRecords.of(level.getServer()).tally(key(outpost, player));
    }

    public static void spend(ServerLevel level, ServerPlayer player, Outpost outpost, int caps) {
        if (caps <= 0) return;
        int now = WorldRecords.of(level.getServer()).tally(key(outpost, player), caps), before = now - caps;
        Component name = Component.translatable("journal.backrooms_level0." + outpost.feature.id);
        if (before < REGULAR && now >= REGULAR) {
            player.sendSystemMessage(Component.translatable("message.backrooms_level0.regular", name).withStyle(ChatFormatting.GOLD));
            ModTriggers.fire(player, "regular");
        }
        if (before < FRIEND && now >= FRIEND) {
            player.sendSystemMessage(Component.translatable("message.backrooms_level0.friend", name).withStyle(ChatFormatting.GOLD));
            ModTriggers.fire(player, "friend");
        }
    }

    /** Once a day, for friends. Whoever says it has hidden it themselves, from the looks of it. */
    public static void tip(ServerLevel level, ServerPlayer player, Outpost outpost) {
        WorldRecords records = WorldRecords.of(level.getServer());
        String key = "tip/" + outpost.feature.id + "/" + level.getGameTime() / DAY + "/" + player.getUUID();
        if (spent(level, player, outpost) < FRIEND || records.tally(key) > 0) return;
        BlockPos stash = hide(level, player.blockPosition(), player.getRandom());
        if (stash == null) return;
        records.tally(key, 1);
        double dx = stash.getX() - player.getX(), dz = stash.getZ() - player.getZ();
        player.sendSystemMessage(Component.translatable("message.backrooms_level0.stash", (int) (Math.round(Math.hypot(dx, dz) / 10.0) * 10),
                Component.translatable("direction.backrooms_level0." + Jobs.direction(dx, dz))).withStyle(ChatFormatting.YELLOW));
    }

    private static @Nullable BlockPos hide(ServerLevel level, BlockPos around, RandomSource random) {
        for (int i = 0; i < 80; i++) {
            double angle = random.nextDouble() * Math.PI * 2.0, distance = NEAR + random.nextInt(FAR - NEAR);
            BlockPos pos = new BlockPos(around.getX() + (int) (Math.cos(angle) * distance), BackroomsChunkGenerator.FLOOR_Y + 1, around.getZ() + (int) (Math.sin(angle) * distance));
            level.getChunk(pos);
            if (io.github.backrooms.level0.player.Places.isOutpost(io.github.backrooms.level0.player.Places.at(level, pos)) || !Landings.isSafe(level, pos)) continue;
            // With its back to a wall.
            boolean wall = false;
            for (var side : net.minecraft.core.Direction.Plane.HORIZONTAL) wall |= level.getBlockState(pos.relative(side)).canOcclude();
            if (!wall && i < 60) continue;
            level.setBlock(pos, Blocks.BARREL.defaultBlockState(), Block.UPDATE_ALL);
            RandomizableContainer.setBlockEntityLootTable(level, random, pos, ResourceKey.create(Registries.LOOT_TABLE, BackroomsMod.id("chests/stash")));
            return pos;
        }
        return null;
    }

    private Regulars() {}
}
