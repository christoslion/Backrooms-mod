package io.github.backrooms.level0.entity;

import java.util.Comparator;

import io.github.backrooms.level0.item.GunItem;
import io.github.backrooms.level0.registry.ModItems;
import io.github.backrooms.level0.registry.ModSounds;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;

/** Stands at the gate of an outpost and shoots everything that is not a person. Misses now and then. */
public class Guard extends Survivor {
    private static final double SIGHT = 26.0;
    private static final GunItem.Stats RIFLE = new GunItem.Stats(() -> ModItems.PISTOL_ROUNDS, 30, 1, 7.0F, 1.6, 40.0, 0.2, 14, 40, false);

    private int pause;

    public Guard(EntityType<? extends Guard> type, Level level) {
        super(type, level);
    }

    @Override
    protected Role hatchedRole() {
        return Role.GUARD;
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (pause > 0) pause--;
        if (tickCount % 5 != 0) return;
        BackroomsMonster target = level.getEntitiesOfClass(BackroomsMonster.class, getBoundingBox().inflate(SIGHT, 8.0, SIGHT),
                monster -> monster.isAlive() && !(monster instanceof WindowFigure) && hasLineOfSight(monster))
                .stream().min(Comparator.comparingDouble(this::distanceToSqr)).orElse(null);
        setAggressive(target != null);
        if (target == null) return;
        getLookControl().setLookAt(target, 60.0F, 60.0F);
        if (pause > 0) return;
        pause = RIFLE.pause() + getRandom().nextInt(14);
        Vec3 towards = target.getEyePosition().subtract(getEyePosition()).normalize();
        GunItem.shoot(level, this, towards, RIFLE);
        level.playSound(null, blockPosition(), ModSounds.ITEM_PISTOL_SHOT, SoundSource.NEUTRAL, 1.2F, 0.8F);
    }
}
