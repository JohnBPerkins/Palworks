package dev.dayswork.fabric;

import dev.dayswork.DaysWorkCommon;
import net.fabricmc.api.ModInitializer;

/** Fabric's entry point: everything is set up in common (see {@link DaysWorkCommon}). */
public class DaysWorkFabric implements ModInitializer {
    @Override
    public void onInitialize() {
        DaysWorkCommon.init();
    }
}
