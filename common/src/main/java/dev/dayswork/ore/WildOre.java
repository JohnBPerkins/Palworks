package dev.dayswork.ore;

import dev.dayswork.boulder.Boulders;
import dev.dayswork.crystal.MiningTool;
import dev.dayswork.job.JobBlockTags;
import dev.dayswork.suitability.Suitability;
import java.util.EnumSet;
import java.util.Set;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Ore out in the world that a miner can see: a block of {@code #dayswork:ores} with a side open to
 * the air, in a cave as on a cliff. Only the ore is mined, never the stone round it, and ore still
 * buried isn't work until something opens it up. A boulder's ore is the boulder's, mined from its
 * top down like the rest of it (see {@link Boulders}), never as wild ore.
 */
public final class WildOre {
    private WildOre() {}

    /** Whether this block is an ore a miner takes (see {@link JobBlockTags#ORES}). */
    public static boolean isOre(BlockState state) {
        return state.is(JobBlockTags.ORES);
    }

    /**
     * Whether the ore at {@code pos} is wild ore to mine now: an ore that can be broken, open to the
     * air, no boulder's.
     */
    public static boolean isMinable(Level level, BlockPos pos, BlockState state) {
        return isOre(state)
                && MiningTool.isBreakable(level, pos, state)
                && isExposed(level, pos)
                && !(level instanceof ServerLevel serverLevel
                        && Boulders.get(serverLevel).boulderAt(pos) != null);
    }

    /** Whether any side of the block at {@code pos} touches air (cave air too). */
    public static boolean isExposed(Level level, BlockPos pos) {
        BlockPos.MutableBlockPos next = new BlockPos.MutableBlockPos();
        for (Direction side : Direction.values()) {
            if (level.getBlockState(next.setWithOffset(pos, side)).isAir()) {
                return true;
            }
        }
        return false;
    }

    /** The skills mining this ore takes: Mining, and Nether work too for a Nether ore. */
    public static Set<Suitability> skillsFor(BlockState state) {
        return state.is(JobBlockTags.NETHER_ORES)
                ? EnumSet.of(Suitability.MINING, Suitability.NETHER)
                : EnumSet.of(Suitability.MINING);
    }
}
