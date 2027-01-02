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

    private static SoundEvent sound(String name) {
        Identifier id = BackroomsMod.id(name);
        return Registry.register(BuiltInRegistries.SOUND_EVENT, id, SoundEvent.createVariableRangeEvent(id));
    }

    /** Calling this loads the class, which registers everything above. */
    public static void register() {}

    private ModSounds() {}
}
