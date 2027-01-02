package io.github.backrooms.level0.entity;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.mojang.serialization.Codec;
import io.github.backrooms.level0.player.Places;
import io.github.backrooms.level0.world.Feature;
import io.github.backrooms.level0.registry.ModItems;
import io.github.backrooms.level0.registry.ModTriggers;
import io.github.backrooms.level0.world.Outpost;
import io.github.backrooms.level0.world.Regulars;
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
import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;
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
import net.minecraft.world.item.trading.MerchantOffers;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.ServerLevelAccessor;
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

    /** What somebody does all day. In the order of {@link io.github.backrooms.level0.world.OutpostPlan}. */
    public enum Role { RESIDENT, TRADER, GUARD, SHOPPER }

    private static final EntityDataAccessor<Integer> LOOK = SynchedEntityData.defineId(Survivor.class, EntityDataSerializers.INT);

    private Outpost home = Outpost.BASE_ALPHA;
    private Role role = Role.RESIDENT;
    private BlockPos post = BlockPos.ZERO;
    private int line;
    /** The id of a level, for people who do not live in an outpost. */
    private String elsewhere = "";
    /** How many of the offers everybody gets to see, or -1 before the first customer. */
    private int usual = -1;
    private @Nullable List<MerchantOffer> extra;

    public Survivor(EntityType<? extends Survivor> type, Level level) {
        super(type, level);
        setPersistenceRequired();
    }

    public static AttributeSupplier.Builder attributes() {
        return Mob.createMobAttributes().add(Attributes.MOVEMENT_SPEED, 0.45);
    }

    /** Traders and guards stay where they are put. Everybody else strolls about, shoppers further than most. */
    public void moveIn(Outpost home, Role role, BlockPos post) {
        this.home = home;
        this.role = role;
        this.post = post;
        entityData.set(LOOK, random.nextInt(LOOKS));
        line = random.nextInt(LINES);
        setHomeTo(post, range());
        setCustomName(Component.translatable("entity.backrooms_level0.survivor." + home.feature.id + (role == Role.TRADER ? ".trader" : role == Role.GUARD ? ".guard" : "")));
    }

    /** Out of a spawn egg: somebody from any of the outposts. Every other one has something to sell. */
    @Override
    public @Nullable SpawnGroupData finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, @Nullable SpawnGroupData group) {
        if (reason == EntitySpawnReason.SPAWN_ITEM_USE) {
            Outpost[] homes = Outpost.values();
            moveIn(homes[random.nextInt(homes.length)], hatchedRole(), blockPosition());
        }
        return super.finalizeSpawn(level, difficulty, reason, group);
    }

    protected Role hatchedRole() {
        return random.nextBoolean() ? Role.TRADER : Role.RESIDENT;
    }

    /** Somewhere that is not an outpost. Has its own things to say, and to sell. */
    public void settle(String where, Role role, BlockPos post) {
        moveIn(Outpost.BASE_ALPHA, role, post);
        elsewhere = where;
        setCustomName(Component.translatable("entity.backrooms_level0.survivor." + where + (role == Role.TRADER ? ".trader" : "")));
    }

    private String circle() {
        return elsewhere.isEmpty() ? home.feature.id : elsewhere;
    }

    private int range() {
        return role == Role.TRADER || role == Role.GUARD ? 1 : role == Role.SHOPPER ? 16 : 7;
    }

    public boolean isTrader() {
        return role == Role.TRADER;
    }

    public Outpost home() {
        return home;
    }

    /** Everything is back in stock. */
    public void restock() {
        if (!isTrader()) return;
        // Written again from scratch, because what an outpost deals in can change with an update.
        if (!isTrading()) offers = null;
        usual = -1;
        extra = null;
    }

    /** Shows somebody what they may see: the usual things, and for regulars what is under the counter. */
    private void serve(ServerPlayer customer) {
        MerchantOffers all = getOffers();
        if (usual < 0) usual = all.size();
        while (all.size() > usual) all.removeLast();
        if (!elsewhere.isEmpty()) return;
        int spent = Regulars.spent(customer.level(), customer, home);
        if (spent >= Regulars.REGULAR) {
            if (extra == null) extra = new ArrayList<>(Trades.forRegulars(home));
            all.addAll(extra);
        }
        for (MerchantOffer offer : all) {
            offer.resetSpecialPriceDiff();
            // A tenth off for friends, and never less than one cap.
            if (spent >= Regulars.FRIEND && offer.getBaseCostA().is(ModItems.STAMPED_BOTTLE_CAP)) offer.addToSpecialPriceDiff(-(offer.getBaseCostA().getCount() + 5) / 10);
        }
        Regulars.tip(customer.level(), customer, home);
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
        goalSelector.addGoal(5, new RandomStrollGoal(this, 0.7, 120) {
            @Override
            public boolean canUse() {
                return (role == Role.RESIDENT || role == Role.SHOPPER) && !isTrading() && super.canUse();
            }
        });
        goalSelector.addGoal(6, new LookAtPlayerGoal(this, Player.class, 8.0F));
        goalSelector.addGoal(7, new RandomLookAroundGoal(this));
    }

    @Override
    protected InteractionResult mobInteract(Player player, InteractionHand hand) {
        if (!isAlive() || isTrading() || hand != InteractionHand.MAIN_HAND) return super.mobInteract(player, hand);
        if (level().isClientSide()) return InteractionResult.SUCCESS;
        if (isTrader() && !getOffers().isEmpty()) {
            serve((ServerPlayer) player);
            setTradingPlayer(player);
            openTradingScreen(player, getDisplayName(), 1);
        } else {
            line = (line + 1) % LINES;
            player.sendOverlayMessage(Component.translatable("message.backrooms_level0.survivor." + circle() + "." + line));
            playSound(SoundEvents.WANDERING_TRADER_AMBIENT, 0.5F, 0.7F);
        }
        return InteractionResult.SUCCESS_SERVER;
    }

    @Override
    protected void updateTrades(ServerLevel level) {
        if (!isTrader()) return;
        long seed = getUUID().getLeastSignificantBits();
        if (elsewhere.isEmpty()) Trades.fill(getOffers(), home, seed);
        else if (elsewhere.equals(Feature.CRIMSON_FOREST.id)) Trades.rosewood(getOffers(), seed);
        else Trades.snacks(getOffers(), seed);
    }

    @Override
    protected void rewardTradeXp(MerchantOffer offer) {
        if (!(getTradingPlayer() instanceof ServerPlayer customer) || !elsewhere.isEmpty()) return;
        ModTriggers.fire(customer, "traded_" + home.feature.id);
        if (offer.getBaseCostA().is(ModItems.STAMPED_BOTTLE_CAP)) Regulars.spend(customer.level(), customer, home, offer.getCostA().getCount());
    }

    @Override
    public boolean showProgressBar() {
        return false;
    }

    @Override
    public boolean hurtServer(ServerLevel level, DamageSource source, float amount) {
        if (source.getEntity() instanceof ServerPlayer player && !player.isCreative() && Places.at(level, blockPosition()) == Feature.CRIMSON_FOREST) Perfected.offend(player);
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
        output.store("Role", Codec.INT, role.ordinal());
        output.store("Post", BlockPos.CODEC, post);
        output.store("Look", Codec.INT, variant());
        if (usual >= 0) output.store("Usual", Codec.INT, usual);
        if (!elsewhere.isEmpty()) output.store("Elsewhere", Codec.STRING, elsewhere);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        Optional<String> id = input.read("Home", Codec.STRING);
        for (Outpost outpost : Outpost.values()) {
            if (id.isPresent() && outpost.feature.id.equals(id.get())) home = outpost;
        }
        // Before 0.6.0 there were only traders and everybody else.
        boolean trader = input.read("Trader", Codec.BOOL).orElse(false);
        role = Role.values()[Math.clamp(input.read("Role", Codec.INT).orElse(trader ? 1 : 0), 0, Role.values().length - 1)];
        usual = input.read("Usual", Codec.INT).orElse(-1);
        elsewhere = input.read("Elsewhere", Codec.STRING).orElse("");
        post = input.read("Post", BlockPos.CODEC).orElse(blockPosition());
        entityData.set(LOOK, input.read("Look", Codec.INT).orElse(0));
        setHomeTo(post, range());
    }
}
