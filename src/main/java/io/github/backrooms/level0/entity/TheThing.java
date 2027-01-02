package io.github.backrooms.level0.entity;

import io.github.backrooms.level0.player.Injuries;
import io.github.backrooms.level0.player.Sanity;
import io.github.backrooms.level0.registry.ModSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import org.jspecify.annotations.Nullable;

/** Waits where no light reaches, with a small light of its own. Anybody who brings another one has its full attention. */
public class TheThing extends Swimmer implements Injuries.Cuts {
    /** It wants this much water above it, and can only bear less for a few seconds at a time. */
    private static final int COMFORT = 16, SHALLOW = 9, PATIENCE = 20 * 5, DIVE = 20 * 9;

    private int exposed, diving;

    public TheThing(EntityType<? extends TheThing> type, Level level) {
        super(type, level);
        xpReward = 40;
    }

    public static AttributeSupplier.Builder attributes() {
        return swimmer(140.0, 1.15, 14.0, 2.6);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        targetSelector.addGoal(2, hunt(swimming((target, level) -> target instanceof Player player && (carriesLight(player) || distanceTo(player) < 9.0F))));
    }

    private static boolean carriesLight(Player player) {
        return player.getMainHandItem().is(Smiler.LIGHTS) || player.getOffhandItem().is(Smiler.LIGHTS);
    }

    /** Put the light away in time, and it forgets where you were. */
    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        dive();
        if (tickCount % 20 == 0 && getTarget() instanceof Player player && !carriesLight(player) && distanceTo(player) > 12.0F && random.nextInt(3) == 0) setTarget(null);
    }

    /** Comes up to bite, and goes down again to where nobody can see it. */
    private void dive() {
        if (!isInWater()) return;
        int depth = depth(COMFORT);
        exposed = depth < SHALLOW ? exposed + 1 : Math.max(0, exposed - 2);
        if (exposed > PATIENCE) {
            diving = DIVE;
            exposed = 0;
        }
        boolean idle = getTarget() == null && depth < COMFORT;
        if (diving > 0 || idle) {
            diving--;
            if (depth < COMFORT) {
                // Down, and a little to the side it was going anyway.
                getNavigation().stop();
                Vec3 ahead = getLookAngle();
                getMoveControl().setWantedPosition(getX() + ahead.x * 6.0, getY() - 8.0, getZ() + ahead.z * 6.0, 1.3);
                setDeltaMovement(getDeltaMovement().add(0.0, -0.02, 0.0));
            }
        }
        // It never breaks the surface.
        if (depth < 2 && getDeltaMovement().y > 0.0) setDeltaMovement(getDeltaMovement().multiply(1.0, -0.5, 1.0));
    }

    @Override
    public boolean doHurtTarget(ServerLevel level, Entity target) {
        boolean hurt = super.doHurtTarget(level, target);
        if (hurt && depth(COMFORT) < SHALLOW) diving = DIVE;
        if (hurt && target instanceof Player player) Sanity.change(player, -12.0F);
        return hurt;
    }

    @Override
    public void setTarget(@Nullable LivingEntity target) {
        if (target != null && getTarget() == null) playSound(ModSounds.ENTITY_THE_THING_ROAR, 3.0F, 1.0F);
        super.setTarget(target);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.ENTITY_THE_THING_ROAR;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 700;
    }
}
