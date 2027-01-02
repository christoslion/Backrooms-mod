package io.github.backrooms.level0.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Set;

import io.github.backrooms.level0.BackroomsMod;
import io.github.backrooms.level0.player.Guide;
import io.github.backrooms.level0.player.Places;
import io.github.backrooms.level0.registry.Act2Blocks;
import io.github.backrooms.level0.registry.ModEntities;
import io.github.backrooms.level0.world.BackroomsChunkGenerator;
import io.github.backrooms.level0.world.Feature;
import io.github.backrooms.level0.world.GarageLayout;
import io.github.backrooms.level0.world.Sublevel;
import io.github.backrooms.level0.world.LevelHazards;
import io.github.backrooms.level0.world.SublevelChunkGenerator;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerEntityEvents;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;
import net.minecraft.core.BlockPos;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.RandomSource;
import net.minecraft.world.Difficulty;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.EntityTypes;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.LightLayer;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/**
 * The only thing that puts creatures into the Backrooms, and the guard that keeps every vanilla one
 * out. Rare where it is quiet: most of the time there is nothing behind you. In the places that the
 * Field Journal calls dangerous or deadly, something usually is. See {@link Pace}.
 */
public final class EntitySpawner {
    /**
     * How busy a place is. Every so many seconds, each player has a chance of company: the one in the
     * place's table, times a factor. No more than so many creatures are around at once.
     */
    private enum Pace {
        QUIET(15, 1, 2), DANGEROUS(10, 3, 3), DEADLY(10, 4, 4);

        final int seconds, factor, crowd;

        Pace(int seconds, int factor, int crowd) {
            this.seconds = seconds;
            this.factor = factor;
            this.crowd = crowd;
        }

        static Pace of(Feature place) {
            return switch (Guide.of(place).tier) {
                case DANGEROUS -> DANGEROUS;
                case DEADLY -> DEADLY;
                default -> QUIET;
            };
        }
    }

    private static final int MAX_CHANCE = 60;
    private static final int MIN_DISTANCE = 14, MAX_DISTANCE = 30;
    private static final int MAX_MOTHS = 5;
    private static final double NEARBY = 56.0;
    private static final int TRIES = 24;
    /** Below this, Level 7 is completely dark. */
    private static final int MIDNIGHT = 78;
    private static final int LAMP = 20;
    private static final Set<EntityType<?>> SWIMMERS = Set.of(ModEntities.TINY, ModEntities.THE_THING, ModEntities.TRENCH_STALKER, ModEntities.BILGE_CRAWLER);

    /** What can turn up somewhere. Only in block light of at most maxLight. */
    private record Entry(EntityType<? extends BackroomsMonster> type, int weight, int maxLight) {}

    /** The chance per attempt, in percent, and the candidates. */
    private record Table(int chance, List<Entry> entries) {
        boolean has(EntityType<?> type) {
            return entries.stream().anyMatch(entry -> entry.type == type);
        }
    }

    private static @Nullable Table table(Feature place) {
        Entry smiler = new Entry(ModEntities.SMILER, 30, 5), hound = new Entry(ModEntities.HOUND, 30, 11);
        Entry stealer = new Entry(ModEntities.SKIN_STEALER, 14, 15), wretch = new Entry(ModEntities.WRETCH, 22, 9);
        Entry clump = new Entry(ModEntities.CLUMP, 22, 8), moth = new Entry(ModEntities.DEATHMOTH, 26, 15);
        return switch (place) {
            case ZENITH_STATION -> new Table(14, List.of(new Entry(ModEntities.AUTOMATON, 1, 15)));
            case INFIRMARY -> new Table(16, List.of(new Entry(ModEntities.THE_DROWNED, 1, 15)));
            case LEVEL_1 -> new Table(7, List.of(smiler, hound, stealer));
            case CORRUPTED_CORRIDOR -> new Table(10, List.of(smiler, hound, stealer));
            case LEVEL_2 -> new Table(12, List.of(smiler, hound, clump, moth, wretch));
            case LOCKED -> new Table(12, List.of(hound, hound, smiler, moth, wretch));
            case LEVEL_3 -> new Table(16, List.of(smiler, hound, clump, moth, stealer, wretch));
            case LEVEL_4 -> new Table(7, List.of(hound, new Entry(ModEntities.DULLER, 40, 15)));
            case LEVEL_5 -> new Table(11, List.of(new Entry(ModEntities.BELLHOP, 40, 15), moth, hound));
            case SCENIC_VIEWS -> new Table(9, List.of(moth));
            case LEVEL_6 -> new Table(15, List.of(new Entry(ModEntities.MIMICRY, 1, 15)));
            case NEON_MAZE -> new Table(14, List.of(new Entry(ModEntities.NEON_LADY, 1, 15)));
            case VANTABLACK -> new Table(13, List.of(new Entry(ModEntities.HOLLOW, 1, 15)));
            case LEVEL_7 -> new Table(10, List.of(new Entry(ModEntities.TINY, 1, 15)));
            case HADAL_ZONE -> new Table(12, List.of(new Entry(ModEntities.TRENCH_STALKER, 1, 15)));
            case TARTAREAL_ZONE -> new Table(14, List.of(new Entry(ModEntities.TRENCH_STALKER, 3, 15), new Entry(ModEntities.THE_THING, 1, 15)));
            case LEVEL_8 -> new Table(15, List.of(new Entry(ModEntities.LURKER, 50, 12), new Entry(ModEntities.BROOD, 26, 8), new Entry(ModEntities.TAR_HAND, 22, 12), moth, smiler));
            case DEAD_CAVERNS -> new Table(12, List.of(new Entry(ModEntities.BROOD, 1, 9)));
            case LEVEL_9 -> new Table(12, List.of(new Entry(ModEntities.PROWLER, 60, 15), hound, stealer, moth));
            case BLACK_MARKET -> new Table(6, List.of(hound, stealer, new Entry(ModEntities.LAMPLIGHTER, 40, 15)));
            case REFUGE -> new Table(5, List.of(new Entry(ModEntities.LAMPLIGHTER, 1, 15)));
            case EVACUATION -> new Table(12, List.of(new Entry(ModEntities.BILGE_CRAWLER, 1, 15)));
            case LEVEL_FUN -> new Table(12, List.of(new Entry(ModEntities.PARTYGOER, 1, 15)));
            case LEVEL_11 -> new Table(22, List.of(new Entry(ModEntities.COMMUTER, 60, 15), new Entry(ModEntities.FACELING, 30, 15), new Entry(ModEntities.LUCKY_CRANE, 8, 15), new Entry(ModEntities.LAMPLIGHTER, 16, 15), new Entry(ModEntities.HOUND, 8, 11)));
            case LIBRARY -> new Table(12, List.of(new Entry(ModEntities.ARCHIVIST, 1, 15)));
            // Everywhere else is empty. That is not the same as safe.
            default -> null;
        };
    }

    public static void register() {
        ServerEntityEvents.ALLOW_LOAD.register(EntitySpawner::allow);
        ServerTickEvents.END_LEVEL_TICK.register(level -> {
            if (level.getGameTime() % 20 != 0 || level.getDifficulty() == Difficulty.PEACEFUL || !Places.isBackrooms(level)) return;
            for (ServerPlayer player : List.copyOf(level.players())) {
                // Spread out, so that a group does not get everything at once.
                if (player.isSpectator() || player.isCreative() || !player.isAlive()) continue;
                Feature place = Places.at(level, player.blockPosition());
                if (place != null && (level.getGameTime() / 20 + player.getId()) % Pace.of(place).seconds == 0) attempt(level, player, place);
            }
        });
    }

    /** No vanilla creature appears by itself in the Backrooms. Pets that are brought along, and commands, are fine. */
    private static boolean allow(Entity entity, ServerLevel level, @Nullable EntitySpawnReason reason, boolean fromDisk) {
        if (!(entity instanceof Mob) || !Places.isBackrooms(level)) return true;
        if (BuiltInRegistries.ENTITY_TYPE.getKey(entity.getType()).getNamespace().equals(BackroomsMod.MOD_ID)) return true;
        if (fromDisk) {
            // Stand-ins that older versions of the mod used in Levels 0.1 and 0.5.
            return entity.getType() != EntityTypes.COPPER_GOLEM && entity.getType() != EntityTypes.DROWNED;
        }
        if (reason == null) return true;
        return switch (reason) {
            case NATURAL, CHUNK_GENERATION, SPAWNER, STRUCTURE, JOCKEY, REINFORCEMENT, PATROL, EVENT, TRIGGERED, TRIAL_SPAWNER -> false;
            default -> true;
        };
    }

    private static void attempt(ServerLevel level, ServerPlayer player, Feature place) {
        Table table = table(place);
        Pace pace = Pace.of(place);
        RandomSource random = level.getRandom();
        if (table == null || random.nextInt(100) >= Math.min(MAX_CHANCE, table.chance * pace.factor)) return;
        Entry entry = pick(table, random);
        // Tiny stays where there is light. Further down it is not the largest thing in the water.
        if (place == Feature.LEVEL_7 && player.getY() < MIDNIGHT) entry = new Entry(ModEntities.THE_THING, 1, 15);
        List<BackroomsMonster> nearby = level.getEntitiesOfClass(BackroomsMonster.class, player.getBoundingBox().inflate(NEARBY));
        boolean moths = entry.type == ModEntities.DEATHMOTH;
        // Whoever lives here anyway does not count.
        long count = nearby.stream().filter(monster -> monster instanceof Deathmoth == moths && (place == Feature.LEVEL_7 || table.has(monster.getType()))).count();
        if (count >= (moths ? MAX_MOTHS : pace.crowd)) return;
        // One of these is enough.
        if (entry.type == ModEntities.THE_THING && nearby.stream().anyMatch(monster -> monster instanceof TheThing)) return;

        BlockPos pos = SWIMMERS.contains(entry.type) ? findWater(level, player, entry) : entry.type == ModEntities.TAR_HAND ? findTar(level, player) : findSpot(level, player, entry);
        if (pos == null) return;
        if (isClaimed(level, pos)) return;
        int group = entry.type == ModEntities.BROOD ? 3 + random.nextInt(3) : entry.type == ModEntities.COMMUTER ? 1 + random.nextInt(3) : !moths ? 1 : place == Feature.LEVEL_3 ? 2 + random.nextInt(3) : 1 + random.nextInt(2);
        for (int i = 0; i < group; i++) spawn(level, entry.type, pos);
        // Now and then the lights know first.
        if (!moths && random.nextInt(4 * pace.factor) == 0) LevelHazards.blackout(level, player.blockPosition(), 60 + random.nextInt(60));
    }

    /** A shot, or something like it. In places where creatures live, each one may bring another. */
    public static void alarm(ServerLevel level, ServerPlayer player, int times) {
        Feature place = Places.at(level, player.blockPosition());
        if (place == null || level.getDifficulty() == Difficulty.PEACEFUL) return;
        for (int i = 0; i < times; i++) {
            if (level.getRandom().nextInt(4) == 0) attempt(level, player, place);
        }
    }

    /** A hand needs something to reach out of. */
    private static @Nullable BlockPos findTar(ServerLevel level, ServerPlayer player) {
        List<BlockPos> found = new ArrayList<>();
        for (BlockPos pos : BlockPos.betweenClosed(player.blockPosition().offset(-20, -6, -20), player.blockPosition().offset(20, 6, 20))) {
            if (found.size() < 40 && pos.distSqr(player.blockPosition()) > 64.0 && level.getBlockState(pos).is(Act2Blocks.TAR) && level.getBlockState(pos.above()).isAir()
                    && level.noCollision(ModEntities.TAR_HAND.getSpawnAABB(pos.getX() + 0.5, pos.getY() + 1, pos.getZ() + 0.5))) found.add(pos.above());
        }
        return found.isEmpty() ? null : found.get(level.getRandom().nextInt(found.size()));
    }

    private static Entry pick(Table table, RandomSource random) {
        int roll = random.nextInt(table.entries.stream().mapToInt(Entry::weight).sum());
        for (Entry entry : table.entries) {
            roll -= entry.weight;
            if (roll < 0) return entry;
        }
        throw new IllegalStateException();
    }

    public static @Nullable BackroomsMonster spawn(ServerLevel level, EntityType<? extends BackroomsMonster> type, BlockPos pos) {
        BackroomsMonster monster = type.create(level, EntitySpawnReason.EVENT);
        if (monster == null) return null;
        monster.snapTo(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5, level.getRandom().nextFloat() * 360.0F, 0.0F);
        if (monster instanceof Deathmoth moth && level.getRandom().nextInt(5) == 0) moth.setFemale();
        level.addFreshEntity(monster);
        return monster;
    }

    /** Somewhere on the floor, out of sight, in the same place, and with room to stand. */
    private static @Nullable BlockPos findSpot(ServerLevel level, ServerPlayer player, Entry entry) {
        RandomSource random = level.getRandom();
        Feature place = Places.at(level, player.blockPosition());
        // Level 1 has several floors. Company comes from the one the player is on.
        int above = Math.floorDiv(player.getBlockY() - BackroomsChunkGenerator.FLOOR_Y, GarageLayout.STOREY) * GarageLayout.STOREY;
        int y = BackroomsChunkGenerator.FLOOR_Y + 1 + (level.dimension().equals(BackroomsMod.dimension(Sublevel.LEVEL_1)) ? above : 0);
        boolean uneven = level.getChunkSource().getGenerator() instanceof SublevelChunkGenerator generator && generator.sublevel.hasRealm();
        for (int i = 0; i < TRIES; i++) {
            double angle = random.nextDouble() * Math.PI * 2.0;
            double distance = MIN_DISTANCE + random.nextInt(MAX_DISTANCE - MIN_DISTANCE);
            BlockPos pos = new BlockPos(player.getBlockX() + (int) (Math.cos(angle) * distance), y,
                    player.getBlockZ() + (int) (Math.sin(angle) * distance));
            if (!level.hasChunkAt(pos)) continue;
            if (uneven) pos = floorNear(level, pos.atY(player.getBlockY()));
            if (pos == null || level.getBlockState(pos.below()).getCollisionShape(level, pos.below()).isEmpty()) continue;
            if (level.getBrightness(LightLayer.BLOCK, pos.above()) > entry.maxLight || Places.at(level, pos) != place) continue;
            if (!level.noCollision(entry.type.getSpawnAABB(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5))) continue;
            Vec3 eye = player.getEyePosition();
            HitResult clip = level.clip(new ClipContext(eye, Vec3.atCenterOf(pos).add(0.0, 1.0, 0.0),
                    ClipContext.Block.VISUAL, ClipContext.Fluid.NONE, player));
            boolean visible = clip.getType() == HitResult.Type.MISS;
            boolean inView = player.getLookAngle().dot(Vec3.atCenterOf(pos).subtract(eye).normalize()) > 0.3;
            if (visible && inView) continue;
            return pos;
        }
        return null;
    }

    /** Nothing appears close to a Calming Lamp. That is what makes a house a home. */
    private static boolean isClaimed(ServerLevel level, BlockPos pos) {
        for (BlockPos at : BlockPos.betweenClosed(pos.offset(-LAMP, -6, -LAMP), pos.offset(LAMP, 6, LAMP))) {
            if (level.hasChunkAt(at) && level.getBlockState(at).is(Act2Blocks.SANITY_LAMP)) return true;
        }
        return false;
    }

    /** Open water around somebody who is in it, and where they are not looking. */
    private static @Nullable BlockPos findWater(ServerLevel level, ServerPlayer player, Entry entry) {
        if (!player.isInWater()) return null;
        RandomSource random = level.getRandom();
        for (int i = 0; i < TRIES * 2; i++) {
            Vec3 way = new Vec3(random.nextGaussian(), random.nextGaussian() * 0.6, random.nextGaussian()).normalize();
            if (player.getLookAngle().dot(way) > 0.3) continue;
            BlockPos pos = BlockPos.containing(player.position().add(way.scale(20 + random.nextInt(16))));
            if (!level.hasChunkAt(pos) || pos.getY() < level.getMinY() + 3) continue;
            AABB room = entry.type.getSpawnAABB(pos.getX() + 0.5, pos.getY(), pos.getZ() + 0.5).inflate(2.5);
            if (BlockPos.betweenClosedStream(room).allMatch(at -> level.getBlockState(at).is(Blocks.WATER))) return pos;
        }
        return null;
    }

    /** The closest floor above or below, because Act 2 is anything but flat. */
    private static @Nullable BlockPos floorNear(ServerLevel level, BlockPos pos) {
        for (int i = 0; i < 12; i++) {
            BlockPos at = pos.above(i % 2 == 0 ? i / 2 : -i / 2 - 1);
            boolean solid = !level.getBlockState(at.below()).getCollisionShape(level, at.below()).isEmpty();
            if (solid && level.getBlockState(at).getCollisionShape(level, at).isEmpty()) return at;
        }
        return null;
    }

    private EntitySpawner() {}
}
