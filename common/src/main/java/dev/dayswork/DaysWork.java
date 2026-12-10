package dev.dayswork;

import net.minecraft.resources.ResourceLocation;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public final class DaysWork {
    public static final String MOD_ID = "dayswork";
    /**
     * Day's Work's logger. Job-level events log at DEBUG (in {@code logs/debug.log} in dev runs, and
     * on NeoForge); per-tick detail at TRACE, off unless the log config turns it on.
     */
    public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

    private DaysWork() {}

    /** An id in Day's Work's namespace: {@code dayswork:<path>}. */
    public static ResourceLocation id(String path) {
        return ResourceLocation.fromNamespaceAndPath(MOD_ID, path);
    }
}
