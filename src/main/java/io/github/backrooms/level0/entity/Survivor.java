package io.github.backrooms.level0.entity;

import java.util.Optional;

import com.mojang.serialization.Codec;
import io.github.backrooms.level0.registry.ModTriggers;
import io.github.backrooms.level0.world.Outpost;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.network.syncher.EntityDataAccessor;
import net.minecraft.network.syncher.EntityDataSerializers;
import net.minecraft.network.syncher.SynchedEntityData;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.DamageTypeTags;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.LookAtTradingPlayerGoal;
import net.minecraft.world.entity.ai.goal.MoveTowardsRestrictionGoal;
import net.minecraft.world.entity.ai.goal.RandomLookAroundGoal;
import net.minecraft.world.entity.ai.goal.RandomStrollGoal;
import net.minecraft.world.entity.npc.villager.AbstractVillager;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.trading.MerchantOffer;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import org.jspecify.annotations.Nullable;

/**
 * Somebody who lives in an outpost. Some trade, the others only talk. Nobody can hurt them, and they
 * never leave: {@link io.github.backrooms.level0.world.Outposts} moves each of them in exactly once.
 */
public class Survivor extends AbstractVillager implements Creature {
    /** How many looks there are. */
    public static final int LOOKS = 5;
    private static final int LINES = 5;
    private static final EntityDataAccessor<Integer> LOOK = SynchedEntityData.defineId(Survivor.class, EntityDataSerializers.INT);

    private Outpost home = Outpost.BASE_ALPHA;
    private boolean trader;
    private BlockPos post = BlockPos.ZERO;
    private int line;

    public Survivor(EntityType<? extends Survivor> type, Level level) {
        super(type, level);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.45);
    }

    /** Traders stay where they are put. Everybody else strolls about nearby. */
    public void moveIn(Outpost home, boolean trader, BlockPos post) {
        this.home = home;
        this.trader = trader;
        this.post = post;
        entityData.set(LOOK, random.nextInt(LOOKS));
        line = random.nextInt(LINES);
        setHomeTo(post, trader ? 1 : 7);
        setCustomName(Component.translatable("entity.backrooms_level0.survivor." + home.feature.id + (trader ? ".trader" : "")));
    }

    public boolean isTrader() {
        return trader;
    }

    public Outpost home() {
        return home;
    }

    /** Everything is back in stock. */
    public void restock() {
        if (!trader || offers == null) return;
        for (MerchantOffer offer : offers) offer.resetUses();
    }

    @Override
    protected void defineSynchedData(SynchedEntityData.Builder builder) {
        super.defineSynchedData(builder);
        builder.define(LOOK, 0);
    }

    @Override
    public int variant() {
        return entityData.get(LOOK);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new LookAtTradingPlayerGoal(this));
        goalSelector.addGoal(3, new MoveTowardsRestrictionGoal(this, 0.8));
        goalSelector.addGoal(5, new RandomStrollGoal(this, 0.7, 240) {
            @Override
            public boolean canUse() {
                return !trader && !isTrading() && super.canUse();
            }
        });
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!isAlive() || isTrading() || hand != InteractionHand.MAIN_HAND) return super.mobInteract(player, hand);
        if (level().isClientSide()) return InteractionResult.SUCCESS;
        if (trader && !getOffers().isEmpty()) {
            setTradingPlayer(player);
            openTradingScreen(player, getDisplayName(), 1);
        } else {
            line = (line + 1) % LINES;
            player.sendOverlayMessage(Component.translatable("message.backrooms_level0.survivor." + home.feature.id + "." + line));
            playSound(SoundEvents.WANDERING_TRADER_AMBIENT, 0.5F, 0.7F);
        }
        return InteractionResult.SUCCESS_SERVER;
    }

    @Override
    protected void updateTrades(ServerLevel level) {
        if (trader) Trades.fill(getOffers(), home, getUUID().getLeastSignificantBits());
    }

    @Override
    protected void rewardTradeXp(MerchantOffer offer) {
        if (getTradingPlayer() instanceof ServerPlayer customer) ModTriggers.fire(customer, "traded_" + home.feature.id);
    }

    @Override
    public boolean showProgressBar() {
        return false;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        return (source.is(DamageTypeTags.BYPASSES_INVULNERABILITY) || source.isCreativePlayer()) && super.hurtServer(level, source, amount);
    }

    @Override
    public boolean removeWhenFarAway(double distance) {
        return false;
    }

    @Override
    public @Nullable AgeableMob getBreedOffspring(ServerLevel level, AgeableMob partner) {
        return null;
    }

    @Override
    protected @Nullable SoundEvent getAmbientSound() {
        return null;
    }

    @Override
    public SoundEvent getNotifyTradeSound() {
        return SoundEvents.WANDERING_TRADER_YES;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        output.store("Home", Codec.STRING, home.feature.id);
        output.store("Trader", Codec.BOOL, trader);
        output.store("Post", BlockPos.CODEC, post);
        output.store("Look", Codec.INT, variant());
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        Optional<String> id = input.read("Home", Codec.STRING);
        for (Outpost outpost : Outpost.values()) {
            if (id.isPresent() && outpost.feature.id.equals(id.get())) home = outpost;
        }
        trader = input.read("Trader", Codec.BOOL).orElse(false);
        post = input.read("Post", BlockPos.CODEC).orElse(blockPosition());
        entityData.set(LOOK, input.read("Look", Codec.INT).orElse(0));
        setHomeTo(post, trader ? 1 : 7);
    }
}
