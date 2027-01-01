package io.github.backrooms.level0.registry;

import java.util.function.UnaryOperator;

import io.github.backrooms.level0.BackroomsMod;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.HolderSet;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.food.FoodProperties;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.component.Consumable;
import net.minecraft.world.item.component.Consumables;
import net.minecraft.world.item.consume_effects.ApplyStatusEffectsConsumeEffect;
import net.minecraft.world.item.consume_effects.RemoveStatusEffectsConsumeEffect;

public final class ModItems {
    private static final Consumable DRINK_ALMOND_WATER = Consumables.defaultDrink()
            .onConsume(new RemoveStatusEffectsConsumeEffect(HolderSet.direct(
                    MobEffects.POISON, MobEffects.WITHER, MobEffects.HUNGER, MobEffects.WEAKNESS,
                    MobEffects.SLOWNESS, MobEffects.MINING_FATIGUE, MobEffects.NAUSEA,
                    MobEffects.BLINDNESS, MobEffects.DARKNESS)))
            .onConsume(new ApplyStatusEffectsConsumeEffect(new MobEffectInstance(MobEffects.NIGHT_VISION, 20 * 30)))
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

    private static Item item(String name, UnaryOperator<Item.Properties> settings) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, BackroomsMod.id(name));
        return Registry.register(BuiltInRegistries.ITEM, key, new Item(settings.apply(new Item.Properties().setId(key))));
    }

    public static void register() {
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, BackroomsMod.id("main"), FabricCreativeModeTab.builder()
                .title(Component.translatable("itemGroup.backrooms_level0"))
                .icon(() -> new ItemStack(ALMOND_WATER))
                .displayItems((context, output) -> {
                    ModBlocks.BLOCK_ITEMS.forEach(output::accept);
                    output.accept(ALMOND_WATER);
                    output.accept(WALLPAPER_SCRAP);
                    output.accept(CARPET_FIBER);
                    output.accept(LEVEL_COMPASS);
                })
                .build());
    }

    private ModItems() {}
}
