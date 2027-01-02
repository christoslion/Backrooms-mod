package io.github.backrooms.level0.registry;

import java.util.ArrayList;
import java.util.List;

import io.github.backrooms.level0.BackroomsMod;
import io.github.backrooms.level0.entity.Archivist;
import io.github.backrooms.level0.entity.ArgosSentinel;
import io.github.backrooms.level0.entity.Automaton;
import io.github.backrooms.level0.entity.BackroomsMonster;
import io.github.backrooms.level0.entity.Bellhop;
import io.github.backrooms.level0.entity.Clump;
import io.github.backrooms.level0.entity.Croupier;
import io.github.backrooms.level0.entity.Deathmoth;
import io.github.backrooms.level0.entity.Duller;
import io.github.backrooms.level0.entity.Faceling;
import io.github.backrooms.level0.entity.Guard;
import io.github.backrooms.level0.entity.Hound;
import io.github.backrooms.level0.entity.SkinStealer;
import io.github.backrooms.level0.entity.Smiler;
import io.github.backrooms.level0.entity.TheDrowned;
import io.github.backrooms.level0.entity.Survivor;
import io.github.backrooms.level0.entity.WindowFigure;
import io.github.backrooms.level0.entity.Wretch;
import io.github.backrooms.level0.entity.Hollow;
import io.github.backrooms.level0.entity.Mimicry;
import io.github.backrooms.level0.entity.NeonLady;
import io.github.backrooms.level0.entity.Seawalker;
import io.github.backrooms.level0.entity.TheThing;
import io.github.backrooms.level0.entity.Tiny;
import io.github.backrooms.level0.entity.TrenchStalker;
import io.github.backrooms.level0.entity.Veiled;
import io.github.backrooms.level0.entity.Brood;
import io.github.backrooms.level0.entity.Commuter;
import io.github.backrooms.level0.entity.Dealer;
import io.github.backrooms.level0.entity.Hayruler;
import io.github.backrooms.level0.entity.LuckyCrane;
import io.github.backrooms.level0.entity.Lurker;
import io.github.backrooms.level0.entity.Prowler;
import io.github.backrooms.level0.entity.SanctumGuardian;
import io.github.backrooms.level0.entity.BilgeCrawler;
import io.github.backrooms.level0.entity.Howler;
import io.github.backrooms.level0.entity.Kitty;
import io.github.backrooms.level0.entity.Lamplighter;
import io.github.backrooms.level0.entity.Partygoer;
import io.github.backrooms.level0.entity.Perfected;
import io.github.backrooms.level0.entity.Pursuer;
import io.github.backrooms.level0.entity.TarHand;
import net.fabricmc.fabric.api.object.builder.v1.entity.FabricDefaultAttributeRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.AttributeSupplier;

/** Models and textures are registered on the client, in BackroomsClient. */
public final class ModEntities {
    /** Everything below, in order. Each of them gets a spawn egg, see {@link ModSpawnEggs}. */
    public static final List<EntityType<? extends Mob>> CREATURES = new ArrayList<>();

    public static final EntityType<Smiler> SMILER = entity("smiler", Smiler::new, 0.8F, 2.1F, Smiler.attributes());
    public static final EntityType<Hound> HOUND = entity("hound", Hound::new, 0.9F, 1.1F, Hound.attributes());
    public static final EntityType<Clump> CLUMP = entity("clump", Clump::new, 1.2F, 1.1F, Clump.attributes());
    public static final EntityType<Deathmoth> DEATHMOTH = entity("deathmoth", Deathmoth::new, 0.7F, 0.5F, Deathmoth.attributes());
    public static final EntityType<SkinStealer> SKIN_STEALER = entity("skin_stealer", SkinStealer::new, 0.6F, 2.1F, SkinStealer.attributes());
    public static final EntityType<Wretch> WRETCH = entity("wretch", Wretch::new, 0.6F, 1.8F, Wretch.attributes());
    public static final EntityType<Duller> DULLER = entity("duller", Duller::new, 0.6F, 2.6F, Duller.attributes());
    public static final EntityType<TheDrowned> THE_DROWNED = entity("the_drowned", TheDrowned::new, 0.7F, 1.9F, TheDrowned.attributes());
    public static final EntityType<Automaton> AUTOMATON = entity("automaton", Automaton::new, 0.8F, 1.7F, Automaton.attributes());

    /** Found behind some of the windows of Level 4. The journal knows it as "entity.window". */
    public static final EntityType<WindowFigure> WINDOW = entity("window", WindowFigure::new, 0.6F, 2.2F, WindowFigure.attributes());

    // Level 5
    public static final EntityType<Bellhop> BELLHOP = entity("bellhop", Bellhop::new, 0.6F, 2.0F, Bellhop.attributes());
    public static final EntityType<Croupier> CROUPIER = resident("croupier", Croupier::new, 0.6F, 2.0F, Croupier.attributes());
    public static final EntityType<Faceling> FACELING = resident("faceling", Faceling::new, 0.6F, 1.9F, Faceling.attributes());
    public static final EntityType<Archivist> ARCHIVIST = entity("archivist", Archivist::new, 0.7F, 2.5F, Archivist.attributes());
    public static final EntityType<ArgosSentinel> ARGOS_SENTINEL = resident("argos_sentinel", ArgosSentinel::new, 0.8F, 2.6F, ArgosSentinel.attributes());

    // Level 6
    public static final EntityType<Mimicry> MIMICRY = entity("mimicry", Mimicry::new, 0.6F, 2.1F, Mimicry.attributes());
    public static final EntityType<NeonLady> NEON_LADY = entity("neon_lady", NeonLady::new, 0.6F, 2.0F, NeonLady.attributes());
    public static final EntityType<Hollow> HOLLOW = entity("hollow", Hollow::new, 0.6F, 2.2F, Hollow.attributes());
    public static final EntityType<Veiled> VEILED = resident("veiled", Veiled::new, 0.7F, 1.9F, Veiled.attributes());

    // Level 7. The sizes are multiplied by the scale of each.
    public static final EntityType<Tiny> TINY = entity("tiny", Tiny::new, 1.0F, 0.8F, Tiny.attributes());
    public static final EntityType<TheThing> THE_THING = entity("the_thing", TheThing::new, 1.1F, 1.0F, TheThing.attributes());
    public static final EntityType<TrenchStalker> TRENCH_STALKER = entity("trench_stalker", TrenchStalker::new, 0.8F, 1.1F, TrenchStalker.attributes());
    public static final EntityType<Seawalker> SEAWALKER = resident("seawalker", Seawalker::new, 0.6F, 1.9F, Seawalker.attributes());

    // Levels 8 to 11
    public static final EntityType<Lurker> LURKER = entity("lurker", Lurker::new, 0.9F, 0.9F, Lurker.attributes());
    public static final EntityType<Brood> BROOD = entity("brood", Brood::new, 0.6F, 0.4F, Brood.attributes());
    public static final EntityType<SanctumGuardian> SANCTUM_GUARDIAN = resident("sanctum_guardian", SanctumGuardian::new, 0.7F, 2.1F, SanctumGuardian.attributes());
    public static final EntityType<Prowler> PROWLER = entity("prowler", Prowler::new, 0.6F, 2.3F, Prowler.attributes());
    public static final EntityType<Hayruler> HAYRULER = resident("hayruler", Hayruler::new, 0.9F, 2.9F, Hayruler.attributes());
    public static final EntityType<Commuter> COMMUTER = resident("commuter", Commuter::new, 0.6F, 2.0F, Commuter.attributes());
    public static final EntityType<LuckyCrane> LUCKY_CRANE = resident("lucky_crane", LuckyCrane::new, 0.6F, 0.6F, LuckyCrane.attributes());
    public static final EntityType<Dealer> DEALER = resident("dealer", Dealer::new, 0.6F, 1.9F, Dealer.attributes());

    // The iconic ones, and a few more that fit where they are
    public static final EntityType<Partygoer> PARTYGOER = entity("partygoer", Partygoer::new, 0.7F, 2.3F, Partygoer.attributes());
    public static final EntityType<Kitty> KITTY = resident("kitty", Kitty::new, 0.6F, 2.9F, Kitty.attributes());
    public static final EntityType<Perfected> PERFECTED = resident("perfected", Perfected::new, 1.6F, 1.6F, Perfected.attributes());
    public static final EntityType<Pursuer> PURSUER = entity("pursuer", Pursuer::new, 1.3F, 1.7F, Pursuer.attributes());
    public static final EntityType<BilgeCrawler> BILGE_CRAWLER = entity("bilge_crawler", BilgeCrawler::new, 0.9F, 0.6F, BilgeCrawler.attributes());
    public static final EntityType<Lamplighter> LAMPLIGHTER = entity("lamplighter", Lamplighter::new, 0.6F, 2.5F, Lamplighter.attributes());
    public static final EntityType<TarHand> TAR_HAND = entity("tar_hand", TarHand::new, 0.8F, 1.7F, TarHand.attributes());

    // TH3 SH4DY GR3Y
    public static final EntityType<Howler> HOWLER = entity("howler", Howler::new, 0.9F, 1.5F, Howler.attributes());

    public static final EntityType<Survivor> SURVIVOR = person("survivor", Survivor::new);

    public static final EntityType<Guard> GUARD = person("guard", Guard::new);

    private static <T extends Survivor> EntityType<T> person(String name, EntityType.EntityFactory<T> factory) {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, BackroomsMod.id(name));
        EntityType<T> type = Registry.register(BuiltInRegistries.ENTITY_TYPE, key, EntityType.Builder.of(factory, MobCategory.MISC)
                .sized(0.6F, 1.9F).eyeHeight(1.65F).clientTrackingRange(8).build(key));
        FabricDefaultAttributeRegistry.register(type, Survivor.attributes());
        CREATURES.add(type);
        return type;
    }

    private static <T extends BackroomsMonster> EntityType<T> entity(String name, EntityType.EntityFactory<T> factory,
            float width, float height, AttributeSupplier.Builder attributes) {
        return register(name, EntityType.Builder.of(factory, MobCategory.MONSTER).sized(width, height).notInPeaceful(), height, attributes);
    }

    /** Somebody who belongs to a place, and is there only once. Peaceful difficulty must not make them disappear for good. */
    private static <T extends BackroomsMonster> EntityType<T> resident(String name, EntityType.EntityFactory<T> factory,
            float width, float height, AttributeSupplier.Builder attributes) {
        return register(name, EntityType.Builder.of(factory, MobCategory.MONSTER).sized(width, height), height, attributes);
    }

    private static <T extends BackroomsMonster> EntityType<T> register(String name, EntityType.Builder<T> builder, float height, AttributeSupplier.Builder attributes) {
        ResourceKey<EntityType<?>> key = ResourceKey.create(Registries.ENTITY_TYPE, BackroomsMod.id(name));
        EntityType<T> type = Registry.register(BuiltInRegistries.ENTITY_TYPE, key, builder.eyeHeight(height * 0.88F).clientTrackingRange(8).build(key));
        FabricDefaultAttributeRegistry.register(type, attributes);
        CREATURES.add(type);
        return type;
    }

    /** Calling this loads the class, which registers everything above. */
    public static void register() {}

    private ModEntities() {}
}
