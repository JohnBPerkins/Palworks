package dev.dayswork;

import dev.architectury.event.events.common.CommandRegistrationEvent;
import dev.architectury.event.events.common.EntityEvent;
import dev.architectury.event.events.common.InteractionEvent;
import dev.architectury.event.events.common.LifecycleEvent;
import dev.architectury.event.events.common.PlayerEvent;
import dev.architectury.event.events.common.TickEvent;
import dev.architectury.registry.ReloadListenerRegistry;
import dev.dayswork.advancement.WorkerAdvancements;
import dev.dayswork.animation.WorkAnimationReloadListener;
import dev.dayswork.animation.WorkAspectSync;
import dev.dayswork.block.ModBlocks;
import dev.dayswork.block.TroughBlock;
import dev.dayswork.boulder.BoulderKindReloadListener;
import dev.dayswork.boulder.BoulderOreLevelsReloadListener;
import dev.dayswork.boulder.BoulderRise;
import dev.dayswork.command.DaysWorkCommands;
import dev.dayswork.drops.TrackedDrops;
import dev.dayswork.hunger.StartingFullness;
import dev.dayswork.hunger.TroughFoodReloadListener;
import dev.dayswork.inventory.ModMenuTypes;
import dev.dayswork.suitability.SuitabilityOverrides;
import dev.dayswork.suitability.SuitabilityReloadListener;
import dev.dayswork.worker.WorkLevelSync;
import dev.dayswork.worker.WorkerStatusSync;
import dev.dayswork.worker.WorkerTicking;
import net.minecraft.server.packs.PackType;
import net.minecraft.world.level.storage.LevelResource;

/**
 * Sets Day's Work up, the same on both loaders: each loader's entry point calls {@link #init} once,
 * and everything else goes through Architectury API.
 */
public final class DaysWorkCommon {
    private DaysWorkCommon() {}

    public static void init() {
        DaysWork.LOGGER.info("Day's Work initializing...");

        ModBlocks.register();
        ModMenuTypes.register();
        WorkerAdvancements.register();

        // Work suitabilities (data/<namespace>/dayswork/suitability) and species' own work
        // animations (data/<namespace>/dayswork/work_animations), from datapacks
        ReloadListenerRegistry.register(
                PackType.SERVER_DATA, new SuitabilityReloadListener(), SuitabilityReloadListener.ID);
        ReloadListenerRegistry.register(
                PackType.SERVER_DATA, new WorkAnimationReloadListener(), WorkAnimationReloadListener.ID);
        // How much fullness each trough food gives (data/<namespace>/dayswork/trough_food)
        ReloadListenerRegistry.register(
                PackType.SERVER_DATA, new TroughFoodReloadListener(), TroughFoodReloadListener.ID);
        // What boulders are made of (data/<namespace>/dayswork/boulders) and the Unearthing level
        // each ore takes (data/<namespace>/dayswork/boulder_ores)
        ReloadListenerRegistry.register(
                PackType.SERVER_DATA, new BoulderKindReloadListener(), BoulderKindReloadListener.ID);
        ReloadListenerRegistry.register(
                PackType.SERVER_DATA, new BoulderOreLevelsReloadListener(), BoulderOreLevelsReloadListener.ID);

        CommandRegistrationEvent.EVENT.register(
                (dispatcher, registryAccess, selection) -> dispatcher.register(DaysWorkCommands.build()));

        // Shift-right-clicking a trough with food puts the whole stack in
        InteractionEvent.RIGHT_CLICK_BLOCK.register(TroughBlock::onShiftRightClick);
        // A player's new Pokémon starts half full, not empty
        StartingFullness.register();

        // Run workers: each from its own entity tick (PokemonEntityTickMixin), JobManager once a tick
        LifecycleEvent.SERVER_STARTING.register(server -> WorkerTicking.onServerStarting());
        TickEvent.SERVER_POST.register(WorkerTicking::onServerTick);
        LifecycleEvent.SERVER_STOPPED.register(server -> WorkerTicking.onServerStopped());

        // What workers and players drop is picked up by transporters, and nothing else on the
        // ground: marked as it spawns, and given a pickup job as it comes into the world
        EntityEvent.ADD.register(TrackedDrops::onEntityAdded);
        // A rising boulder's blocks (display entities) are never loaded back: see BoulderRise
        EntityEvent.ADD.register(BoulderRise::onEntityAdded);

        // Admins' in-game changes to work suitabilities (/dayswork suitability), saved with the world
        LifecycleEvent.SERVER_STARTING.register(server -> SuitabilityOverrides.load(
                server.getWorldPath(LevelResource.ROOT).resolve(DaysWork.MOD_ID).normalize()));
        LifecycleEvent.SERVER_STOPPED.register(server -> SuitabilityOverrides.clear());

        // Work levels for the PC and summary screens: each player's party's as they change
        TickEvent.SERVER_POST.register(WorkLevelSync::onServerTick);
        PlayerEvent.PLAYER_QUIT.register(player -> WorkLevelSync.forget(player.getUUID()));
        LifecycleEvent.SERVER_STOPPED.register(server -> WorkLevelSync.clear());

        // Workers that started working before their owner joined count for the owner's advancements
        PlayerEvent.PLAYER_JOIN.register(WorkerAdvancements::onPlayerJoin);

        // Show what workers are doing as aspects, for posers to animate from
        WorkAspectSync.register();
        // And what's holding them back (hungry), for clients to show over their heads
        WorkerStatusSync.register();
        // Hit or hurt in its sleep, a worker wakes
        dev.dayswork.sleep.SleepDisturbances.register();

        // CI's server boot test looks for this line (.github/scripts/boot_server.sh)
        DaysWork.LOGGER.info("Day's Work initialized!");
    }
}
