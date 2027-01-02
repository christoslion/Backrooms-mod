package io.github.backrooms.level0.registry;

import static io.github.backrooms.level0.registry.ModItems.*;

import java.util.ArrayList;
import java.util.List;

import io.github.backrooms.level0.BackroomsMod;
import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ItemLike;

/**
 * The creative tabs: blocks by level, items by what they are for. Ten tabs fill exactly one page.
 * Fabric sorts them by name, which is why the names start with a number.
 */
public final class ModTabs {
    /** Blocks that were added later than the rest of Level 0. */
    private static final List<Item> MORE_OF_LEVEL_0 = items(ModBlocks.STAINED_CEILING_TILE, ModBlocks.DAMP_CARPET_STEP,
            ModBlocks.WALL_OUTLET, ModBlocks.LIGHT_SWITCH);

    public static void register() {
        List<Item> lobby = blocks(ModBlocks.DAMP_CARPET, ModBlocks.VOIDSTONE);
        lobby.addAll(MORE_OF_LEVEL_0);

        List<Item> outposts = items(ModBlocks.TRADE_COUNTER, ModBlocks.CAMP_COT);
        outposts.addAll(blocks(ModBlocks.CORRUGATED_METAL, ModBlocks.CAP_PRESS));

        List<Item> firstAct = blocks(ModBlocks.CRACKED_CONCRETE, ModBlocks.DOOR_BUTTON);
        firstAct.removeAll(MORE_OF_LEVEL_0);
        firstAct.removeAll(outposts);

        List<Item> iconic = blocks(Act2Blocks.POOL_TILE, Act2Blocks.GURNEY);
        outposts.addAll(blocks(Act2Blocks.REINFORCED_DOOR, Act2Blocks.FRAMED_PHOTO));
        outposts.removeAll(iconic);

        List<Item> survival = items(ALMOND_WATER);
        survival.addAll(between(ITEMS, SUPER_ALMOND_WATER, DUMB_GUM));
        survival.addAll(items(RATION_PACK, CANNED_BEANS));

        survival.addAll(items(STICKY_TAPE, LEVEL_COMPASS, FLASHLIGHT, CRANK_TORCH, RADIO_RECEIVER, EARMUFFS, BATTERY, FLARE, AIR_CANISTER));
        survival.addAll(between(ITEMS, LIQUID_SILENCE, REALITY_FRESHENER));
        survival.addAll(between(ITEMS, BANDAGE, MEDKIT));
        survival.addAll(items(CROWBAR, FIRE_AXE, PISTOL, PISTOL_ROUNDS, SHOTGUN, SHOTGUN_SHELLS));

        List<Item> finds = items(FIELD_JOURNAL, CREATIVE_JOURNAL);
        finds.addAll(between(ITEMS, LEVEL_KEY_0, HUB_KEY));
        finds.add(SIGIL_OF_ARGOS);
        finds.addAll(between(ITEMS, TORN_SCHEMATIC, CASSETTE_RAIN));
        finds.addAll(items(RAW_BOTTLE_CAP, STAMPED_BOTTLE_CAP, HOTEL_CHIP, HIGH_ROLLER_CHIP, JOB_SLIP, RED_PAMPHLET, SCRAP_METAL, DEAD_BATTERY, CAR_PARTS,
                WALLPAPER_SCRAP, CARPET_FIBER));

        tab("0_level_0", ModBlocks.YELLOW_WALLPAPER, lobby);
        tab("1_levels_1_to_4", ModBlocks.OIL_DRUM, firstAct);
        tab("2_level_5", Act2Blocks.SLOT_MACHINE, blocks(Act2Blocks.HOTEL_WALLPAPER, Act2Blocks.GRAVESTONE));
        tab("3_levels_6_and_7", Act2Blocks.PINK_NEON, blocks(Act2Blocks.COLD_CONCRETE, Act2Blocks.RED_MURK));
        tab("4_levels_8_to_11", Act2Blocks.ARGOS_EYE, blocks(Act2Blocks.CAVE_LIMESTONE, Act2Blocks.WHITE_PANEL));
        iconic.addAll(items(ModBlocks.GREY_CLOCK, BRANCH));
        tab("5_iconic", Act2Blocks.YELLOW_SLIDE, iconic);
        outposts.addAll(Woods.ITEMS);
        tab("6_outposts", ModBlocks.SANDBAGS, outposts);
        tab("7_survival", FLASHLIGHT, survival);
        tab("8_finds", LEVEL_KEY_0, finds);
        tab("9_spawn_eggs", ModSpawnEggs.EGGS.getFirst(), ModSpawnEggs.EGGS);
    }

    private static void tab(String name, ItemLike icon, List<Item> contents) {
        Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, BackroomsMod.id(name), FabricCreativeModeTab.builder()
                .title(Component.translatable("itemGroup.backrooms_level0." + name))
                .icon(() -> new ItemStack(icon))
                .displayItems((context, output) -> contents.forEach(output::accept))
                .build());
    }

    private static List<Item> items(ItemLike... items) {
        List<Item> list = new ArrayList<>();
        for (ItemLike item : items) list.add(item.asItem());
        return list;
    }

    private static List<Item> blocks(ItemLike first, ItemLike last) {
        return between(ModBlocks.BLOCK_ITEMS, first, last);
    }

    /** Both ends included, in the order in which they were registered. */
    private static List<Item> between(List<Item> all, ItemLike first, ItemLike last) {
        return new ArrayList<>(all.subList(all.indexOf(first.asItem()), all.indexOf(last.asItem()) + 1));
    }

    private ModTabs() {}
}
