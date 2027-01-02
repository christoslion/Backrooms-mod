package io.github.backrooms.level0.entity;

import io.github.backrooms.level0.player.Journal;
import io.github.backrooms.level0.player.Sanity;
import io.github.backrooms.level0.registry.ModSounds;
import io.github.backrooms.level0.world.Detour;
import net.minecraft.core.BlockPos;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/**
 * Kitty, of Level 974. Three metres tall, black, and without a face, and it has never hurt anybody. It follows its guests around
 * the house, and is always somewhere else when they look back. It collects things that are cute.
 */
public class Kitty extends BackroomsMonster {
    private static final int SHY = 50;
    private int unseen;

    public Kitty(EntityType<? extends Kitty> type, Level level) {
        super(type, level);
        xpReward = 0;
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 200.0).add(Attributes.MOVEMENT_SPEED, 0.2)
                .add(Attributes.ATTACK_DAMAGE, 0.0).add(Attributes.FOLLOW_RANGE, 40.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0);
    }

    /** It only ever stands and stares. Getting from one place to another is its secret. */
    @Override
    protected void registerGoals() {}

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        Player guest = level.getNearestPlayer(this, 48.0);
        if (guest == null) return;
        getLookControl().setLookAt(guest, 30.0F, 40.0F);
        boolean seen = false;
        for (Player other : level.players()) seen |= distanceToSqr(other) < 48.0 * 48.0 && isWatchedBy(other);
        unseen = seen ? 0 : unseen + 1;
        if (unseen > SHY && random.nextInt(50) == 0 && (distanceTo(guest) > 7.0F || random.nextInt(4) == 0)) follow(level, guest);
    }

    /** To a place close to a guest from which it can see them, and where they are not looking. */
    private void follow(ServerLevel level, Player guest) {
        for (int i = 0; i < 40; i++) {
            BlockPos pos = guest.blockPosition().offset(random.nextInt(17) - 8, random.nextInt(3) - 1, random.nextInt(17) - 8);
            double x = pos.getX() + 0.5, z = pos.getZ() + 0.5;
            if (guest.distanceToSqr(x, pos.getY(), z) < 9.0 || level.getBlockState(pos.below()).getCollisionShape(level, pos.below()).isEmpty()) continue;
            if (!level.noCollision(this, getDimensions(getPose()).makeBoundingBox(x, pos.getY(), z))) continue;
            if (guest.getLookAngle().dot(new net.minecraft.world.phys.Vec3(x - guest.getX(), 0.0, z - guest.getZ()).normalize()) > 0.35) continue;
            teleportTo(x, pos.getY(), z);
            unseen = 0;
            if (random.nextInt(3) == 0) playSound(ModSounds.ENTITY_KITTY_PURR, 0.5F, 0.8F);
            return;
        }
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        ItemStack gift = player.getItemInHand(hand);
        if (!(player instanceof ServerPlayer guest)) return InteractionResult.SUCCESS;
        if (!gift.is(Detour.CUTE)) {
            guest.sendOverlayMessage(Component.translatable("message.backrooms_level0.kitty.wants"));
            return InteractionResult.SUCCESS_SERVER;
        }
        if (!guest.hasInfiniteMaterials()) gift.shrink(1);
        ((ServerLevel) level()).sendParticles(ParticleTypes.HEART, getX(), getY(1.0), getZ(), 8, 0.4, 0.3, 0.4, 0.0);
        playSound(ModSounds.ENTITY_KITTY_PURR, 1.0F, 1.0F);
        Journal.observe(guest, "entity.kitty");
        Sanity.change(guest, 40.0F);
        Detour.release(guest);
        return InteractionResult.SUCCESS_SERVER;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || source.isCreativePlayer()) return super.hurtServer(level, source, amount);
        if (source.getEntity() instanceof ServerPlayer guest) guest.sendOverlayMessage(Component.translatable("message.backrooms_level0.kitty.tilts"));
        return false;
    }

    @Override
    public boolean isUnsettling() {
        return false;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return null;
    }
}
