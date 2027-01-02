package io.github.backrooms.level0.registry;

import io.github.backrooms.level0.BackroomsMod;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.Identifier;
import net.minecraft.sounds.SoundEvent;

public final class ModSounds {
    // Looped by the ambient_sounds attribute of the dimension types and biomes.
    public static final SoundEvent BUZZ = sound("ambient.level0.buzz");
    public static final SoundEvent CONCRETE_HALL = sound("ambient.concrete_hall");
    public static final SoundEvent UTILITY_HALLS = sound("ambient.utility_halls");
    public static final SoundEvent ELECTRICAL = sound("ambient.electrical");
    public static final SoundEvent OFFICE = sound("ambient.office");
    public static final SoundEvent STORM_WIND = sound("ambient.storm_wind");
    public static final SoundEvent VOID_HUM = sound("ambient.void_hum");
    public static final SoundEvent BLOWN_OUT = sound("ambient.blown_out");
    public static final SoundEvent AMBIENT_DRAFT = sound("ambient.draft");
    public static final SoundEvent ENTITY_WINDOW_SHATTER = sound("entity.window.shatter");

    // What people hear when they have been down here for too long.
    public static final SoundEvent PLAYER_WHISPER = sound("player.whisper");
    public static final SoundEvent PLAYER_TINNITUS = sound("player.tinnitus");
    public static final SoundEvent PLAYER_FOOTSTEP = sound("player.footstep");
    public static final SoundEvent PLAYER_HEARTBEAT = sound("player.heartbeat");

    // Entities
    public static final SoundEvent ENTITY_HOUND_GROWL = sound("entity.hound.growl");
    public static final SoundEvent ENTITY_HOUND_ATTACK = sound("entity.hound.attack");
    public static final SoundEvent ENTITY_HOUND_HURT = sound("entity.hound.hurt");
    public static final SoundEvent ENTITY_SMILER_HISS = sound("entity.smiler.hiss");
    public static final SoundEvent ENTITY_SMILER_LUNGE = sound("entity.smiler.lunge");
    public static final SoundEvent ENTITY_CLUMP_CREAK = sound("entity.clump.creak");
    public static final SoundEvent ENTITY_DEATHMOTH_FLUTTER = sound("entity.deathmoth.flutter");
    public static final SoundEvent ENTITY_SKIN_STEALER_MIMIC = sound("entity.skin_stealer.mimic");
    public static final SoundEvent ENTITY_SKIN_STEALER_SCREAM = sound("entity.skin_stealer.scream");
    public static final SoundEvent ENTITY_WRETCH_MOAN = sound("entity.wretch.moan");
    public static final SoundEvent ENTITY_WRETCH_HURT = sound("entity.wretch.hurt");
    public static final SoundEvent ENTITY_DULLER_DRONE = sound("entity.duller.drone");
    public static final SoundEvent ENTITY_AUTOMATON_CLICK = sound("entity.automaton.click");
    public static final SoundEvent ENTITY_WINDOW_KNOCK = sound("entity.window.knock");
    public static final SoundEvent ITEM_PISTOL_SHOT = sound("item.pistol.shot");
    public static final SoundEvent ITEM_SHOTGUN_SHOT = sound("item.shotgun.shot");
    public static final SoundEvent ITEM_GUN_RELOAD = sound("item.gun.reload");
    public static final SoundEvent ITEM_GUN_LOADED = sound("item.gun.loaded");
    public static final SoundEvent ITEM_GUN_EMPTY = sound("item.gun.empty");

    // Items
    public static final SoundEvent ITEM_CRANK = sound("item.crank");
    public static final SoundEvent ITEM_SWITCH = sound("item.switch");
    public static final SoundEvent ITEM_CASSETTE = sound("item.cassette");

    // Act 2
    public static final SoundEvent AMBIENT_HOTEL = sound("ambient.hotel");
    public static final SoundEvent AMBIENT_BOILERS = sound("ambient.boilers");
    public static final SoundEvent AMBIENT_CASINO = sound("ambient.casino");
    public static final SoundEvent AMBIENT_SCENIC = sound("ambient.scenic");
    public static final SoundEvent AMBIENT_LIBRARY = sound("ambient.library");
    public static final SoundEvent AMBIENT_MONASTERIES = sound("ambient.monasteries");
    public static final SoundEvent ACT_TWO = sound("act.two");
    public static final SoundEvent ECHO_JAZZ = sound("echo.jazz");
    public static final SoundEvent ENTITY_BELLHOP_BELL = sound("entity.bellhop.bell");
    public static final SoundEvent ENTITY_BELLHOP_HUM = sound("entity.bellhop.hum");
    public static final SoundEvent ENTITY_ARCHIVIST_HUSH = sound("entity.archivist.hush");
    public static final SoundEvent ENTITY_ARCHIVIST_RUSTLE = sound("entity.archivist.rustle");
    public static final SoundEvent ENTITY_SENTINEL_WAKE = sound("entity.sentinel.wake");
    public static final SoundEvent ENTITY_SENTINEL_BREATH = sound("entity.sentinel.breath");
    public static final SoundEvent ENTITY_CROUPIER_SHUFFLE = sound("entity.croupier.shuffle");
    public static final SoundEvent CASINO_TICK = sound("casino.tick");
    public static final SoundEvent CASINO_LEVER = sound("casino.lever");
    public static final SoundEvent CASINO_CHIPS = sound("casino.chips");
    public static final SoundEvent CASINO_WIN = sound("casino.win");
    public static final SoundEvent CASINO_WHEEL = sound("casino.wheel");
    public static final SoundEvent AMBIENT_LIGHTS_OUT = sound("ambient.lights_out");
    public static final SoundEvent AMBIENT_SNACKROOMS = sound("ambient.snackrooms");
    public static final SoundEvent AMBIENT_NEON_MAZE = sound("ambient.neon_maze");
    public static final SoundEvent AMBIENT_VANTABLACK = sound("ambient.vantablack");
    public static final SoundEvent AMBIENT_VEIL = sound("ambient.veil");
    public static final SoundEvent AMBIENT_OCEAN = sound("ambient.ocean");
    public static final SoundEvent AMBIENT_CALM_SEA = sound("ambient.calm_sea");
    public static final SoundEvent AMBIENT_WARM_SEA = sound("ambient.warm_sea");
    public static final SoundEvent AMBIENT_MIDNIGHT = sound("ambient.midnight");
    public static final SoundEvent AMBIENT_HADAL = sound("ambient.hadal");
    public static final SoundEvent AMBIENT_TARTAREAL = sound("ambient.tartareal");
    public static final SoundEvent AMBIENT_EVACUATION = sound("ambient.evacuation");
    public static final SoundEvent WAVES = sound("waves");
    public static final SoundEvent PRESSURE = sound("pressure");
    public static final SoundEvent GUST = sound("gust");
    public static final SoundEvent AVALANCHE = sound("avalanche");
    public static final SoundEvent ITEM_CANISTER = sound("item.canister");
    public static final SoundEvent ENTITY_MIMICRY_LURE = sound("entity.mimicry.lure");
    public static final SoundEvent ENTITY_MIMICRY_BITE = sound("entity.mimicry.bite");
    public static final SoundEvent ENTITY_NEON_LADY_SING = sound("entity.neon_lady.sing");
    public static final SoundEvent ENTITY_NEON_LADY_RED = sound("entity.neon_lady.red");
    public static final SoundEvent ENTITY_HOLLOW_BREATH = sound("entity.hollow.breath");
    public static final SoundEvent ENTITY_VEILED_RUSTLE = sound("entity.veiled.rustle");
    public static final SoundEvent ENTITY_TINY_CALL = sound("entity.tiny.call");
    public static final SoundEvent ENTITY_THE_THING_ROAR = sound("entity.the_thing.roar");
    public static final SoundEvent ENTITY_TRENCH_STALKER_CLICK = sound("entity.trench_stalker.click");
    public static final SoundEvent ENTITY_SEAWALKER_GROAN = sound("entity.seawalker.groan");
    public static final SoundEvent AMBIENT_CAVES = sound("ambient.caves");
    public static final SoundEvent AMBIENT_DEAD_CAVERNS = sound("ambient.dead_caverns");
    public static final SoundEvent AMBIENT_SANCTUM = sound("ambient.sanctum");
    public static final SoundEvent AMBIENT_SUBURBS = sound("ambient.suburbs");
    public static final SoundEvent AMBIENT_MARKET_NIGHT = sound("ambient.market_night");
    public static final SoundEvent AMBIENT_FIELDS = sound("ambient.fields");
    public static final SoundEvent AMBIENT_HAY_HEAVEN = sound("ambient.hay_heaven");
    public static final SoundEvent AMBIENT_CITY = sound("ambient.city");
    public static final SoundEvent AMBIENT_REFUGE = sound("ambient.refuge");
    public static final SoundEvent LOW_FREQUENCY = sound("low_frequency");
    public static final SoundEvent ENTITY_LURKER_WAKE = sound("entity.lurker.wake");
    public static final SoundEvent ENTITY_BROOD_SKITTER = sound("entity.brood.skitter");
    public static final SoundEvent ENTITY_PROWLER_WHISTLE = sound("entity.prowler.whistle");
    public static final SoundEvent ENTITY_HAYRULER_RUSTLE = sound("entity.hayruler.rustle");
    public static final SoundEvent ENTITY_COMMUTER_TUT = sound("entity.commuter.tut");
    public static final SoundEvent ENTITY_CRANE_FLUTTER = sound("entity.crane.flutter");
    public static final SoundEvent CLICK = sound("click");
    public static final SoundEvent CLANK = sound("clank");
    public static final SoundEvent ITEM_RADIO = sound("item.radio");
    public static final SoundEvent BLOCK_BOOMBOX = sound("block.boombox");
    public static final SoundEvent AMBIENT_POOLS = sound("ambient.pools");
    public static final SoundEvent AMBIENT_PARTY = sound("ambient.party");
    public static final SoundEvent AMBIENT_CRIMSON = sound("ambient.crimson");
    public static final SoundEvent AMBIENT_PINK_HOUSE = sound("ambient.pink_house");
    public static final SoundEvent AMBIENT_CORRIDOR_RUN = sound("ambient.corridor_run");
    public static final SoundEvent ENTITY_PARTYGOER_GIGGLE = sound("entity.partygoer.giggle");
    public static final SoundEvent BALLOON_POP = sound("balloon.pop");
    public static final SoundEvent ENTITY_KITTY_PURR = sound("entity.kitty.purr");
    public static final SoundEvent ENTITY_PERFECTED_HUM = sound("entity.perfected.hum");
    public static final SoundEvent ENTITY_PERFECTED_BEAM = sound("entity.perfected.beam");
    public static final SoundEvent ENTITY_PURSUER_ROAR = sound("entity.pursuer.roar");
    public static final SoundEvent PURSUIT = sound("pursuit");
    public static final SoundEvent ENTITY_LAMPLIGHTER_CREAK = sound("entity.lamplighter.creak");
    public static final SoundEvent ENTITY_TAR_HAND_GRAB = sound("entity.tar_hand.grab");
    public static final SoundEvent SLIDE = sound("slide");
    public static final SoundEvent AMBIENT_GREY_JUNGLE = sound("ambient.grey_jungle");
    public static final SoundEvent ENTITY_HOWLER_HOWL = sound("entity.howler.howl");
    public static final SoundEvent ENTITY_HOWLER_SNARL = sound("entity.howler.snarl");
    public static final SoundEvent ENTITY_HOWLER_BREATH = sound("entity.howler.breath");
    public static final SoundEvent BLOCK_GREY_CLOCK_TICK = sound("block.grey_clock.tick");
    public static final SoundEvent BLOCK_GREY_CLOCK_STRIKE = sound("block.grey_clock.strike");
    public static final SoundEvent BLOCK_PENTAGRAM_OPEN = sound("block.pentagram.open");

    private static SoundEvent sound(String name) {
        Identifier id = BackroomsMod.id(name);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
    }

    /** Calling this loads the class, which registers everything above. */
    public static void register() {}

    private ModSounds() {}
}
