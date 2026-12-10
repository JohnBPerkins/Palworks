package dev.dayswork.job.handler;

import dev.dayswork.animation.WorkAnimations;
import dev.dayswork.station.FurnaceHelper;
import dev.dayswork.station.KindlingHeat;
import dev.dayswork.suitability.Suitability;
import dev.dayswork.suitability.SuitabilityDetector;
import java.util.List;

/**
 * Lighting a furnace with Ember, so it burns as long as the kindler's level gives (see
 * {@link KindlingHeat}). A level 1 kindler stays and lights it again each smelt while it has more
 * to smelt; one of a higher level lights it and goes, and the furnace going out makes it work again.
 */
final class FuelFurnaceHandler implements JobHandler {

    // One cycle matches one smelting operation: Ember, lighting the furnace as its flames reach
    // it, then wait out the rest of the smelt.
    private static final int CYCLE_TICKS = 200;
    private final Step ember =
            Step.animated("ember", 0, WorkAnimations.IGNITE_FURNACE, Step.effect(FuelFurnaceHandler::ignite));
    private final List<Step> steps = List.of(
            ember,
            // A level 1 kindler waits by its furnace: re-igniting once per cycle keeps it lit across
            // repeats, the 201-tick burn covering the 200-tick gap to the next ignite, however long
            // the species' ember takes
            Step.pause("smelt", species -> Math.max(0, CYCLE_TICKS - ember.ticksFor(species)))
                    .onlyIf(FuelFurnaceHandler::staysAtItsFurnace));

    @Override
    public List<Step> steps() {
        return steps;
    }

    private static int kindlingLevel(JobContext ctx) {
        return SuitabilityDetector.getSuitabilityLevel(ctx.pokemon(), Suitability.KINDLING);
    }

    private static boolean staysAtItsFurnace(JobContext ctx) {
        return KindlingHeat.staysToRelight(kindlingLevel(ctx));
    }

    private static void ignite(JobContext ctx) {
        int burnDuration = KindlingHeat.burnTicks(kindlingLevel(ctx));
        FurnaceHelper.igniteFurnace(ctx.level(), ctx.pos(), burnDuration);
        ctx.didWork(1);
    }

    @Override
    public boolean repeatAfterComplete(JobContext ctx) {
        // Keep going only if it stays to relight, and the furnace still has more than the item
        // being smelted
        return staysAtItsFurnace(ctx) && FurnaceHelper.hasQueuedItems(ctx.level(), ctx.pos());
    }
}
