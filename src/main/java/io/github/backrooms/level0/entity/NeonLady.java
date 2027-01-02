package io.github.backrooms.level0.entity;

import java.util.Map;
import java.util.WeakHashMap;

import io.github.backrooms.level0.player.Journal;
import io.github.backrooms.level0.registry.ModSounds;
import io.github.backrooms.level0.registry.ModTriggers;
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
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** The voice in Level 6.2. While she is pink she only sings. When she turns red, do not move. */
public class NeonLady extends BackroomsMonster {
    private static final int RED = 1, SINGING = 20 * 16, WARNING = 25, WATCHING = 20 * 5;
    private final Map<Player, Vec3> stood = new WeakHashMap<>();
    private int clock;

    public NeonLady(EntityType<? extends NeonLady> type, Level level) {
        super(type, level);
        xpReward = 15;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 50.0).add(Attributes.MOVEMENT_SPEED, 0.33)
                .add(Attributes.ATTACK_DAMAGE, 9.0).add(Attributes.FOLLOW_RANGE, 40.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2, true));
        goalSelector.addGoal(5, new RandomStrollGoal(this, 0.5, 60) {
            @Override
            public boolean canUse() {
                return !isRed() && super.canUse();
            }
        });
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 32.0F));
    }

    public boolean isRed() {
        return variant() == RED;
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        clock++;
        if (!isRed()) {
            if (getTarget() != null && clock > 20 * 8) setTarget(null);
            if (clock < SINGING || getTarget() != null) return;
            clock = 0;
            stood.clear();
            setVariant(RED);
            getNavigation().stop();
            playSound(ModSounds.ENTITY_NEON_LADY_RED, 2.0F, 1.0F);
            return;
        }
        // A moment to stop, then whoever still moves has been seen.
        if (clock >= WARNING && clock % 5 == 0) {
            for (ServerPlayer player : level.players()) {
                if (player.isSpectator() || player.isCreative() || distanceTo(player) > 32.0F || !hasLineOfSight(player)) continue;
                Vec3 before = stood.put(player, player.position());
                if (before == null || before.distanceToSqr(player.position()) < 0.01) continue;
                Journal.hazard(player, "red_light");
                stood.clear();
                setVariant(0);
                clock = 0;
                setTarget(player);
                return;
            }
        }
        if (clock < WATCHING) return;
        for (Player player : stood.keySet()) if (player instanceof ServerPlayer still) ModTriggers.fire(still, "stood_still");
        stood.clear();
        setVariant(0);
        clock = 0;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.ENTITY_NEON_LADY_SING;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 220;
    }

    @Override
    protected SoundEvent getHurtSound(DamageSource source) {
        return ModSounds.ENTITY_WRETCH_HURT;
    }
}
