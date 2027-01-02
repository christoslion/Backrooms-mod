package io.github.backrooms.level0.registry;

import io.github.backrooms.level0.BackroomsMod;
import io.github.backrooms.level0.casino.GameMenu;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.world.flag.FeatureFlags;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.MenuType;

/** The games of the casino. Their screens are registered on the client, in BackroomsClient. */
public final class ModMenus {
    public static final MenuType<GameMenu.Slots> SLOTS = menu("slots", new MenuType<>(GameMenu.Slots::new, FeatureFlags.VANILLA_SET));
    public static final MenuType<GameMenu.Blackjack> BLACKJACK = menu("blackjack", new MenuType<>(GameMenu.Blackjack::new, FeatureFlags.VANILLA_SET));
    public static final MenuType<GameMenu.Roulette> ROULETTE = menu("roulette", new MenuType<>(GameMenu.Roulette::new, FeatureFlags.VANILLA_SET));

    private static <T extends AbstractContainerMenu> MenuType<T> menu(String name, MenuType<T> type) {
        return Registry.register(BuiltInRegistries.MENU, BackroomsMod.id(name), type);
    }

    /** Calling this loads the class, which registers everything above. */
    public static void register() {}

    private ModMenus() {}
}
