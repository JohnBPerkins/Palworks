package dev.dayswork.client;

import dev.architectury.event.events.client.ClientPlayerEvent;
import dev.architectury.platform.Platform;
import dev.architectury.registry.menu.MenuRegistry;
import dev.dayswork.client.gui.DexWorkSkillFilter;
import dev.dayswork.client.gui.PokemonInteractHandler;
import dev.dayswork.client.gui.WorkSkillsOverlay;
import dev.dayswork.client.gui.WorkedByTooltip;
import dev.dayswork.config.DaysWorkClientConfig;
import dev.dayswork.inventory.ModMenuTypes;
import dev.dayswork.inventory.WorkerInventoryScreen;

/**
 * Sets up Day's Work's client side, the same on both loaders: each loader's client entry point
 * calls {@link #init} once, as the client starts.
 *
 * <p>The party HUD icons, workers' status icons and the debug overlay are still hooked up by each loader: the icons have
 * to draw after Cobblemon's HUD, and the overlay at the "after entities" stage of the world
 * render, and Architectury's events can't say either.
 */
public final class DaysWorkClient {
    private DaysWorkClient() {}

    public static void init() {
        // Each player's own display settings (config/dayswork-client.json)
        DaysWorkClientConfig.load(Platform.getConfigFolder());

        // Once the menu type is registered (on NeoForge, Architectury registers the screen in its event)
        ModMenuTypes.WORKER_INVENTORY.listen(
                type -> MenuRegistry.registerScreenFactory(type, WorkerInventoryScreen::new));

        // The work toggle (and inventory button) on Cobblemon's interact wheel
        PokemonInteractHandler.init();

        // Work skills on Cobblemon's PC and summary screens
        WorkSkillsOverlay.init();

        // "Worked by" on the items of blocks Pokémon work on, while Shift is held
        WorkedByTooltip.init();

        // A work skill filter on Cobblemon's Pokédex
        DexWorkSkillFilter.init();

        // Another world or server: what this one said about its workers was about its own
        ClientPlayerEvent.CLIENT_PLAYER_QUIT.register(player -> ClientWorkerData.clear());
    }
}
