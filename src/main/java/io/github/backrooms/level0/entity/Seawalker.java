package io.github.backrooms.level0.entity;

import io.github.backrooms.level0.registry.ModSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.level.Level;

/** Level 7.8's crabs. They wear the houses that fell into the sea, are as tall as a mast, and do not notice people at all. */
public class Seawalker extends BackroomsMonster {
    private float heading;
    private int steps;

    public Seawalker(EntityType<? extends Seawalker> type, Level level) {
        super(type, level);
        xpReward = 25;
        // Scale is only applied when it changes.
        refreshDimensions();
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 300.0).add(Attributes.MOVEMENT_SPEED, 0.16).add(Attributes.SCALE, 7.0)
                .add(Attributes.STEP_HEIGHT, 4.0).add(Attributes.KNOCKBACK_RESISTANCE, 1.0).add(Attributes.ARMOR, 12.0).add(Attributes.WATER_MOVEMENT_EFFICIENCY, 1.0);
    }

    /** Far too big to look for a path. It walks straight on, and turns when something is in the way. */
    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (steps-- <= 0 || horizontalCollision) {
            steps = 200 + random.nextInt(300);
            heading = horizontalCollision ? heading + 90.0F + random.nextFloat() * 90.0F : random.nextFloat() * 360.0F;
        }
        double angle = Math.toRadians(heading);
        getMoveControl().setWantedPosition(getX() - Math.sin(angle) * 8.0, getY(), getZ() + Math.cos(angle) * 8.0, steps > 120 ? 1.0 : 0.0);
    }

    @Override
    public boolean isUnsettling() {
        return false;
    }

    @Override
    public boolean canBreatheUnderwater() {
        return true;
    }

    @Override
    public boolean isPushedByFluid() {
        return false;
    }

    @Override
    public boolean isPushable() {
        return false;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.ENTITY_SEAWALKER_GROAN;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 500;
    }

    @Override
    protected float getSoundVolume() {
        return 3.0F;
    }
}
