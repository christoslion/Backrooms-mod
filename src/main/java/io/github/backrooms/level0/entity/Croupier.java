package io.github.backrooms.level0.entity;

import io.github.backrooms.level0.casino.PrizeDesk;
import io.github.backrooms.level0.player.Journal;
import io.github.backrooms.level0.registry.ModSounds;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.MeleeAttackGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.ai.goal.target.HurtByTargetGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import org.jspecify.annotations.Nullable;

/** Works in the casino of Level 5.1. Parts of it have been replaced with what the house had lying around. Polite, until it is not. */
public class Croupier extends BackroomsMonster {
    private @Nullable BlockPos post;

    public Croupier(EntityType<? extends Croupier> type, Level level) {
        super(type, level);
        xpReward = 8;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 50.0).add(Attributes.MOVEMENT_SPEED, 0.33)
                .add(Attributes.ATTACK_DAMAGE, 8.0).add(Attributes.FOLLOW_RANGE, 24.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new MeleeAttackGoal(this, 1.2, true));
        goalSelector.addGoal(4, new RandomStrollGoal(this, 0.6, 20) {
            @Override
            public boolean canUse() {
                // Only ever back to where it belongs.
                if (post == null) post = blockPosition();
                return distanceToSqr(post.getX() + 0.5, post.getY(), post.getZ() + 0.5) > 3.0;
            }

            @Override
            public void start() {
                getNavigation().moveTo(post.getX() + 0.5, post.getY(), post.getZ() + 0.5, 0.8);
            }
        });
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
        // The whole staff takes it personally.
        targetSelector.addGoal(1, new HurtByTargetGoal(this).setAlertOthers());
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!isAlive() || getTarget() != null || hand != InteractionHand.MAIN_HAND) return super.mobInteract(player, hand);
        if (level().isClientSide()) return InteractionResult.SUCCESS;
        new PrizeDesk(player, this).openTradingScreen(player, getDisplayName(), 1);
        if (player instanceof ServerPlayer guest) Journal.observe(guest, "entity.croupier");
        return InteractionResult.SUCCESS_SERVER;
    }

    @Override
    public boolean isUnsettling() {
        return getTarget() != null;
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.ENTITY_CROUPIER_SHUFFLE;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 300;
    }
}
