package io.github.backrooms.level0.registry;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.function.Supplier;
import java.util.function.UnaryOperator;

import io.github.backrooms.level0.BackroomsMod;
import io.github.backrooms.level0.mixin.FireBlockInvoker;
import net.fabricmc.fabric.api.event.player.UseBlockCallback;
import net.fabricmc.fabric.api.object.builder.v1.block.entity.FabricBlockEntityType;
import net.fabricmc.fabric.api.object.builder.v1.block.type.BlockSetTypeBuilder;
import net.fabricmc.fabric.api.object.builder.v1.block.type.WoodTypeBuilder;
import net.minecraft.advancements.triggers.CriteriaTriggers;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.vehicle.boat.Boat;
import net.minecraft.world.entity.vehicle.boat.ChestBoat;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BoatItem;
import net.minecraft.world.item.DoubleHighBlockItem;
import net.minecraft.world.item.HangingSignItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.StandingAndWallBlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.ButtonBlock;
import net.minecraft.world.level.block.CeilingHangingSignBlock;
import net.minecraft.world.level.block.DoorBlock;
import net.minecraft.world.level.block.FenceBlock;
import net.minecraft.world.level.block.FenceGateBlock;
import net.minecraft.world.level.block.FireBlock;
import net.minecraft.world.level.block.PressurePlateBlock;
import net.minecraft.world.level.block.RotatedPillarBlock;
import net.minecraft.world.level.block.SlabBlock;
import net.minecraft.world.level.block.StairBlock;
import net.minecraft.world.level.block.StandingSignBlock;
import net.minecraft.world.level.block.TrapDoorBlock;
import net.minecraft.world.level.block.WallHangingSignBlock;
import net.minecraft.world.level.block.WallSignBlock;
import net.minecraft.world.level.block.entity.BlockEntityTypes;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProvider;
import net.minecraft.world.level.storage.loot.providers.number.ints.ContextIntProviders;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.BlockSetType;
import net.minecraft.world.level.block.state.properties.BlockStateProperties;
import net.minecraft.world.level.block.state.properties.WoodType;
import net.minecraft.world.level.gameevent.GameEvent;
import org.jspecify.annotations.Nullable;

/**
 * Everything that is made of the mod's own kinds of wood, the way the game has it for its own. Rosewood grows, so it has logs, signs and
 * boats as well. The other three only ever turn up as boards. Names, recipes, tags and pictures are in gen/woods.py.
 */
public final class Woods {
    /** All items, family by family. */
    public static final List<Item> ITEMS = new ArrayList<>();
    private static final List<Block> SIGNS = new ArrayList<>(), HANGING_SIGNS = new ArrayList<>();

    public static final Family ROSEWOOD = new Family("rosewood", Act2Blocks.ROSEWOOD_PLANKS, Act2Blocks.ROSEWOOD_LOG, true);
    public static final Family BARN = new Family("barn_wood", Act2Blocks.BARN_PLANKS, null, true);
    public static final Family WET = new Family("wet_wood", Act2Blocks.WET_PLANKS, null, false);
    public static final Family WALNUT = new Family("walnut", Act2Blocks.WALNUT_FLOOR, null, true);

    public static final class Family {
        public final String name;
        public final Block planks, stairs, slab, fence, fenceGate, door, trapdoor, pressurePlate, button;
        public final @Nullable Block log, strippedLog, wood, strippedWood;
        public @Nullable EntityType<Boat> boat;
        public @Nullable EntityType<ChestBoat> chestBoat;
        private final boolean burns;

        private Family(String name, Block planks, @Nullable Block log, boolean burns) {
            this.name = name;
            this.planks = planks;
            this.log = log;
            this.burns = burns;
            BlockSetType set = BlockSetTypeBuilder.copyOf(BlockSetType.DEFAULT_WOOD).build();
            WoodType type = WoodTypeBuilder.copyOf(WoodType.OAK).build(BackroomsMod.id(name), set);
            if (log != null) {
                wood = block(name + "_wood", RotatedPillarBlock::new, Blocks.OAK_WOOD);
                strippedLog = block("stripped_" + name + "_log", RotatedPillarBlock::new, Blocks.STRIPPED_OAK_LOG);
                strippedWood = block("stripped_" + name + "_wood", RotatedPillarBlock::new, Blocks.STRIPPED_OAK_WOOD);
            } else {
                wood = strippedLog = strippedWood = null;
            }
            stairs = block(name + "_stairs", p -> new StairBlock(planks.defaultBlockState(), p) {}, Blocks.OAK_STAIRS);
            slab = block(name + "_slab", SlabBlock::new, Blocks.OAK_SLAB);
            fence = block(name + "_fence", FenceBlock::new, Blocks.OAK_FENCE);
            fenceGate = block(name + "_fence_gate", p -> new FenceGateBlock(type, p), Blocks.OAK_FENCE_GATE);
            door = only(name + "_door", p -> new DoorBlock(set, p) {}, Blocks.OAK_DOOR);
            item(name + "_door", p -> new DoubleHighBlockItem(door, p.useBlockDescriptionPrefix()), p -> burns ? p.cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_LARGE) : p);
            trapdoor = block(name + "_trapdoor", p -> new TrapDoorBlock(set, p) {}, Blocks.OAK_TRAPDOOR);
            pressurePlate = block(name + "_pressure_plate", p -> new PressurePlateBlock(set, p) {}, Blocks.OAK_PRESSURE_PLATE);
            button = block(name + "_button", p -> new ButtonBlock(set, 30, p) {}, Blocks.OAK_BUTTON);
            if (log == null) return;
            Block sign = only(name + "_sign", p -> new StandingSignBlock(type, p), Blocks.OAK_SIGN), wall = onWall(name + "_wall_sign", sign, p -> new WallSignBlock(type, p), Blocks.OAK_WALL_SIGN);
            Block hanging = only(name + "_hanging_sign", p -> new CeilingHangingSignBlock(type, p), Blocks.OAK_HANGING_SIGN);
            Block hangingOnWall = onWall(name + "_wall_hanging_sign", hanging, p -> new WallHangingSignBlock(type, p), Blocks.OAK_WALL_HANGING_SIGN);
            SIGNS.addAll(List.of(sign, wall));
            HANGING_SIGNS.addAll(List.of(hanging, hangingOnWall));
            item(name + "_sign", p -> new StandingAndWallBlockItem(sign, wall, Direction.DOWN, p.useBlockDescriptionPrefix()), p -> p.stacksTo(16).signText().cookingFuel(ContextIntProviders.COOKING_TIME_WOOD_ITEMS_LARGE));
            item(name + "_hanging_sign", p -> new HangingSignItem(hanging, hangingOnWall, p.useBlockDescriptionPrefix()), p -> p.stacksTo(16).signText().cookingFuel(ContextIntProviders.COOKING_TIME_HANGING_SIGNS));
            Item[] drops = new Item[2];
            boat = entity(name + "_boat", (kind, level) -> new Boat(kind, level, () -> drops[0]));
            chestBoat = entity(name + "_chest_boat", (kind, level) -> new ChestBoat(kind, level, () -> drops[1]));
            drops[0] = item(name + "_boat", BoatItem::new, p -> p.stacksTo(1).cookingFuel(ContextIntProviders.COOKING_TIME_BOATS).spawns(boat));
            drops[1] = item(name + "_chest_boat", BoatItem::new, p -> p.stacksTo(1).cookingFuel(ContextIntProviders.COOKING_TIME_BOATS).spawns(chestBoat));
        }

        private static Block only(String name, Function<BlockBehaviour.Properties, Block> factory, Block like) {
            return ModBlocks.copy(name, factory, like, p -> p);
        }

        private static Block onWall(String name, Block standing, Function<BlockBehaviour.Properties, Block> factory, Block like) {
            return ModBlocks.copy(name, factory, like, p -> p.overrideLootTable(standing.getLootTable()).overrideDescription(standing.getDescriptionId()));
        }

        private Block block(String name, Function<BlockBehaviour.Properties, Block> factory, Block like) {
            Block block = only(name, factory, like);
            ResourceKey<ContextIntProvider> time = like == Blocks.OAK_SLAB ? ContextIntProviders.COOKING_TIME_WOOD_SLABS : like == Blocks.OAK_BUTTON ? ContextIntProviders.COOKING_TIME_WOOD_ITEMS_EXTRA_SMALL : ContextIntProviders.COOKING_TIME_WOOD_BLOCKS;
            item(name, p -> new BlockItem(block, p.useBlockDescriptionPrefix()), p -> burns ? p.cookingFuel(time) : p);
            return block;
        }
    }

    private static Item item(String name, Function<Item.Properties, Item> factory, UnaryOperator<Item.Properties> settings) {
        ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, BackroomsMod.id(name));
        Item item = Registry.register(BuiltInRegistries.ITEM, key, factory.apply(settings.apply(new Item.Properties().setId(key))));
        ITEMS.add(item);
        return item;
    }

    private static <T extends net.minecraft.world.entity.Entity> EntityType<T> entity(String name, EntityType.EntityFactory<T> factory) {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, BackroomsMod.id(name));
        return Registry.register(BuiltInRegistries.ENTITY_TYPE, key, EntityType.Builder.of(factory, MobCategory.MISC).noLootTable().sized(1.375F, 0.5625F).eyeHeight(0.5625F).clientTrackingRange(10).build(key));
    }

    public static void register() {
        for (Block sign : SIGNS) ((FabricBlockEntityType) (Object) BlockEntityTypes.SIGN).addValidBlock(sign);
        for (Block sign : HANGING_SIGNS) ((FabricBlockEntityType) (Object) BlockEntityTypes.HANGING_SIGN).addValidBlock(sign);
        FireBlockInvoker fire = (FireBlockInvoker) (FireBlock) Blocks.FIRE;
        for (Family family : List.of(ROSEWOOD, BARN, WET, WALNUT)) {
            if (!family.burns) continue;
            // What the levels themselves are built of does not burn, or a single spark would take a whole hotel.
            if (family == ROSEWOOD) fire.backrooms$setFlammable(family.planks, 5, 20);
            for (Block block : List.of(family.stairs, family.slab, family.fence, family.fenceGate)) fire.backrooms$setFlammable(block, 5, 20);
            if (family.log == null) continue;
            for (Block block : List.of(family.log, family.strippedLog, family.wood, family.strippedWood)) fire.backrooms$setFlammable(block, 5, 5);
        }
        fire.backrooms$setFlammable(Act2Blocks.CRIMSON_FOLIAGE, 30, 60);
        UseBlockCallback.EVENT.register((player, level, hand, hit) -> {
            ItemStack axe = player.getItemInHand(hand);
            BlockPos pos = hit.getBlockPos();
            BlockState state = level.getBlockState(pos);
            Block bare = state.is(ROSEWOOD.log) ? ROSEWOOD.strippedLog : state.is(ROSEWOOD.wood) ? ROSEWOOD.strippedWood : null;
            if (bare == null || !axe.is(ItemTags.AXES) || player.isSpectator()) return InteractionResult.PASS;
            level.playSound(player, pos, SoundEvents.AXE_STRIP, SoundSource.BLOCKS, 1.0F, 1.0F);
            if (player instanceof ServerPlayer carver) {
                BlockState now = bare.defaultBlockState().setValue(BlockStateProperties.AXIS, state.getValue(BlockStateProperties.AXIS));
                CriteriaTriggers.ITEM_USED_ON_BLOCK.trigger(carver, pos, axe);
                level.setBlock(pos, now, Block.UPDATE_ALL_IMMEDIATE);
                level.gameEvent(GameEvent.BLOCK_CHANGE, pos, GameEvent.Context.of(player, now));
                axe.hurtAndBreak(1, player, hand.asEquipmentSlot());
            }
            return InteractionResult.SUCCESS;
        });
    }

    private Woods() {}
}
