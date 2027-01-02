package io.github.backrooms.level0.entity;

import io.github.backrooms.level0.player.Injuries;
import io.github.backrooms.level0.registry.ModSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** What is left of somebody who went too deep. Backs away from a steady look, and comes from behind. */
public class TrenchStalker extends Swimmer implements Injuries.Cuts {
    private int fled;

    public TrenchStalker(EntityType<? extends TrenchStalker> type, Level level) {
        super(type, level);
        xpReward = 15;
    }

    public static AttributeSupplier.Builder attributes() {
        return swimmer(36.0, 1.1, 7.0, 1.1);
    }

    @Override
    protected void registerGoals() {
        super.registerGoals();
        targetSelector.addGoal(1, hunt(swimming((target, level) -> fled == 0)));
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (fled > 0) fled--;
        if (tickCount % 10 != 0 || !(getTarget() instanceof Player player) || distanceTo(player) < 4.0F || !isWatchedBy(player)) return;
        fled = 60 + random.nextInt(60);
        setTarget(null);
        Vec3 away = position().subtract(player.position()).normalize().scale(14.0).add(position());
        getNavigation().moveTo(away.x, away.y, away.z, 1.4);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.ENTITY_TRENCH_STALKER_CLICK;
    }
}
