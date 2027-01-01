package io.github.backrooms.level0.entity;

import io.github.backrooms.level0.registry.ModItems;
import io.github.backrooms.level0.registry.ModSounds;
import io.github.backrooms.level0.registry.ModTriggers;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.ai.goal.AvoidEntityGoal;
import net.minecraft.world.entity.ai.goal.LookAtPlayerGoal;
import net.minecraft.world.entity.ai.goal.WaterAvoidingRandomStrollGoal;
import net.minecraft.world.entity.monster.Monster;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;

/**
 * Entity 6. Runs when it is noticed. Its arm reaches through walls: whoever stands on the other side
 * of one loses something, for no reason anybody knows. Assumption: dragging people through the wall
 * would be a teleport, so it only takes an item. It drops everything when killed. Hates Almond Water.
 */
public class Duller extends BackroomsMonster {
    private static final double REACH = 3.2;
    private static final int PAUSE = 20 * 20;

    private ItemStack loot = ItemStack.EMPTY;
    private int cooldown = 20 * 5;

    public Duller(EntityType<? extends Duller> type, Level level) {
        super(type, level);
        xpReward = 10;
    }

    public static AttributeSupplier.Builder attributes() {
        return Monster.createMonsterAttributes().add(Attributes.MAX_HEALTH, 24.0).add(Attributes.MOVEMENT_SPEED, 0.3)
                .add(Attributes.ATTACK_DAMAGE, 2.0).add(Attributes.FOLLOW_RANGE, 20.0);
    }

    @Override
    protected void registerGoals() {
        goalSelector.addGoal(1, new AvoidEntityGoal<>(this, Player.class, 7.0F, 1.1, 1.35,
                target -> target instanceof Player player && (isWatchedBy(player) || carriesAlmondWater(player))));
        goalSelector.addGoal(4, new WaterAvoidingRandomStrollGoal(this, 0.7));
        goalSelector.addGoal(5, new LookAtPlayerGoal(this, Player.class, 20.0F, 0.6F));
    }

    private static boolean carriesAlmondWater(Player player) {
        return player.getMainHandItem().is(ModItems.ALMOND_WATER) || player.getOffhandItem().is(ModItems.ALMOND_WATER);
    }

    @Override
    protected void customServerAiStep(ServerLevel level) {
        super.customServerAiStep(level);
        if (cooldown > 0) cooldown--;
        if (cooldown > 0 || !loot.isEmpty() || tickCount % 10 != 0) return;
        if (!(level.getNearestPlayer(this, REACH) instanceof ServerPlayer player) || !canAttack(player)
                || carriesAlmondWater(player) || hasLineOfSight(player)) return;
        // Only the hotbar and backpack, never what somebody is wearing.
        int slot = getRandom().nextInt(36);
        for (int i = 0; i < 36 && player.getInventory().getItem(slot).isEmpty(); i++) slot = (slot + 1) % 36;
        ItemStack stack = player.getInventory().getItem(slot);
        cooldown = PAUSE;
        if (stack.isEmpty()) return;
        loot = stack.split(Math.max(1, stack.getCount() / 2));
        setPersistenceRequired();
        player.hurtServer(level, level.damageSources().mobAttack(this), 2.0F);
        playSound(ModSounds.ENTITY_DULLER_DRONE, 1.2F, 1.3F);
        ModTriggers.fire(player, "robbed");
    }

    @Override
    protected void dropCustomDeathLoot(ServerLevel level, DamageSource source, boolean byPlayer) {
        super.dropCustomDeathLoot(level, source, byPlayer);
        if (!loot.isEmpty()) spawnAtLocation(level, loot);
        loot = ItemStack.EMPTY;
    }

    @Override
    protected void addAdditionalSaveData(ValueOutput output) {
        super.addAdditionalSaveData(output);
        if (!loot.isEmpty()) output.store("StolenItem", ItemStack.CODEC, loot);
    }

    @Override
    protected void readAdditionalSaveData(ValueInput input) {
        super.readAdditionalSaveData(input);
        loot = input.read("StolenItem", ItemStack.CODEC).orElse(ItemStack.EMPTY);
    }

    @Override
    protected SoundEvent getAmbientSound() {
        return ModSounds.ENTITY_DULLER_DRONE;
    }

    @Override
    public int getAmbientSoundInterval() {
        return 400;
    }
}
