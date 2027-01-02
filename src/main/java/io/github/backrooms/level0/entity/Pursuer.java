package io.github.backrooms.level0.entity;

import io.github.backrooms.level0.registry.ModSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/**
 * What comes down the corridor of Level !. There is no fighting it, and it does not think: {@link io.github.backrooms.level0.world.Run}
 * decides where it is, and it is only there while somebody runs from it. One from an egg just stands there.
 */
public class Pursuer extends BackroomsMonster {
    private int alone;

    public Pursuer(EntityType<? extends Pursuer> type, Level level) {
        super(type, level);
        noPhysics = true;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 500.0).add(Attributes.MOVEMENT_SPEED, 0.5)
                .add(Attributes.FOLLOW_RANGE, 64.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.SCALE, 1.7);
    }

    @Override
    protected void registerGoals() {}

    /** Moves it along, and keeps it there for another moment. */
    public void chase(Vec3 to, float yRot) {
        alone = 0;
        // Its legs should know how fast it is.
        setNoGravity(true);
        setDeltaMovement(Vec3.ZERO);
        setPos(to);
        setYRot(yRot);
        setYHeadRot(yRot);
        yBodyRot = yRot;
        setAggressive(true);
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (!isPersistenceRequired() && ++alone > 40) discard();
    }

    @Override
    public void checkDespawn() {}

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || source.isCreativePlayer()) && super.hurtServer(level, source, amount);
    }

    @Override
    protected void hatch() {
        noPhysics = false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.ENTITY_PURSUER_ROAR;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 90;
    }
}
