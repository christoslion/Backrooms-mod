package io.github.backrooms.level0.registry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.UnaryOperator;

import io.github.backrooms.level0.BackroomsMod;
import io.github.backrooms.level0.item.ActionItem;
import io.github.backrooms.level0.item.ActionItem.Cost;
import io.github.backrooms.level0.item.CalmingConsumeEffect;
import io.github.backrooms.level0.item.CapConsumeEffect;
import io.github.backrooms.level0.item.CrowbarItem;
import io.github.backrooms.level0.item.FlareItem;
import io.github.backrooms.level0.item.GunItem;
import io.github.backrooms.level0.item.JobSlipItem;
import io.github.backrooms.level0.item.MedicalItem;
import io.github.backrooms.level0.item.RadioItem;
import io.github.backrooms.level0.item.Treatments;
import io.github.backrooms.level0.item.FieldJournalItem;
import io.github.backrooms.level0.item.BranchItem;
import io.github.backrooms.level0.item.StickyTapeItem;
import io.github.backrooms.level0.item.TorchItem;
import io.github.backrooms.level0.item.WarpberriesItem;
import io.github.backrooms.level0.world.Feature;
import io.github.backrooms.level0.world.NoclipHandler;
import io.github.backrooms.level0.world.Objects;
import io.github.backrooms.level0.world.RealmHazards;
import io.github.backrooms.level0.world.Sublevel;
import io.github.backrooms.level0.world.SublevelEffects;
import net.minecraft.ChatFormatting;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.effect.MobEffect;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.Rarity;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.equipment.EquipmentAssets;
import net.minecraft.world.item.equipment.Equippable;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ToolMaterial;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.component.ItemLore;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ClearAllStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.ConsumeEffect;
import net.minecraft.world.item.consume_effects.RemoveStatusEffectsConsumeEffect;
import org.jspecify.annotations.Nullable;

public final class ModItems {
    /** Every item that is not a block or a spawn egg. See {@link ModTabs} for where each is found in creative mode. */
    public static final List<Item> ITEMS = new ArrayList<>();

    private static final Consumable DRINK_ALMOND_WATER = Consumables.defaultDrink()
            .onConsume(new RemoveStatusEffectsConsumeEffect(HolderSet.direct(
                    MobEffects.POISON, MobEffects.WITHER, MobEffects.HUNGER, MobEffects.WEAKNESS,
                    MobEffects.SLOWNESS, MobEffects.MINING_FATIGUE, MobEffects.NAUSEA,
                    MobEffects.BLINDNESS, MobEffects.DARKNESS)))
            .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 20 * 30)))
            .onConsume(new CalmingConsumeEffect(35.0F))
            .onConsume(new CapConsumeEffect())
            .build();

    public static final Item ALMOND_WATER = item("almond_water", p -> p
            .stacksTo(16)
            .food(new FoodProperties.Builder().nutrition(4).saturationModifier(0.8F).alwaysEdible().build(),
                    DRINK_ALMOND_WATER)
            .usingConvertsTo(Items.GLASS_BOTTLE));
    public static final Item WALLPAPER_SCRAP = item("wallpaper_scrap", p -> p);
    public static final Item CARPET_FIBER = item("carpet_fiber", p -> p);
    /** The spinning is done entirely by its item model definition. */
    public static final Item LEVEL_COMPASS = item("level_compass", p -> p.stacksTo(1));

    /** One line for every point of a star. */
    public static final Item BRANCH = item("branch", BranchItem::new, p -> described(p, "branch").durability(5));
    public static final Item STICKY_TAPE = item("sticky_tape", StickyTapeItem::new, p -> described(p, "sticky_tape").durability(128));

    // Drinks. Most of them look like Almond Water, which is the problem.
    public static final Item SUPER_ALMOND_WATER = item("super_almond_water", p -> drink(p, "super_almond_water", 8, 1.0F,
            clear(), effect(MobEffects.INSTANT_HEALTH, 0, 1), effect(MobEffects.REGENERATION, 20, 1), effect(MobEffects.ABSORPTION, 120, 1), calm(70), new CapConsumeEffect())
            .rarity(Rarity.RARE));
    public static final Item CASHEW_WATER = item("cashew_water", p -> drink(p, "cashew_water", 0, 0.0F,
            effect(MobEffects.HUNGER, 10, 49), effect(MobEffects.POISON, 6, 0), calm(-10)));
    public static final Item LIQUID_PAIN = item("liquid_pain", p -> drink(p, "liquid_pain", 0, 0.0F,
            effect(MobEffects.INSTANT_DAMAGE, 0, 1), effect(MobEffects.WITHER, 12, 1), effect(MobEffects.NAUSEA, 15, 0), calm(-25)));
    public static final Item LUCKY_MILK = item("lucky_milk", p -> drink(p, "lucky_milk", 3, 0.4F,
            effect(MobEffects.SPEED, 90, 0), effect(MobEffects.HASTE, 90, 0), effect(MobEffects.LUCK, 90, 0), calm(15)));

    // Food
    public static final Item ROYAL_RATION = item("royal_ration", p -> eat(p, "royal_ration", 20, 1.0F,
            effect(MobEffects.SATURATION, 1, 0), effect(MobEffects.NAUSEA, 5, 0), calm(25)).rarity(Rarity.RARE));
    public static final Item WARPBERRIES = item("warpberries", WarpberriesItem::new, p -> eat(p, "warpberries", 2, 0.1F));
    public static final Item GREASY_MARSHMALLOW = item("greasy_marshmallow", p -> eat(p, "greasy_marshmallow", 2, 0.1F,
            effect(MobEffects.SLOWNESS, 20, 1), effect(MobEffects.MINING_FATIGUE, 20, 0)));
    public static final Item MELTED_MARSHMALLOW = item("melted_marshmallow", p -> eat(p, "melted_marshmallow", 5, 0.5F,
            effect(MobEffects.STRENGTH, 45, 0), effect(MobEffects.SPEED, 45, 0), calm(12)));
    public static final Item DUMB_GUM = item("dumb_gum", p -> eat(p, "dumb_gum", 1, 0.0F,
            effect(MobEffects.SLOWNESS, 15, 4), effect(MobEffects.BLINDNESS, 15, 0), effect(MobEffects.NAUSEA, 20, 0), calm(5)));

    // Tools
    public static final Item LIQUID_SILENCE = action("liquid_silence", Objects::liquidSilence, Cost.ONE_ITEM, 20, Items.GLASS_BOTTLE, p -> p.stacksTo(16));
    public static final Item FIRESALT = action("firesalt", Objects::firesalt, Cost.ONE_ITEM, 10, null, p -> p);
    public static final Item LIGHTNING_IN_A_BOTTLE = action("lightning_in_a_bottle", Objects::lightning, Cost.ONE_ITEM, 20, Items.GLASS_BOTTLE,
            p -> p.stacksTo(16).rarity(Rarity.RARE));
    public static final Item ARIADNES_STRING = action("ariadnes_string", Objects::ariadnesString, Cost.NOTHING, 40, null,
            p -> p.stacksTo(1).rarity(Rarity.UNCOMMON));
    public static final Item REALITY_FRESHENER = action("reality_freshener", SublevelEffects::stabilise, Cost.DURABILITY, 40, null, p -> p.durability(8));

    // Light, for as long as the charge lasts. See TorchItem for how each is charged.
    public static final Item FLASHLIGHT = item("flashlight", p -> new TorchItem(p, false, 16.0, 13), p -> described(p, "flashlight").durability(600));
    public static final Item CRANK_TORCH = item("crank_torch", p -> new TorchItem(p, true, 9.0, 10), p -> described(p, "crank_torch").durability(120));

    // Medicine. See Treatments for what each of them does.
    public static final Item BANDAGE = medical("bandage", 30, Treatments::bandage, 16);
    public static final Item TRAUMA_WRAP = medical("trauma_wrap", 20, Treatments::traumaWrap, 8);
    public static final Item SPLINT = medical("splint", 50, Treatments::splint, 8);
    public static final Item PAINKILLERS = medical("painkillers", 20, Treatments::painkillers, 8);
    public static final Item MEDKIT = medical("medkit", 70, Treatments::medkit, 2);

    // Weapons. Ammunition is the expensive part.
    public static final Item PISTOL_ROUNDS = item("pistol_rounds", p -> described(p, "pistol_rounds"));
    public static final Item SHOTGUN_SHELLS = item("shotgun_shells", p -> described(p, "shotgun_shells").stacksTo(32));
    public static final Item PISTOL = item("pistol", p -> new GunItem(p, new GunItem.Stats(() -> PISTOL_ROUNDS, 12, 1, 7.0F, 0.9, 48.0, 0.25, 7, 32, false),
            () -> ModSounds.ITEM_PISTOL_SHOT), p -> described(p, "pistol").durability(600));
    public static final Item SHOTGUN = item("shotgun", p -> new GunItem(p, new GunItem.Stats(() -> SHOTGUN_SHELLS, 5, 9, 3.2F, 4.5, 18.0, 1.3, 22, 13, true),
            () -> ModSounds.ITEM_SHOTGUN_SHOT), p -> described(p, "shotgun").durability(350));
    public static final Item CROWBAR = item("crowbar", CrowbarItem::new, p -> described(p, "crowbar").sword(ToolMaterial.IRON, 3.0F, -2.6F));
    public static final Item FIRE_AXE = item("fire_axe", p -> described(p, "fire_axe").axe(ToolMaterial.IRON, 6.0F, -3.0F));
    public static final Item FLARE = item("flare", FlareItem::new, p -> described(p, "flare").stacksTo(16));
    public static final Item BATTERY = item("battery", p -> described(p, "battery").stacksTo(16));

    public static final Item RATION_PACK = item("ration_pack", p -> eat(p, "ration_pack", 9, 0.8F, calm(6)).stacksTo(16));
    public static final Item CANNED_BEANS = item("canned_beans", p -> eat(p, "canned_beans", 6, 0.6F, calm(2)).stacksTo(16));

    // Money. Raw caps are worth nothing until an outpost has stamped them.
    public static final Item RAW_BOTTLE_CAP = item("raw_bottle_cap", p -> described(p, "raw_bottle_cap"));
    public static final Item STAMPED_BOTTLE_CAP = item("stamped_bottle_cap", p -> described(p, "stamped_bottle_cap").rarity(Rarity.UNCOMMON));

    // What people find in old cars, and sell.
    public static final Item SCRAP_METAL = item("scrap_metal", p -> described(p, "scrap_metal"));
    public static final Item DEAD_BATTERY = item("dead_battery", p -> described(p, "dead_battery").stacksTo(16));

    public static final Item CAR_PARTS = item("car_parts", p -> described(p, "car_parts").stacksTo(16));

    /** Everybody who can be heard, and everything that should not be. */
    /** Worn on the head. Only what a level sounds like gets quieter, not what lives in it. See LoopSoundInstanceMixin. */
    public static final Item EARMUFFS = item("earmuffs", p -> described(onHead(p, "earmuffs"), "earmuffs"));
    public static final Item RADIO_RECEIVER = item("radio_receiver", RadioItem::new, p -> described(p, "radio_receiver").stacksTo(1));
    /** Only from a notice board. */
    public static final Item JOB_SLIP = item("job_slip", JobSlipItem::new, p -> p.stacksTo(1));
    /** From the ship in Level 7.6. All of them end a page too early. */
    public static final Item RED_PAMPHLET = action("red_pamphlet", Objects::readPamphlet, Cost.ONE_ITEM, 20, null, p -> p.stacksTo(16));
    /** Creative only: fills in the whole Field Journal. */
    public static final Item CREATIVE_JOURNAL = action("creative_journal", Objects::completeJournal, Cost.NOTHING, 20, null, p -> p.stacksTo(1).rarity(Rarity.EPIC));

    // Things that were left behind.
    public static final Item FIELD_JOURNAL = item("field_journal", FieldJournalItem::new, p -> described(p, "field_journal").stacksTo(1));
    public static final Item TORN_SCHEMATIC = action("torn_schematic", Objects::readSchematic, Cost.ONE_ITEM, 20, null, p -> p.stacksTo(16));
    public static final Item CASSETTE_HUM = cassette("cassette_hum");
    public static final Item CASSETTE_STEPS = cassette("cassette_steps");
    public static final Item CASSETTE_RAIN = cassette("cassette_rain");

    /** For Level 7 and everything below it. */
    public static final Item AIR_CANISTER = action("air_canister", RealmHazards::breathe, Cost.DURABILITY, 40, null, p -> p.durability(6));

    /** Held in either hand, it opens the Sanctum: the guards let pass whoever shows one. */
    public static final Item SIGIL_OF_ARGOS = item("sigil_of_argos", Item::new, p -> described(p, "sigil_of_argos").stacksTo(1).rarity(Rarity.UNCOMMON));

    // The casino
    public static final Item HOTEL_CHIP = item("hotel_chip", Item::new, p -> described(p, "hotel_chip"));
    public static final Item HIGH_ROLLER_CHIP = item("high_roller_chip", Item::new, p -> described(p, "high_roller_chip").rarity(Rarity.UNCOMMON));

    // Object 2. A key is gone once the door behind you has closed.
    public static final Item LEVEL_KEY_0 = key("level_key_0", null);
    public static final Item LEVEL_KEY_MANILA_ROOM = regionKey("level_key_manila_room", Feature.MANILA_ROOM);
    public static final Item LEVEL_KEY_RED_ROOMS = regionKey("level_key_red_rooms", Feature.RED_ROOMS);
    public static final Item LEVEL_KEY_0_1 = key("level_key_0_1", Sublevel.ZENITH);
    public static final Item LEVEL_KEY_0_2 = regionKey("level_key_0_2", Feature.REMODELED_MESS);
    public static final Item LEVEL_KEY_0_3 = regionKey("level_key_0_3", Feature.ICY_ROOMS);
    public static final Item LEVEL_KEY_0_5 = key("level_key_0_5", Sublevel.INFIRMARY);
    public static final Item LEVEL_KEY_0_7 = key("level_key_0_7", Sublevel.REMINISCENCE);
    public static final Item LEVEL_KEY_1 = key("level_key_1", Sublevel.LEVEL_1);
    public static final Item LEVEL_KEY_1_1 = key("level_key_1_1", Sublevel.CORRIDOR);
    public static final Item LEVEL_KEY_1_2 = regionKey("level_key_1_2", Feature.CONCRETE_GARDEN);
    public static final Item LEVEL_KEY_1_3 = key("level_key_1_3", Sublevel.MALIGNANCE);
    public static final Item LEVEL_KEY_1_5 = key("level_key_1_5", Sublevel.INVERTED);
    public static final Item LEVEL_KEY_2 = key("level_key_2", Sublevel.LEVEL_2);
    public static final Item LEVEL_KEY_2_1 = regionKey("level_key_2_1", Feature.LOCKED);
    public static final Item LEVEL_KEY_3 = key("level_key_3", Sublevel.LEVEL_3);
    public static final Item LEVEL_KEY_3_5 = key("level_key_3_5", Sublevel.ELECTROPOLIS);
    public static final Item LEVEL_KEY_4 = key("level_key_4", Sublevel.LEVEL_4);
    public static final Item LEVEL_KEY_5 = key("level_key_5", Sublevel.LEVEL_5);
    public static final Item LEVEL_KEY_5_1 = key("level_key_5_1", Sublevel.CASINO);
    public static final Item LEVEL_KEY_5_2 = key("level_key_5_2", Sublevel.SCENIC_VIEWS);
    public static final Item LEVEL_KEY_5_3 = key("level_key_5_3", Sublevel.LIBRARY);
    public static final Item LEVEL_KEY_5_5 = key("level_key_5_5", Sublevel.MONASTERIES);
    public static final Item LEVEL_KEY_6 = key("level_key_6", Sublevel.LEVEL_6);
    public static final Item LEVEL_KEY_6_1 = key("level_key_6_1", Sublevel.SNACKROOMS);
    public static final Item LEVEL_KEY_6_2 = key("level_key_6_2", Sublevel.NEON_MAZE);
    public static final Item LEVEL_KEY_6_3 = key("level_key_6_3", Sublevel.VANTABLACK);
    public static final Item LEVEL_KEY_6_31 = key("level_key_6_31", Sublevel.PIERCE_THE_VEIL);
    public static final Item LEVEL_KEY_7 = key("level_key_7", Sublevel.LEVEL_7);
    public static final Item LEVEL_KEY_7_6 = key("level_key_7_6", Sublevel.EVACUATION);
    public static final Item LEVEL_KEY_7_7 = key("level_key_7_7", Sublevel.FORSAKEN_DEBRIS);
    public static final Item LEVEL_KEY_7_8 = key("level_key_7_8", Sublevel.IMPALED_OCEAN);
    public static final Item LEVEL_KEY_HADAL_ZONE = key("level_key_hadal_zone", Sublevel.HADAL_ZONE);
    public static final Item LEVEL_KEY_TARTAREAL_ZONE = key("level_key_tartareal_zone", Sublevel.TARTAREAL_ZONE);
    public static final Item LEVEL_KEY_8 = key("level_key_8", Sublevel.LEVEL_8);
    public static final Item LEVEL_KEY_8_1 = key("level_key_8_1", Sublevel.DEAD_CAVERNS);
    public static final Item LEVEL_KEY_SANCTUM = key("level_key_sanctum", Sublevel.SANCTUM);
    public static final Item LEVEL_KEY_9 = key("level_key_9", Sublevel.LEVEL_9);
    public static final Item LEVEL_KEY_9_2 = key("level_key_9_2", Sublevel.BLACK_MARKET);
    public static final Item LEVEL_KEY_10 = key("level_key_10", Sublevel.LEVEL_10);
    public static final Item LEVEL_KEY_10_2 = key("level_key_10_2", Sublevel.HAY_BALE_HEAVEN);
    public static final Item LEVEL_KEY_11 = key("level_key_11", Sublevel.LEVEL_11);
    public static final Item LEVEL_KEY_11_2 = key("level_key_11_2", Sublevel.REFUGE);
    public static final Item LEVEL_KEY_SUBLIMITY = key("level_key_sublimity", Sublevel.SUBLIMITY);
    public static final Item LEVEL_KEY_LEVEL_FUN = key("level_key_level_fun", Sublevel.LEVEL_FUN);
    public static final Item LEVEL_KEY_CRIMSON_FOREST = key("level_key_crimson_forest", Sublevel.CRIMSON_FOREST);
    public static final Item LEVEL_KEY_974 = key("level_key_974", Sublevel.KITTYS_HOUSE);
    public static final Item HUB_KEY = key("hub_key", Sublevel.HUB);

    /** A line of grey text under the item's name. */
    private static Item.Properties described(Item.Properties properties, String name) {
        Component line = Component.translatable("item.backrooms_level0." + name + ".desc")
                .withStyle(style -> style.withColor(ChatFormatting.GRAY).withItalic(false));
        return properties.component(DataComponents.LORE, new ItemLore(List.of(line)));
    }

    /** Seconds and level, where level 0 is the first. Instant effects last 0 seconds. */
    private static ConsumeEffect effect(Holder<MobEffect> effect, int seconds, int level) {
        return new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(effect, Math.max(1, seconds * 20), level));
    }

    private static ConsumeEffect clear() {
        return ClearAllStatusEffectsConsumeEffect.INSTANCE;
    }

    private static Item.Properties consumable(Item.Properties properties, String name, int nutrition, float saturation,
            Consumable.Builder consumable, ConsumeEffect... effects) {
        for (ConsumeEffect effect : effects) consumable.onConsume(effect);
        return described(properties, name).food(new FoodProperties.Builder().nutrition(nutrition).saturationModifier(saturation)
                .alwaysEdible().build(), consumable.build());
    }

    private static Item.Properties drink(Item.Properties properties, String name, int nutrition, float saturation, ConsumeEffect... effects) {
        return consumable(properties, name, nutrition, saturation, Consumables.defaultDrink(), effects)
                .stacksTo(16).usingConvertsTo(Items.GLASS_BOTTLE);
    }

    private static Item.Properties eat(Item.Properties properties, String name, int nutrition, float saturation, ConsumeEffect... effects) {
        return consumable(properties, name, nutrition, saturation, Consumables.defaultFood(), effects);
    }

    private static Item action(String name, ActionItem.Action action, Cost cost, int cooldown, @Nullable Item leftover,
            UnaryOperator<Item.Properties> settings) {
        return item(name, p -> new ActionItem(p, action, cost, cooldown, leftover), p -> settings.apply(described(p, name)));
    }

    private static Item medical(String name, int ticks, BiConsumer<ServerLevel, LivingEntity> treatment, int stack) {
        return item(name, p -> new MedicalItem(p, ticks, treatment), p -> described(p, name).stacksTo(stack));
    }

    private static Item cassette(String name) {
        return action(name, (level, player) -> Objects.playCassette(level, player, name), Cost.NOTHING, 20 * 7, null,
                p -> p.stacksTo(1).rarity(Rarity.UNCOMMON));
    }

    /** What something does to your sanity. */
    private static ConsumeEffect calm(int amount) {
        return new CalmingConsumeEffect(amount);
    }

    private static Item key(String name, @Nullable Sublevel destination) {
        return action(name, (level, player) -> NoclipHandler.turnKey(level, player, destination), Cost.ONE_ITEM, 40, null,
                p -> p.stacksTo(16).rarity(Rarity.UNCOMMON));
    }

    /** To a place that is only a part of a level. */
    private static Item regionKey(String name, Feature region) {
        return action(name, (level, player) -> NoclipHandler.turnKey(level, player, region), Cost.ONE_ITEM, 40, null,
                p -> p.stacksTo(16).rarity(Rarity.UNCOMMON));
    }

    private static Item.Properties onHead(Item.Properties properties, String name) {
        return properties.stacksTo(1).component(DataComponents.EQUIPPABLE, Equippable.builder(EquipmentSlot.HEAD).setEquipSound(SoundEvents.ARMOR_EQUIP_LEATHER)
                .setAsset(ResourceKey.create(EquipmentAssets.ROOT_ID, BackroomsMod.id(name))).setDamageOnHurt(false).build());
    }

    private static Item item(String name, UnaryOperator<Item.Properties> settings) {
        return item(name, Item::new, settings);
    }

    private static Item item(String name, Function<Item.Properties, Item> factory, UnaryOperator<Item.Properties> settings) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, BackroomsMod.id(name));
        Item item = factory.apply(settings.apply(new Item.Properties().setId(key)));
        ITEMS.add(item);
        return Registry.register(BuiltInRegistries.ITEM, key, item);
    }

    /** Calling this loads the class, which registers everything above. */
    public static void register() {}

    private ModItems() {}
}
