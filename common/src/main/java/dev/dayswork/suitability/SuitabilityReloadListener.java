package dev.dayswork.suitability;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import dev.dayswork.DaysWork;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.SimpleJsonResourceReloadListener;
import net.minecraft.util.profiling.ProfilerFiller;

/**
 * Loads {@code data/<namespace>/dayswork/suitability/<job>.json} into {@link SuitabilityData} when
 * the server starts and on {@code /reload}. Registered once for both loaders, through Architectury
 * ({@code DaysWorkCommon.init}). Admins' in-game changes ({@link SuitabilityOverrides}) are put back
 * over it.
 */
public class SuitabilityReloadListener extends SimpleJsonResourceReloadListener {
    public static final ResourceLocation ID = DaysWork.id("suitability");
    public static final String DIRECTORY = "dayswork/suitability";

    public SuitabilityReloadListener() {
        super(new Gson(), DIRECTORY);
    }

    @Override
    protected void apply(
            Map<ResourceLocation, JsonElement> files, ResourceManager resourceManager, ProfilerFiller profiler) {
        Map<String, JsonElement> byId = new HashMap<>();
        files.forEach((id, json) -> byId.put(id.toString(), json));
        SuitabilityData data =
                SuitabilityData.fromFiles(byId, message -> DaysWork.LOGGER.warn("[suitability] {}", message));
        SuitabilityOverrides.setDatapack(data);
        DaysWork.LOGGER.info(
                "Loaded work suitabilities: {} jobs, {} types, {} species and forms",
                data.jobCount(),
                data.typeCount(),
                data.speciesCount());
    }
}
