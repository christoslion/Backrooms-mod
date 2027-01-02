package io.github.backrooms.level0.entity;

import io.github.backrooms.level0.registry.ModSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;

/** Looks after the library of Level 5.3. It has no eyes: it goes by noise, and those who creep are not there for it. */
public class Archivist extends BackroomsMonster {
    private static final double EARSHOT = 18.0;
    private static final int FORGETS = 20 * 5;
    private int silence;

    public Archivist(EntityType<? extends Archivist> type, Level level) {
        super(type, level);
        xpReward = 10;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 44.0).add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 6.0).add(Attributes.FOLLOW_RANGE, 28.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.5);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.1, true));
        goalSelector.addGoal(5, new RandomStrollGoal(this, 0.55, 60));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    /** Running, jumping, landing and hitting things can be heard. Walking only from close by. */
    private static boolean isLoud(Player player, double distance) {
        if (player.isShiftKeyDown()) return false;
        boolean moving = player.getKnownMovement().horizontalDistanceSqr() > 0.002;
        return player.isSprinting() || !player.onGround() || moving && distance < 6.0;
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (tickCount % 5 != 0) return;
        Player loudest = null;
        double nearest = EARSHOT;
        for (Player player : level.players()) {
            double distance = distanceTo(player);
            if (distance < nearest && canAttack(player) && isLoud(player, distance)) {
                nearest = distance;
                loudest = player;
            }
        }
        if (loudest != null) {
            if (getTarget() == null) playSound(ModSounds.ENTITY_ARCHIVIST_HUSH, 1.3F, 1.0F);
            setTarget(loudest);
            silence = 0;
        } else if (getTarget() != null && (silence += 5) > FORGETS) {
            setTarget(null);
            getNavigation().stop();
            silence = 0;
        }
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.ENTITY_ARCHIVIST_RUSTLE;
    }
}
