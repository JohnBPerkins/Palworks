package dev.dayswork.command;

import com.cobblemon.mod.common.entity.pokemon.PokemonEntity;
import com.cobblemon.mod.common.pokemon.Pokemon;
import dev.dayswork.boulder.BoulderKind;
import dev.dayswork.boulder.BoulderKinds;
import dev.dayswork.debug.BoulderShowcase;
import dev.dayswork.debug.DebugInfo;
import dev.dayswork.debug.DebugManager;
import dev.dayswork.debug.TestArea;
import dev.dayswork.inventory.ModMenuTypes;
import dev.dayswork.inventory.WorkerInventory;
import dev.dayswork.inventory.WorkerInventoryManager;
import dev.dayswork.job.JobManager;
import dev.dayswork.sleep.NonWorkerSleep;
import dev.dayswork.sleep.Sleep;
import dev.dayswork.worker.WorkerEligibility;
import dev.dayswork.worker.WorkerState;
import dev.dayswork.worker.WorkerStateManager;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

/**
 * Implements the /dayswork commands: a worker-activity chat toggle, worker inspection/control,
 * inventory access, and the job-state dump.
 */
public class DebugCommand {
    private static final String NO_POKEMON_NEARBY = "No owned Pokemon nearby";

    /** Toggle worker debugging for this player: job activity in chat, and the overlay in the world. */
    public static void toggleDebug(ServerPlayer player) {
        boolean on = DebugManager.toggleDebugging(player.getUUID());
        player.sendSystemMessage(Component.literal("Worker debug: "
                + (on ? "ON (activity in chat; job icons, paths and job blocks shown in the world)" : "OFF")));
    }

    /**
     * Build the test area ({@link TestArea}) from where the player stands, east and south, and say
     * where it is and anything that couldn't be placed.
     */
    public static void buildTestArea(ServerPlayer player) {
        if (!(player.level() instanceof net.minecraft.server.level.ServerLevel level)) {
            return;
        }
        player.sendSystemMessage(Component.literal("Building the Day's Work test area..."));
        TestArea.Result result = TestArea.build(level, player.blockPosition(), player);
        player.sendSystemMessage(Component.literal(String.format(
                "Built the test area from %s to %s (%d plots). You're at its north-west corner.",
                result.min().toShortString(), result.max().toShortString(), result.plots())));
        if (result.problems().isEmpty()) {
            player.sendSystemMessage(Component.literal("Everything was placed."));
        } else {
            player.sendSystemMessage(
                    Component.literal("§eCouldn't place " + result.problems().size() + ":"));
            for (String problem : result.problems()) {
                player.sendSystemMessage(Component.literal("§e- " + problem));
            }
        }
    }

    /**
     * Build a grid of boulders east and south of the player (see {@link BoulderShowcase}): every
     * kind in every style at {@code level}, or, with {@code kindId}, that kind in every style at
     * every level.
     */
    public static void buildBoulderShowcase(ServerPlayer player, int level, @Nullable String kindId) {
        if (!(player.level() instanceof net.minecraft.server.level.ServerLevel serverLevel)) {
            return;
        }
        if (BoulderKinds.current().all().isEmpty()) {
            player.sendSystemMessage(Component.literal("§eNo boulder kinds are loaded (data/*/dayswork/boulders)."));
            return;
        }
        BoulderShowcase.Result result;
        if (kindId == null) {
            result = BoulderShowcase.everyKind(
                    serverLevel, player.blockPosition().offset(2, 0, 2), level);
        } else {
            BoulderKind kind = BoulderKinds.current().get(kindId);
            if (kind == null) {
                player.sendSystemMessage(Component.literal("§eNo boulder kind \"" + kindId + "\"."));
                return;
            }
            result = BoulderShowcase.oneKind(serverLevel, player.blockPosition().offset(2, 0, 2), kind);
        }
        player.sendSystemMessage(Component.literal(String.format(
                "Built %d boulders from %s to %s.",
                result.boulders(), result.min().toShortString(), result.max().toShortString())));
    }

    /** Clear all worker reservations (force fresh job assignments). */
    public static void clearAllReservations(ServerPlayer player) {
        int count = 0;
        if (player.level() instanceof net.minecraft.server.level.ServerLevel serverLevel) {
            for (Entity entity : serverLevel.getAllEntities()) {
                if (entity instanceof com.cobblemon.mod.common.entity.pokemon.PokemonEntity pokemonEntity) {
                    Pokemon pokemon = pokemonEntity.getPokemon();
                    if (pokemon != null && pokemon.getOwnerUUID() != null) {
                        WorkerState state = WorkerStateManager.get(pokemon);
                        if (state != null && state.getCurrentReservation() != null) {
                            state.clearReservation();
                            WorkerStateManager.save(pokemon, state);
                            count++;
                        }
                    }
                }
            }
        }
        player.sendSystemMessage(Component.literal("Cleared reservations for " + count + " workers"));
    }

    /** Show inventory of nearest worker. */
    public static void showWorkerInventory(ServerPlayer player) {
        Pokemon pokemon = findNearestOwnedPokemon(player);
        if (pokemon == null) {
            player.sendSystemMessage(Component.literal(NO_POKEMON_NEARBY));
            return;
        }

        WorkerState state = WorkerStateManager.get(pokemon);
        if (state == null) {
            player.sendSystemMessage(Component.literal(pokemon.getSpecies().getName() + " is not a worker"));
            return;
        }

        player.sendSystemMessage(Component.literal("=== " + pokemon.getSpecies().getName() + " Inventory ==="));

        WorkerInventory inventory = WorkerInventoryManager.getOrCreate(pokemon);
        if (inventory.isEmpty()) {
            player.sendSystemMessage(Component.literal("Inventory: EMPTY"));
        } else {
            for (int i = 0; i < inventory.getContainerSize(); i++) {
                ItemStack stack = inventory.getItem(i);
                if (!stack.isEmpty()) {
                    player.sendSystemMessage(Component.literal(String.format(
                            "  Slot %d: %dx %s",
                            i, stack.getCount(), stack.getItem().toString())));
                }
            }
            player.sendSystemMessage(Component.literal("Total: " + inventory.getTotalItemCount() + " items"));
        }

        if (state.getCurrentReservation() != null) {
            player.sendSystemMessage(Component.literal(
                    "Current Job: " + state.getCurrentReservation().getJobType()));
            player.sendSystemMessage(
                    Component.literal("Job Step: " + state.getJobStep() + " (" + state.getStepTicks() + " ticks in)"));
        } else {
            player.sendSystemMessage(Component.literal("Current Job: IDLE"));
        }
    }

    /** Clear inventory of nearest worker. */
    public static void clearWorkerInventory(ServerPlayer player) {
        Pokemon pokemon = findNearestOwnedPokemon(player);
        if (pokemon == null) {
            player.sendSystemMessage(Component.literal(NO_POKEMON_NEARBY));
            return;
        }

        WorkerState state = WorkerStateManager.get(pokemon);
        if (state == null) {
            player.sendSystemMessage(Component.literal(pokemon.getSpecies().getName() + " is not a worker"));
            return;
        }

        WorkerInventory inventory = WorkerInventoryManager.getOrCreate(pokemon);
        inventory.clearContent();

        player.sendSystemMessage(
                Component.literal("Cleared " + pokemon.getSpecies().getName() + "'s inventory"));
    }

    /** Open the inventory GUI for the nearest worker. */
    public static void openWorkerInventoryGUI(ServerPlayer player) {
        Pokemon pokemon = findNearestOwnedPokemon(player);
        if (pokemon == null) {
            player.sendSystemMessage(Component.literal(NO_POKEMON_NEARBY));
            return;
        }
        ModMenuTypes.openWorkerInventory(player, pokemon);
    }

    /** Show worker info for the nearest Pokémon worker to the player. */
    public static void showNearestWorkerInfo(ServerPlayer player) {
        Vec3 playerPos = player.position();
        AABB searchBox = new AABB(
                playerPos.x - 10,
                playerPos.y - 10,
                playerPos.z - 10,
                playerPos.x + 10,
                playerPos.y + 10,
                playerPos.z + 10);

        for (Entity entity : player.level().getEntities(player, searchBox)) {
            Pokemon pokemon = getPokemonFromEntity(entity);
            if (pokemon != null && WorkerStateManager.hasWorkerState(pokemon)) {
                showWorkerInfo(player, pokemon);
                return;
            }
        }

        player.sendSystemMessage(Component.literal("No workers nearby"));
    }

    /** Show detailed worker info. */
    public static void showWorkerInfo(ServerPlayer player, Pokemon pokemon) {
        DebugInfo.WorkerDebugInfo info = DebugInfo.getWorkerInfo(pokemon, null);
        if (info == null) {
            player.sendSystemMessage(Component.literal("Not a worker"));
            return;
        }

        for (String line : info.toStringList()) {
            player.sendSystemMessage(Component.literal(line));
        }
    }

    /**
     * Show detailed job debug information: available jobs, reserved jobs, workers, and the
     * per-worker assignment analysis.
     */
    public static void showJobsInfo(ServerPlayer player) {
        if (!(player.level() instanceof net.minecraft.server.level.ServerLevel serverLevel)) {
            player.sendSystemMessage(Component.literal("Must be run on server"));
            return;
        }

        JobManager jobManager = JobManager.getInstance(serverLevel);
        for (String line : jobManager.getJobsDebugInfo(serverLevel)) {
            player.sendSystemMessage(Component.literal(line));
        }
    }

    /** Enable the nearest Pokemon as a worker. */
    public static void enableNearestWorker(ServerPlayer player) {
        Pokemon pokemon = findNearestOwnedPokemon(player);
        if (pokemon == null) {
            player.sendSystemMessage(Component.literal(NO_POKEMON_NEARBY));
            return;
        }

        if (WorkerStateManager.isEnabled(pokemon)) {
            player.sendSystemMessage(Component.literal(pokemon.getSpecies().getName() + " is already a worker"));
            return;
        }

        WorkerStateManager.setEnabled(pokemon, true);
        player.sendSystemMessage(
                Component.literal("Enabled " + pokemon.getSpecies().getName() + " as a worker!"));
    }

    /** Disable the nearest Pokemon worker. */
    public static void disableNearestWorker(ServerPlayer player) {
        Pokemon pokemon = findNearestOwnedPokemon(player);
        if (pokemon == null) {
            player.sendSystemMessage(Component.literal(NO_POKEMON_NEARBY));
            return;
        }

        WorkerState state = WorkerStateManager.get(pokemon);
        if (state == null || !state.isEnabled(WorkerEligibility.isFromParty(pokemon))) {
            player.sendSystemMessage(Component.literal(pokemon.getSpecies().getName() + " is not a worker"));
            return;
        }

        WorkerStateManager.setEnabled(pokemon, false);
        player.sendSystemMessage(
                Component.literal("Disabled " + pokemon.getSpecies().getName() + " as a worker"));
    }

    /**
     * Make the nearest owned Pokémon drowsy now, by Cobblemon's own drowsiness check (see
     * NonWorkerSleep.makeDrowsy), and say what it does: to a free bed, or asleep where it is.
     */
    public static void makeNearestDrowsy(ServerPlayer player) {
        Pokemon pokemon = findNearestOwnedPokemon(player);
        PokemonEntity entity = pokemon == null ? null : pokemon.getEntity();
        if (entity == null) {
            player.sendSystemMessage(Component.literal(NO_POKEMON_NEARBY));
            return;
        }
        String name = pokemon.getSpecies().getName();
        if (!NonWorkerSleep.makeDrowsy(entity)) {
            player.sendSystemMessage(Component.literal(name
                    + " isn't sleepy: it's outside its resting hours (or Cobblemon never lets it sleep,"
                    + " or it's a worker with a job or in its bedtime)"));
            return;
        }
        JobManager.NonWorkerBed bed =
                JobManager.getInstance(player.serverLevel()).nonWorkerBed(pokemon.getUuid());
        if (bed != null) {
            player.sendSystemMessage(Component.literal(
                    name + " is drowsy, and off to the bed at " + bed.pos().toShortString()));
        } else if (Sleep.cobblemonHasItAsleep(entity)) {
            player.sendSystemMessage(Component.literal(name + " is asleep"));
        } else {
            player.sendSystemMessage(Component.literal(name
                    + " is drowsy, and sleeps where it is (no free bed it fits, or it isn't a pastured"
                    + " non-worker)"));
        }
    }

    /** Find the nearest owned Pokemon to the player. */
    @Nullable
    private static Pokemon findNearestOwnedPokemon(ServerPlayer player) {
        for (Entity entity :
                player.level().getEntities(player, player.getBoundingBox().inflate(10.0))) {
            Pokemon pokemon = getPokemonFromEntity(entity);
            if (pokemon != null
                    && pokemon.getOwnerUUID() != null
                    && pokemon.getOwnerUUID().equals(player.getUUID())) {
                return pokemon;
            }
        }
        return null;
    }

    private static Pokemon getPokemonFromEntity(Entity entity) {
        if (entity instanceof com.cobblemon.mod.common.entity.pokemon.PokemonEntity pokemonEntity) {
            return pokemonEntity.getPokemon();
        }
        return null;
    }
}
