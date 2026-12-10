package dev.dayswork.neoforge;

import dev.dayswork.DaysWork;
import dev.dayswork.DaysWorkCommon;
import net.neoforged.fml.common.Mod;

/** NeoForge's entry point: everything is set up in common (see {@link DaysWorkCommon}). */
@Mod(DaysWork.MOD_ID)
public class DaysWorkNeoForge {
    public DaysWorkNeoForge() {
        DaysWorkCommon.init();
    }
}
