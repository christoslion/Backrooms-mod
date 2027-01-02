package io.github.backrooms.level0.entity;

import io.github.backrooms.level0.BackroomsMod;
import io.github.backrooms.level0.player.Injuries;
import io.github.backrooms.level0.player.Journal;
import io.github.backrooms.level0.registry.ModSounds;
import io.github.backrooms.level0.world.Sublevel;
import net.fabricmc.fabric.api.event.player.PlayerBlockBreakEvents;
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
 * One of the Eyes of Argos, on guard over the ruins of Level 5.5 as if they were still standing. Does nothing to
 * visitors. Digging, or taking things out of the crypts, wakes every one that is near.
 */
public class ArgosSentinel extends BackroomsMonster implements Injuries.Cuts {
    private static final int ASLEEP = 0, AWAKE = 1;
    private static final double WATCH = 26.0;

    public ArgosSentinel(EntityType<? extends ArgosSentinel> type, Level level) {
        super(type, level);
        xpReward = 20;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 70.0).add(Attributes.MOVEMENT_SPEED, 0.25).add(Attributes.ARMOR, 10.0)
                .add(Attributes.ATTACK_DAMAGE, 11.0).add(Attributes.FOLLOW_RANGE, 40.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.9);
    }

    public static void register() {
        PlayerBlockBreakEvents.AFTER.register((level, player, pos, state, blockEntity) -> {
            if (player instanceof ServerPlayer digger && !digger.isCreative()) offend(digger);
        });
    }

    /** Somebody has taken something. */
    public static void offend(ServerPlayer player) {
        ServerLevel level = player.level();
        if (!level.dimension().equals(BackroomsMod.dimension(Sublevel.MONASTERIES))) return;
        for (ArgosSentinel sentinel : level.getEntitiesOfClass(ArgosSentinel.class, player.getBoundingBox().inflate(WATCH))) {
            sentinel.wake(player);
            Journal.hazard(player, "restless_dead");
        }
    }

    private void wake(Player thief) {
        if (variant() == ASLEEP) playSound(ModSounds.ENTITY_SENTINEL_WAKE, 1.5F, 1.0F);
        setVariant(AWAKE);
        setTarget(thief);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.1, true));
        goalSelector.addGoal(5, new RandomStrollGoal(this, 0.7, 400));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 12.0F));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (variant() == AWAKE && getTarget() == null && tickCount % 40 == 0) setVariant(ASLEEP);
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        boolean hurt = super.hurtServer(level, source, amount);
        if (hurt && source.getEntity() instanceof Player attacker && !attacker.isCreative()) wake(attacker);
        return hurt;
    }

    @Override
    public boolean isUnsettling() {
        return variant() == AWAKE;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.ENTITY_SENTINEL_BREATH;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 240;
    }
}
