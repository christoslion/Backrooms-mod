package io.github.backrooms.level0.world;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.github.backrooms.level0.block.ThresholdBlock;
import io.github.backrooms.level0.player.Journal;
import io.github.backrooms.level0.player.Places;
import io.github.backrooms.level0.registry.ModComponents;
import io.github.backrooms.level0.registry.ModEntities;
import io.github.backrooms.level0.registry.ModItems;
import io.github.backrooms.level0.registry.ModTriggers;
import net.fabricmc.fabric.api.entity.event.v1.ServerLivingEntityEvents;
import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.network.chat.MutableComponent;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.util.Prediction;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.level.block.state.BlockState;
import org.jspecify.annotations.Nullable;

/**
 * The notice boards of the outposts. Each day there are three new slips on each of them: something to bring, a doorway
 * to mark, and something to get rid of. Which ones depends on nothing but the outpost and the day, so a slip only has to say that.
 */
public final class Jobs {
    private static final int DAY = 24000, SLIPS = 3, MARK_REACH = 7;
    private static final double RUMOUR_REACH = 1600.0;

    /** A slip of paper. done: how many have been dealt with, or 1 for a doorway that has been marked. */
    public record Slip(String outpost, long day, int index, int done) {
        public static final Codec<Slip> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                Codec.STRING.fieldOf("outpost").forGetter(Slip::outpost), Codec.LONG.fieldOf("day").forGetter(Slip::day),
                Codec.INT.fieldOf("index").forGetter(Slip::index), Codec.INT.optionalFieldOf("done", 0).forGetter(Slip::done))
                .apply(instance, Slip::new));

        private String key(ServerPlayer player, String what) {
            return what + "/" + outpost + "/" + day + "/" + index + "/" + player.getUUID();
        }
    }

    private enum Kind { FETCH, MARK, CLEAR }

    /** What a slip says. Only one of item, prey and door is there. */
    private record Job(Kind kind, int count, int pay, @Nullable Item item, @Nullable EntityType<?> prey, @Nullable Sublevel door) {
        MutableComponent text() {
            return switch (kind) {
                case FETCH -> Component.translatable("job.backrooms_level0.fetch", count, new ItemStack(item).getHoverName());
                case MARK -> Component.translatable("job.backrooms_level0.mark", Component.translatable("journal.backrooms_level0." + (door == null ? "level_0" : door.id) + ".number"));
                case CLEAR -> Component.translatable("job.backrooms_level0.clear", count, prey.getDescription());
            };
        }
    }

    private static @Nullable Outpost outpost(String id) {
        for (Outpost outpost : Outpost.values()) if (outpost.feature.id.equals(id)) return outpost;
        return null;
    }

    private static @Nullable Job job(Slip slip) {
        Outpost outpost = outpost(slip.outpost);
        if (outpost == null) return null;
        Random random = new Random(slip.day * 31 + outpost.ordinal() * 7919L + slip.index * 104729L);
        random.nextInt();
        return switch (slip.index) {
            case 0 -> switch (random.nextInt(6)) {
                case 0 -> fetch(ModItems.RAW_BOTTLE_CAP, 12, 4);
                case 1 -> fetch(ModItems.SCRAP_METAL, 10, 4);
                case 2 -> fetch(ModItems.DEAD_BATTERY, 6, 5);
                case 3 -> fetch(ModItems.ALMOND_WATER, 5, 5);
                case 4 -> fetch(ModItems.CAR_PARTS, 3, 6);
                default -> fetch(ModItems.WALLPAPER_SCRAP, 16, 4);
            };
            case 1 -> new Job(Kind.MARK, 1, 5, null, null, switch (outpost.level) {
                case LEVEL_1 -> random.nextBoolean() ? Sublevel.LEVEL_2 : null;
                case LEVEL_2 -> random.nextBoolean() ? Sublevel.LEVEL_3 : Sublevel.LEVEL_1;
                default -> random.nextBoolean() ? Sublevel.LEVEL_5 : Sublevel.LEVEL_3;
            });
            default -> switch (outpost.level) {
                case LEVEL_1 -> random.nextBoolean() ? clear(ModEntities.HOUND, 2, 7) : clear(ModEntities.SMILER, 1, 7);
                case LEVEL_2 -> random.nextInt(3) == 0 ? clear(ModEntities.CLUMP, 2, 8) : random.nextBoolean() ? clear(ModEntities.DEATHMOTH, 4, 6) : clear(ModEntities.WRETCH, 2, 7);
                default -> random.nextBoolean() ? clear(ModEntities.DULLER, 2, 9) : clear(ModEntities.HOUND, 3, 9);
            };
        };
    }

    private static Job fetch(Item item, int count, int pay) {
        return new Job(Kind.FETCH, count, pay, item, null, null);
    }

    private static Job clear(EntityType<?> prey, int count, int pay) {
        return new Job(Kind.CLEAR, count, pay, null, prey, null);
    }

    public static void register() {
        ServerLivingEntityEvents.AFTER_DEATH.register((victim, source) -> {
            if (!(source.getEntity() instanceof ServerPlayer hunter)) return;
            for (int i = 0; i < hunter.getInventory().getContainerSize(); i++) {
                ItemStack stack = hunter.getInventory().getItem(i);
                Slip slip = stack.get(ModComponents.SLIP);
                Job job = slip == null ? null : job(slip);
                if (job == null || job.prey != victim.getType() || slip.done >= job.count) continue;
                write(stack, new Slip(slip.outpost, slip.day, slip.index, slip.done + 1), job);
                hunter.sendOverlayMessage(Component.translatable("job.backrooms_level0.progress", slip.done + 1, job.count));
                return;
            }
        });
    }

    private static void write(ItemStack stack, Slip slip, Job job) {
        stack.set(ModComponents.SLIP, slip);
        List<Component> lines = new ArrayList<>();
        lines.add(job.text().withStyle(style -> style.withColor(ChatFormatting.GRAY).withItalic(false)));
        lines.add(Component.translatable("job.backrooms_level0.pay", job.pay, Component.translatable("journal.backrooms_level0." + slip.outpost)).withStyle(style -> style.withColor(ChatFormatting.DARK_GREEN).withItalic(false)));
        if (job.kind == Kind.CLEAR) lines.add(Component.translatable("job.backrooms_level0.progress", slip.done, job.count).withStyle(style -> style.withColor(ChatFormatting.GRAY).withItalic(false)));
        if (job.kind != Kind.FETCH && slip.done >= job.count) lines.add(Component.translatable("job.backrooms_level0.signed").withStyle(style -> style.withColor(ChatFormatting.GOLD).withItalic(false)));
        stack.set(DataComponents.LORE, new ItemLore(lines));
    }

    // ------------------------------------------------------------------ at the board

    /** Pays for what has been done, hands out the next slip, and once there are none left it has only rumours. */
    public static void read(ServerLevel level, BlockPos pos, ServerPlayer player) {
        Feature place = Places.at(level, pos);
        if (!Places.isOutpost(place)) {
            player.sendOverlayMessage(Component.translatable("job.backrooms_level0.nobody"));
            return;
        }
        if (redeem(level, player, place)) return;
        WorldRecords records = WorldRecords.of(level.getServer());
        long day = level.getGameTime() / DAY;
        for (int index = 0; index < SLIPS; index++) {
            Slip slip = new Slip(place.id, day, index, 0);
            Job job = job(slip);
            if (job == null || records.tally(slip.key(player, "taken")) > 0) continue;
            records.tally(slip.key(player, "taken"), 1);
            ItemStack paper = new ItemStack(ModItems.JOB_SLIP);
            write(paper, slip, job);
            player.getInventory().placeItemBackInInventory(paper, Prediction.SERVER_ONLY);
            player.sendSystemMessage(Component.translatable("job.backrooms_level0.taken", index + 1, SLIPS, job.text()).withStyle(ChatFormatting.YELLOW));
            return;
        }
        if (!rumour(level, pos, player, place)) player.sendOverlayMessage(Component.translatable("job.backrooms_level0.none"));
    }

    private static boolean redeem(ServerLevel level, ServerPlayer player, Feature place) {
        for (int i = 0; i < player.getInventory().getContainerSize(); i++) {
            ItemStack stack = player.getInventory().getItem(i);
            Slip slip = stack.get(ModComponents.SLIP);
            Job job = slip == null || !slip.outpost.equals(place.id) ? null : job(slip);
            if (job == null) continue;
            boolean done = job.kind == Kind.FETCH ? player.getInventory().countItem(job.item) >= job.count : slip.done >= job.count;
            if (!done) continue;
            if (job.kind == Kind.FETCH) {
                Item wanted = job.item;
                int left = job.count;
                for (int k = 0; k < player.getInventory().getContainerSize() && left > 0; k++) {
                    ItemStack other = player.getInventory().getItem(k);
                    if (!other.is(wanted)) continue;
                    int part = Math.min(left, other.getCount());
                    other.shrink(part);
                    left -= part;
                }
            }
            stack.shrink(1);
            WorldRecords records = WorldRecords.of(level.getServer());
            // A copied slip is just paper.
            if (records.tally(slip.key(player, "paid")) > 0) return true;
            records.tally(slip.key(player, "paid"), 1);
            player.getInventory().placeItemBackInInventory(new ItemStack(ModItems.STAMPED_BOTTLE_CAP, job.pay), Prediction.SERVER_ONLY);
            Outpost outpost = outpost(slip.outpost);
            // Work is worth as much to them as money.
            if (outpost != null) Regulars.spend(level, player, outpost, job.pay);
            level.playSound(null, player.blockPosition(), SoundEvents.VILLAGER_WORK_CARTOGRAPHER, SoundSource.NEUTRAL, 0.9F, 1.0F);
            player.sendSystemMessage(Component.translatable("job.backrooms_level0.paid", job.pay).withStyle(ChatFormatting.GREEN));
            ModTriggers.fire(player, "job_done");
            return true;
        }
        return false;
    }

    // ------------------------------------------------------------------ out there

    /** Reads it again, or signs it if this is the doorway that it is about. */
    public static void use(ServerLevel level, ServerPlayer player, ItemStack stack) {
        Slip slip = stack.get(ModComponents.SLIP);
        Job job = slip == null ? null : job(slip);
        if (job == null) return;
        if (job.kind == Kind.MARK && slip.done == 0 && isAtDoor(level, player.blockPosition(), job.door)) {
            write(stack, new Slip(slip.outpost, slip.day, slip.index, 1), job);
            level.playSound(null, player.blockPosition(), SoundEvents.PAINTING_PLACE, SoundSource.PLAYERS, 1.0F, 1.3F);
            player.sendOverlayMessage(Component.translatable("job.backrooms_level0.marked"));
            return;
        }
        player.sendOverlayMessage(job.text());
    }

    private static boolean isAtDoor(ServerLevel level, BlockPos pos, @Nullable Sublevel door) {
        for (BlockPos at : BlockPos.betweenClosed(pos.offset(-MARK_REACH, -3, -MARK_REACH), pos.offset(MARK_REACH, 4, MARK_REACH))) {
            BlockState state = level.getBlockState(at);
            if (state.getBlock() instanceof ThresholdBlock && state.getValue(ThresholdBlock.TARGET) != ThresholdBlock.Target.OUTSIDE && state.getValue(ThresholdBlock.TARGET).sublevel == door) return true;
        }
        return false;
    }

    /** In pencil, at the very bottom: a hidden place that really is where it says. */
    private static boolean rumour(ServerLevel level, BlockPos pos, ServerPlayer player, Feature outpost) {
        if (!(level.getChunkSource().getGenerator() instanceof SublevelChunkGenerator generator)) return false;
        List<Landmarks.Hidden> known = Landmarks.hidden(generator, pos, RUMOUR_REACH);
        if (known.isEmpty()) return false;
        Landmarks.Hidden one = known.get(player.getRandom().nextInt(known.size()));
        double dx = one.at().getX() - pos.getX(), dz = one.at().getZ() - pos.getZ();
        int hundreds = Math.max(1, (int) Math.round(Math.hypot(dx, dz) / 100.0));
        player.sendSystemMessage(Component.translatable("job.backrooms_level0.rumour", Component.translatable("journal.backrooms_level0." + one.place().id + ".name"), hundreds * 100,
                Component.translatable("direction.backrooms_level0." + direction(dx, dz))).withStyle(ChatFormatting.GRAY, ChatFormatting.ITALIC));
        Journal.rumour(player, generator.sublevel.feature, one.place());
        return true;
    }

    /** One of eight, as "north_east". */
    static String direction(double dx, double dz) {
        String[] names = {"east", "south_east", "south", "south_west", "west", "north_west", "north", "north_east"};
        return names[Math.floorMod((int) Math.round(Math.atan2(dz, dx) / (Math.PI / 4.0)), 8)];
    }

    private Jobs() {}
}
