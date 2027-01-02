package io.github.backrooms.level0.item;

import java.util.HashMap;
import java.util.Map;
import java.util.function.Supplier;

import io.github.backrooms.level0.BackroomsMod;
import io.github.backrooms.level0.entity.BackroomsMonster;
import io.github.backrooms.level0.entity.EntitySpawner;
import io.github.backrooms.level0.registry.ModComponents;
import io.github.backrooms.level0.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.BlockParticleOption;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.network.protocol.game.ClientboundHurtAnimationPacket;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.RandomSource;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.damagesource.DamageType;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.projectile.ProjectileUtil;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.Vec3;

/**
 * A firearm. Right-click fires, crouching and right-click reloads, and so does pulling the trigger on
 * an empty one. Bullets hit at once, so there is no projectile. They are loud: see {@link #alert}.
 */
public class GunItem extends Item {
    /** Everything that tells one gun from another. Spread is in degrees, times are in ticks. */
    public record Stats(Supplier<Item> ammo, int capacity, int pellets, float damage, double spread, double range, double knockback,
            int pause, int reloadTime, boolean oneByOne) {}

    /** Ignores the moment of invulnerability after being hit, or a fast trigger would be useless. */
    private static final ResourceKey<DamageType> GUNSHOT = ResourceKey.create(Registries.DAMAGE_TYPE, BackroomsMod.id("gunshot"));
    /** How far away a pistol can be heard. Further along a corridor than through walls, see {@link #alert}. */
    private static final double EARSHOT = 72.0, MUFFLED = 40.0;

    private final Stats stats;
    private final Supplier<SoundEvent> shot;

    public GunItem(Properties properties, Stats stats, Supplier<SoundEvent> shot) {
        super(properties);
        this.stats = stats;
        this.shot = shot;
    }

    public static int loaded(ItemStack stack) {
        return stack.getOrDefault(ModComponents.LOADED, 0);
    }

    public int capacity() {
        return stats.capacity;
    }

    @Override
    public InteractionResult use(Level level, Player player, InteractionHand hand) {
        ItemStack stack = player.getItemInHand(hand);
        if (!(level instanceof ServerLevel server)) return InteractionResult.CONSUME;
        // Shooting interrupts a reload, which matters for the shotgun.
        boolean reloading = stack.has(ModComponents.RELOADING);
        if (player.isShiftKeyDown() && loaded(stack) < stats.capacity || loaded(stack) == 0) return reloading ? InteractionResult.CONSUME : startReload(server, player, stack);
        if (reloading && !stats.oneByOne) return InteractionResult.CONSUME;
        stack.remove(ModComponents.RELOADING);
        fire(server, player, stack);
        return InteractionResult.CONSUME;
    }

    private InteractionResult startReload(ServerLevel level, Player player, ItemStack stack) {
        if (findAmmo(player).isEmpty() && !player.hasInfiniteMaterials()) {
            level.playSound(null, player.blockPosition(), ModSounds.ITEM_GUN_EMPTY, SoundSource.PLAYERS, 0.7F, 1.0F);
            player.sendOverlayMessage(Component.translatable("message.backrooms_level0.gun.empty"));
            return InteractionResult.CONSUME;
        }
        stack.set(ModComponents.RELOADING, stats.reloadTime);
        level.playSound(null, player.blockPosition(), ModSounds.ITEM_GUN_RELOAD, SoundSource.PLAYERS, 0.8F, 1.0F);
        player.sendOverlayMessage(Component.translatable("message.backrooms_level0.gun.reloading"));
        return InteractionResult.CONSUME;
    }

    private ItemStack findAmmo(Player player) {
        int slot = player.getInventory().findSlotMatchingItem(new ItemStack(stats.ammo.get()));
        return slot < 0 ? ItemStack.EMPTY : player.getInventory().getItem(slot);
    }

    /** Counts down the reload. Putting the gun away starts it over. */
    @Override
    public void inventoryTick(ItemStack stack, ServerLevel level, Entity holder, EquipmentSlot slot) {
        Integer left = stack.get(ModComponents.RELOADING);
        if (left == null || !(holder instanceof Player player)) return;
        if (slot != EquipmentSlot.MAINHAND && slot != EquipmentSlot.OFFHAND) {
            stack.remove(ModComponents.RELOADING);
            return;
        }
        if (left > 1) {
            stack.set(ModComponents.RELOADING, left - 1);
            return;
        }
        int wanted = stats.oneByOne ? 1 : stats.capacity - loaded(stack), got = 0;
        if (player.hasInfiniteMaterials()) got = wanted;
        for (ItemStack ammo = findAmmo(player); got < wanted && !ammo.isEmpty(); ammo = findAmmo(player)) {
            int take = Math.min(wanted - got, ammo.getCount());
            ammo.shrink(take);
            got += take;
        }
        stack.set(ModComponents.LOADED, loaded(stack) + got);
        level.playSound(null, player.blockPosition(), ModSounds.ITEM_GUN_LOADED, SoundSource.PLAYERS, 0.8F, 1.0F);
        boolean more = stats.oneByOne && loaded(stack) < stats.capacity && (player.hasInfiniteMaterials() || !findAmmo(player).isEmpty());
        if (more) stack.set(ModComponents.RELOADING, stats.reloadTime);
        else stack.remove(ModComponents.RELOADING);
        showAmmo(player, stack);
    }

    private void showAmmo(Player player, ItemStack stack) {
        player.sendOverlayMessage(Component.translatable("message.backrooms_level0.gun.ammo", loaded(stack), stats.capacity));
    }

    private void fire(ServerLevel level, Player player, ItemStack stack) {
        stack.set(ModComponents.LOADED, loaded(stack) - 1);
        player.getCooldowns().addCooldown(stack, stats.pause);
        level.playSound(null, player.getX(), player.getEyeY(), player.getZ(), shot.get(), SoundSource.PLAYERS, 1.6F, 0.95F + level.getRandom().nextFloat() * 0.1F);
        shoot(level, player, player.getLookAngle(), stats);
        // The view kicks, like when being hit, only without the pain.
        if (player instanceof ServerPlayer shooter) shooter.connection.send(new ClientboundHurtAnimationPacket(shooter.getId(), 0.0F));
        stack.hurtAndBreak(1, player, InteractionHand.MAIN_HAND);
        showAmmo(player, stack);
        alert(level, player);
    }

    /** Also used by the guards of outposts. */
    public static void shoot(ServerLevel level, LivingEntity shooter, Vec3 direction, Stats stats) {
        Vec3 eye = shooter.getEyePosition();
        RandomSource random = level.getRandom();
        Vec3 muzzle = eye.add(direction.scale(0.9)).add(0.0, -0.15, 0.0);
        level.sendParticles(ParticleTypes.SMOKE, muzzle.x, muzzle.y, muzzle.z, 4, 0.03, 0.03, 0.03, 0.02);
        level.sendParticles(ParticleTypes.FLAME, muzzle.x, muzzle.y, muzzle.z, 2, 0.02, 0.02, 0.02, 0.01);
        Map<LivingEntity, Float> hits = new HashMap<>();
        for (int i = 0; i < stats.pellets; i++) {
            double spread = Math.toRadians(stats.spread);
            Vec3 path = direction.add(random.nextGaussian() * spread, random.nextGaussian() * spread, random.nextGaussian() * spread).normalize();
            Vec3 end = eye.add(path.scale(stats.range));
            BlockHitResult wall = level.clip(new ClipContext(eye, end, ClipContext.Block.COLLIDER, ClipContext.Fluid.NONE, shooter));
            if (wall.getType() != HitResult.Type.MISS) end = wall.getLocation();
            EntityHitResult target = ProjectileUtil.getEntityHitResult(shooter, eye, end, shooter.getBoundingBox().expandTowards(path.scale(stats.range)).inflate(1.0),
                    entity -> entity instanceof LivingEntity && entity.isAlive() && entity != shooter && !entity.isSpectator(), eye.distanceToSqr(end));
            if (target == null) {
                if (wall.getType() == HitResult.Type.MISS) continue;
                level.sendParticles(new BlockParticleOption(ParticleTypes.BLOCK, level.getBlockState(wall.getBlockPos())), end.x, end.y, end.z, 5, 0.05, 0.05, 0.05, 0.05);
                continue;
            }
            double distance = target.getLocation().distanceTo(eye);
            hits.merge((LivingEntity) target.getEntity(), (float) (stats.damage * Math.clamp(1.25 - distance / stats.range, 0.35, 1.0)), Float::sum);
        }
        // All pellets that hit somebody count as one wound, or only the first would do anything.
        DamageSource source = new DamageSource(level.registryAccess().lookupOrThrow(Registries.DAMAGE_TYPE).getOrThrow(GUNSHOT), shooter);
        hits.forEach((victim, damage) -> {
            victim.hurtServer(level, source, damage);
            if (stats.knockback > 0.0) victim.knockback(stats.knockback, -direction.x, -direction.z, source, damage);
        });
    }

    /**
     * Everything within earshot now knows where the shooter is, and walls only help so much. And there is always
     * something a little further away that had not been interested so far.
     */
    private void alert(ServerLevel level, Player player) {
        if (player.isCreative()) return;
        boolean shotgun = stats.oneByOne();
        double far = shotgun ? EARSHOT * 1.4 : EARSHOT, near = shotgun ? MUFFLED * 1.4 : MUFFLED;
        for (var monster : level.getEntitiesOfClass(BackroomsMonster.class, player.getBoundingBox().inflate(far, 12.0, far))) {
            if (monster.getTarget() != null || !monster.canAttack(player)) continue;
            if (monster.distanceTo(player) > near && !carries(level, player, monster)) continue;
            monster.hear(player.position());
        }
        if (player instanceof ServerPlayer shooter) EntitySpawner.alarm(level, shooter, shotgun ? 2 : 1);
    }

    /** Whether there is a straight way for the sound at any height a corridor could have. */
    private static boolean carries(ServerLevel level, Player player, BackroomsMonster monster) {
        Vec3 from = player.getEyePosition(), to = monster.getEyePosition();
        int walls = 0;
        for (double t = 0.05; t < 1.0; t += 1.5 / from.distanceTo(to)) {
            if (level.getBlockState(BlockPos.containing(from.lerp(to, t))).canOcclude()) walls++;
        }
        return walls < 3;
    }

    @Override
    public boolean isBarVisible(ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(ItemStack stack) {
        return Math.round(13.0F * loaded(stack) / stats.capacity);
    }

    @Override
    public int getBarColor(ItemStack stack) {
        return loaded(stack) == 0 ? 0xA02020 : 0xD8B040;
    }
}
