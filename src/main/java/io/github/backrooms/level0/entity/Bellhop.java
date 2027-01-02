package io.github.backrooms.level0.entity;

import io.github.backrooms.level0.player.Injuries;
import io.github.backrooms.level0.registry.ModSounds;
import io.github.backrooms.level0.registry.ModTriggers;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/**
 * The staff of Level 5. Stands still and smiles for as long as somebody is looking, and comes closer whenever
 * nobody is. The bell rings when it is right behind you. Those who keep looking are left alone in the end.
 */
public class Bellhop extends BackroomsMonster implements Injuries.Cuts {
    private static final int PATIENCE = 20 * 7;
    private int watched;

    public Bellhop(EntityType<? extends Bellhop> type, Level level) {
        super(type, level);
        xpReward = 10;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 40.0).add(Attributes.MOVEMENT_SPEED, 0.36)
                .add(Attributes.ATTACK_DAMAGE, 7.0).add(Attributes.FOLLOW_RANGE, 32.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.0, true) {
            @Override
            public boolean canUse() {
                return !isSeen() && super.canUse();
            }

            @Override
            public boolean canContinueToUse() {
                return !isSeen() && super.canContinueToUse();
            }
        });
        goalSelector.addGoal(6, new RandomStrollGoal(this, 0.5, 200) {
            @Override
            public boolean canUse() {
                return !isSeen() && super.canUse();
            }
        });
        goalSelector.addGoal(7, new LookAtPlayerGoal(this, Player.class, 24.0F));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, hunt((target, level) -> true));
    }

    private boolean isSeen() {
        return watched > 0;
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        Player watcher = null;
        for (Player player : level.players()) {
            if (!player.isSpectator() && distanceTo(player) < 40.0F && isWatchedBy(player)) watcher = player;
        }
        if (watcher == null) {
            watched = 0;
            if (getTarget() != null && tickCount % 24 == 0) {
                double distance = distanceTo(getTarget());
                if (distance < 7.0) playSound(ModSounds.ENTITY_BELLHOP_BELL, 1.0F, distance < 3.5 ? 1.2F : 1.0F);
            }
            return;
        }
        getNavigation().stop();
        setDeltaMovement(0.0, getDeltaMovement().y, 0.0);
        getLookControl().setLookAt(watcher, 60.0F, 60.0F);
        if (++watched < PATIENCE) return;
        // A bow, and then there is only the corridor.
        level.sendParticles(ParticleTypes.SMOKE, getX(), getY(1.0), getZ(), 30, 0.3, 0.8, 0.3, 0.01);
        playSound(ModSounds.ENTITY_BELLHOP_BELL, 1.0F, 0.6F);
        if (watcher instanceof ServerPlayer guest) ModTriggers.fire(guest, "no_service");
        discard();
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.ENTITY_BELLHOP_HUM;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 260;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.ENTITY_WRETCH_HURT;
    }
}
