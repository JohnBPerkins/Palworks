package dev.dayswork.hunger;

/**
 * The arithmetic of worker hunger, with no Minecraft or Cobblemon types, so it's unit-tested. See
 * {@link Hunger} for what it's used for.
 */
public final class HungerMath {
    /** Ticks in a Minecraft day. */
    public static final int TICKS_PER_DAY = 24_000;

    /** Logs of a tree that make one unit of work. */
    static final int LOGS_PER_UNIT = 8;

    /** The most units of work one tree counts as, however big: a giant jungle tree doesn't empty a worker. */
    static final int MAX_TREE_UNITS = 5;

    /** The hunger a food fills on a player's bar for each point of fullness it gives a worker. */
    static final int NUTRITION_PER_FULLNESS = 4;

    private HungerMath() {}

    /**
     * The fullness food that fills {@code nutrition} of a player's hunger bar gives a worker: a
     * quarter of it, rounded up, so a carrot (3) gives 1, bread (5) and steak (8) give 2. At least
     * 1, as every berry gives.
     */
    public static int foodFullness(int nutrition) {
        return Math.max(1, (nutrition + NUTRITION_PER_FULLNESS - 1) / NUTRITION_PER_FULLNESS);
    }

    /**
     * The fullness a trough fills a worker up to: {@code fraction} of its max, rounded up, so a
     * worker that can be fed at all eats at least one point's worth. 0 if troughs never feed.
     */
    public static int troughCap(int maxFullness, double fraction) {
        if (fraction <= 0 || maxFullness <= 0) {
            return 0;
        }
        return Math.min(maxFullness, (int) Math.ceil(maxFullness * fraction - 1e-9));
    }

    /** The fullness a worker loses each tick its work is on: {@code perDay} of its max over a day. */
    public static double idleDrainPerTick(int maxFullness, double perDay) {
        return perDay <= 0 ? 0 : perDay * maxFullness / TICKS_PER_DAY;
    }

    /** The fullness {@code units} of work use up. */
    public static double workDrain(int units, int workPerFullness) {
        return units <= 0 ? 0 : (double) units / Math.max(1, workPerFullness);
    }

    /**
     * The units of work a tree of {@code logs} logs counts as: one per {@link #LOGS_PER_UNIT}
     * (rounded up), at most {@link #MAX_TREE_UNITS}. An oak is 1, a 2x2 spruce about 4.
     */
    public static int treeUnits(int logs) {
        if (logs <= 0) {
            return 0;
        }
        return Math.min(MAX_TREE_UNITS, (logs + LOGS_PER_UNIT - 1) / LOGS_PER_UNIT);
    }

    /**
     * Fullness owed (used up, not yet taken off) after adding {@code drain} to {@code owed}: whole
     * points come off the Pokémon ({@link Drained#points}), at most what it has, and the fraction
     * left over is owed. Once it's at 0, nothing more is owed: it doesn't build up a debt to eat off.
     */
    public static Drained drain(double owed, double drain, int fullness) {
        double total = Math.max(0, owed) + Math.max(0, drain);
        int whole = (int) Math.floor(total);
        int points = Math.min(whole, Math.max(0, fullness));
        double left = fullness - points <= 0 ? 0 : total - whole;
        return new Drained(points, left);
    }

    /**
     * What a drain comes to.
     *
     * @param points whole points of fullness to take off now
     * @param owed   the fraction of a point still owed
     */
    public record Drained(int points, double owed) {}
}
