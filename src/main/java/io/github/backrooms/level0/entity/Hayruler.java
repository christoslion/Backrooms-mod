package io.github.backrooms.level0.entity;

import io.github.backrooms.level0.player.Journal;
import io.github.backrooms.level0.registry.ModSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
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

/** Three metres of straw with three eyes. Peaceful, and very particular about where each bale of hay belongs. */
public class Hayruler extends BackroomsMonster {
    public static final double WATCH = 40.0;

    public Hayruler(EntityType<? extends Hayruler> type, Level level) {
        super(type, level);
        xpReward = 22;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 90.0).add(Attributes.MOVEMENT_SPEED, 0.32)
                .add(Attributes.ATTACK_DAMAGE, 13.0).add(Attributes.FOLLOW_RANGE, 48.0).add(Attributes.KNOCKBACK_RESISTANCE, 0.8);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.15, true));
        goalSelector.addGoal(5, new RandomStrollGoal(this, 0.5, 200));
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 20.0F));
        targetSelector.addGoal(1, new HurtByTargetGoal(this));
    }

    /** Somebody has moved a bale. */
    public static void offend(ServerPlayer player) {
        for (Hayruler ruler : player.level().getEntitiesOfClass(Hayruler.class, player.getBoundingBox().inflate(WATCH))) {
            if (ruler.getTarget() == null) ruler.playSound(ModSounds.ENTITY_HAYRULER_RUSTLE, 2.0F, 0.6F);
            ruler.setTarget(player);
            Journal.hazard(player, "moved_bale");
        }
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        setVariant(getTarget() == null ? 0 : 1);
    }

    @Override
    public boolean isUnsettling() {
        return getTarget() != null;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.ENTITY_HAYRULER_RUSTLE;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 260;
    }
}
