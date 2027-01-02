package io.github.backrooms.level0.client;

import io.github.backrooms.level0.BackroomsMod;
import io.github.backrooms.level0.item.FieldJournalItem;
import io.github.backrooms.level0.registry.ModEntities;
import io.github.backrooms.level0.registry.ModMenus;
import io.github.backrooms.level0.registry.Woods;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.ModelLayerRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.core.registries.BuiltInClientRegistries;
import net.minecraft.client.core.registries.ClientRegistries;
import net.minecraft.client.gui.screens.MenuScreens;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.gui.screens.inventory.MenuAccess;
import net.minecraft.client.model.geom.ModelLayerLocation;
import net.minecraft.client.model.object.boat.BoatModel;
import net.minecraft.client.renderer.entity.BoatRenderer;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.core.Registry;
import net.minecraft.core.WritableRegistry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.vehicle.boat.AbstractBoat;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** Everything that only exists where there is a screen. */
public final class BackroomsClient implements ClientModInitializer {
    private static final boolean[] PLAIN = {false}, GLOWING = {true};

    @Override
    public void onInitializeClient() {
        creature(ModEntities.SMILER, CreatureShapes::smiler, 0.0F, GLOWING, "smiler");
        creature(ModEntities.HOUND, CreatureShapes::hound, 0.6F, GLOWING, "hound");
        creature(ModEntities.CLUMP, CreatureShapes::clump, 0.8F, GLOWING, "clump");
        creature(ModEntities.DEATHMOTH, CreatureShapes::deathmoth, 0.3F, new boolean[] {true, true}, "deathmoth", "deathmoth_female");
        creature(ModEntities.SKIN_STEALER, CreatureShapes::skinStealer, 0.5F, new boolean[] {false, true}, "skin_stealer", "skin_stealer_revealed");
        creature(ModEntities.WRETCH, CreatureShapes::wretch, 0.5F, GLOWING, "wretch");
        creature(ModEntities.DULLER, CreatureShapes::duller, 0.4F, GLOWING, "duller");
        creature(ModEntities.WINDOW, CreatureShapes::window, 0.0F, PLAIN, "window");
        creature(ModEntities.SURVIVOR, CreatureShapes::survivor, 0.5F, new boolean[5], "survivor", "survivor_1", "survivor_2", "survivor_3", "survivor_4");
        creature(ModEntities.GUARD, CreatureShapes::guard, 0.5F, new boolean[5], "guard", "guard_1", "guard_2", "guard_3", "guard_4");
        creature(ModEntities.THE_DROWNED, CreatureShapes::theDrowned, 0.6F, GLOWING, "the_drowned");
        creature(ModEntities.AUTOMATON, CreatureShapes::automaton, 0.5F, GLOWING, "automaton");

        // Level 5
        creature(ModEntities.BELLHOP, CreatureShapes::bellhop, 0.4F, GLOWING, "bellhop");
        creature(ModEntities.CROUPIER, CreatureShapes::croupier, 0.5F, PLAIN, "croupier");
        creature(ModEntities.FACELING, CreatureShapes::faceling, 0.5F, new boolean[3], "faceling", "faceling_1", "faceling_2");
        creature(ModEntities.ARCHIVIST, CreatureShapes::archivist, 0.6F, GLOWING, "archivist");
        creature(ModEntities.ARGOS_SENTINEL, CreatureShapes::argosSentinel, 0.7F, new boolean[] {false, true}, "argos_sentinel", "argos_sentinel_awake");

        // Levels 6 and 7
        creature(ModEntities.MIMICRY, CreatureShapes::mimicry, 0.4F, GLOWING, "mimicry");
        creature(ModEntities.NEON_LADY, CreatureShapes::neonLady, 0.4F, new boolean[] {true, true}, "neon_lady", "neon_lady_red");
        creature(ModEntities.HOLLOW, CreatureShapes::hollow, 0.0F, new boolean[] {false, true}, "hollow", "hollow_seen");
        creature(ModEntities.VEILED, CreatureShapes::veiled, 0.5F, new boolean[] {false, true}, "veiled", "veiled_awake");
        creature(ModEntities.TINY, CreatureShapes::tiny, 0.0F, GLOWING, "tiny");
        creature(ModEntities.THE_THING, CreatureShapes::theThing, 0.0F, GLOWING, "the_thing");
        creature(ModEntities.TRENCH_STALKER, CreatureShapes::trenchStalker, 0.0F, GLOWING, "trench_stalker");
        creature(ModEntities.SEAWALKER, CreatureShapes::seawalker, 0.8F, GLOWING, "seawalker");

        // Levels 8 to 11
        creature(ModEntities.LURKER, CreatureShapes::lurker, 0.6F, new boolean[] {false, true}, "lurker", "lurker_awake");
        creature(ModEntities.BROOD, CreatureShapes::brood, 0.3F, GLOWING, "brood");
        creature(ModEntities.SANCTUM_GUARDIAN, CreatureShapes::sanctumGuardian, 0.5F, new boolean[] {true, true}, "sanctum_guardian", "sanctum_guardian_warning");
        creature(ModEntities.PROWLER, CreatureShapes::prowler, 0.4F, GLOWING, "prowler");
        creature(ModEntities.HAYRULER, CreatureShapes::hayruler, 0.8F, new boolean[] {false, true}, "hayruler", "hayruler_angry");
        creature(ModEntities.COMMUTER, CreatureShapes::commuter, 0.5F, PLAIN, "commuter");
        creature(ModEntities.LUCKY_CRANE, CreatureShapes::luckyCrane, 0.3F, PLAIN, "lucky_crane");
        creature(ModEntities.DEALER, CreatureShapes::dealer, 0.5F, new boolean[3], "dealer", "dealer_1", "dealer_2");

        // And whoever lives in the more famous places
        creature(ModEntities.PARTYGOER, CreatureShapes::partygoer, 0.5F, GLOWING, "partygoer");
        creature(ModEntities.HOWLER, CreatureShapes::howler, 0.6F, GLOWING, "howler");
        creature(ModEntities.KITTY, CreatureShapes::kitty, 0.4F, PLAIN, "kitty");
        creature(ModEntities.PERFECTED, CreatureShapes::perfected, 0.0F, new boolean[] {true, true}, "perfected", "perfected_wrath");
        creature(ModEntities.PURSUER, CreatureShapes::pursuer, 0.0F, GLOWING, "pursuer");
        creature(ModEntities.BILGE_CRAWLER, CreatureShapes::bilgeCrawler, 0.3F, GLOWING, "bilge_crawler");
        creature(ModEntities.LAMPLIGHTER, CreatureShapes::lamplighter, 0.4F, new boolean[] {true, true}, "lamplighter", "lamplighter_angry");
        creature(ModEntities.TAR_HAND, CreatureShapes::tarHand, 0.0F, GLOWING, "tar_hand");

        ModelLayerLocation boat = new ModelLayerLocation(BackroomsMod.id("boat/rosewood"), "main"), chestBoat = new ModelLayerLocation(BackroomsMod.id("chest_boat/rosewood"), "main");
        ModelLayerRegistry.registerModelLayer(boat, BoatModel::createBoatModel);
        ModelLayerRegistry.registerModelLayer(chestBoat, BoatModel::createChestBoatModel);
        BackroomsClient.<AbstractBoat>renderer(Woods.ROSEWOOD.boat, context -> new BoatRenderer(context, boat));
        BackroomsClient.<AbstractBoat>renderer(Woods.ROSEWOOD.chestBoat, context -> new BoatRenderer(context, chestBoat));

        screen(ModMenus.SLOTS, SlotsScreen::new);
        screen(ModMenus.BLACKJACK, BlackjackScreen::new);
        screen(ModMenus.ROULETTE, RouletteScreen::new);

        // Beneath everything else on the screen.
        HudElementRegistry.attachElementBefore(VanillaHudElements.MISC_OVERLAYS, BackroomsMod.id("unease"), new UneaseOverlay());
        FieldJournalItem.openScreen = () -> Minecraft.getInstance().gui.setScreen(new JournalScreen());
    }

    @SuppressWarnings("unchecked")
    private static <M extends AbstractContainerMenu, S extends Screen & MenuAccess<M>> void screen(MenuType<M> type, MenuScreens.ScreenConstructor<M, S> screen) {
        MenuScreens.register((WritableRegistry<MenuScreens.ScreenConstructor<?, ?>>) BuiltInClientRegistries.MENU_SCREEN, type, screen);
    }

    private static void creature(EntityType<? extends Mob> type, ModelLayerRegistry.TexturedLayerDefinitionProvider shape,
            float shadow, boolean[] glows, String... textures) {
        Identifier id = BuiltInRegistries.ENTITY_TYPE.getKey(type);
        ModelLayerLocation layer = new ModelLayerLocation(id, "main");
        ModelLayerRegistry.registerModelLayer(layer, shape);
        EntityRendererProvider<Mob> provider = context -> new CreatureRenderer(context, layer, shadow, textures, glows);
        renderer(type, provider);
    }

    private static <E extends Entity> void renderer(EntityType<? extends E> type, EntityRendererProvider<E> provider) {
        Registry.register(BuiltInClientRegistries.ENTITY_RENDERER, ResourceKey.create(ClientRegistries.ENTITY_RENDERER, BuiltInRegistries.ENTITY_TYPE.getKey(type)), provider);
    }
}
