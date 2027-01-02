package io.github.backrooms.level0.entity;

import io.github.backrooms.level0.player.Injuries;
import io.github.backrooms.level0.player.Journal;
import io.github.backrooms.level0.registry.ModItems;
import io.github.backrooms.level0.registry.ModSounds;
import io.github.backrooms.level0.registry.ModTriggers;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Keeps the Sanctum. Gives visitors a few seconds to show a Sigil of Argos, or to turn around. */
public class SanctumGuardian extends BackroomsMonster implements Injuries.Cuts {
    private static final int RESTING = 0, WARNING = 1;
    private static final int PATIENCE = 20 * 5;
    private int doubt;

    public SanctumGuardian(EntityType<? extends SanctumGuardian> type, Level level) {
        super(type, level);
        xpReward = 15;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 60.0).add(Attributes.MOVEMENT_SPEED, 0.28)
                .add(Attributes.ATTACK_DAMAGE, 10.0).add(Attributes.FOLLOW_RANGE, 32.0).add(Attributes.ARMOR, 12.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.8);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.1, true));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 16.0F));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
    }

    private static boolean isWelcome(Player player) {
        return player.getOffhandItem().is(ModItems.SIGIL_OF_ARGOS) || player.getMainHandItem().is(ModItems.SIGIL_OF_ARGOS);
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (getTarget() instanceof Player player) {
            if (distanceTo(player) > 28.0F || isWelcome(player) && getLastHurtByMob() != player) setTarget(null);
            return;
        }
        if (tickCount % 10 != 0) return;
        Player near = level.getNearestPlayer(getX(), getY(), getZ(), 11.0, entity -> entity instanceof Player player && !player.isSpectator() && !player.isCreative() && hasLineOfSight(player));
        if (near instanceof ServerPlayer guest && isWelcome(near)) ModTriggers.fire(guest, "shown_the_sigil");
        if (near == null || isWelcome(near)) {
            doubt = Math.max(0, doubt - 10);
            setVariant(RESTING);
            return;
        }
        if (doubt == 0) {
            playSound(ModSounds.ENTITY_SENTINEL_WAKE, 1.0F, 1.3F);
            near.sendOverlayMessage(Component.translatable("message.backrooms_level0.sanctum.warning"));
        }
        setVariant(WARNING);
        doubt += 10;
        if (doubt < PATIENCE) return;
        doubt = 0;
        Journal.hazard(near, "trespassing");
        setTarget(near);
    }

    @Override
    public boolean isUnsettling() {
        return getTarget() != null;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.ENTITY_SENTINEL_BREATH;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 300;
    }
}
