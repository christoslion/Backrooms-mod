package io.github.backrooms.level0.entity;

import io.github.backrooms.level0.player.Journal;
import io.github.backrooms.level0.player.Sanity;
import io.github.backrooms.level0.registry.ModSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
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
import net.minecraft.world.phys.Vec3;

/**
 * Entity 67, a host of Level Fun. Yellow felt, a stitched smile, and suckers in the palms of its hands. It is polite: while a
 * guest looks at it from a distance, it stands there and smiles. As soon as nobody does, it comes closer.
 */
public class Partygoer extends BackroomsMonster {
    private static final double POLITE = 6.0;

    public Partygoer(EntityType<? extends Partygoer> type, Level level) {
        super(type, level);
        xpReward = 12;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 44.0).add(Attributes.MOVEMENT_SPEED, 0.33)
                .add(Attributes.ATTACK_DAMAGE, 7.0).add(Attributes.FOLLOW_RANGE, 30.0).add(Attributes.STEP_HEIGHT, 1.1);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.1, true));
        goalSelector.addGoal(5, new RandomStrollGoal(this, 0.6, 60));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 30.0F));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
        targetSelector.addGoal(2, hunt((target, level) -> true));
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (!(getTarget() instanceof Player guest) || getLastHurtByMob() != null) return;
        if (distanceTo(guest) < POLITE || !isWatchedBy(guest)) return;
        // Caught. It waves with its eyes, so to speak.
        getNavigation().stop();
        setDeltaMovement(0.0, Math.min(0.0, getDeltaMovement().y), 0.0);
        getLookControl().setLookAt(guest, 30.0F, 30.0F);
    }

    /** A balloon has burst. Nobody here thinks that is funny. */
    @Override
    public void hear(Vec3 where) {
        super.hear(where);
        playSound(ModSounds.ENTITY_PARTYGOER_GIGGLE, 1.6F, 0.7F);
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hurt = super.doHurtTarget(level, target);
        if (hurt && target instanceof ServerPlayer guest) {
            Journal.hazard(guest, "party_games");
            Sanity.change(guest, -8.0F);
            guest.addEffect(new MobEffectInstance(MobEffects.SLOWNESS, 60, 1));
            guest.addEffect(new MobEffectInstance(MobEffects.NAUSEA, 120));
        }
        return hurt;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.ENTITY_PARTYGOER_GIGGLE;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 240;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.BALLOON_POP;
    }
}
